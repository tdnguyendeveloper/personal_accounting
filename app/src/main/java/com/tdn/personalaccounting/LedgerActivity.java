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

import java.util.ArrayList;
import java.util.List;

public class LedgerActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TransactionWithJournalEntriesAdapter adapter;
    private LedgerViewModel viewModel;
    private MainViewModel mainViewModel;
    private List<Account> accountList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ledger);

        long accountId = getIntent().getLongExtra("accountId", -1);
        String accountTypeStr = getIntent().getStringExtra("accountType");

        recyclerView = findViewById(R.id.ledger_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        viewModel = new ViewModelProvider(this).get(LedgerViewModel.class);
        mainViewModel = new ViewModelProvider(this).get(MainViewModel.class);

        mainViewModel.getAllAccounts().observe(this, accounts -> {
            accountList.clear();
            accountList.addAll(accounts);
            if (adapter != null) {
                adapter.notifyDataSetChanged();
            }
        });

        viewModel.getTransactions().observe(this, transactions -> {
            adapter = new TransactionWithJournalEntriesAdapter(transactions, accountList, this);
            recyclerView.setAdapter(adapter);
        });

        if (accountId != -1) {
            viewModel.loadTransactionsForAccount(accountId);
        } else if (accountTypeStr != null) {
            Account.AccountType accountType = Account.AccountType.valueOf(accountTypeStr);
            viewModel.loadTransactionsForAccountType(accountType);
        }

        mainViewModel.loadDashboardData();
    }
}
