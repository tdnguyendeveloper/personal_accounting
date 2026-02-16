package com.tdn.personalaccounting.ui.analysis;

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

public class AnalysisFragment extends Fragment {

    private ProfitLossViewModel profitLossViewModel;
    private BalanceSheetViewModel balanceSheetViewModel;

    private LinearLayout bsRatiosContainer;
    private LinearLayout plRatiosContainer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_analysis, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Activity-scoped ViewModels synchronized with Dashboard filters
        profitLossViewModel = new ViewModelProvider(requireActivity()).get(ProfitLossViewModel.class);
        balanceSheetViewModel = new ViewModelProvider(requireActivity()).get(BalanceSheetViewModel.class);

        bsRatiosContainer = view.findViewById(R.id.bs_ratios_container);
        plRatiosContainer = view.findViewById(R.id.pl_ratios_container);

        setupObservers();
    }

    private void setupObservers() {
        // Observe Balance Sheet data changes
        balanceSheetViewModel.getTotalAssets().observe(getViewLifecycleOwner(), v -> updateBsRatios());
        balanceSheetViewModel.getTotalLiabilities().observe(getViewLifecycleOwner(), v -> updateBsRatios());
        balanceSheetViewModel.getTotalEquity().observe(getViewLifecycleOwner(), v -> updateBsRatios());

        // Observe Profit & Loss data changes
        profitLossViewModel.getProfitLossData().observe(getViewLifecycleOwner(), v -> updatePlRatios());
    }

    private void updateBsRatios() {
        bsRatiosContainer.removeAllViews();

        BigDecimal assets = balanceSheetViewModel.getTotalAssets().getValue();
        BigDecimal liabilities = balanceSheetViewModel.getTotalLiabilities().getValue();
        BigDecimal equity = balanceSheetViewModel.getTotalEquity().getValue();

        if (assets == null || liabilities == null || equity == null) return;

        // 1. Current Ratio (Total Assets / Total Liabilities)
        if (liabilities.compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal currentRatio = assets.divide(liabilities, 2, RoundingMode.HALF_UP);
            addRatioItem(bsRatiosContainer, getString(R.string.current_ratio), 
                    String.format(Locale.getDefault(), "%.2f", currentRatio.floatValue()), 
                    getString(R.string.current_ratio_desc));
        }

        // 2. Debt to Assets (%)
        if (assets.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal debtToAssets = liabilities.multiply(new BigDecimal(100)).divide(assets, 2, RoundingMode.HALF_UP);
            addRatioItem(bsRatiosContainer, getString(R.string.debt_to_assets), 
                    String.format(Locale.getDefault(), "%.1f%%", debtToAssets.floatValue()), 
                    getString(R.string.debt_to_assets_desc));
        }

        // 3. Debt to Equity (Solvency)
        if (equity.compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal debtToEquity = liabilities.divide(equity, 2, RoundingMode.HALF_UP);
            addRatioItem(bsRatiosContainer, getString(R.string.debt_to_equity), 
                    String.format(Locale.getDefault(), "%.2f", debtToEquity.floatValue()), 
                    getString(R.string.debt_to_equity_desc));
        }
    }

    private void updatePlRatios() {
        plRatiosContainer.removeAllViews();

        ProfitLossViewModel.ProfitLossData data = profitLossViewModel.getProfitLossData().getValue();
        if (data == null) return;

        BigDecimal income = data.income;
        BigDecimal netProfit = data.netProfit;

        if (income.compareTo(BigDecimal.ZERO) > 0) {
            // 1. Net Profit Margin (%)
            BigDecimal margin = netProfit.multiply(new BigDecimal(100)).divide(income, 2, RoundingMode.HALF_UP);
            addRatioItem(plRatiosContainer, getString(R.string.net_profit_margin), 
                    String.format(Locale.getDefault(), "%.1f%%", margin.floatValue()), 
                    getString(R.string.net_profit_margin_desc));

            // 2. Savings Ratio (%)
            addRatioItem(plRatiosContainer, getString(R.string.savings_ratio), 
                    String.format(Locale.getDefault(), "%.1f%%", margin.floatValue()), 
                    getString(R.string.savings_ratio_desc));
        }
    }

    private void addRatioItem(LinearLayout container, String name, String value, String description) {
        View view = getLayoutInflater().inflate(R.layout.item_ratio, container, false);
        
        TextView nameTxt = view.findViewById(R.id.ratio_name);
        TextView valueTxt = view.findViewById(R.id.ratio_value);
        TextView descTxt = view.findViewById(R.id.ratio_description);

        nameTxt.setText(name);
        valueTxt.setText(value);
        descTxt.setText(description);

        container.addView(view);
        
        // Add divider or margin
        View spacer = new View(requireContext());
        spacer.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 24));
        container.addView(spacer);
    }
}
