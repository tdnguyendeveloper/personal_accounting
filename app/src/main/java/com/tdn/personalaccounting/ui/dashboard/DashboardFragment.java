package com.tdn.personalaccounting.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.RecentTransactionAdapter;
import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.viewmodel.MainViewModel;

import java.util.ArrayList;
import java.util.List;

public class DashboardFragment extends Fragment {

    private MainViewModel viewModel;
    private TextView netWorthTextView;
    private TextView assetsTextView;
    private TextView liabilitiesTextView;
    private TextView incomeTextView;
    private TextView expensesTextView;
    private RecyclerView recentTransactionsRecyclerView;
    private RecentTransactionAdapter recentTransactionAdapter;
    private List<Account> accountList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_dashboard, container, false);

        netWorthTextView = root.findViewById(R.id.net_worth_text_view);
        assetsTextView = root.findViewById(R.id.assets_text_view);
        liabilitiesTextView = root.findViewById(R.id.liabilities_text_view);
        incomeTextView = root.findViewById(R.id.income_text_view);
        expensesTextView = root.findViewById(R.id.expenses_text_view);
        recentTransactionsRecyclerView = root.findViewById(R.id.recent_transactions_recycler_view);
        recentTransactionsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        viewModel.getNetWorth().observe(getViewLifecycleOwner(), netWorth -> netWorthTextView.setText(String.format("$%.2f", netWorth)));
        viewModel.getTotalAssets().observe(getViewLifecycleOwner(), totalAssets -> assetsTextView.setText(String.format("$%.2f", totalAssets)));
        viewModel.getTotalLiabilities().observe(getViewLifecycleOwner(), totalLiabilities -> liabilitiesTextView.setText(String.format("$%.2f", totalLiabilities)));
        viewModel.getIncome().observe(getViewLifecycleOwner(), income -> incomeTextView.setText(String.format("$%.2f", income)));
        viewModel.getExpenses().observe(getViewLifecycleOwner(), expenses -> expensesTextView.setText(String.format("$%.2f", expenses)));

        viewModel.getAllAccounts().observe(getViewLifecycleOwner(), accounts -> {
            accountList = accounts;
            if (recentTransactionAdapter != null) {
                recentTransactionsRecyclerView.getAdapter().notifyDataSetChanged();
            }
        });

        viewModel.getRecentTransactions().observe(getViewLifecycleOwner(), transactions -> {
            recentTransactionAdapter = new RecentTransactionAdapter(transactions, accountList, getContext());
            recentTransactionsRecyclerView.setAdapter(recentTransactionAdapter);
        });
    }
}
