package com.tdn.personalaccounting;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.tdn.personalaccounting.adapter.TransactionWithJournalEntriesAdapter;
import com.tdn.personalaccounting.viewmodel.MainViewModel;
import com.tdn.personalaccounting.viewmodel.TransactionListViewModel;

public class TransactionListActivity extends AppCompatActivity {

    private TransactionWithJournalEntriesAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction_list);

        RecyclerView recyclerView = findViewById(R.id.transaction_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransactionWithJournalEntriesAdapter(this);
        recyclerView.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.add_transaction_fab);
        fab.setOnClickListener(view -> {
            Intent intent = new Intent(TransactionListActivity.this, AddTransactionActivity.class);
            startActivity(intent);
        });

        TransactionListViewModel viewModel = new ViewModelProvider(this).get(TransactionListViewModel.class);
        MainViewModel mainViewModel = new ViewModelProvider(this).get(MainViewModel.class);

//        mainViewModel.getAllAccounts().observe(this, accounts -> adapter.setAccounts(accounts));
        viewModel.getTransactionList().observe(this, transactions -> adapter.setTransactions(transactions));
    }
}
