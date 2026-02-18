package com.tdn.personalaccounting.ui;

import android.app.DatePickerDialog;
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
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.viewmodel.AddTransactionViewModel;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class AddEditTransactionDialogFragment extends DialogFragment {

    private EditText descriptionInput;
    private EditText dateInput;
    private EditText amountInput;
    private AutoCompleteTextView debitAccountAutocomplete;
    private AutoCompleteTextView creditAccountAutocomplete;
    private Button saveButton;
    private Button cancelButton;

    private AddTransactionViewModel viewModel;
    private List<Account> accounts;
    private Map<String, Account> accountMap = new HashMap<>();
    
    private Calendar selectedDate = Calendar.getInstance();
    private long transactionId = -1;

    public static AddEditTransactionDialogFragment newInstance(long transactionId) {
        AddEditTransactionDialogFragment fragment = new AddEditTransactionDialogFragment();
        Bundle args = new Bundle();
        args.putLong("transactionId", transactionId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dialog_add_edit_transaction, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(AddTransactionViewModel.class);

        descriptionInput = view.findViewById(R.id.description_input);
        dateInput = view.findViewById(R.id.date_input);
        amountInput = view.findViewById(R.id.amount_input);
        debitAccountAutocomplete = view.findViewById(R.id.debit_account_autocomplete);
        creditAccountAutocomplete = view.findViewById(R.id.credit_account_autocomplete);
        saveButton = view.findViewById(R.id.save_transaction_button);
        cancelButton = view.findViewById(R.id.cancel_transaction_button);

        updateDateInView();
        dateInput.setOnClickListener(v -> showDatePickerDialog());

        viewModel.getAccountList().observe(getViewLifecycleOwner(), accountList -> {
            this.accounts = accountList;
            accountMap.clear();
            for (Account acc : accounts) {
                accountMap.put(acc.getName(), acc);
            }

            List<String> accountNames = accounts.stream().map(Account::getName).collect(Collectors.toList());
            ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, accountNames);
            
            debitAccountAutocomplete.setAdapter(adapter);
            creditAccountAutocomplete.setAdapter(adapter);

            if (getArguments() != null && transactionId == -1) {
                transactionId = getArguments().getLong("transactionId", -1);
                if (transactionId != -1) {
                    loadTransactionData();
                }
            }
        });

        viewModel.getTransactionSaved().observe(getViewLifecycleOwner(), saved -> {
            if (saved) {
                Toast.makeText(requireContext(), getString(R.string.transaction_saved), Toast.LENGTH_SHORT).show();
                dismiss();
            } else {
                Toast.makeText(requireContext(), getString(R.string.error_saving_transaction), Toast.LENGTH_SHORT).show();
            }
        });

        saveButton.setOnClickListener(v -> saveTransaction());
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

    private void loadTransactionData() {
        DatabaseClient.getInstance(requireContext()).getAppDatabase().transactionDao().get(transactionId).observe(getViewLifecycleOwner(), transactionWithJournalEntries -> {
            if (transactionWithJournalEntries != null) {
                descriptionInput.setText(transactionWithJournalEntries.transaction.getDescription());
                amountInput.setText(transactionWithJournalEntries.journalEntries.get(0).getAmount().toPlainString());
                selectedDate.setTime(transactionWithJournalEntries.transaction.getDate());
                updateDateInView();

                long debitId = transactionWithJournalEntries.journalEntries.get(0).getAccountId();
                long creditId = transactionWithJournalEntries.journalEntries.get(1).getAccountId();

                for (Account acc : accounts) {
                    if (acc.getId() == debitId) {
                        debitAccountAutocomplete.setText(acc.getName(), false);
                    } else if (acc.getId() == creditId) {
                        creditAccountAutocomplete.setText(acc.getName(), false);
                    }
                }
            }
        });
    }

    private void showDatePickerDialog() {
        new DatePickerDialog(requireContext(),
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
        String debitName = debitAccountAutocomplete.getText().toString();
        String creditName = creditAccountAutocomplete.getText().toString();

        if (description.isEmpty() || amountStr.isEmpty() || debitName.isEmpty() || creditName.isEmpty()) {
            Toast.makeText(requireContext(), getString(R.string.please_fill_all_fields), Toast.LENGTH_SHORT).show();
            return;
        }

        Account debitAccount = accountMap.get(debitName);
        Account creditAccount = accountMap.get(creditName);

        if (debitAccount == null || creditAccount == null) {
            Toast.makeText(requireContext(), "Invalid account selected", Toast.LENGTH_SHORT).show();
            return;
        }

        viewModel.saveTransaction(transactionId, description, debitAccount, creditAccount, amountStr, selectedDate.getTime());
    }
}
