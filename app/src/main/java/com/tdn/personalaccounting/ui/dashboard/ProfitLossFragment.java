package com.tdn.personalaccounting.ui.dashboard;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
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
    private MaterialButtonToggleGroup periodTypeToggleGroup;
    private MaterialButtonToggleGroup periodToggleGroup;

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
        periodTypeToggleGroup = root.findViewById(R.id.pl_period_type_toggle_group);
        periodToggleGroup = root.findViewById(R.id.pl_period_toggle_group);

        MaterialButton customDateButton = root.findViewById(R.id.pl_custom_date_button);
        customDateButton.setOnClickListener(v -> showDateRangePicker());

        setupPieChart(incomePieChart);
        setupPieChart(expensesPieChart);
        setupPeriodTypeToggle();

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

    private void setupPeriodTypeToggle() {
        periodTypeToggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.pl_btn_weekly) {
                    populateWeeklyToggles();
                } else if (checkedId == R.id.pl_btn_monthly) {
                    populateMonthlyToggles();
                } else if (checkedId == R.id.pl_btn_yearly) {
                    populateYearlyToggles();
                } else if (checkedId == R.id.pl_btn_all_time) {
                    viewModel.selectPLPeriod("ALL_TIME");
                    periodToggleGroup.removeAllViews();
                }
            }
        });

        periodToggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                MaterialButton button = group.findViewById(checkedId);
                if (button != null) {
                    String tag = (String) button.getTag();
                    if (tag != null) {
                        viewModel.selectPLPeriod(tag);
                    }
                }
            }
        });
    }

    private void populateWeeklyToggles() {
        periodToggleGroup.removeAllViews();
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("MMM d", Locale.getDefault());
        for (int i = 0; i < 8; i++) {
            Calendar startOfWeek = (Calendar) cal.clone();
            startOfWeek.set(Calendar.DAY_OF_WEEK, startOfWeek.getFirstDayOfWeek());
            Calendar endOfWeek = (Calendar) startOfWeek.clone();
            endOfWeek.add(Calendar.DAY_OF_YEAR, 6);
            String label = i == 0 ? getString(R.string.this_week) : sdf.format(startOfWeek.getTime()) + " - " + sdf.format(endOfWeek.getTime());
            String tag = startOfWeek.getTimeInMillis() + "-" + endOfWeek.getTimeInMillis();
            addToggleButton(periodToggleGroup, label, tag, i == 0);
            cal.add(Calendar.WEEK_OF_YEAR, -1);
        }
    }

    private void populateMonthlyToggles() {
        periodToggleGroup.removeAllViews();
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        for (int i = 0; i < 12; i++) {
            String label = i == 0 ? getString(R.string.this_month) : sdf.format(cal.getTime());
            Calendar startOfMonth = (Calendar) cal.clone();
            startOfMonth.set(Calendar.DAY_OF_MONTH, 1);
            Calendar endOfMonth = (Calendar) cal.clone();
            endOfMonth.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
            String tag = startOfMonth.getTimeInMillis() + "-" + endOfMonth.getTimeInMillis();
            addToggleButton(periodToggleGroup, label, tag, i == 0);
            cal.add(Calendar.MONTH, -1);
        }
    }

    private void populateYearlyToggles() {
        periodToggleGroup.removeAllViews();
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
            String label = i == 0 ? getString(R.string.this_year) : String.valueOf(year);
            addToggleButton(periodToggleGroup, label, tag, i == 0);
            cal.add(Calendar.YEAR, -1);
        }
    }

    private void addToggleButton(MaterialButtonToggleGroup group, String label, Object tag, boolean checked) {
        MaterialButton button = new MaterialButton(requireContext(), null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        button.setId(View.generateViewId());
        button.setText(label);
        button.setTag(tag);
        button.setCheckable(true);
        button.setPadding(24, 0, 24, 0);
        button.setTextSize(12);
        group.addView(button);
        if (checked) {
            group.check(button.getId());
        }
    }

    private void showDateRangePicker() {
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_date_range_picker, null);
        DatePicker startDatePicker = dialogView.findViewById(R.id.start_date_picker);
        DatePicker endDatePicker = dialogView.findViewById(R.id.end_date_picker);

        new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setTitle(R.string.select_date_range)
                .setPositiveButton(R.string.ok, (dialog, which) -> {
                    Calendar start = Calendar.getInstance();
                    start.set(startDatePicker.getYear(), startDatePicker.getMonth(), startDatePicker.getDayOfMonth(), 0, 0, 0);
                    Calendar end = Calendar.getInstance();
                    end.set(endDatePicker.getYear(), endDatePicker.getMonth(), endDatePicker.getDayOfMonth(), 23, 59, 59);
                    String tag = start.getTimeInMillis() + "-" + end.getTimeInMillis();
                    
                    viewModel.selectPLPeriod(tag);
                    
                    SimpleDateFormat sdf = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());
                    String label = sdf.format(start.getTime()) + " - " + sdf.format(end.getTime());
                    periodToggleGroup.removeAllViews();
                    addToggleButton(periodToggleGroup, label, tag, true);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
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
        periodTypeToggleGroup.check(R.id.pl_btn_monthly);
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
