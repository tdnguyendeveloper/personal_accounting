package com.tdn.personalaccounting.ui;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.textfield.TextInputLayout;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.persistance.DatabaseClient;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;

public class AddEditAccountDialogFragment extends DialogFragment {

    private EditText nameEditText;
    private Spinner typeSpinner;
    private EditText openingBalanceEditText;
    private TextInputLayout openingBalanceLayout;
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
        typeSpinner = view.findViewById(R.id.account_type_spinner);
        openingBalanceEditText = view.findViewById(R.id.opening_balance_edit_text);
        openingBalanceLayout = view.findViewById(R.id.opening_balance_layout);
        saveButton = view.findViewById(R.id.save_button);
        cancelButton = view.findViewById(R.id.cancel_button);

        ArrayAdapter<Account.AccountType> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, Account.AccountType.values());
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        typeSpinner.setAdapter(adapter);

        typeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Account.AccountType selectedType = (Account.AccountType) parent.getItemAtPosition(position);
                if (selectedType == Account.AccountType.ASSET || selectedType == Account.AccountType.LIABILITY) {
                    openingBalanceLayout.setVisibility(View.VISIBLE);
                } else {
                    openingBalanceLayout.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        if (getArguments() != null) {
            accountId = getArguments().getLong("account_id", -1);
            defaultTypeStr = getArguments().getString("default_account_type");
        }

        if (accountId != -1) {
            loadAccountData();
        } else if (defaultTypeStr != null) {
            try {
                Account.AccountType defaultType = Account.AccountType.valueOf(defaultTypeStr);
                typeSpinner.setSelection(defaultType.ordinal());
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
        CompletableFuture.supplyAsync(() ->
                DatabaseClient.getInstance(requireContext()).getAppDatabase().accountDao().getById(accountId)
        ).thenAccept(account -> {
            if (account != null && isAdded()) {
                requireActivity().runOnUiThread(() -> {
                    nameEditText.setText(account.getName());
                    typeSpinner.setSelection(account.getType().ordinal());
                    openingBalanceEditText.setText(account.getOpeningBalance().toPlainString());
                    
                    if (account.getType() == Account.AccountType.ASSET || account.getType() == Account.AccountType.LIABILITY) {
                        openingBalanceLayout.setVisibility(View.VISIBLE);
                    } else {
                        openingBalanceLayout.setVisibility(View.GONE);
                    }
                });
            }
        });
    }

    private void saveAccount() {
        String name = nameEditText.getText().toString().trim();
        Account.AccountType type = (Account.AccountType) typeSpinner.getSelectedItem();
        String openingBalanceStr = openingBalanceEditText.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(requireContext(), R.string.please_fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        BigDecimal openingBalance = BigDecimal.ZERO;
        if (!openingBalanceStr.isEmpty()) {
            try {
                openingBalance = new BigDecimal(openingBalanceStr);
            } catch (NumberFormatException e) {
                Toast.makeText(requireContext(), "Invalid opening balance", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        final BigDecimal finalOpeningBalance = (type == Account.AccountType.ASSET || type == Account.AccountType.LIABILITY) 
                ? openingBalance : BigDecimal.ZERO;

        CompletableFuture.runAsync(() -> {
            if (accountId == -1) {
                Account newAccount = new Account();
                newAccount.setName(name);
                newAccount.setType(type);
                newAccount.setOpeningBalance(finalOpeningBalance);
                DatabaseClient.getInstance(requireContext()).getAppDatabase().accountDao().insert(newAccount);
            } else {
                Account account = DatabaseClient.getInstance(requireContext()).getAppDatabase().accountDao().getById(accountId);
                if (account != null) {
                    account.setName(name);
                    account.setType(type);
                    account.setOpeningBalance(finalOpeningBalance);
                    DatabaseClient.getInstance(requireContext()).getAppDatabase().accountDao().update(account);
                }
            }
            if (isAdded()) {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), R.string.transaction_saved, Toast.LENGTH_SHORT).show();
                    dismiss();
                });
            }
        });
    }
}
