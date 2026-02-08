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
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.CategorySummary;
import com.tdn.personalaccounting.viewmodel.MainViewModel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProfitLossFragment extends Fragment {

    private MainViewModel viewModel;
    private HorizontalBarChart performanceChart;
    private TextView totalIncomeDetailTextView;
    private TextView totalExpensesDetailTextView;
    private TextView netProfitTotalTextView;
    private LinearLayout incomeContainer;
    private LinearLayout expensesContainer;
    private PieChart incomePieChart;
    private PieChart expensesPieChart;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_profit_loss, container, false);
        
        performanceChart = root.findViewById(R.id.performance_chart);
        totalIncomeDetailTextView = root.findViewById(R.id.total_income_detail_text_view);
        totalExpensesDetailTextView = root.findViewById(R.id.total_expenses_detail_text_view);
        netProfitTotalTextView = root.findViewById(R.id.net_profit_total_text_view);
        incomeContainer = root.findViewById(R.id.income_container);
        expensesContainer = root.findViewById(R.id.expenses_container);
        incomePieChart = root.findViewById(R.id.income_pie_chart);
        expensesPieChart = root.findViewById(R.id.expenses_pie_chart);

        setupPerformanceChart();
        setupPieChart(incomePieChart);
        setupPieChart(expensesPieChart);

        return root;
    }

    private void setupPerformanceChart() {
        int textColor = ContextCompat.getColor(requireContext(), R.color.chart_text_color);

        performanceChart.setDrawBarShadow(false);
        performanceChart.setDrawValueAboveBar(true);
        performanceChart.getDescription().setEnabled(false);
        performanceChart.setPinchZoom(false);
        performanceChart.setDrawGridBackground(false);

        XAxis xAxis = performanceChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(2);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(new String[]{getString(R.string.income_label), getString(R.string.expenses_label)}));
        xAxis.setTextColor(textColor);

        performanceChart.getAxisLeft().setEnabled(false);
        performanceChart.getAxisRight().setDrawGridLines(false);
        performanceChart.getAxisRight().setTextColor(textColor);
        performanceChart.getLegend().setEnabled(false);
        performanceChart.getLegend().setTextColor(textColor);
    }

    private void setupPieChart(PieChart pieChart) {
        int textColor = ContextCompat.getColor(requireContext(), R.color.chart_text_color);

        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setExtraOffsets(5, 10, 5, 5);
        pieChart.setDragDecelerationFrictionCoef(0.95f);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.TRANSPARENT);
        pieChart.setTransparentCircleColor(Color.WHITE);
        pieChart.setTransparentCircleAlpha(110);
        pieChart.setHoleRadius(58f);
        pieChart.setTransparentCircleRadius(61f);
        pieChart.setDrawCenterText(true);
        pieChart.setRotationAngle(0);
        pieChart.setRotationEnabled(true);
        pieChart.setHighlightPerTapEnabled(true);
        pieChart.setDrawEntryLabels(false);

        Legend l = pieChart.getLegend();
        l.setVerticalAlignment(Legend.LegendVerticalAlignment.TOP);
        l.setHorizontalAlignment(Legend.LegendHorizontalAlignment.RIGHT);
        l.setOrientation(Legend.LegendOrientation.VERTICAL);
        l.setDrawInside(false);
        l.setEnabled(true);
        l.setTextColor(textColor);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        viewModel.getPlIncome().observe(getViewLifecycleOwner(), income -> {
            updatePerformanceChart();
            if (totalIncomeDetailTextView != null) {
                totalIncomeDetailTextView.setText(formatCurrency(income));
            }
        });

        viewModel.getPlExpenses().observe(getViewLifecycleOwner(), expenses -> {
            updatePerformanceChart();
            if (totalExpensesDetailTextView != null) {
                totalExpensesDetailTextView.setText(formatCurrency(expenses));
            }
        });

        viewModel.getPlIncomeAccounts().observe(getViewLifecycleOwner(), accounts -> {
            incomeContainer.removeAllViews();
            updatePieChart(incomePieChart, getString(R.string.tab_income), accounts);
            if (accounts != null) {
                for (CategorySummary summary : accounts) {
                    incomeContainer.addView(createAccountBalanceView(summary.getCategoryName(), summary.getTotalAmount()));
                }
            }
        });

        viewModel.getPlExpenseAccounts().observe(getViewLifecycleOwner(), accounts -> {
            expensesContainer.removeAllViews();
            updatePieChart(expensesPieChart, getString(R.string.tab_expenses), accounts);
            if (accounts != null) {
                for (CategorySummary summary : accounts) {
                    expensesContainer.addView(createAccountBalanceView(summary.getCategoryName(), summary.getTotalAmount()));
                }
            }
        });
    }

    private void updatePerformanceChart() {
        BigDecimal income = viewModel.getPlIncome().getValue() != null ? viewModel.getPlIncome().getValue() : BigDecimal.ZERO;
        BigDecimal expenses = viewModel.getPlExpenses().getValue() != null ? viewModel.getPlExpenses().getValue() : BigDecimal.ZERO;
        BigDecimal netProfit = income.subtract(expenses);

        // Update detail net profit text
        if (netProfitTotalTextView != null) {
            netProfitTotalTextView.setText(formatCurrency(netProfit));
        }

        List<BarEntry> entries = new ArrayList<>();
        // Bar 0: Total Income
        entries.add(new BarEntry(0f, income.floatValue()));
        
        // Bar 1: Stacked Expenses + Net Profit (if positive)
        if (netProfit.compareTo(BigDecimal.ZERO) >= 0) {
            entries.add(new BarEntry(1f, new float[]{expenses.floatValue(), netProfit.floatValue()}));
        } else {
            // If net profit is negative, just show expenses
            entries.add(new BarEntry(1f, expenses.floatValue()));
        }

        BarDataSet dataSet = new BarDataSet(entries, getString(R.string.performance_summary));
        dataSet.setColors(new int[]{
            ContextCompat.getColor(requireContext(), R.color.color_income),
            ContextCompat.getColor(requireContext(), R.color.color_expenses),
            ContextCompat.getColor(requireContext(), R.color.color_net_profit)
        });

        int textColor = ContextCompat.getColor(requireContext(), R.color.chart_text_color);
        dataSet.setValueTextColor(textColor);
        dataSet.setValueTextSize(10f);
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return formatCurrency(new BigDecimal(value));
            }
        });

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.7f);
        performanceChart.setData(data);
        performanceChart.invalidate();
    }

    private String formatCurrency(BigDecimal amount) {
        return String.format(Locale.getDefault(), getString(R.string.currency_format), amount != null ? amount.doubleValue() : 0.0);
    }

    private void updatePieChart(PieChart pieChart, String label, List<CategorySummary> accounts) {
        List<PieEntry> entries = new ArrayList<>();
        if (accounts != null) {
            for (CategorySummary summary : accounts) {
                float balance = summary.getTotalAmount().abs().floatValue();
                if (balance > 0) {
                    entries.add(new PieEntry(balance, summary.getCategoryName()));
                }
            }
        }

        if (entries.isEmpty()) {
            pieChart.clear();
            return;
        }

        int textColor = ContextCompat.getColor(requireContext(), R.color.chart_text_color);

        PieDataSet dataSet = createPieDataSet(entries, label);
        PieData data = new PieData(dataSet);
        data.setValueFormatter(new PercentFormatter(pieChart));
        data.setValueTextSize(11f);
        data.setValueTextColor(textColor);
        pieChart.setData(data);
        pieChart.setEntryLabelColor(textColor);
        pieChart.getLegend().setTextColor(textColor);
        pieChart.invalidate();
    }

    private PieDataSet createPieDataSet(List<PieEntry> entries, String label) {
        PieDataSet dataSet = new PieDataSet(entries, label);
        dataSet.setSliceSpace(3f);
        dataSet.setSelectionShift(5f);

        ArrayList<Integer> colors = new ArrayList<>();
        for (int c : ColorTemplate.VORDIPLOM_COLORS) colors.add(c);
        for (int c : ColorTemplate.JOYFUL_COLORS) colors.add(c);
        for (int c : ColorTemplate.COLORFUL_COLORS) colors.add(c);
        for (int c : ColorTemplate.LIBERTY_COLORS) colors.add(c);
        for (int c : ColorTemplate.PASTEL_COLORS) colors.add(c);
        colors.add(ColorTemplate.getHoloBlue());
        dataSet.setColors(colors);
        return dataSet;
    }

    private View createAccountBalanceView(String name, BigDecimal balance) {
        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.HORIZONTAL);
        TextView nameTextView = new TextView(getContext());
        nameTextView.setText(name);
        nameTextView.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        layout.addView(nameTextView);
        TextView balanceTextView = new TextView(getContext());
        balanceTextView.setText(formatCurrency(balance));
        layout.addView(balanceTextView);
        return layout;
    }
}
