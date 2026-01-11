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

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.persistance.CategorySummary;
import com.tdn.personalaccounting.ui.util.PeriodFilterHelper;
import com.tdn.personalaccounting.viewmodel.MainViewModel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProfitLossFragment extends Fragment {

    private MainViewModel viewModel;
    private PeriodFilterHelper periodFilterHelper;
    private TextView netIncomeTextView;
    private TextView totalIncomeTextView;
    private TextView totalExpensesTextView;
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

        netIncomeTextView = root.findViewById(R.id.net_income_text_view);
        totalIncomeTextView = root.findViewById(R.id.total_income_text_view);
        totalExpensesTextView = root.findViewById(R.id.total_expenses_text_view);
        totalIncomeDetailTextView = root.findViewById(R.id.total_income_detail_text_view);
        totalExpensesDetailTextView = root.findViewById(R.id.total_expenses_detail_text_view);
        netProfitTotalTextView = root.findViewById(R.id.net_profit_total_text_view);
        incomeContainer = root.findViewById(R.id.income_container);
        expensesContainer = root.findViewById(R.id.expenses_container);
        incomePieChart = root.findViewById(R.id.income_pie_chart);
        expensesPieChart = root.findViewById(R.id.expenses_pie_chart);

        MaterialButtonToggleGroup periodTypeToggleGroup = root.findViewById(R.id.period_type_toggle_group);
        MaterialButtonToggleGroup periodToggleGroup = root.findViewById(R.id.period_toggle_group);
        View customDateButton = root.findViewById(R.id.custom_date_button);
        if (customDateButton != null) {
            customDateButton.setVisibility(View.GONE);
        }

        periodFilterHelper = new PeriodFilterHelper(requireContext(),
                periodTypeToggleGroup, periodToggleGroup,
                R.id.btn_weekly, R.id.btn_monthly, R.id.btn_quarterly, R.id.btn_yearly, R.id.btn_all_time, View.NO_ID,
                tag -> viewModel.selectPLPeriod(tag));

        setupPieChart(incomePieChart);
        setupPieChart(expensesPieChart);

        return root;
    }

    private void setupPieChart(PieChart pieChart) {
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
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        viewModel.getPlIncome().observe(getViewLifecycleOwner(), income -> {
            String formatted = formatCurrency(income);
            totalIncomeTextView.setText(formatted);
            if (totalIncomeDetailTextView != null) {
                totalIncomeDetailTextView.setText(formatted);
            }
            updateNetProfit();
        });

        viewModel.getPlExpenses().observe(getViewLifecycleOwner(), expenses -> {
            String formatted = formatCurrency(expenses);
            totalExpensesTextView.setText(formatted);
            if (totalExpensesDetailTextView != null) {
                totalExpensesDetailTextView.setText(formatted);
            }
            updateNetProfit();
        });

        viewModel.getPlIncomeAccounts().observe(getViewLifecycleOwner(), accounts -> {
            incomeContainer.removeAllViews();
            updatePieChart(incomePieChart, getString(R.string.tab_income), accounts);
            if (accounts != null) {
                for (CategorySummary summary : accounts) {
                    incomeContainer.addView(createAccountBalanceView(summary.getCategoryName(), BigDecimal.valueOf(summary.getTotalAmount())));
                }
            }
        });

        viewModel.getPlExpenseAccounts().observe(getViewLifecycleOwner(), accounts -> {
            expensesContainer.removeAllViews();
            updatePieChart(expensesPieChart, getString(R.string.tab_expenses), accounts);
            if (accounts != null) {
                for (CategorySummary summary : accounts) {
                    expensesContainer.addView(createAccountBalanceView(summary.getCategoryName(), BigDecimal.valueOf(summary.getTotalAmount())));
                }
            }
        });

        // Initialize with Monthly
        View monthlyBtn = view.findViewById(R.id.btn_monthly);
        if (monthlyBtn != null) {
            ((MaterialButtonToggleGroup)monthlyBtn.getParent()).check(R.id.btn_monthly);
        }
    }

    private String formatCurrency(BigDecimal amount) {
        return String.format(Locale.getDefault(), "$%.2f", amount != null ? amount : 0.0);
    }

    private void updatePieChart(PieChart pieChart, String label, List<CategorySummary> accounts) {
        List<PieEntry> entries = new ArrayList<>();
        if (accounts != null) {
            for (CategorySummary summary : accounts) {
                float balance = (float) Math.abs(summary.getTotalAmount());
                if (balance > 0) {
                    entries.add(new PieEntry(balance, summary.getCategoryName()));
                }
            }
        }

        if (entries.isEmpty()) {
            pieChart.clear();
            return;
        }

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

        PieData data = new PieData(dataSet);
        data.setValueFormatter(new PercentFormatter(pieChart));
        data.setValueTextSize(11f);
        data.setValueTextColor(Color.BLACK);
        pieChart.setData(data);
        pieChart.invalidate();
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

    private void updateNetProfit() {
        BigDecimal income = viewModel.getPlIncome().getValue();
        BigDecimal expenses = viewModel.getPlExpenses().getValue();
        
        BigDecimal safeIncome = income != null ? income : BigDecimal.ZERO;
        BigDecimal safeExpenses = expenses != null ? expenses : BigDecimal.ZERO;
        
        BigDecimal netProfit = safeIncome.subtract(safeExpenses);
        String formatted = formatCurrency(netProfit);
        netIncomeTextView.setText(formatted);
        netProfitTotalTextView.setText(formatted);
    }
}
