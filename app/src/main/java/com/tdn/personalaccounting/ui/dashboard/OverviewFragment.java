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

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.viewmodel.BalanceSheetViewModel;
import com.tdn.personalaccounting.viewmodel.ProfitLossViewModel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

public class OverviewFragment extends Fragment {

    private TextView netWorthValue, totalAssetsValue, totalLiabilitiesValue;
    private TextView netIncomeValue, incomeValue, expenseValue;
    private LinearLayout ratiosContainer;
    
    private BalanceSheetViewModel balanceSheetViewModel;
    private ProfitLossViewModel profitLossViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_overview, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Using separate ViewModel instances for the Dashboard to keep it independent of filters in other tabs
        ViewModelProvider provider = new ViewModelProvider(this);
        balanceSheetViewModel = provider.get(BalanceSheetViewModel.class);
        profitLossViewModel = provider.get(ProfitLossViewModel.class);

        initViews(view);
        setupObservers();

        // Initialize with "Current" (To Date / This Month)
        balanceSheetViewModel.selectPeriod(getString(R.string.period_current));
        profitLossViewModel.selectPeriod(getString(R.string.period_current), getString(R.string.period_this_month));
    }

    private void initViews(View view) {
        netWorthValue = view.findViewById(R.id.net_worth_value);
        totalAssetsValue = view.findViewById(R.id.total_assets_value);
        totalLiabilitiesValue = view.findViewById(R.id.total_liabilities_value);
        
        netIncomeValue = view.findViewById(R.id.net_income_value);
        incomeValue = view.findViewById(R.id.income_value);
        expenseValue = view.findViewById(R.id.expense_value);
        
        ratiosContainer = view.findViewById(R.id.dashboard_ratios_container);
    }

    private void setupObservers() {
        balanceSheetViewModel.getTotalAssets().observe(getViewLifecycleOwner(), assets -> {
            totalAssetsValue.setText(formatCurrency(assets));
            updateRatios();
        });
        
        balanceSheetViewModel.getTotalLiabilities().observe(getViewLifecycleOwner(), liabs -> {
            totalLiabilitiesValue.setText(formatCurrency(liabs));
            updateRatios();
        });
        
        balanceSheetViewModel.getTotalEquity().observe(getViewLifecycleOwner(), equity -> 
            netWorthValue.setText(formatCurrency(equity)));

        profitLossViewModel.getProfitLossData().observe(getViewLifecycleOwner(), data -> {
            netIncomeValue.setText(formatCurrency(data.netProfit));
            incomeValue.setText(formatCurrency(data.income));
            expenseValue.setText(formatCurrency(data.expenses));
            updateRatios();
        });
    }

    private void updateRatios() {
        ratiosContainer.removeAllViews();
        
        BigDecimal assets = balanceSheetViewModel.getTotalAssets().getValue();
        BigDecimal liabs = balanceSheetViewModel.getTotalLiabilities().getValue();
        BigDecimal equity = balanceSheetViewModel.getTotalEquity().getValue();
        ProfitLossViewModel.ProfitLossData plData = profitLossViewModel.getProfitLossData().getValue();

        // Debt to Assets Ratio
        if (assets != null && assets.compareTo(BigDecimal.ZERO) > 0 && liabs != null) {
            BigDecimal ratio = liabs.multiply(new BigDecimal(100)).divide(assets, 2, RoundingMode.HALF_UP);
            addRatioItem(getString(R.string.debt_to_assets), 
                       String.format(Locale.getDefault(), "%.1f%%", ratio.floatValue()), 
                       getString(R.string.debt_to_assets_desc));
        }

        // Debt to Equity Ratio
        if (equity != null && equity.compareTo(BigDecimal.ZERO) > 0 && liabs != null) {
            BigDecimal ratio = liabs.multiply(new BigDecimal(100)).divide(equity, 2, RoundingMode.HALF_UP);
            addRatioItem(getString(R.string.debt_to_equity), 
                       String.format(Locale.getDefault(), "%.1f%%", ratio.floatValue()), 
                       getString(R.string.debt_to_equity_desc));
        }

        // Savings Ratio (Current Month)
        if (plData != null && plData.income.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal margin = plData.netProfit.multiply(new BigDecimal(100)).divide(plData.income, 2, RoundingMode.HALF_UP);
            addRatioItem(getString(R.string.savings_ratio), 
                       String.format(Locale.getDefault(), "%.1f%%", margin.floatValue()), 
                       getString(R.string.savings_ratio_desc));
        }
    }

    private void addRatioItem(String name, String value, String desc) {
        View view = getLayoutInflater().inflate(R.layout.item_ratio, ratiosContainer, false);
        ((TextView) view.findViewById(R.id.ratio_name)).setText(name);
        ((TextView) view.findViewById(R.id.ratio_value)).setText(value);
        ((TextView) view.findViewById(R.id.ratio_description)).setText(desc);
        ratiosContainer.addView(view);
        
        // Add minor vertical spacing
        View spacer = new View(requireContext());
        spacer.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 16));
        ratiosContainer.addView(spacer);
    }

    private String formatCurrency(BigDecimal amount) {
        return String.format(Locale.getDefault(), getString(R.string.currency_format), amount != null ? amount : BigDecimal.ZERO);
    }
}
