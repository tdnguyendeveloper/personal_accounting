package com.tdn.personalaccounting.ui.analysis;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieEntry;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.AccountWithBalance;
import com.tdn.personalaccounting.ui.chart.FinancialBarChartHelper;
import com.tdn.personalaccounting.ui.chart.FinancialPieChartHelper;
import com.tdn.personalaccounting.util.IconUtils;
import com.tdn.personalaccounting.viewmodel.BalanceSheetViewModel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BalanceSheetFragment extends Fragment {

    private BalanceSheetViewModel viewModel;
    private HorizontalBarChart financialStatusChart;
    private PieChart assetsPieChart, liabilitiesPieChart;
    private TextView totalAssetsText, totalLiabilitiesText, totalLiabilitiesEquityText, equityText;
    private TextView currentAssetsSubtotal, fixedAssetsSubtotal, currentLiabilitiesSubtotal, longTermLiabilitiesSubtotal;
    private LinearLayout currentAssetsContainer, fixedAssetsContainer, currentLiabilitiesContainer, longTermLiabilitiesContainer, ratiosContainer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_balance_sheet, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(BalanceSheetViewModel.class);

        initViews(view);
        setupCharts();
        setupObservers();
    }

    private void initViews(View view) {
        financialStatusChart = view.findViewById(R.id.financial_status_chart);
        assetsPieChart = view.findViewById(R.id.assets_pie_chart);
        liabilitiesPieChart = view.findViewById(R.id.liabilities_pie_chart);
        
        totalAssetsText = view.findViewById(R.id.balance_sheet_total_assets);
        totalLiabilitiesText = view.findViewById(R.id.balance_sheet_total_liabilities);
        totalLiabilitiesEquityText = view.findViewById(R.id.balance_sheet_total_liabilities_equity);
        equityText = view.findViewById(R.id.balance_sheet_equity);

        currentAssetsSubtotal = view.findViewById(R.id.balance_sheet_current_assets_subtotal);
        fixedAssetsSubtotal = view.findViewById(R.id.balance_sheet_fixed_assets_subtotal);
        currentLiabilitiesSubtotal = view.findViewById(R.id.balance_sheet_current_liabilities_subtotal);
        longTermLiabilitiesSubtotal = view.findViewById(R.id.balance_sheet_long_term_liabilities_subtotal);

        currentAssetsContainer = view.findViewById(R.id.current_assets_container);
        fixedAssetsContainer = view.findViewById(R.id.fixed_assets_container);
        currentLiabilitiesContainer = view.findViewById(R.id.current_liabilities_container);
        longTermLiabilitiesContainer = view.findViewById(R.id.long_term_liabilities_container);
        
        ratiosContainer = view.findViewById(R.id.bs_ratios_container);
    }

    private void setupCharts() {
        String[] labels = {getString(R.string.assets), getString(R.string.liabilities_and_equity)};
        String[][] stackLabels = {null, {getString(R.string.liabilities), getString(R.string.equity)}};

        FinancialBarChartHelper.setup(financialStatusChart, requireContext(), labels);
        FinancialBarChartHelper.setupInteractions(financialStatusChart, requireContext(), labels, stackLabels, this::formatCurrency);

        FinancialPieChartHelper.setup(assetsPieChart, requireContext(), this::formatCurrency);
        FinancialPieChartHelper.setup(liabilitiesPieChart, requireContext(), this::formatCurrency);
    }

    private void setupObservers() {
        viewModel.getTotalAssets().observe(getViewLifecycleOwner(), ta -> {
            updateBarChart();
            totalAssetsText.setText(formatCurrency(ta));
            updateRatios();
        });
        viewModel.getTotalLiabilities().observe(getViewLifecycleOwner(), tl -> {
            updateBarChart();
            if (totalLiabilitiesText != null) {
                totalLiabilitiesText.setText(formatCurrency(tl));
            }
            updateTotalLiabilitiesEquity();
            updateRatios();
        });
        viewModel.getTotalEquity().observe(getViewLifecycleOwner(), te -> {
            equityText.setText(formatCurrency(te));
            updateTotalLiabilitiesEquity();
            updateRatios();
        });

        // Subtotals
        viewModel.getCurrentAssetsSubtotal().observe(getViewLifecycleOwner(), val -> currentAssetsSubtotal.setText(formatCurrency(val)));
        viewModel.getFixedAssetsSubtotal().observe(getViewLifecycleOwner(), val -> fixedAssetsSubtotal.setText(formatCurrency(val)));
        viewModel.getCurrentLiabilitiesSubtotal().observe(getViewLifecycleOwner(), val -> currentLiabilitiesSubtotal.setText(formatCurrency(val)));
        viewModel.getLongTermLiabilitiesSubtotal().observe(getViewLifecycleOwner(), val -> longTermLiabilitiesSubtotal.setText(formatCurrency(val)));

        // Account Lists
        viewModel.getCurrentAssetAccounts().observe(getViewLifecycleOwner(), list -> populateAccountList(currentAssetsContainer, list));
        viewModel.getFixedAssetAccounts().observe(getViewLifecycleOwner(), list -> populateAccountList(fixedAssetsContainer, list));
        viewModel.getCurrentLiabilityAccounts().observe(getViewLifecycleOwner(), list -> populateAccountList(currentLiabilitiesContainer, list));
        viewModel.getLongTermLiabilityAccounts().observe(getViewLifecycleOwner(), list -> populateAccountList(longTermLiabilitiesContainer, list));

        // Combined for Pie Charts
        viewModel.getAssetAccountsWithBalance().observe(getViewLifecycleOwner(), list -> 
            updatePieChart(assetsPieChart, list, getString(R.string.assets)));
        viewModel.getLiabilityAccountsWithBalance().observe(getViewLifecycleOwner(), list -> 
            updatePieChart(liabilitiesPieChart, list, getString(R.string.liabilities)));
    }

    private void updateBarChart() {
        BigDecimal assets = viewModel.getTotalAssets().getValue() != null ? viewModel.getTotalAssets().getValue() : BigDecimal.ZERO;
        BigDecimal liabilities = viewModel.getTotalLiabilities().getValue() != null ? viewModel.getTotalLiabilities().getValue() : BigDecimal.ZERO;
        BigDecimal equity = viewModel.getTotalEquity().getValue() != null ? viewModel.getTotalEquity().getValue() : BigDecimal.ZERO;

        float assetsPct = 0f, liabilitiesPct = 0f, equityPct = 0f;
        if (assets.compareTo(BigDecimal.ZERO) > 0) {
            assetsPct = 100f;
            liabilitiesPct = liabilities.multiply(new BigDecimal(100)).divide(assets, 2, RoundingMode.HALF_UP).floatValue();
            equityPct = equity.multiply(new BigDecimal(100)).divide(assets, 2, RoundingMode.HALF_UP).floatValue();
        }

        List<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0f, assetsPct, assets));
        entries.add(new BarEntry(1f, new float[]{liabilitiesPct, equityPct}, new BigDecimal[]{liabilities, equity}));

        int[] colors = {
                ContextCompat.getColor(requireContext(), R.color.color_assets),
                ContextCompat.getColor(requireContext(), R.color.color_liabilities),
                ContextCompat.getColor(requireContext(), R.color.color_net_income)
        };
        FinancialBarChartHelper.updateData(financialStatusChart, entries, getString(R.string.financial_status), colors, ContextCompat.getColor(requireContext(), R.color.chart_text_color));
    }

    private void updatePieChart(PieChart chart, List<AccountWithBalance> list, String label) {
        List<PieEntry> entries = new ArrayList<>();
        if (list != null) {
            for (AccountWithBalance acc : list) {
                if (acc.balance.compareTo(BigDecimal.ZERO) != 0) {
                    PieEntry entry = new PieEntry(acc.balance.abs().floatValue(), acc.translatedName);
                    String svgPath = (acc.icon != null) ? acc.icon.getSvgPath() : null;
                    int resId = (acc.icon != null) ? acc.icon.getResId() : R.drawable.ic_account_circle;

                    entry.setIcon(IconUtils.getAccountIcon(requireContext(),
                            svgPath,
                            resId,
                            acc.account.getType()));
                    entries.add(entry);
                }
            }
        }
        FinancialPieChartHelper.updateData(chart, entries, label, ContextCompat.getColor(requireContext(), R.color.chart_text_color));
    }

    private void populateAccountList(LinearLayout container, List<AccountWithBalance> list) {
        container.removeAllViews();
        if (list == null) return;
        for (AccountWithBalance acc : list) {
            View itemView = getLayoutInflater().inflate(R.layout.item_balance_sheet_account, container, false);
            ((TextView) itemView.findViewById(R.id.account_name)).setText(acc.translatedName);
            ((TextView) itemView.findViewById(R.id.account_balance)).setText(formatCurrency(acc.balance));

            ImageView iconView = itemView.findViewById(R.id.account_icon);
            if (iconView != null) {
                String svgPath = (acc.icon != null) ? acc.icon.getSvgPath() : null;
                int resId = (acc.icon != null) ? acc.icon.getResId() : R.drawable.ic_account_circle;

                iconView.setImageDrawable(IconUtils.getAccountIcon(requireContext(),
                        svgPath,
                        resId,
                        acc.account.getType()));
            }

            container.addView(itemView);
        }
    }

    private void updateRatios() {
        ratiosContainer.removeAllViews();
        BigDecimal assets = viewModel.getTotalAssets().getValue();
        BigDecimal liabilities = viewModel.getTotalLiabilities().getValue();
        BigDecimal equity = viewModel.getTotalEquity().getValue();

        if (assets == null || liabilities == null || equity == null) return;

        if (liabilities.compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal currentRatio = assets.divide(liabilities, 2, RoundingMode.HALF_UP);
            addRatioItem(getString(R.string.current_ratio), String.format(Locale.getDefault(), "%.2f", currentRatio.floatValue()), getString(R.string.current_ratio_desc));
        }

        if (assets.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal debtToAssets = liabilities.multiply(new BigDecimal(100)).divide(assets, 2, RoundingMode.HALF_UP);
            addRatioItem(getString(R.string.debt_to_assets), String.format(Locale.getDefault(), "%.1f%%", debtToAssets.floatValue()), getString(R.string.debt_to_assets_desc));
        }

        if (equity.compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal debtToEquity = liabilities.divide(equity, 2, RoundingMode.HALF_UP);
            addRatioItem(getString(R.string.debt_to_equity), String.format(Locale.getDefault(), "%.2f", debtToEquity.floatValue()), getString(R.string.debt_to_equity_desc));
        }
    }

    private void addRatioItem(String name, String value, String desc) {
        View view = getLayoutInflater().inflate(R.layout.item_ratio, ratiosContainer, false);
        ((TextView) view.findViewById(R.id.ratio_name)).setText(name);
        ((TextView) view.findViewById(R.id.ratio_value)).setText(value);
        ((TextView) view.findViewById(R.id.ratio_description)).setText(desc);
        ratiosContainer.addView(view);
        
        View spacer = new View(requireContext());
        spacer.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 24));
        ratiosContainer.addView(spacer);
    }

    private void updateTotalLiabilitiesEquity() {
        BigDecimal liab = viewModel.getTotalLiabilities().getValue() != null ? viewModel.getTotalLiabilities().getValue() : BigDecimal.ZERO;
        BigDecimal equity = viewModel.getTotalEquity().getValue() != null ? viewModel.getTotalEquity().getValue() : BigDecimal.ZERO;
        if (totalLiabilitiesEquityText != null) {
            totalLiabilitiesEquityText.setText(formatCurrency(liab.add(equity)));
        }
    }

    private String formatCurrency(BigDecimal amount) {
        return String.format(Locale.getDefault(), getString(R.string.currency_format), amount != null ? amount : BigDecimal.ZERO);
    }
}
