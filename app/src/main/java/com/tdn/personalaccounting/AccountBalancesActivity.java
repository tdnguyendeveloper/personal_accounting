package com.tdn.personalaccounting;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tdn.personalaccounting.adapter.AccountBalanceAdapter;
import com.tdn.personalaccounting.viewmodel.AccountBalancesViewModel;

public class AccountBalancesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AccountBalanceAdapter adapter;
    private AccountBalancesViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_balances);

        recyclerView = findViewById(R.id.accounts_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        viewModel = new ViewModelProvider(this).get(AccountBalancesViewModel.class);
        viewModel.getAccountWithBalanceList().observe(this, accountWithBalances -> {
            adapter = new AccountBalanceAdapter(accountWithBalances);
            recyclerView.setAdapter(adapter);
        });

        viewModel.loadAccountBalances();
    }
}
