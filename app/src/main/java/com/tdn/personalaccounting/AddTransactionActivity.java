package com.tdn.personalaccounting;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.core.view.WindowCompat;
import androidx.lifecycle.ViewModelProvider;

import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.persistance.DatabaseClient;
import com.tdn.personalaccounting.viewmodel.AddTransactionViewModel;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class AddTransactionActivity extends BaseActivity {

    private EditText descriptionInput;
    private EditText dateInput;
    private EditText amountInput;
    private Spinner debitAccountSpinner;
    private Spinner creditAccountSpinner;
    private Button saveButton;
    private Button cancelButton;

    private AddTransactionViewModel viewModel;
    private List<Account> accounts;
    private Calendar selectedDate = Calendar.getInstance();
    private long transactionId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_add_edit_transaction);

        viewModel = new ViewModelProvider(this).get(AddTransactionViewModel.class);

        descriptionInput = findViewById(R.id.description_input);
        dateInput = findViewById(R.id.date_input);
        amountInput = findViewById(R.id.amount_input);
        debitAccountSpinner = findViewById(R.id.debit_account_spinner);
        creditAccountSpinner = findViewById(R.id.credit_account_spinner);
        saveButton = findViewById(R.id.save_transaction_button);
        cancelButton = findViewById(R.id.cancel_transaction_button);

        updateDateInView();
        dateInput.setOnClickListener(v -> showDatePickerDialog());

        viewModel.getAccountList().observe(this, accountList -> {
            this.accounts = accountList;
            List<String> accountNames = accounts.stream().map(Account::getName).collect(Collectors.toList());
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, accountNames);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            debitAccountSpinner.setAdapter(adapter);
            creditAccountSpinner.setAdapter(adapter);

            if (getIntent().hasExtra("transactionId")) {
                transactionId = getIntent().getLongExtra("transactionId", -1);
                loadTransactionData();
            }
        });

        viewModel.getTransactionSaved().observe(this, saved -> {
            if (saved) {
                Toast.makeText(this, getString(R.string.transaction_saved), Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, getString(R.string.error_saving_transaction), Toast.LENGTH_SHORT).show();
            }
        });

        saveButton.setOnClickListener(v -> saveTransaction());
        cancelButton.setOnClickListener(v -> finish());
    }

    private void loadTransactionData() {
        DatabaseClient.getInstance(this).getAppDatabase().transactionDao().get(transactionId).observe(this, transactionWithJournalEntries -> {
            if (transactionWithJournalEntries != null) {
                descriptionInput.setText(transactionWithJournalEntries.transaction.getDescription());
                amountInput.setText(transactionWithJournalEntries.journalEntries.get(0).getAmount().toPlainString());
                selectedDate.setTime(transactionWithJournalEntries.transaction.getDate());
                updateDateInView();

                for (int i = 0; i < accounts.size(); i++) {
                    if (accounts.get(i).getId() == transactionWithJournalEntries.journalEntries.get(0).getAccountId()) {
                        debitAccountSpinner.setSelection(i);
                    } else if (accounts.get(i).getId() == transactionWithJournalEntries.journalEntries.get(1).getAccountId()) {
                        creditAccountSpinner.setSelection(i);
                    }
                }
            }
        });
    }

    private void showDatePickerDialog() {
        new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    selectedDate.set(Calendar.YEAR, year);
                    selectedDate.set(Calendar.MONTH, month);
                    selectedDate.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    updateDateInView();
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateDateInView() {
        String dateFormat = getString(R.string.date_format_short);
        SimpleDateFormat sdf = new SimpleDateFormat(dateFormat, Locale.getDefault());
        dateInput.setText(sdf.format(selectedDate.getTime()));
    }

    private void saveTransaction() {
        String description = descriptionInput.getText().toString();
        String amountStr = amountInput.getText().toString();

        if (description.isEmpty() || amountStr.isEmpty()) {
            Toast.makeText(this, getString(R.string.please_fill_all_fields), Toast.LENGTH_SHORT).show();
            return;
        }

        Account debitAccount = accounts.get(debitAccountSpinner.getSelectedItemPosition());
        Account creditAccount = accounts.get(creditAccountSpinner.getSelectedItemPosition());

        viewModel.saveTransaction(transactionId, description, debitAccount, creditAccount, amountStr, selectedDate.getTime());
    }
}
