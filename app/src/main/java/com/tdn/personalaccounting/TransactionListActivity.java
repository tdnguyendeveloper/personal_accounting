package com.tdn.personalaccounting;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.tdn.personalaccounting.adapter.TransactionWithJournalEntriesAdapter;
import com.tdn.personalaccounting.viewmodel.TransactionListViewModel;

import java.util.ArrayList;

public class TransactionListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TransactionWithJournalEntriesAdapter adapter;
    private TransactionListViewModel viewModel;

    private final ActivityResultLauncher<Intent> addTransactionLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> viewModel.loadTransactions());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction_list);

        recyclerView = findViewById(R.id.transaction_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        FloatingActionButton fab = findViewById(R.id.add_transaction_fab);
        fab.setOnClickListener(view -> {
            Intent intent = new Intent(TransactionListActivity.this, AddTransactionActivity.class);
            addTransactionLauncher.launch(intent);
        });

        viewModel = new ViewModelProvider(this).get(TransactionListViewModel.class);
        viewModel.getTransactionList().observe(this, transactions -> {
            adapter = new TransactionWithJournalEntriesAdapter(transactions, new ArrayList<>(), this);
            recyclerView.setAdapter(adapter);
        });

        viewModel.loadTransactions();
    }
}
