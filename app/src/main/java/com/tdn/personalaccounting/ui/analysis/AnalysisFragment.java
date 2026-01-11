package com.tdn.personalaccounting.ui.analysis;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.ui.util.PeriodFilterHelper;
import com.tdn.personalaccounting.viewmodel.MainViewModel;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class AnalysisFragment extends Fragment {

    private MainViewModel viewModel;
    private PeriodFilterHelper periodFilterHelper;

    private View ratioCurrentView;
    private View ratioDebtToAssetsView;
    private View ratioDebtToEquityView;
    private View ratioSavingsView;
    private View ratioNetProfitMarginView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_analysis, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        ratioCurrentView = view.findViewById(R.id.ratio_current);
        ratioDebtToAssetsView = view.findViewById(R.id.ratio_debt_to_assets);
        ratioDebtToEquityView = view.findViewById(R.id.ratio_debt_to_equity);
        ratioSavingsView = view.findViewById(R.id.ratio_savings);
        ratioNetProfitMarginView = view.findViewById(R.id.ratio_net_profit_margin);

        setupRatioItem(ratioCurrentView, R.string.current_ratio, R.string.current_ratio_desc);
        setupRatioItem(ratioDebtToAssetsView, R.string.debt_to_assets, R.string.debt_to_assets_desc);
        setupRatioItem(ratioDebtToEquityView, R.string.debt_to_equity, R.string.debt_to_equity_desc);
        setupRatioItem(ratioSavingsView, R.string.savings_ratio, R.string.savings_ratio_desc);
        setupRatioItem(ratioNetProfitMarginView, R.string.net_profit_margin, R.string.net_profit_margin_desc);

        MaterialButtonToggleGroup periodTypeToggleGroup = view.findViewById(R.id.period_type_toggle_group);
        MaterialButtonToggleGroup periodToggleGroup = view.findViewById(R.id.period_toggle_group);

        // Hide options not needed for Analysis
        view.findViewById(R.id.btn_weekly).setVisibility(View.GONE);
        view.findViewById(R.id.btn_monthly).setVisibility(View.GONE);
        view.findViewById(R.id.btn_all_time).setVisibility(View.GONE);
        view.findViewById(R.id.custom_date_button).setVisibility(View.GONE);

        periodFilterHelper = new PeriodFilterHelper(requireContext(),
                periodTypeToggleGroup, periodToggleGroup,
                View.NO_ID, View.NO_ID, R.id.btn_quarterly, R.id.btn_yearly, View.NO_ID, View.NO_ID,
                tag -> {
                    viewModel.selectPLPeriod(tag);
                    viewModel.selectBSPeriod(tag);
                });

        observeRatios();

        // Initialize with Quarterly
        View quarterlyBtn = view.findViewById(R.id.btn_quarterly);
        if (quarterlyBtn != null) {
            ((MaterialButtonToggleGroup)quarterlyBtn.getParent()).check(R.id.btn_quarterly);
        }
    }

    private void setupRatioItem(View view, int nameResId, int descResId) {
        ((TextView) view.findViewById(R.id.ratio_name)).setText(nameResId);
        ((TextView) view.findViewById(R.id.ratio_description)).setText(descResId);
    }

    private void observeRatios() {
        // Current Ratio = Current Assets / Current Liabilities
        viewModel.getBsTotalCurrentAssets().observe(getViewLifecycleOwner(), ca -> updateLiquidityRatios());
        viewModel.getBsTotalCurrentLiabilities().observe(getViewLifecycleOwner(), cl -> updateLiquidityRatios());

        // Solvency Ratios
        viewModel.getBsTotalAssets().observe(getViewLifecycleOwner(), ta -> updateSolvencyRatios());
        viewModel.getBsTotalLiabilities().observe(getViewLifecycleOwner(), tl -> updateSolvencyRatios());
        viewModel.getBsTotalEquity().observe(getViewLifecycleOwner(), te -> updateSolvencyRatios());

        // Profitability Ratios
        viewModel.getPlIncome().observe(getViewLifecycleOwner(), ti -> updateProfitabilityRatios());
        viewModel.getPlExpenses().observe(getViewLifecycleOwner(), te -> updateProfitabilityRatios());
    }

    private void updateLiquidityRatios() {
        BigDecimal ca = viewModel.getBsTotalCurrentAssets().getValue();
        BigDecimal cl = viewModel.getBsTotalCurrentLiabilities().getValue();
        
        if (ca != null && cl != null && cl.compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal ratio = ca.divide(cl, 2, RoundingMode.HALF_UP);
            updateRatioValue(ratioCurrentView, ratio.toString());
        } else {
            updateRatioValue(ratioCurrentView, "N/A");
        }
    }

    private void updateSolvencyRatios() {
        BigDecimal ta = viewModel.getBsTotalAssets().getValue();
        BigDecimal tl = viewModel.getBsTotalLiabilities().getValue();
        BigDecimal te = viewModel.getBsTotalEquity().getValue();

        if (ta != null && tl != null && ta.compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal dta = tl.multiply(new BigDecimal("100")).divide(ta, 2, RoundingMode.HALF_UP);
            updateRatioValue(ratioDebtToAssetsView, dta + "%");
        } else {
            updateRatioValue(ratioDebtToAssetsView, "N/A");
        }

        if (tl != null && te != null && te.compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal dte = tl.divide(te, 2, RoundingMode.HALF_UP);
            updateRatioValue(ratioDebtToEquityView, dte.toString());
        } else {
            updateRatioValue(ratioDebtToEquityView, "N/A");
        }
    }

    private void updateProfitabilityRatios() {
        BigDecimal income = viewModel.getPlIncome().getValue();
        BigDecimal expenses = viewModel.getPlExpenses().getValue();

        if (income != null && expenses != null && income.compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal netProfit = income.subtract(expenses);
            BigDecimal savingsRatio = netProfit.multiply(new BigDecimal("100")).divide(income, 2, RoundingMode.HALF_UP);
            updateRatioValue(ratioSavingsView, savingsRatio + "%");
            updateRatioValue(ratioNetProfitMarginView, savingsRatio + "%");
        } else {
            updateRatioValue(ratioSavingsView, "N/A");
            updateRatioValue(ratioNetProfitMarginView, "N/A");
        }
    }

    private void updateRatioValue(View view, String value) {
        ((TextView) view.findViewById(R.id.ratio_value)).setText(value);
    }
}
