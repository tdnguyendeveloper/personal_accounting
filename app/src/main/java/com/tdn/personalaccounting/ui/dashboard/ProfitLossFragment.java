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
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.persistance.CategorySummary;
import com.tdn.personalaccounting.viewmodel.MainViewModel;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ProfitLossFragment extends Fragment {

    private MainViewModel viewModel;
    private TextView netIncomeTextView;
    private TextView totalIncomeTextView;
    private TextView totalExpensesTextView;
    private TextView netProfitTotalTextView;
    private LinearLayout incomeContainer;
    private LinearLayout expensesContainer;
    private PieChart incomePieChart;
    private PieChart expensesPieChart;
    private ChipGroup periodTypeChipGroup;
    private ChipGroup periodChipGroup;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_profit_loss, container, false);

        netIncomeTextView = root.findViewById(R.id.net_income_text_view);
        totalIncomeTextView = root.findViewById(R.id.total_income_text_view);
        totalExpensesTextView = root.findViewById(R.id.total_expenses_text_view);
        netProfitTotalTextView = root.findViewById(R.id.net_profit_total_text_view);
        incomeContainer = root.findViewById(R.id.income_container);
        expensesContainer = root.findViewById(R.id.expenses_container);
        incomePieChart = root.findViewById(R.id.income_pie_chart);
        expensesPieChart = root.findViewById(R.id.expenses_pie_chart);
        periodTypeChipGroup = root.findViewById(R.id.pl_period_type_chip_group);
        periodChipGroup = root.findViewById(R.id.pl_period_chip_group);

        setupPieChart(incomePieChart);
        setupPieChart(expensesPieChart);
        setupPeriodTypeChips();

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

    private void setupPeriodTypeChips() {
        periodTypeChipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.pl_chip_weekly) {
                populateWeeklyChips();
            } else if (checkedId == R.id.pl_chip_monthly) {
                populateMonthlyChips();
            } else if (checkedId == R.id.pl_chip_yearly) {
                populateYearlyChips();
            } else if (checkedId == R.id.pl_chip_all_time) {
                viewModel.selectPLPeriod("ALL_TIME");
                periodChipGroup.removeAllViews();
            }
        });
    }

    private void populateWeeklyChips() {
        periodChipGroup.removeAllViews();
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("MMM d", Locale.getDefault());
        for (int i = 0; i < 8; i++) {
            Calendar startOfWeek = (Calendar) cal.clone();
            startOfWeek.set(Calendar.DAY_OF_WEEK, startOfWeek.getFirstDayOfWeek());
            Calendar endOfWeek = (Calendar) startOfWeek.clone();
            endOfWeek.add(Calendar.DAY_OF_YEAR, 6);
            String label = i == 0 ? "This Week" : sdf.format(startOfWeek.getTime()) + " - " + sdf.format(endOfWeek.getTime());
            String tag = startOfWeek.getTimeInMillis() + "-" + endOfWeek.getTimeInMillis();
            addPeriodChip(label, tag, i == 0);
            cal.add(Calendar.WEEK_OF_YEAR, -1);
        }
    }

    private void populateMonthlyChips() {
        periodChipGroup.removeAllViews();
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        for (int i = 0; i < 12; i++) {
            String label = i == 0 ? "This Month" : sdf.format(cal.getTime());
            Calendar startOfMonth = (Calendar) cal.clone();
            startOfMonth.set(Calendar.DAY_OF_MONTH, 1);
            Calendar endOfMonth = (Calendar) cal.clone();
            endOfMonth.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
            String tag = startOfMonth.getTimeInMillis() + "-" + endOfMonth.getTimeInMillis();
            addPeriodChip(label, tag, i == 0);
            cal.add(Calendar.MONTH, -1);
        }
    }

    private void populateYearlyChips() {
        periodChipGroup.removeAllViews();
        Calendar cal = Calendar.getInstance();
        for (int i = 0; i < 5; i++) {
            int year = cal.get(Calendar.YEAR);
            Calendar startOfYear = (Calendar) cal.clone();
            startOfYear.set(Calendar.MONTH, Calendar.JANUARY);
            startOfYear.set(Calendar.DAY_OF_MONTH, 1);
            Calendar endOfYear = (Calendar) cal.clone();
            endOfYear.set(Calendar.MONTH, Calendar.DECEMBER);
            endOfYear.set(Calendar.DAY_OF_MONTH, 31);
            String tag = startOfYear.getTimeInMillis() + "-" + endOfYear.getTimeInMillis();
            addPeriodChip(String.valueOf(year), tag, i == 0);
            cal.add(Calendar.YEAR, -1);
        }
    }

    private void addPeriodChip(String label, String tag, boolean checked) {
        Chip chip = (Chip) getLayoutInflater().inflate(R.layout.layout_chip_choice, periodChipGroup, false);
        chip.setId(View.generateViewId());
        chip.setText(label);
        chip.setTag(tag);
        chip.setOnClickListener(v -> viewModel.selectPLPeriod(tag));
        periodChipGroup.addView(chip);
        if (checked) {
            chip.setChecked(true);
            viewModel.selectPLPeriod(tag);
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        viewModel.getPlIncome().observe(getViewLifecycleOwner(), income -> {
            totalIncomeTextView.setText(String.format(Locale.getDefault(), "$%.2f", income != null ? income : 0.0));
            updateNetProfit();
        });

        viewModel.getPlExpenses().observe(getViewLifecycleOwner(), expenses -> {
            totalExpensesTextView.setText(String.format(Locale.getDefault(), "$%.2f", expenses != null ? expenses : 0.0));
            updateNetProfit();
        });

        viewModel.getPlIncomeAccounts().observe(getViewLifecycleOwner(), accounts -> {
            incomeContainer.removeAllViews();
            updatePieChart(incomePieChart, "Income", accounts);
            for (CategorySummary summary : accounts) {
                incomeContainer.addView(createAccountBalanceView(summary.getCategoryName(), BigDecimal.valueOf(summary.getTotalAmount())));
            }
        });

        viewModel.getPlExpenseAccounts().observe(getViewLifecycleOwner(), accounts -> {
            expensesContainer.removeAllViews();
            updatePieChart(expensesPieChart, "Expenses", accounts);
            for (CategorySummary summary : accounts) {
                expensesContainer.addView(createAccountBalanceView(summary.getCategoryName(), BigDecimal.valueOf(summary.getTotalAmount())));
            }
        });

        // Initialize with Monthly
        periodTypeChipGroup.check(R.id.pl_chip_monthly);
    }

    private void updatePieChart(PieChart pieChart, String label, List<CategorySummary> accounts) {
        List<PieEntry> entries = new ArrayList<>();
        for (CategorySummary summary : accounts) {
            float balance = (float) Math.abs(summary.getTotalAmount());
            if (balance > 0) {
                entries.add(new PieEntry(balance, summary.getCategoryName()));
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
        balanceTextView.setText(String.format(Locale.getDefault(), "$%.2f", balance));
        layout.addView(balanceTextView);
        return layout;
    }

    private void updateNetProfit() {
        BigDecimal income = viewModel.getPlIncome().getValue();
        BigDecimal expenses = viewModel.getPlExpenses().getValue();
        if (income != null && expenses != null) {
            BigDecimal netProfit = income.subtract(expenses);
            netIncomeTextView.setText(String.format(Locale.getDefault(), "$%.2f", netProfit));
            netProfitTotalTextView.setText(String.format(Locale.getDefault(), "$%.2f", netProfit));
        }
    }
}
