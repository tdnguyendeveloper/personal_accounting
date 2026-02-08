package com.tdn.personalaccounting.ui.dashboard;

import android.graphics.Color;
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

import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.AccountWithBalance;
import com.tdn.personalaccounting.viewmodel.MainViewModel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BalanceSheetFragment extends Fragment {

    private MainViewModel mainViewModel;
    private HorizontalBarChart financialStatusChart;
    private PieChart assetsPieChart, liabilitiesPieChart;
    private TextView totalAssetsText, totalLiabilitiesEquityText, equityText;
    private LinearLayout assetsContainer, liabilitiesContainer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_balance_sheet, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mainViewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        financialStatusChart = view.findViewById(R.id.financial_status_chart);
        assetsPieChart = view.findViewById(R.id.assets_pie_chart);
        liabilitiesPieChart = view.findViewById(R.id.liabilities_pie_chart);
        totalAssetsText = view.findViewById(R.id.balance_sheet_total_assets);
        totalLiabilitiesEquityText = view.findViewById(R.id.balance_sheet_total_liabilities_equity);
        equityText = view.findViewById(R.id.balance_sheet_equity);
        assetsContainer = view.findViewById(R.id.assets_container);
        liabilitiesContainer = view.findViewById(R.id.liabilities_container);

        setupChart();
        setupObservers();
    }

    private void setupChart() {
        financialStatusChart.setDrawBarShadow(false);
        financialStatusChart.setDrawValueAboveBar(true);
        financialStatusChart.getDescription().setEnabled(false);
        financialStatusChart.setPinchZoom(false);
        financialStatusChart.setDrawGridBackground(false);

        XAxis xAxis = financialStatusChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(2);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(new String[]{"Assets", "Liab. & Equity"}));

        financialStatusChart.getAxisLeft().setEnabled(false);
        financialStatusChart.getAxisRight().setDrawGridLines(false);
        financialStatusChart.getLegend().setEnabled(false);
    }

    private void setupObservers() {
        mainViewModel.getBsNetWorth().observe(getViewLifecycleOwner(), nw -> updateFinancialStatusChart());
        mainViewModel.getBsTotalAssets().observe(getViewLifecycleOwner(), ta -> {
            updateFinancialStatusChart();
            totalAssetsText.setText(formatCurrency(ta));
        });
        mainViewModel.getBsTotalLiabilities().observe(getViewLifecycleOwner(), tl -> {
            updateFinancialStatusChart();
            updateTotalLiabilitiesEquity();
        });
        mainViewModel.getBsTotalEquity().observe(getViewLifecycleOwner(), te -> {
            equityText.setText(formatCurrency(te));
            updateTotalLiabilitiesEquity();
        });

        mainViewModel.getBsAssetAccountsWithBalance().observe(getViewLifecycleOwner(), list -> {
            populateAccountList(assetsContainer, list);
            updatePieChart(assetsPieChart, list, "Assets");
        });
        mainViewModel.getBsLiabilityAccountsWithBalance().observe(getViewLifecycleOwner(), list -> {
            populateAccountList(liabilitiesContainer, list);
            updatePieChart(liabilitiesPieChart, list, "Liabilities");
        });
    }

    private void updateFinancialStatusChart() {
        BigDecimal netWorth = mainViewModel.getBsNetWorth().getValue() != null ? mainViewModel.getBsNetWorth().getValue() : BigDecimal.ZERO;
        BigDecimal assets = mainViewModel.getBsTotalAssets().getValue() != null ? mainViewModel.getBsTotalAssets().getValue() : BigDecimal.ZERO;
        BigDecimal liabilities = mainViewModel.getBsTotalLiabilities().getValue() != null ? mainViewModel.getBsTotalLiabilities().getValue() : BigDecimal.ZERO;

        List<BarEntry> entries = new ArrayList<>();
        // Bar 0: Total Assets
        entries.add(new BarEntry(0f, assets.floatValue()));
        // Bar 1: Stacked Liabilities + Equity (Net Worth)
        entries.add(new BarEntry(1f, new float[]{liabilities.floatValue(), netWorth.floatValue()}));

        BarDataSet dataSet = new BarDataSet(entries, "Financial Status");
        // Green for Assets, Red for Liabilities, Blue for Net Worth (Equity)
        dataSet.setColors(new int[]{
            Color.parseColor("#4CAF50"), // Color for Assets
            Color.parseColor("#F44336"), // Color for Liabilities (first stack element)
            Color.parseColor("#2196F3")  // Color for Net Worth (second stack element)
        });
        
        dataSet.setValueTextSize(10f);
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return formatCurrency(new BigDecimal(value));
            }
        });

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.7f);
        financialStatusChart.setData(data);
        financialStatusChart.invalidate();
    }

    private void updateTotalLiabilitiesEquity() {
        BigDecimal liab = mainViewModel.getBsTotalLiabilities().getValue() != null ? mainViewModel.getBsTotalLiabilities().getValue() : BigDecimal.ZERO;
        BigDecimal equity = mainViewModel.getBsTotalEquity().getValue() != null ? mainViewModel.getBsTotalEquity().getValue() : BigDecimal.ZERO;
        totalLiabilitiesEquityText.setText(formatCurrency(liab.add(equity)));
    }

    private void updatePieChart(PieChart chart, List<AccountWithBalance> list, String label) {
        List<PieEntry> entries = new ArrayList<>();
        if (list != null) {
            for (AccountWithBalance acc : list) {
                if (acc.balance.compareTo(BigDecimal.ZERO) != 0) {
                    entries.add(new PieEntry(acc.balance.abs().floatValue(), acc.account.getName()));
                }
            }
        }

        PieDataSet dataSet = new PieDataSet(entries, label);
        dataSet.setColors(getChartColors());
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(12f);

        PieData data = new PieData(dataSet);
        chart.setData(data);
        chart.setEntryLabelColor(Color.BLACK);
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.invalidate();
    }

    private void populateAccountList(LinearLayout container, List<AccountWithBalance> list) {
        container.removeAllViews();
        if (list == null) return;

        for (AccountWithBalance acc : list) {
            View itemView = getLayoutInflater().inflate(R.layout.item_balance_sheet_account, container, false);
            TextView nameText = itemView.findViewById(R.id.account_name);
            TextView balanceText = itemView.findViewById(R.id.account_balance);

            nameText.setText(acc.account.getName());
            balanceText.setText(formatCurrency(acc.balance));

            container.addView(itemView);
        }
    }

    private int[] getChartColors() {
        return new int[]{Color.parseColor("#4CAF50"), Color.parseColor("#F44336"), Color.parseColor("#2196F3"), Color.parseColor("#FF9800"), Color.parseColor("#9C27B0")};
    }

    private String formatCurrency(BigDecimal amount) {
        return String.format(Locale.getDefault(), "$%.2f", amount != null ? amount : BigDecimal.ZERO);
    }
}
