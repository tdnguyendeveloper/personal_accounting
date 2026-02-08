package com.tdn.personalaccounting.ui.analysis;

import android.graphics.Color;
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
import com.tdn.personalaccounting.adapter.CategorySummaryAdapter;
import com.tdn.personalaccounting.model.CategorySummary;
import com.tdn.personalaccounting.ui.DateRangePickerDialog;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;
import com.tdn.personalaccounting.viewmodel.MainViewModel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AnalysisFragment extends Fragment {

    private MainViewModel mainViewModel;
    private JournalViewModel journalViewModel;

    private PieChart incomePieChart, expensePieChart;
    private HorizontalBarChart netIncomeSummaryChart;
    private CategorySummaryAdapter incomeAdapter, expenseAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_analysis, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mainViewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        journalViewModel = new ViewModelProvider(requireActivity()).get(JournalViewModel.class);

        setupViews(view);
        setupObservers();
    }

    private void setupViews(View view) {
        incomePieChart = view.findViewById(R.id.income_pie_chart);
        expensePieChart = view.findViewById(R.id.expense_pie_chart);
        netIncomeSummaryChart = view.findViewById(R.id.net_income_summary_chart);
        
        RecyclerView incomeCategoryList = view.findViewById(R.id.income_category_list);
        RecyclerView expenseCategoryList = view.findViewById(R.id.expense_category_list);

        incomeCategoryList.setLayoutManager(new LinearLayoutManager(requireContext()));
        expenseCategoryList.setLayoutManager(new LinearLayoutManager(requireContext()));
        incomeAdapter = new CategorySummaryAdapter(new ArrayList<>());
        expenseAdapter = new CategorySummaryAdapter(new ArrayList<>());
        incomeCategoryList.setAdapter(incomeAdapter);
        expenseCategoryList.setAdapter(expenseAdapter);

        setupSummaryChart();
    }

    private void setupSummaryChart() {
        netIncomeSummaryChart.setDrawBarShadow(false);
        netIncomeSummaryChart.setDrawValueAboveBar(true);
        netIncomeSummaryChart.getDescription().setEnabled(false);
        netIncomeSummaryChart.setPinchZoom(false);
        netIncomeSummaryChart.setDrawGridBackground(false);

        XAxis xAxis = netIncomeSummaryChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(2);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(new String[]{"Income", "Exp. & Net"}));

        netIncomeSummaryChart.getAxisLeft().setEnabled(false);
        netIncomeSummaryChart.getAxisRight().setDrawGridLines(false);
        netIncomeSummaryChart.getLegend().setEnabled(false);
    }

    private void setupObservers() {
        mainViewModel.getPlIncome().observe(getViewLifecycleOwner(), total -> updateNetIncomeSummaryChart());
        mainViewModel.getPlExpenses().observe(getViewLifecycleOwner(), total -> updateNetIncomeSummaryChart());
        
        mainViewModel.getPlIncomeAccounts().observe(getViewLifecycleOwner(), this::updateIncomeData);
        mainViewModel.getPlExpenseAccounts().observe(getViewLifecycleOwner(), this::updateExpenseData);

        journalViewModel.getSelectedPeriod().observe(getViewLifecycleOwner(), period -> {
            mainViewModel.selectPLPeriod(period);
        });

        journalViewModel.getShowDateRangePicker().observe(getViewLifecycleOwner(), unused -> {
            DateRangePickerDialog.show(requireContext(), (startMillis, endMillis) -> {
                journalViewModel.setCustomDateRange(startMillis, endMillis);
            });
        });
    }

    private void updateNetIncomeSummaryChart() {
        BigDecimal income = mainViewModel.getPlIncome().getValue() != null ? mainViewModel.getPlIncome().getValue() : BigDecimal.ZERO;
        BigDecimal expenses = mainViewModel.getPlExpenses().getValue() != null ? mainViewModel.getPlExpenses().getValue() : BigDecimal.ZERO;
        BigDecimal netIncome = income.subtract(expenses);

        List<BarEntry> entries = new ArrayList<>();
        // Bar 0: Total Income
        entries.add(new BarEntry(0f, income.floatValue()));
        
        // Bar 1: Stacked Expenses + Net Income (if positive)
        if (netIncome.compareTo(BigDecimal.ZERO) >= 0) {
            entries.add(new BarEntry(1f, new float[]{expenses.floatValue(), netIncome.floatValue()}));
        } else {
            // If negative net income, just show expenses (which will be larger than income)
            entries.add(new BarEntry(1f, expenses.floatValue()));
        }

        BarDataSet dataSet = new BarDataSet(entries, "Net Income Summary");
        dataSet.setColors(new int[]{
            Color.parseColor("#4CAF50"), // Green for Income
            Color.parseColor("#F44336"), // Red for Expenses
            Color.parseColor("#2196F3")  // Blue for Net Income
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
        netIncomeSummaryChart.setData(data);
        netIncomeSummaryChart.invalidate();
    }

    private void updateIncomeData(List<CategorySummary> summaries) {
        incomeAdapter.updateData(summaries);
        updatePieChart(incomePieChart, summaries, "Income");
    }

    private void updateExpenseData(List<CategorySummary> summaries) {
        expenseAdapter.updateData(summaries);
        updatePieChart(expensePieChart, summaries, "Expenses");
    }

    private void updatePieChart(PieChart chart, List<CategorySummary> summaries, String label) {
        List<PieEntry> entries = new ArrayList<>();
        if (summaries != null) {
            for (CategorySummary summary : summaries) {
                if (summary.getTotalAmount().compareTo(BigDecimal.ZERO) != 0) {
                    entries.add(new PieEntry(summary.getTotalAmount().abs().floatValue(), summary.getCategoryName()));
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

    private int[] getChartColors() {
        return new int[]{Color.parseColor("#4CAF50"), Color.parseColor("#F44336"), Color.parseColor("#2196F3"), Color.parseColor("#FF9800"), Color.parseColor("#9C27B0")};
    }

    private String formatCurrency(BigDecimal amount) {
        return String.format(Locale.getDefault(), "$%.2f", amount != null ? amount : BigDecimal.ZERO);
    }
}
