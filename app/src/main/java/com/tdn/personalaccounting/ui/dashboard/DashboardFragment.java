package com.tdn.personalaccounting.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.RecentTransactionAdapter;
import com.tdn.personalaccounting.model.AccountWithBalance;
import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.viewmodel.MainViewModel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DashboardFragment extends Fragment {

    private MainViewModel viewModel;
    private TextView netWorthTextView;
    private TextView assetsTextView;
    private TextView liabilitiesTextView;
    private TextView balanceSheetEquityTextView;
    private TextView balanceSheetTotalTextView;
    private TextView balanceSheetTotalAssetsTextView;
    private TextView balanceSheetTotalLiabilitiesTextView;
    private RecyclerView recentTransactionsRecyclerView;
    private RecentTransactionAdapter recentTransactionAdapter;
    private List<Account> accountList = new ArrayList<>();
    private LinearLayout assetsContainer;
    private LinearLayout liabilitiesContainer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_dashboard, container, false);

        netWorthTextView = root.findViewById(R.id.net_worth_text_view);
        assetsTextView = root.findViewById(R.id.assets_text_view);
        liabilitiesTextView = root.findViewById(R.id.liabilities_text_view);
        balanceSheetEquityTextView = root.findViewById(R.id.balance_sheet_equity);
        balanceSheetTotalTextView = root.findViewById(R.id.balance_sheet_total);
        balanceSheetTotalAssetsTextView = root.findViewById(R.id.balance_sheet_total_assets);
        balanceSheetTotalLiabilitiesTextView = root.findViewById(R.id.balance_sheet_total_liabilities);
        recentTransactionsRecyclerView = root.findViewById(R.id.recent_transactions_recycler_view);
        recentTransactionsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        assetsContainer = root.findViewById(R.id.assets_container);
        liabilitiesContainer = root.findViewById(R.id.liabilities_container);

        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        viewModel.getNetWorth().observe(getViewLifecycleOwner(), netWorth -> {
            if (netWorth != null) {
                netWorthTextView.setText(String.format(Locale.getDefault(), "$%.2f", netWorth));
            }
        });

        viewModel.getTotalAssets().observe(getViewLifecycleOwner(), totalAssets -> {
            if (totalAssets != null) {
                assetsTextView.setText(String.format(Locale.getDefault(), "$%.2f", totalAssets));
                balanceSheetTotalAssetsTextView.setText(String.format(Locale.getDefault(), "$%.2f", totalAssets));
            }
            updateBalanceSheetTotal();
        });

        viewModel.getAssetAccountsWithBalance().observe(getViewLifecycleOwner(), accounts -> {
            assetsContainer.removeAllViews();
            for (AccountWithBalance account : accounts) {
                assetsContainer.addView(createAccountBalanceView(account.account.getName(), account.balance));
            }
        });

        viewModel.getTotalLiabilities().observe(getViewLifecycleOwner(), totalLiabilities -> {
            if (totalLiabilities != null) {
                liabilitiesTextView.setText(String.format(Locale.getDefault(), "$%.2f", totalLiabilities));
                balanceSheetTotalLiabilitiesTextView.setText(String.format(Locale.getDefault(), "$%.2f", totalLiabilities));
            }
            updateBalanceSheetTotal();
        });

        viewModel.getLiabilityAccountsWithBalance().observe(getViewLifecycleOwner(), accounts -> {
            liabilitiesContainer.removeAllViews();
            for (AccountWithBalance account : accounts) {
                liabilitiesContainer.addView(createAccountBalanceView(account.account.getName(), account.balance));
            }
        });

        viewModel.getTotalEquity().observe(getViewLifecycleOwner(), totalEquity -> {
            if (totalEquity != null) {
                balanceSheetEquityTextView.setText(String.format(Locale.getDefault(), "$%.2f", totalEquity));
            }
            updateBalanceSheetTotal();
        });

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

    private View createAccountBalanceView(String name, BigDecimal balance) {
        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.HORIZONTAL);

        TextView nameTextView = new TextView(getContext());
        nameTextView.setText(name);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        nameTextView.setLayoutParams(params);
        layout.addView(nameTextView);

        TextView balanceTextView = new TextView(getContext());
        balanceTextView.setText(String.format(Locale.getDefault(), "$%.2f", balance));
        layout.addView(balanceTextView);

        return layout;
    }


    private void updateBalanceSheetTotal() {
        BigDecimal liabilities = viewModel.getTotalLiabilities().getValue();
        BigDecimal equity = viewModel.getTotalEquity().getValue();

        if (liabilities != null && equity != null) {
            BigDecimal total = liabilities.add(equity);
            balanceSheetTotalTextView.setText(String.format(Locale.getDefault(), "$%.2f", total));
        }
    }
}
