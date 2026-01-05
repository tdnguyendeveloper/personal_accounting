package com.tdn.personalaccounting;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.tdn.personalaccounting.adapter.TransactionWithJournalEntriesAdapter;
import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.viewmodel.LedgerViewModel;
import com.tdn.personalaccounting.viewmodel.MainViewModel;

public class LedgerActivity extends AppCompatActivity {

    private LedgerViewModel viewModel;
    private TransactionWithJournalEntriesAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ledger);

        long accountId = getIntent().getLongExtra("accountId", -1);
        String accountTypeStr = getIntent().getStringExtra("accountType");

        RecyclerView recyclerView = findViewById(R.id.ledger_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransactionWithJournalEntriesAdapter(this);
        recyclerView.setAdapter(adapter);

        MainViewModel mainViewModel = new ViewModelProvider(this).get(MainViewModel.class);
        mainViewModel.getAllAccounts().observe(this, accounts -> {
            adapter.setAccounts(accounts);
        });

        viewModel = new ViewModelProvider(this).get(LedgerViewModel.class);
        viewModel.getTransactions().observe(this, transactions -> {
            adapter.setTransactions(transactions);
        });

        if (accountId != -1) {
            viewModel.loadTransactionsForAccount(accountId);
        } else if (accountTypeStr != null) {
            Account.AccountType accountType = Account.AccountType.valueOf(accountTypeStr);
            viewModel.loadTransactions(accountType, "All Time");
        }
    }
}
