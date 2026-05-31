package com.tdn.personalaccounting.ui.settings;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.ProfileAdapter;
import com.tdn.personalaccounting.repository.AppDatabase;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.util.Constants;
import com.tdn.personalaccounting.util.IconUtils;
import com.tdn.personalaccounting.util.LedgerIconLibrary;
import com.tdn.personalaccounting.viewmodel.SettingsViewModel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class ProfileManagementDialog extends DialogFragment {

    private SettingsViewModel viewModel;
    private ProfileAdapter adapter;
    private boolean mAllowAddProfile = true;

    private String mSelectedCustomAvatarUri = null;
    private ActivityResultLauncher<String> mGetContent;
    private android.widget.ImageView mCustomAvatarPreview;

    public static ProfileManagementDialog newInstance(boolean allowAddProfile) {
        ProfileManagementDialog fragment = new ProfileManagementDialog();
        Bundle args = new Bundle();
        args.putBoolean("allow_add_profile", allowAddProfile);
        fragment.setArguments(args);
        return fragment;
    }

    public void setViewModel(SettingsViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mAllowAddProfile = getArguments().getBoolean("allow_add_profile", true);
        }

        mGetContent = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                try {
                    requireContext().getContentResolver().takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } catch (Exception ignored) {
                }

                mSelectedCustomAvatarUri = uri.toString();
                if (mCustomAvatarPreview != null) {
                    IconUtils.setProfileIcon(mCustomAvatarPreview, mSelectedCustomAvatarUri);
                }
            }
        });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_manage_profiles, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView currentProfileText = view.findViewById(R.id.current_profile_text);
        RecyclerView recyclerView = view.findViewById(R.id.profiles_recycler_view);

        adapter = new ProfileAdapter(new ProfileAdapter.OnProfileClickListener() {
            @Override
            public void onProfileClick(String profileName) {
                viewModel.switchProfile(profileName);
                Toast.makeText(requireContext(), getString(R.string.msg_profile_switched, profileName), Toast.LENGTH_SHORT).show();
                dismiss();
                if (getActivity() != null) {
                    getActivity().recreate();
                }
            }

            @Override
            public void onEditClick(String profileName) {
                showAddEditProfileDialog(profileName);
            }

            @Override
            public void onDeleteClick(String profileName) {
                showDeleteConfirmation(profileName);
            }
        });
        recyclerView.setAdapter(adapter);

        viewModel.getCurrentProfile().observe(getViewLifecycleOwner(), profile -> {
            currentProfileText.setText(getString(R.string.current_profile, profile));
            updateList();
        });

        viewModel.getProfiles().observe(getViewLifecycleOwner(), profiles -> updateList());

        View btnAddProfile = view.findViewById(R.id.btn_add_profile);
        btnAddProfile.setVisibility(mAllowAddProfile ? View.VISIBLE : View.GONE);
        btnAddProfile.setOnClickListener(v -> showAddEditProfileDialog(null));
        view.findViewById(R.id.btn_close).setOnClickListener(v -> dismiss());
    }

    private void updateList() {
        if (adapter != null && viewModel != null) {
            adapter.setProfiles(viewModel.getProfiles().getValue(), viewModel.getCurrentProfile().getValue(), viewModel, mAllowAddProfile);
        }
    }

    private void showDeleteConfirmation(String profileName) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.action_delete)
                .setMessage(getString(R.string.msg_confirm_delete, profileName))
                .setPositiveButton(R.string.yes, (dialog, which) -> {
                    viewModel.deleteProfile(profileName);
                    Toast.makeText(requireContext(), "Profile deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }

    private void showAddEditProfileDialog(@Nullable String existingProfileName) {
        View dialogView = getLayoutInflater().inflate(R.layout.layout_add_profile, null);
        TextView title = dialogView.findViewById(R.id.dialog_title);
        EditText nameInput = dialogView.findViewById(R.id.profile_name_input);
        EditText descInput = dialogView.findViewById(R.id.profile_desc_input);

        View step1 = dialogView.findViewById(R.id.step_1_container);
        View step2 = dialogView.findViewById(R.id.step_2_container);
        View step3 = dialogView.findViewById(R.id.step_3_container);

        View btnNext = dialogView.findViewById(R.id.next_button);
        View btnPrev = dialogView.findViewById(R.id.prev_button);
        View btnSave = dialogView.findViewById(R.id.save_button);
        View btnCancel = dialogView.findViewById(R.id.cancel_button);

        com.google.android.material.tabs.TabLayout iconTabs = dialogView.findViewById(R.id.icon_tabs);
        androidx.viewpager2.widget.ViewPager2 iconViewPager = dialogView.findViewById(R.id.icon_view_pager);

        android.widget.RadioGroup strategyGroup = dialogView.findViewById(R.id.strategy_radio_group);
        View sourceProfileCard = dialogView.findViewById(R.id.source_profile_card);
        android.widget.AutoCompleteTextView sourceProfileAutocomplete = dialogView.findViewById(R.id.source_profile_autocomplete);

        TextView selectedLedgersText = dialogView.findViewById(R.id.selected_ledgers_summary);
        TextView selectedCategoriesText = dialogView.findViewById(R.id.selected_categories_summary);
        TextView selectedRatesText = dialogView.findViewById(R.id.selected_rates_summary);
        View labelSelectRates = dialogView.findViewById(R.id.label_select_rates);
        View rateSelectionCard = dialogView.findViewById(R.id.rate_selection_card);
        android.widget.CheckBox checkRates = dialogView.findViewById(R.id.check_rates);

        mCustomAvatarPreview = dialogView.findViewById(R.id.custom_avatar_preview);
        View btnPickImage = dialogView.findViewById(R.id.btn_pick_image);

        boolean isEdit = existingProfileName != null;
        title.setText(isEdit ? R.string.edit_profile : R.string.new_profile);

        final int[] currentStep = {1};
        final String[] selectedIconName = new String[1];
        final Set<Long> selectedLedgerIds = new HashSet<>();
        final Set<Long> selectedCategoryIds = new HashSet<>();
        final Set<String> selectedRateCodes = new HashSet<>();
        final Set<String> selectedDefaultLedgerNames = new HashSet<>();
        final Set<String> selectedDefaultCategoryNames = new HashSet<>();

        Runnable updateStepVisibility = () -> {
            step1.setVisibility(currentStep[0] == 1 ? View.VISIBLE : View.GONE);
            step2.setVisibility(currentStep[0] == 2 ? View.VISIBLE : View.GONE);
            step3.setVisibility(currentStep[0] == 3 ? View.VISIBLE : View.GONE);

            btnPrev.setVisibility(currentStep[0] > 1 ? View.VISIBLE : View.GONE);

            boolean isNameValid = !nameInput.getText().toString().trim().isEmpty();

            if (isEdit) {
                btnNext.setVisibility(View.GONE);
                btnSave.setVisibility(View.VISIBLE);
            } else {
                int strategyId = strategyGroup.getCheckedRadioButtonId();
                boolean needsStep3 = strategyId == R.id.radio_default || strategyId == R.id.radio_copy;

                if (currentStep[0] == 1) {
                    btnNext.setVisibility(View.VISIBLE);
                    btnSave.setVisibility(View.GONE);
                } else if (currentStep[0] == 2 && !needsStep3) {
                    btnNext.setVisibility(View.GONE);
                    btnSave.setVisibility(View.VISIBLE);
                } else if (currentStep[0] == 3 || (currentStep[0] == 2 && needsStep3)) {
                    if (currentStep[0] == 2) {
                        btnNext.setVisibility(View.VISIBLE);
                        btnSave.setVisibility(View.GONE);
                    } else {
                        btnNext.setVisibility(View.GONE);
                        btnSave.setVisibility(View.VISIBLE);
                    }
                } else {
                    btnNext.setVisibility(View.VISIBLE);
                    btnSave.setVisibility(View.GONE);
                }

                if (currentStep[0] == 3) {
                    boolean isCopy = strategyId == R.id.radio_copy;
                    labelSelectRates.setVisibility(isCopy ? View.VISIBLE : View.GONE);
                    rateSelectionCard.setVisibility(isCopy ? View.VISIBLE : View.GONE);
                    checkRates.setVisibility(!isCopy ? View.VISIBLE : View.GONE);
                }
            }

            // Global button state validation
            btnNext.setEnabled(isNameValid);
            btnNext.setAlpha(isNameValid ? 1.0f : 0.5f);
            btnSave.setEnabled(isNameValid);
            btnSave.setAlpha(isNameValid ? 1.0f : 0.5f);
        };

        com.tdn.personalaccounting.adapter.pager.IconPagerAdapter iconPagerAdapter = new com.tdn.personalaccounting.adapter.pager.IconPagerAdapter(icon -> {
            mSelectedCustomAvatarUri = null;
            mCustomAvatarPreview.setImageResource(R.drawable.ic_account_circle);
            if (icon instanceof LedgerIconLibrary.IconInfo info) {
                selectedIconName[0] = info.name;
            } else if (icon instanceof String s) {
                selectedIconName[0] = s;
            }
            updateProfileSaveButtonState(btnSave, nameInput, selectedIconName[0]);
        });
        iconViewPager.setAdapter(iconPagerAdapter);
        new com.google.android.material.tabs.TabLayoutMediator(iconTabs, iconViewPager, (tab, position) -> tab.setText(iconPagerAdapter.getCategory(position))).attach();

        if (isEdit) {
            nameInput.setText(existingProfileName);
            descInput.setText(viewModel.getProfileDescription(existingProfileName));
            String existingIcon = viewModel.getProfileIcon(existingProfileName);
            if (existingIcon != null) {
                if (existingIcon.startsWith("content://") || existingIcon.startsWith("file://")) {
                    mSelectedCustomAvatarUri = existingIcon;
                    IconUtils.setProfileIcon(mCustomAvatarPreview, mSelectedCustomAvatarUri);
                } else {
                    selectedIconName[0] = existingIcon;
                    iconPagerAdapter.setSelectedIcon(existingIcon);
                }
            }
        } else {
            selectedIconName[0] = "ic_account_circle";
            iconPagerAdapter.setSelectedIcon(selectedIconName[0]);

            List<String> existingProfiles = viewModel.getProfiles().getValue();
            if (existingProfiles != null) {
                android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, existingProfiles);
                sourceProfileAutocomplete.setAdapter(adapter);
                if (!existingProfiles.isEmpty())
                    sourceProfileAutocomplete.setText(existingProfiles.get(0), false);
            }

            strategyGroup.setOnCheckedChangeListener((group, checkedId) -> {
                boolean showSource = checkedId == R.id.radio_copy;
                sourceProfileCard.setVisibility(showSource ? View.VISIBLE : View.GONE);
                updateStepVisibility.run();
            });
        }

        AlertDialog innerDialog = new MaterialAlertDialogBuilder(requireContext()).setView(dialogView).create();
        if (innerDialog.getWindow() != null)
            innerDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        btnPickImage.setOnClickListener(v -> mGetContent.launch("image/*"));
        btnNext.setOnClickListener(v -> {
            int strategyId = strategyGroup.getCheckedRadioButtonId();
            boolean needsStep3 = strategyId == R.id.radio_default || strategyId == R.id.radio_copy;
            if (currentStep[0] == 2 && !needsStep3) return;

            if (currentStep[0] == 2) {
                // Initialize defaults if empty
                if (strategyId == R.id.radio_default) {
                    if (selectedDefaultLedgerNames.isEmpty()) {
                        selectedDefaultLedgerNames.addAll(Arrays.asList(com.tdn.personalaccounting.util.data.LedgerDataHelper.getDefaultLedgerNames()));
                    }
                    if (selectedDefaultCategoryNames.isEmpty()) {
                        selectedDefaultCategoryNames.addAll(Arrays.asList(com.tdn.personalaccounting.util.data.LedgerDataHelper.getDefaultCategoryNames()));
                    }
                } else if (strategyId == R.id.radio_copy) {
                    if (selectedLedgerIds.isEmpty() && selectedCategoryIds.isEmpty()) {
                        String source = sourceProfileAutocomplete.getText().toString();
                        prefillCopySelections(source, selectedLedgerIds, selectedCategoryIds, selectedRateCodes,
                                selectedLedgersText, selectedCategoriesText, selectedRatesText);
                    }
                }
            }

            if (currentStep[0] < 3) {
                currentStep[0]++;
                updateStepVisibility.run();
            }
        });
        btnPrev.setOnClickListener(v -> {
            if (currentStep[0] > 1) {
                currentStep[0]--;
                updateStepVisibility.run();
            }
        });

        dialogView.findViewById(R.id.ledger_selection_card).setOnClickListener(v -> {
            String source = sourceProfileAutocomplete.getText().toString();
            int strategyId = strategyGroup.getCheckedRadioButtonId();
            if (strategyId == R.id.radio_copy) {
                showMultiSelectFromProfile(source, true, selectedLedgerIds, selectedLedgersText);
            } else {
                showMultiSelectFromDefault(true, selectedDefaultLedgerNames, selectedLedgersText);
            }
        });

        dialogView.findViewById(R.id.category_selection_card).setOnClickListener(v -> {
            String source = sourceProfileAutocomplete.getText().toString();
            int strategyId = strategyGroup.getCheckedRadioButtonId();
            if (strategyId == R.id.radio_copy) {
                showMultiSelectFromProfile(source, false, selectedCategoryIds, selectedCategoriesText);
            } else {
                showMultiSelectFromDefault(false, selectedDefaultCategoryNames, selectedCategoriesText);
            }
        });

        rateSelectionCard.setOnClickListener(v -> {
            String source = sourceProfileAutocomplete.getText().toString();
            showMultiSelectRatesFromProfile(source, selectedRateCodes, selectedRatesText);
        });

        nameInput.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateStepVisibility.run();
                updateProfileSaveButtonState(btnSave, nameInput, selectedIconName[0]);
            }

            public void afterTextChanged(Editable s) {
            }
        });

        btnCancel.setOnClickListener(v -> innerDialog.dismiss());
        btnSave.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            String desc = descInput.getText().toString().trim();
            String icon = mSelectedCustomAvatarUri != null ? mSelectedCustomAvatarUri : selectedIconName[0];

            if (name.isEmpty()) {
                Toast.makeText(requireContext(), R.string.msg_invalid_profile_name, Toast.LENGTH_SHORT).show();
                return;
            }

            if (isEdit) {
                viewModel.updateProfileInfo(existingProfileName, name, icon, desc);
                innerDialog.dismiss();
                updateList();
            } else {
                String strategy = Constants.STRATEGY_DEFAULT;
                int checkedId = strategyGroup.getCheckedRadioButtonId();
                if (checkedId == R.id.radio_empty) strategy = Constants.STRATEGY_EMPTY;
                else if (checkedId == R.id.radio_copy) strategy = Constants.STRATEGY_COPY_ALL;

                String sourceProfile = sourceProfileAutocomplete.getText().toString();
                Set<String> flags = new HashSet<>();

                if (viewModel.addProfile(name, desc, icon, strategy, sourceProfile, flags)) {
                    SharedPreferences newPrefs = requireContext().getSharedPreferences(Constants.getProfilePrefsName(name), Context.MODE_PRIVATE);
                    SharedPreferences.Editor editor = newPrefs.edit();

                    if (strategy.equals(Constants.STRATEGY_COPY_ALL) || strategy.equals(Constants.STRATEGY_DEFAULT)) {
                        if (!selectedLedgerIds.isEmpty()) {
                            Set<String> lIds = new HashSet<>();
                            for (Long id : selectedLedgerIds) lIds.add(String.valueOf(id));
                            editor.putStringSet("selected_ledger_ids", lIds);
                        }

                        if (!selectedCategoryIds.isEmpty()) {
                            Set<String> cIds = new HashSet<>();
                            for (Long id : selectedCategoryIds) cIds.add(String.valueOf(id));
                            editor.putStringSet("selected_category_ids", cIds);
                        }

                        if (strategy.equals(Constants.STRATEGY_COPY_ALL) && !selectedRateCodes.isEmpty()) {
                            editor.putStringSet("selected_rate_codes", selectedRateCodes);
                        }

                        if (strategy.equals(Constants.STRATEGY_DEFAULT)) {
                            if (!selectedDefaultLedgerNames.isEmpty()) {
                                editor.putStringSet("selected_ledger_names", selectedDefaultLedgerNames);
                            }
                            if (!selectedDefaultCategoryNames.isEmpty()) {
                                editor.putStringSet("selected_category_names", selectedDefaultCategoryNames);
                            }
                        }
                    }
                    if (checkRates.isChecked()) editor.putBoolean("copy_rates", true);
                    editor.apply();

                    Toast.makeText(requireContext(), getString(R.string.msg_profile_added, name), Toast.LENGTH_SHORT).show();
                    innerDialog.dismiss();
                } else {
                    Toast.makeText(requireContext(), R.string.msg_profile_exists, Toast.LENGTH_SHORT).show();
                }
            }
        });

        innerDialog.show();
        updateStepVisibility.run();
        updateProfileSaveButtonState(btnSave, nameInput, selectedIconName[0]);
    }

    private void prefillCopySelections(String source, Set<Long> lIds, Set<Long> cIds, Set<String> rCodes, TextView lTxt, TextView cText, TextView rText) {
        CompletableFuture.runAsync(() -> {
            AppDatabase db = DatabaseClient.getInstance(requireContext()).getDatabaseForProfile(source);
            try {
                List<com.tdn.personalaccounting.repository.entity.Ledger> ledgers = db.ledgerDao().getAllSync();
                for (com.tdn.personalaccounting.repository.entity.Ledger l : ledgers)
                    lIds.add(l.getId());

                List<com.tdn.personalaccounting.repository.entity.Category> categories = db.categoryDao().getAllSync();
                for (com.tdn.personalaccounting.repository.entity.Category c : categories)
                    cIds.add(c.getId());

                List<com.tdn.personalaccounting.repository.entity.ExchangeRate> rates = db.exchangeRateDao().getAllSync();
                for (com.tdn.personalaccounting.repository.entity.ExchangeRate r : rates)
                    rCodes.add(r.getCurrencyCode());

                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        lTxt.setText(R.string.all_ledgers);
                        cText.setText(R.string.all_categories);
                        rText.setText(R.string.flag_currency_rates);
                    });
                }
            } finally {
                db.close();
            }
        });
    }

    private void showMultiSelectFromProfile(String profileName, boolean isLedger, Set<Long> selectedIds, TextView summaryText) {
        CompletableFuture.runAsync(() -> {
            AppDatabase db = DatabaseClient.getInstance(requireContext()).getDatabaseForProfile(profileName);
            try {
                final List<String> namesList = new ArrayList<>();
                final List<Long> idsList = new ArrayList<>();
                if (isLedger) {
                    List<com.tdn.personalaccounting.repository.entity.Ledger> list = db.ledgerDao().getAllSync();
                    for (com.tdn.personalaccounting.repository.entity.Ledger l : list) {
                        namesList.add(l.getName());
                        idsList.add(l.getId());
                    }
                } else {
                    List<com.tdn.personalaccounting.repository.entity.Category> list = db.categoryDao().getAllSync();
                    for (com.tdn.personalaccounting.repository.entity.Category c : list) {
                        namesList.add(c.getName());
                        idsList.add(c.getId());
                    }
                }

                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        showEnhancedMultiSelectDialog(
                                "Select " + (isLedger ? "Ledgers" : "Categories"),
                                namesList.toArray(new String[0]),
                                isChecked -> {
                                    selectedIds.clear();
                                    for (int i = 0; i < isChecked.length; i++) {
                                        if (isChecked[i]) selectedIds.add(idsList.get(i));
                                    }
                                    summaryText.setText(getString(R.string.msg_items_selected, selectedIds.size()));
                                },
                                i -> selectedIds.contains(idsList.get(i))
                        );
                    });
                }
            } finally {
                db.close();
            }
        });
    }

    private void showMultiSelectFromDefault(boolean isLedger, Set<String> selectedNames, TextView summaryText) {
        String[] names = isLedger ?
                com.tdn.personalaccounting.util.data.LedgerDataHelper.getDefaultLedgerNames() :
                com.tdn.personalaccounting.util.data.LedgerDataHelper.getDefaultCategoryNames();

        showEnhancedMultiSelectDialog(
                "Select Default " + (isLedger ? "Ledgers" : "Categories"),
                names,
                isChecked -> {
                    selectedNames.clear();
                    for (int i = 0; i < isChecked.length; i++) {
                        if (isChecked[i]) selectedNames.add(names[i]);
                    }
                    summaryText.setText(getString(R.string.msg_items_selected, selectedNames.size()));
                },
                i -> selectedNames.contains(names[i])
        );
    }

    private void showMultiSelectRatesFromProfile(String profileName, Set<String> selectedCodes, TextView summaryText) {
        CompletableFuture.runAsync(() -> {
            AppDatabase db = DatabaseClient.getInstance(requireContext()).getDatabaseForProfile(profileName);
            try {
                List<com.tdn.personalaccounting.repository.entity.ExchangeRate> list = db.exchangeRateDao().getAllSync();
                final List<String> codes = new ArrayList<>();
                final List<String> labels = new ArrayList<>();

                for (com.tdn.personalaccounting.repository.entity.ExchangeRate r : list) {
                    codes.add(r.getCurrencyCode());
                    String manualSuffix = r.isManual() ? " ★" : "";
                    labels.add(r.getCurrencyCode() + manualSuffix);
                }

                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        showEnhancedMultiSelectDialog(
                                "Select Exchange Rates",
                                labels.toArray(new String[0]),
                                isChecked -> {
                                    selectedCodes.clear();
                                    for (int i = 0; i < isChecked.length; i++) {
                                        if (isChecked[i]) selectedCodes.add(codes.get(i));
                                    }
                                    summaryText.setText(getString(R.string.msg_items_selected, selectedCodes.size()));
                                },
                                i -> selectedCodes.contains(codes.get(i))
                        );
                    });
                }
            } finally {
                db.close();
            }
        });
    }

    private interface OnSelectionChangedListener {
        void onSelectionChanged(boolean[] isChecked);
    }

    private interface InitialSelectionProvider {
        boolean isSelected(int index);
    }

    private void showEnhancedMultiSelectDialog(String title, String[] names, OnSelectionChangedListener listener, InitialSelectionProvider initialProvider) {
        View view = getLayoutInflater().inflate(R.layout.layout_multi_select_dialog, null);
        android.widget.ListView listView = view.findViewById(R.id.multi_select_list);
        View btnSelectAll = view.findViewById(R.id.btn_select_all);
        View btnDeselectAll = view.findViewById(R.id.btn_deselect_all);

        android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<>(
                requireContext(), android.R.layout.simple_list_item_multiple_choice, names);
        listView.setAdapter(adapter);

        for (int i = 0; i < names.length; i++) {
            listView.setItemChecked(i, initialProvider.isSelected(i));
        }

        btnSelectAll.setOnClickListener(v -> {
            for (int i = 0; i < names.length; i++) {
                listView.setItemChecked(i, true);
            }
        });

        btnDeselectAll.setOnClickListener(v -> {
            for (int i = 0; i < names.length; i++) {
                listView.setItemChecked(i, false);
            }
        });

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(title)
                .setView(view)
                .setPositiveButton(R.string.ok, (dialog, which) -> {
                    boolean[] isChecked = new boolean[names.length];
                    android.util.SparseBooleanArray checkedPositions = listView.getCheckedItemPositions();
                    for (int i = 0; i < names.length; i++) {
                        isChecked[i] = checkedPositions.get(i);
                    }
                    listener.onSelectionChanged(isChecked);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void updateProfileSaveButtonState(View btnSave, EditText nameInput, String selectedIcon) {
        String name = nameInput.getText().toString().trim();
        boolean hasIcon = selectedIcon != null || mSelectedCustomAvatarUri != null;
        boolean isValid = !name.isEmpty() && hasIcon;
        btnSave.setEnabled(isValid);
        btnSave.setAlpha(isValid ? 1.0f : 0.5f);
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            int width = WindowManager.LayoutParams.MATCH_PARENT;
            int height = WindowManager.LayoutParams.WRAP_CONTENT;
            Objects.requireNonNull(dialog.getWindow()).setLayout(width, height);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
    }
}
