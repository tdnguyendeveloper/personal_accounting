package com.tdn.personalaccounting;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputLayout;
import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.persistance.DatabaseClient;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;

public class AddEditAccountActivity extends BaseActivity {

    private EditText nameEditText;
    private Spinner typeSpinner;
    private EditText openingBalanceEditText;
    private TextInputLayout openingBalanceLayout;
    private Button saveButton;
    private Button cancelButton;
    private long accountId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_account);

        nameEditText = findViewById(R.id.account_name_edit_text);
        typeSpinner = findViewById(R.id.account_type_spinner);
        openingBalanceEditText = findViewById(R.id.opening_balance_edit_text);
        openingBalanceLayout = findViewById(R.id.opening_balance_layout);
        saveButton = findViewById(R.id.save_button);
        cancelButton = findViewById(R.id.cancel_button);

        ArrayAdapter<Account.AccountType> adapter = new ArrayAdapter<>(this,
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

        if (getIntent().hasExtra("account_id")) {
            accountId = getIntent().getLongExtra("account_id", -1);
            loadAccountData();
            setTitle(R.string.edit_account);
        } else {
            setTitle(R.string.add_account);
            if (getIntent().hasExtra("default_account_type")) {
                String typeStr = getIntent().getStringExtra("default_account_type");
                try {
                    Account.AccountType defaultType = Account.AccountType.valueOf(typeStr);
                    typeSpinner.setSelection(defaultType.ordinal());
                } catch (IllegalArgumentException ignored) {}
            }
        }

        saveButton.setOnClickListener(v -> saveAccount());
        cancelButton.setOnClickListener(v -> finish());
    }

    private void loadAccountData() {
        CompletableFuture.supplyAsync(() ->
                DatabaseClient.getInstance(this).getAppDatabase().accountDao().getById(accountId)
        ).thenAccept(account -> {
            if (account != null) {
                runOnUiThread(() -> {
                    nameEditText.setText(account.getName());
                    typeSpinner.setSelection(account.getType().ordinal());
                    openingBalanceEditText.setText(account.getOpeningBalance().toPlainString());
                    
                    // Trigger UI update for opening balance field visibility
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
            Toast.makeText(this, R.string.please_fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        BigDecimal openingBalance = BigDecimal.ZERO;
        if (!openingBalanceStr.isEmpty()) {
            try {
                openingBalance = new BigDecimal(openingBalanceStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid opening balance", Toast.LENGTH_SHORT).show();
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
                DatabaseClient.getInstance(this).getAppDatabase().accountDao().insert(newAccount);
            } else {
                Account account = DatabaseClient.getInstance(this).getAppDatabase().accountDao().getById(accountId);
                if (account != null) {
                    account.setName(name);
                    account.setType(type);
                    account.setOpeningBalance(finalOpeningBalance);
                    DatabaseClient.getInstance(this).getAppDatabase().accountDao().update(account);
                }
            }
            runOnUiThread(() -> {
                Toast.makeText(this, R.string.transaction_saved, Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}
