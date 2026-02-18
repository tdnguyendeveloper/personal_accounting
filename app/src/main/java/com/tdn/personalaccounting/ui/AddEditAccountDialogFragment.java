package com.tdn.personalaccounting.ui;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.RecyclerView;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.IconAdapter;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.entity.AccountIcon;
import com.tdn.personalaccounting.repository.entity.AccountTranslation;
import com.tdn.personalaccounting.util.IconUtils;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class AddEditAccountDialogFragment extends DialogFragment {

    private EditText nameEditText, nameEnEditText, nameViEditText;
    private AutoCompleteTextView typeAutocomplete;
    private ImageView selectedIconView;
    private Button selectIconButton;
    private AccountIcon selectedIcon;

    private Button saveButton;
    private Button cancelButton;
    private long accountId = -1;
    private String defaultTypeStr = null;

    private List<AccountIcon> iconList;

    public static AddEditAccountDialogFragment newInstance(long accountId, String defaultType) {
        AddEditAccountDialogFragment fragment = new AddEditAccountDialogFragment();
        Bundle args = new Bundle();
        args.putLong("account_id", accountId);
        args.putString("default_account_type", defaultType);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dialog_add_edit_account, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        nameEditText = view.findViewById(R.id.account_name_edit_text);
        nameEnEditText = view.findViewById(R.id.account_name_en_edit_text);
        nameViEditText = view.findViewById(R.id.account_name_vi_edit_text);
        typeAutocomplete = view.findViewById(R.id.account_type_autocomplete);
        selectedIconView = view.findViewById(R.id.selected_icon_view);
        selectIconButton = view.findViewById(R.id.select_icon_button);
        saveButton = view.findViewById(R.id.save_button);
        cancelButton = view.findViewById(R.id.cancel_button);

        ArrayAdapter<Account.AccountType> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, Account.AccountType.values());
        typeAutocomplete.setAdapter(adapter);

        selectIconButton.setOnClickListener(v -> showIconPickerDialog());

        CompletableFuture.runAsync(() -> {
            iconList = DatabaseClient.getInstance(getContext()).getAppDatabase().accountIconDao().getAll();
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (getArguments() != null) {
                        accountId = getArguments().getLong("account_id", -1);
                        defaultTypeStr = getArguments().getString("default_account_type");
                    }

                    if (accountId != -1) {
                        loadAccountData();
                    } else {
                        if (iconList != null && !iconList.isEmpty()) {
                            updateSelectedIcon(iconList.get(0));
                        }
                        if (defaultTypeStr != null) {
                            try {
                                Account.AccountType defaultType = Account.AccountType.valueOf(defaultTypeStr);
                                typeAutocomplete.setText(defaultType.name(), false);
                            } catch (IllegalArgumentException ignored) {}
                        }
                    }
                });
            }
        });

        saveButton.setOnClickListener(v -> saveAccount());
        cancelButton.setOnClickListener(v -> dismiss());
    }

    private void showIconPickerDialog() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_icon_picker, null);
        RecyclerView recyclerView = dialogView.findViewById(R.id.icons_grid);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .create();

        IconAdapter iconAdapter = new IconAdapter(iconList, icon -> {
            updateSelectedIcon(icon);
            dialog.dismiss();
        });
        if (selectedIcon != null) iconAdapter.setSelectedIcon(selectedIcon.getName());

        recyclerView.setAdapter(iconAdapter);
        dialogView.findViewById(R.id.close_button).setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void updateSelectedIcon(AccountIcon icon) {
        selectedIcon = icon;
        selectedIconView.setImageDrawable(IconUtils.getAccountIcon(requireContext(), icon.getSvgPath(), icon.getResId()));
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            int width = WindowManager.LayoutParams.MATCH_PARENT;
            int height = WindowManager.LayoutParams.WRAP_CONTENT;
            dialog.getWindow().setLayout(width, height);
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
    }

    private void loadAccountData() {
        CompletableFuture.runAsync(() -> {
            Account account = DatabaseClient.getInstance(requireContext()).getAppDatabase().accountDao().getById(accountId);
            AccountIcon icon = DatabaseClient.getInstance(requireContext()).getAppDatabase().accountIconDao().getById(account.getIconId());
            String enName = DatabaseClient.getInstance(requireContext()).getAppDatabase().accountTranslationDao().getTranslation(accountId, "en");
            String viName = DatabaseClient.getInstance(requireContext()).getAppDatabase().accountTranslationDao().getTranslation(accountId, "vi");

            if (account != null && isAdded()) {
                requireActivity().runOnUiThread(() -> {
                    nameEditText.setText(account.getName());
                    if (enName != null) nameEnEditText.setText(enName);
                    if (viName != null) nameViEditText.setText(viName);
                    typeAutocomplete.setText(account.getType().name(), false);

                    if (icon != null) {
                        updateSelectedIcon(icon);
                    } else if (iconList != null && !iconList.isEmpty()) {
                        updateSelectedIcon(iconList.get(0));
                    }
                });
            }
        });
    }

    private void saveAccount() {
        String name = nameEditText.getText().toString().trim();
        String enName = nameEnEditText.getText().toString().trim();
        String viName = nameViEditText.getText().toString().trim();
        String typeStr = typeAutocomplete.getText().toString();
        
        Account.AccountType type;
        try {
            type = Account.AccountType.valueOf(typeStr);
        } catch (IllegalArgumentException e) {
            Toast.makeText(requireContext(), "Invalid account type", Toast.LENGTH_SHORT).show();
            return;
        }

        long iconId = selectedIcon != null ? selectedIcon.getId() : 0;

        if (name.isEmpty()) {
            Toast.makeText(requireContext(), R.string.please_fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        CompletableFuture.runAsync(() -> {
            long id = accountId;
            if (id == -1) {
                Account newAccount = new Account(0, name, null, type, iconId);
                id = DatabaseClient.getInstance(requireContext()).getAppDatabase().accountDao().insert(newAccount);
            } else {
                Account account = DatabaseClient.getInstance(requireContext()).getAppDatabase().accountDao().getById(id);
                if (account != null) {
                    account.setName(name);
                    account.setType(type);
                    account.setIconId(iconId);
                    DatabaseClient.getInstance(requireContext()).getAppDatabase().accountDao().update(account);
                }
            }

            DatabaseClient.getInstance(requireContext()).getAppDatabase().accountTranslationDao().insert(new AccountTranslation(id, "en", enName.isEmpty() ? name : enName));
            DatabaseClient.getInstance(requireContext()).getAppDatabase().accountTranslationDao().insert(new AccountTranslation(id, "vi", viName.isEmpty() ? name : viName));

            if (isAdded()) {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), R.string.transaction_saved, Toast.LENGTH_SHORT).show();
                    dismiss();
                });
            }
        });
    }
}
