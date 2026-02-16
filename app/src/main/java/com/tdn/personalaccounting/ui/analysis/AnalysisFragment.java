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
import com.tdn.personalaccounting.ui.dashboard.DashboardFilterController;
import com.tdn.personalaccounting.viewmodel.BalanceSheetViewModel;
import com.tdn.personalaccounting.viewmodel.GeneralLedgerSummaryViewModel;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;
import com.tdn.personalaccounting.viewmodel.ProfitLossViewModel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

public class AnalysisFragment extends Fragment {

    private BalanceSheetViewModel bsViewModel;
    private ProfitLossViewModel plViewModel;
    private LinearLayout bsContainer, plContainer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_analysis, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ViewModelProvider provider = new ViewModelProvider(requireActivity());
        JournalViewModel journalViewModel = provider.get(JournalViewModel.class);
        plViewModel = provider.get(ProfitLossViewModel.class);
        bsViewModel = provider.get(BalanceSheetViewModel.class);
        GeneralLedgerSummaryViewModel glSummaryViewModel = provider.get(GeneralLedgerSummaryViewModel.class);

        bsContainer = view.findViewById(R.id.bs_ratios_container);
        plContainer = view.findViewById(R.id.pl_ratios_container);

        DashboardFilterController filterController = new DashboardFilterController(this, journalViewModel, plViewModel, bsViewModel, glSummaryViewModel);
        filterController.setup(view, getViewLifecycleOwner());

        setupObservers();
    }

    private void setupObservers() {
        bsViewModel.getTotalAssets().observe(getViewLifecycleOwner(), v -> updateBsRatios());
        bsViewModel.getTotalLiabilities().observe(getViewLifecycleOwner(), v -> updateBsRatios());
        bsViewModel.getTotalEquity().observe(getViewLifecycleOwner(), v -> updateBsRatios());

        plViewModel.getProfitLossData().observe(getViewLifecycleOwner(), v -> updatePlRatios());
    }

    private void updateBsRatios() {
        bsContainer.removeAllViews();
        BigDecimal assets = bsViewModel.getTotalAssets().getValue();
        BigDecimal liabilities = bsViewModel.getTotalLiabilities().getValue();
        BigDecimal equity = bsViewModel.getTotalEquity().getValue();

        if (assets == null || liabilities == null || equity == null) return;

        if (liabilities.compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal currentRatio = assets.divide(liabilities, 2, RoundingMode.HALF_UP);
            addRatioItem(bsContainer, getString(R.string.current_ratio), String.format(Locale.getDefault(), "%.2f", currentRatio.floatValue()), getString(R.string.current_ratio_desc));
        }

        if (assets.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal debtToAssets = liabilities.multiply(new BigDecimal(100)).divide(assets, 2, RoundingMode.HALF_UP);
            addRatioItem(bsContainer, getString(R.string.debt_to_assets), String.format(Locale.getDefault(), "%.1f%%", debtToAssets.floatValue()), getString(R.string.debt_to_assets_desc));
        }

        if (equity.compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal debtToEquity = liabilities.divide(equity, 2, RoundingMode.HALF_UP);
            addRatioItem(bsContainer, getString(R.string.debt_to_equity), String.format(Locale.getDefault(), "%.2f", debtToEquity.floatValue()), getString(R.string.debt_to_equity_desc));
        }
    }

    private void updatePlRatios() {
        plContainer.removeAllViews();
        ProfitLossViewModel.ProfitLossData data = plViewModel.getProfitLossData().getValue();
        if (data == null || data.income.compareTo(BigDecimal.ZERO) <= 0) return;

        BigDecimal margin = data.netProfit.multiply(new BigDecimal(100)).divide(data.income, 2, RoundingMode.HALF_UP);
        addRatioItem(plContainer, getString(R.string.net_profit_margin), String.format(Locale.getDefault(), "%.1f%%", margin.floatValue()), getString(R.string.net_profit_margin_desc));
        addRatioItem(plContainer, getString(R.string.savings_ratio), String.format(Locale.getDefault(), "%.1f%%", margin.floatValue()), getString(R.string.savings_ratio_desc));
    }

    private void addRatioItem(LinearLayout container, String name, String value, String desc) {
        View view = getLayoutInflater().inflate(R.layout.item_ratio, container, false);
        ((TextView) view.findViewById(R.id.ratio_name)).setText(name);
        ((TextView) view.findViewById(R.id.ratio_value)).setText(value);
        ((TextView) view.findViewById(R.id.ratio_description)).setText(desc);
        container.addView(view);
        
        View spacer = new View(requireContext());
        spacer.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 24));
        container.addView(spacer);
    }
}
