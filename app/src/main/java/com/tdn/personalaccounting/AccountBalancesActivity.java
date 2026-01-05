package com.tdn.personalaccounting;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.tdn.personalaccounting.adapter.AccountBalanceAdapter;
import com.tdn.personalaccounting.viewmodel.AccountBalancesViewModel;

public class AccountBalancesActivity extends AppCompatActivity {

    private AccountBalanceAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_balances);

        RecyclerView recyclerView = findViewById(R.id.account_balances_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AccountBalanceAdapter();
        recyclerView.setAdapter(adapter);

        AccountBalancesViewModel viewModel = new ViewModelProvider(this).get(AccountBalancesViewModel.class);

        viewModel.getAccountWithBalanceList().observe(this, accountWithBalances -> {
            adapter.setData(accountWithBalances);
        });
    }
}
