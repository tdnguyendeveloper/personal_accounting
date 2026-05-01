package com.tdn.personalaccounting.ui.settings;

import android.app.Dialog;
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
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.IconAdapter;
import com.tdn.personalaccounting.adapter.ProfileAdapter;
import com.tdn.personalaccounting.util.IconUtils;
import com.tdn.personalaccounting.viewmodel.SettingsViewModel;

import java.util.Arrays;
import java.util.List;

public class ProfileManagementDialog extends DialogFragment {

    private SettingsViewModel viewModel;
    private ProfileAdapter adapter;
    private boolean mAllowAddProfile = true;
    
    private String mSelectedCustomAvatarUri = null;
    private ActivityResultLauncher<String> mGetContent;
    private android.widget.ImageView mCustomAvatarPreview;

    private static final List<String> PROFILE_ICONS = Arrays.asList(
            "ic_account_circle", "ic_savings", "ic_salary", "ic_payments", "ic_credit_card",
            "ic_home", "ic_book_black_24dp", "ic_assessment_black_24dp", "ic_restaurant", "ic_directions_car"
    );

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
                // Try to take persistable URI permission if possible
                try {
                    requireContext().getContentResolver().takePersistableUriPermission(uri, 
                            android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } catch (Exception ignored) {}
                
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
        RecyclerView iconGrid = dialogView.findViewById(R.id.icon_grid);
        View btnSave = dialogView.findViewById(R.id.save_button);
        View btnCancel = dialogView.findViewById(R.id.cancel_button);
        
        mCustomAvatarPreview = dialogView.findViewById(R.id.custom_avatar_preview);
        View btnPickImage = dialogView.findViewById(R.id.btn_pick_image);

        boolean isEdit = existingProfileName != null;
        title.setText(isEdit ? R.string.edit_profile : R.string.new_profile);
        
        mSelectedCustomAvatarUri = null;
        if (isEdit) {
            nameInput.setText(existingProfileName);
            descInput.setText(viewModel.getProfileDescription(existingProfileName));
            String existingIcon = viewModel.getProfileIcon(existingProfileName);
            if (existingIcon != null && (existingIcon.startsWith("content://") || existingIcon.startsWith("file://"))) {
                mSelectedCustomAvatarUri = existingIcon;
            }
        }
        
        if (mSelectedCustomAvatarUri != null) {
            IconUtils.setProfileIcon(mCustomAvatarPreview, mSelectedCustomAvatarUri);
        } else {
            mCustomAvatarPreview.setImageResource(R.drawable.ic_account_circle);
        }

        btnPickImage.setOnClickListener(v -> mGetContent.launch("image/*"));

        iconGrid.setLayoutManager(new GridLayoutManager(requireContext(), 5));
        iconGrid.setNestedScrollingEnabled(false);
        
        final IconAdapter[] iconAdapterArr = new IconAdapter[1];
        iconAdapterArr[0] = new IconAdapter(requireContext(), PROFILE_ICONS, icon -> {
            mSelectedCustomAvatarUri = null; // Clear custom selection if grid icon is picked
            mCustomAvatarPreview.setImageResource(R.drawable.ic_account_circle);
            updateProfileSaveButtonState(btnSave, nameInput, iconAdapterArr[0]);
        });
        iconGrid.setAdapter(iconAdapterArr[0]);
        
        if (isEdit && mSelectedCustomAvatarUri == null) {
            iconAdapterArr[0].setSelectedIcon(viewModel.getProfileIcon(existingProfileName));
        } else if (!isEdit) {
            iconAdapterArr[0].setSelectedIcon("ic_account_circle");
        }

        AlertDialog innerDialog = new MaterialAlertDialogBuilder(requireContext())
                .setView(dialogView)
                .create();
        
        if (innerDialog.getWindow() != null) {
            innerDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        nameInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateProfileSaveButtonState(btnSave, nameInput, iconAdapterArr[0]);
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        btnCancel.setOnClickListener(v -> innerDialog.dismiss());
        btnSave.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            String desc = descInput.getText().toString().trim();
            
            String icon;
            if (mSelectedCustomAvatarUri != null) {
                icon = mSelectedCustomAvatarUri;
            } else {
                icon = (String) iconAdapterArr[0].getSelectedItem();
            }

            if (name.isEmpty()) {
                Toast.makeText(requireContext(), R.string.msg_invalid_profile_name, Toast.LENGTH_SHORT).show();
                return;
            }

            if (isEdit) {
                viewModel.updateProfileInfo(existingProfileName, name, icon, desc);
                innerDialog.dismiss();
                updateList();
            } else {
                if (viewModel.addProfile(name, desc, icon)) {
                    Toast.makeText(requireContext(), getString(R.string.msg_profile_added, name), Toast.LENGTH_SHORT).show();
                    innerDialog.dismiss();
                } else {
                    Toast.makeText(requireContext(), R.string.msg_profile_exists, Toast.LENGTH_SHORT).show();
                }
            }
        });

        innerDialog.show();
        updateProfileSaveButtonState(btnSave, nameInput, iconAdapterArr[0]);
    }

    private void updateProfileSaveButtonState(View btnSave, EditText nameInput, IconAdapter iconAdapter) {
        String name = nameInput.getText().toString().trim();
        boolean hasIcon = (iconAdapter != null && iconAdapter.getSelectedItem() != null) || mSelectedCustomAvatarUri != null;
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
            dialog.getWindow().setLayout(width, height);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
    }
}
