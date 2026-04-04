package com.tdn.personalaccounting.ui.analysis;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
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

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.google.android.material.card.MaterialCardView;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.CategorySummary;
import com.tdn.personalaccounting.ui.DateRangePickerDialog;
import com.tdn.personalaccounting.util.DateRangeUtil;
import com.tdn.personalaccounting.util.IconUtils;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;
import com.tdn.personalaccounting.viewmodel.ProfitLossViewModel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProfitLossFragment extends Fragment {

    private ProfitLossViewModel viewModel;
    private JournalViewModel journalViewModel;
    private PieChart incomePieChart, expensesPieChart;
    private TextView totalNetIncomeValue, savingsRatioValue, savingsRatioDescription, selectedPeriodText;
    private LinearLayout incomeLegend, expensesLegend, detailsContainer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profit_loss, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(ProfitLossViewModel.class);
        journalViewModel = new ViewModelProvider(requireActivity()).get(JournalViewModel.class);

        initViews(view);
        setupCharts();
        setupObservers();
    }

    private void initViews(View view) {
        totalNetIncomeValue = view.findViewById(R.id.total_net_income_value);
        incomePieChart = view.findViewById(R.id.income_pie_chart);
        incomeLegend = view.findViewById(R.id.income_legend);
        expensesPieChart = view.findViewById(R.id.expenses_pie_chart);
        expensesLegend = view.findViewById(R.id.expenses_legend);

        savingsRatioValue = view.findViewById(R.id.savings_ratio_value);
        savingsRatioDescription = view.findViewById(R.id.savings_ratio_description);

        detailsContainer = view.findViewById(R.id.pl_details_container);
        
        selectedPeriodText = view.findViewById(R.id.selected_period_text);
        View periodSelectorCard = view.findViewById(R.id.period_selector_card);
        periodSelectorCard.setOnClickListener(v -> DateRangePickerDialog.show(requireContext(), false, (start, end) -> {
            journalViewModel.setCustomDateRange(start, end);
        }));
    }

    private void setupCharts() {
        configureDonutChart(incomePieChart);
        configureDonutChart(expensesPieChart);
    }

    private void configureDonutChart(PieChart chart) {
        chart.setUsePercentValues(true);
        chart.getDescription().setEnabled(false);
        chart.setExtraOffsets(5, 5, 5, 5);
        chart.setDragDecelerationFrictionCoef(0.95f);
        
        chart.setDrawHoleEnabled(true);
        chart.setHoleColor(Color.TRANSPARENT);
        chart.setTransparentCircleAlpha(0);
        chart.setHoleRadius(75f);
        
        chart.setDrawCenterText(true);
        chart.setRotationAngle(0);
        chart.setRotationEnabled(true);
        chart.setHighlightPerTapEnabled(true);
        chart.getLegend().setEnabled(false);
        chart.setEntryLabelColor(Color.TRANSPARENT);
    }

    private void setupObservers() {
        viewModel.getProfitLossData().observe(getViewLifecycleOwner(), data -> {
            if (data != null) {
                totalNetIncomeValue.setText(formatLargeCurrency(data.netProfit));
                
                if (data.income.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal ratio = data.netProfit.multiply(new BigDecimal(100)).divide(data.income, 1, RoundingMode.HALF_UP);
                    savingsRatioValue.setText(String.format(Locale.getDefault(), "%.1f%%", ratio.floatValue()));
                    savingsRatioDescription.setText("Your savings ratio is " + (ratio.floatValue() > 20 ? "healthy." : "lower than average."));
                }
                
                refreshDetailedBreakdown();
            }
        });

        viewModel.getIncomeLedgers().observe(getViewLifecycleOwner(), ledgers -> {
            updateAllocationSection(incomePieChart, incomeLegend, ledgers, true);
            refreshDetailedBreakdown();
        });

        viewModel.getExpenseLedgers().observe(getViewLifecycleOwner(), ledgers -> {
            updateAllocationSection(expensesPieChart, expensesLegend, ledgers, false);
            refreshDetailedBreakdown();
        });

        journalViewModel.getSelectedPeriod().observe(getViewLifecycleOwner(), period -> {
            if (selectedPeriodText != null) {
                selectedPeriodText.setText(DateRangeUtil.getFormattedPeriod(requireContext(), period));
            }
            viewModel.selectPeriod(period, null);
        });
    }

    private void refreshDetailedBreakdown() {
        ProfitLossViewModel.ProfitLossData data = viewModel.getProfitLossData().getValue();
        if (data == null || detailsContainer == null) return;

        detailsContainer.removeAllViews();
        
        // Income Section
        addBreakdownCategory(getString(R.string.incomes), "Primary Revenue Sources", 
            data.income, viewModel.getIncomeLedgers().getValue(), R.drawable.ic_trending_up, R.color.primary, R.color.primary_fixed);
        
        // Expense Section - Following DESIGN.md with tertiary color
        addBreakdownCategory(getString(R.string.expenses_label), "Operational Spend", 
            data.expenses, viewModel.getExpenseLedgers().getValue(), R.drawable.ic_trending_down, R.color.tertiary, R.color.tertiary_fixed);

        // Net Income Completion Card
        addNetIncomeSummaryCard(data.netProfit);
    }

    private void addNetIncomeSummaryCard(BigDecimal netProfit) {
        View cardView = getLayoutInflater().inflate(R.layout.item_analysis_breakdown_group, detailsContainer, false);
        
        ((TextView) cardView.findViewById(R.id.group_title)).setText(R.string.net_income);
        ((TextView) cardView.findViewById(R.id.group_subtitle)).setText("Net Result for Period");
        ((TextView) cardView.findViewById(R.id.group_total)).setText(formatCurrency(netProfit));
        
        ImageView icon = cardView.findViewById(R.id.group_icon);
        boolean isPositive = netProfit.compareTo(BigDecimal.ZERO) >= 0;
        icon.setImageResource(isPositive ? R.drawable.ic_trending_up : R.drawable.ic_trending_down);
        
        int color = ContextCompat.getColor(requireContext(), isPositive ? R.color.primary : R.color.tertiary);
        int bgColor = ContextCompat.getColor(requireContext(), isPositive ? R.color.primary_fixed : R.color.tertiary_fixed);
        
        icon.setColorFilter(color);
        ((MaterialCardView) cardView.findViewById(R.id.icon_container)).setCardBackgroundColor(bgColor);
        
        // Net Income doesn't have children list
        cardView.findViewById(R.id.expand_icon).setVisibility(View.GONE);
        
        // Style total specifically for the completion card
        TextView totalText = cardView.findViewById(R.id.group_total);
        totalText.setTextColor(color);
        totalText.setTextSize(18);

        detailsContainer.addView(cardView);
    }

    private void updateAllocationSection(PieChart chart, LinearLayout legend, List<CategorySummary> list, boolean isIncome) {
        List<PieEntry> entries = new ArrayList<>();
        legend.removeAllViews();
        
        BigDecimal total = BigDecimal.ZERO;
        if (list != null) {
            for (CategorySummary summary : list) total = total.add(summary.getTotalAmount().abs());
        }

        if (list != null && total.compareTo(BigDecimal.ZERO) > 0) {
            int[] colors = isIncome ? getIncomeColors() : getExpenseColors();
            int colorIndex = 0;

            for (CategorySummary summary : list) {
                float val = summary.getTotalAmount().abs().floatValue();
                if (val > 0) {
                    entries.add(new PieEntry(val, summary.getCategoryName()));
                    
                    float pct = (val / total.floatValue()) * 100;
                    addLegendItem(legend, summary.getCategoryName(), String.format(Locale.getDefault(), "%.0f%%", pct), colors[colorIndex % colors.length]);
                    colorIndex++;
                }
            }

            PieDataSet dataSet = new PieDataSet(entries, "");
            dataSet.setSliceSpace(4f);
            dataSet.setColors(colors);
            dataSet.setDrawValues(false);

            PieData data = new PieData(dataSet);
            chart.setData(data);
            chart.setCenterText(generateCenterSpannable(total));
            chart.invalidate();
        }
    }

    private SpannableString generateCenterSpannable(BigDecimal total) {
        String s = "TOTAL\n" + formatCompactCurrency(total);
        SpannableString res = new SpannableString(s);
        int textColor = ContextCompat.getColor(requireContext(), R.color.on_surface);
        int labelColor = ContextCompat.getColor(requireContext(), R.color.text_gray);
        
        res.setSpan(new ForegroundColorSpan(labelColor), 0, 5, 0);
        res.setSpan(new RelativeSizeSpan(0.7f), 0, 5, 0);
        res.setSpan(new ForegroundColorSpan(textColor), 6, s.length(), 0);
        res.setSpan(new StyleSpan(Typeface.BOLD), 6, s.length(), 0);
        return res;
    }

    private void addLegendItem(LinearLayout container, String name, String percent, int color) {
        View item = getLayoutInflater().inflate(R.layout.item_analysis_legend, container, false);
        item.findViewById(R.id.legend_dot).setBackgroundTintList(ColorStateList.valueOf(color));
        ((TextView) item.findViewById(R.id.legend_name)).setText(name);
        ((TextView) item.findViewById(R.id.legend_percent)).setText(percent);
        container.addView(item);
    }

    private void addBreakdownCategory(String title, String subtitle, BigDecimal amount, List<CategorySummary> ledgers, int iconRes, int colorRes, int bgColorRes) {
        View cardView = getLayoutInflater().inflate(R.layout.item_analysis_breakdown_group, detailsContainer, false);
        
        ((TextView) cardView.findViewById(R.id.group_title)).setText(title);
        ((TextView) cardView.findViewById(R.id.group_subtitle)).setText(subtitle);
        ((TextView) cardView.findViewById(R.id.group_total)).setText(formatCurrency(amount));
        
        ImageView icon = cardView.findViewById(R.id.group_icon);
        icon.setImageResource(iconRes);
        icon.setColorFilter(ContextCompat.getColor(requireContext(), colorRes));
        
        ((MaterialCardView) cardView.findViewById(R.id.icon_container)).setCardBackgroundColor(
                ContextCompat.getColor(requireContext(), bgColorRes));

        LinearLayout childrenContainer = cardView.findViewById(R.id.child_items_container);
        ImageView expandIcon = cardView.findViewById(R.id.expand_icon);

        if (ledgers != null && !ledgers.isEmpty()) {
            int semanticColor = ContextCompat.getColor(requireContext(), colorRes);
            for (CategorySummary summary : ledgers) {
                View item = getLayoutInflater().inflate(R.layout.item_balance_sheet_ledger, childrenContainer, false);
                ((TextView) item.findViewById(R.id.ledger_name)).setText(summary.getCategoryName());
                ((TextView) item.findViewById(R.id.ledger_balance)).setText(formatCurrency(summary.getTotalAmount()));
                
                ImageView ledgerIcon = item.findViewById(R.id.ledger_icon);
                if (ledgerIcon != null) {
                    ledgerIcon.setImageDrawable(IconUtils.getLedgerIcon(requireContext(), summary.getSvgPathData(), summary.getIconResId(), semanticColor));
                }

                childrenContainer.addView(item);
            }
            cardView.findViewById(R.id.group_header).setOnClickListener(v -> {
                boolean isExpanded = childrenContainer.getVisibility() == View.VISIBLE;
                childrenContainer.setVisibility(isExpanded ? View.GONE : View.VISIBLE);
                expandIcon.animate().rotation(isExpanded ? 0 : 180).start();
            });
        } else {
            expandIcon.setVisibility(View.GONE);
        }

        detailsContainer.addView(cardView);
    }

    private int[] getIncomeColors() {
        return new int[]{
            Color.parseColor("#006b47"), // Emerald
            Color.parseColor("#4edea3"), // Dark optimized emerald
            Color.parseColor("#00875a"), // Emerald variant
            Color.parseColor("#99c4b5")  // Sage
        };
    }

    private int[] getExpenseColors() {
        return new int[]{
            Color.parseColor("#ba5855"), // Ruby
            Color.parseColor("#ffb4ab"), // Dark optimized ruby
            Color.parseColor("#9b403e"), // Deep ruby
            Color.parseColor("#f9dedc")
        };
    }

    private String formatLargeCurrency(BigDecimal amount) {
        if (amount == null) return "$0.00";
        return String.format(Locale.getDefault(), "$%,.2f", amount.abs());
    }

    private String formatCompactCurrency(BigDecimal amount) {
        if (amount == null) return "$0";
        if (amount.abs().compareTo(new BigDecimal(1000000)) >= 0) {
            return String.format(Locale.getDefault(), "$%.1fM", amount.abs().divide(new BigDecimal(1000000), 1, RoundingMode.HALF_UP));
        } else if (amount.abs().compareTo(new BigDecimal(1000)) >= 0) {
            return String.format(Locale.getDefault(), "$%.0fK", amount.abs().divide(new BigDecimal(1000), 0, RoundingMode.HALF_UP));
        }
        return String.format(Locale.getDefault(), "$%.0f", amount.abs());
    }

    private String formatCurrency(BigDecimal amount) {
        if (amount == null) return "$0.00";
        return String.format(Locale.getDefault(), "$%,.2f", amount.abs());
    }
}
