package com.tdn.personalaccounting.ui;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.entity.AccountTranslation;

import java.util.concurrent.CompletableFuture;

public class AddEditAccountDialogFragment extends DialogFragment {

    private EditText nameEditText, nameEnEditText, nameViEditText;
    private Spinner typeSpinner;
    private Button saveButton;
    private Button cancelButton;
    private long accountId = -1;
    private String defaultTypeStr = null;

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
        typeSpinner = view.findViewById(R.id.account_type_spinner);
        saveButton = view.findViewById(R.id.save_button);
        cancelButton = view.findViewById(R.id.cancel_button);

        ArrayAdapter<Account.AccountType> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, Account.AccountType.values());
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        typeSpinner.setAdapter(adapter);

        if (getArguments() != null) {
            accountId = getArguments().getLong("account_id", -1);
            defaultTypeStr = getArguments().getString("default_account_type");
        }

        if (accountId != -1) {
            loadAccountData();
        } else if (defaultTypeStr != null) {
            try {
                Account.AccountType defaultType = Account.AccountType.valueOf(defaultTypeStr);
                for (int i = 0; i < Account.AccountType.values().length; i++) {
                    if (Account.AccountType.values()[i] == defaultType) {
                        typeSpinner.setSelection(i);
                        break;
                    }
                }
            } catch (IllegalArgumentException ignored) {}
        }

        saveButton.setOnClickListener(v -> saveAccount());
        cancelButton.setOnClickListener(v -> dismiss());
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            int width = WindowManager.LayoutParams.MATCH_PARENT;
            int height = WindowManager.LayoutParams.WRAP_CONTENT;
            dialog.getWindow().setLayout(width, height);
        }
    }

    private void loadAccountData() {
        CompletableFuture.runAsync(() -> {
            Account account = DatabaseClient.getInstance(requireContext()).getAppDatabase().accountDao().getById(accountId);
            String enName = DatabaseClient.getInstance(requireContext()).getAppDatabase().accountTranslationDao().getTranslation(accountId, "en");
            String viName = DatabaseClient.getInstance(requireContext()).getAppDatabase().accountTranslationDao().getTranslation(accountId, "vi");
            
            if (account != null && isAdded()) {
                requireActivity().runOnUiThread(() -> {
                    nameEditText.setText(account.getName());
                    if (enName != null) nameEnEditText.setText(enName);
                    if (viName != null) nameViEditText.setText(viName);
                    typeSpinner.setSelection(account.getType().ordinal());
                });
            }
        });
    }

    private void saveAccount() {
        String name = nameEditText.getText().toString().trim();
        String enName = nameEnEditText.getText().toString().trim();
        String viName = nameViEditText.getText().toString().trim();
        Account.AccountType type = (Account.AccountType) typeSpinner.getSelectedItem();

        if (name.isEmpty()) {
            Toast.makeText(requireContext(), R.string.please_fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        CompletableFuture.runAsync(() -> {
            long id = accountId;
            if (id == -1) {
                Account newAccount = new Account();
                newAccount.setName(name);
                newAccount.setType(type);
                id = DatabaseClient.getInstance(requireContext()).getAppDatabase().accountDao().insert(newAccount);
            } else {
                Account account = DatabaseClient.getInstance(requireContext()).getAppDatabase().accountDao().getById(id);
                if (account != null) {
                    account.setName(name);
                    account.setType(type);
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
