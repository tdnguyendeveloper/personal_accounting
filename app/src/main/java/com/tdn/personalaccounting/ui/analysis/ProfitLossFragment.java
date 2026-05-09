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
import com.tdn.personalaccounting.model.ProfitLossData;
import com.tdn.personalaccounting.model.ReportingContext;
import com.tdn.personalaccounting.ui.DateRangePickerDialog;
import com.tdn.personalaccounting.util.ChartColorUtils;
import com.tdn.personalaccounting.util.CurrencyUtils;
import com.tdn.personalaccounting.util.DateRangeUtil;
import com.tdn.personalaccounting.util.IconUtils;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;
import com.tdn.personalaccounting.viewmodel.ProfitLossViewModel;
import com.tdn.personalaccounting.viewmodel.SettingsViewModel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProfitLossFragment extends Fragment {

    private ProfitLossViewModel viewModel;
    private JournalViewModel journalViewModel;
    private SettingsViewModel settingsViewModel;
    private PieChart incomePieChart, expensesPieChart;
    private TextView totalNetIncomeValue, savingsRatioValue, savingsRatioDescription, selectedPeriodText, comparisonPeriodText, netIncomeTrendText, savingsRatioLabel;
    private ImageView netIncomeTrendIcon, btnResetComparison;
    private View netIncomeTrendCard, savingsRatioCard;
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
        settingsViewModel = new ViewModelProvider(requireActivity()).get(SettingsViewModel.class);

        initViews(view);
        setupCharts();
        setupObservers();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) viewModel.refresh();
        if (journalViewModel != null) journalViewModel.refresh();
    }

    private void initViews(View view) {
        totalNetIncomeValue = view.findViewById(R.id.total_net_income_value);
        netIncomeTrendText = view.findViewById(R.id.net_income_trend_text);
        netIncomeTrendIcon = view.findViewById(R.id.net_income_trend_icon);
        netIncomeTrendCard = view.findViewById(R.id.net_income_trend_card);

        incomePieChart = view.findViewById(R.id.income_pie_chart);
        incomeLegend = view.findViewById(R.id.income_legend);
        expensesPieChart = view.findViewById(R.id.expenses_pie_chart);
        expensesLegend = view.findViewById(R.id.expenses_legend);

        savingsRatioValue = view.findViewById(R.id.savings_ratio_value);
        savingsRatioDescription = view.findViewById(R.id.savings_ratio_description);
        savingsRatioCard = view.findViewById(R.id.savings_ratio_card);
        savingsRatioLabel = view.findViewById(R.id.savings_ratio_label);

        detailsContainer = view.findViewById(R.id.pl_details_container);

        selectedPeriodText = view.findViewById(R.id.selected_period_text);
        View periodSelectorCard = view.findViewById(R.id.period_selector_card);
        periodSelectorCard.setOnClickListener(v -> {
            DateRangePickerDialog picker = new DateRangePickerDialog(requireContext(), new DateRangePickerDialog.OnDateRangeSelectedListener() {
                @Override
                public void onDateRangeSelected(long start, long end) {
                    journalViewModel.setCustomDateRange(start, end);
                }

                @Override
                public void onPresetSelected(String presetKey) {
                    journalViewModel.selectPeriod(presetKey);
                }
            });
            picker.setTitle(getString(R.string.select_period));
            picker.show();
        });

        comparisonPeriodText = view.findViewById(R.id.comparison_period_text);
        btnResetComparison = view.findViewById(R.id.btn_reset_comparison);

        View comparisonSelectorCard = view.findViewById(R.id.comparison_selector_card);
        comparisonSelectorCard.setOnClickListener(v -> {
            DateRangePickerDialog picker = new DateRangePickerDialog(requireContext(), new DateRangePickerDialog.OnDateRangeSelectedListener() {
                @Override
                public void onDateRangeSelected(long start, long end) {
                    journalViewModel.setComparisonPeriod(start + "-" + end);
                }

                @Override
                public void onPresetSelected(String presetKey) {
                    journalViewModel.setComparisonPeriod(presetKey);
                }
            });
            picker.setTitle(getString(R.string.label_compare_period));
            picker.show();
        });

        btnResetComparison.setOnClickListener(v -> journalViewModel.resetComparisonPeriod());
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
                totalNetIncomeValue.setTextColor(data.netProfit.compareTo(BigDecimal.ZERO) >= 0 ? ContextCompat.getColor(requireContext(), R.color.color_income) : ContextCompat.getColor(requireContext(), R.color.color_expenses));

                if (data.income.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal ratio = data.netProfit.multiply(new BigDecimal(100)).divide(data.income, 1, RoundingMode.HALF_UP);
                    float ratioVal = ratio.floatValue();
                    savingsRatioValue.setText(String.format(Locale.getDefault(), "%.1f%%", ratioVal));

                    int color;
                    if (ratioVal > 20) {
                        color = ContextCompat.getColor(requireContext(), R.color.color_income);
                        savingsRatioDescription.setText(R.string.msg_savings_healthy);
                    } else if (ratioVal > 0) {
                        color = ContextCompat.getColor(requireContext(), R.color.secondary);
                        savingsRatioDescription.setText(R.string.msg_savings_low);
                    } else {
                        color = ContextCompat.getColor(requireContext(), R.color.color_expenses);
                        savingsRatioDescription.setText(R.string.msg_savings_low);
                    }
                    if (savingsRatioCard instanceof MaterialCardView) {
                        ((MaterialCardView) savingsRatioCard).setCardBackgroundColor(ColorStateList.valueOf(color));
                    }
                    savingsRatioValue.setTextColor(Color.WHITE);
                    savingsRatioDescription.setTextColor(Color.WHITE);
                    if (savingsRatioLabel != null) savingsRatioLabel.setTextColor(Color.WHITE);
                } else {
                    savingsRatioValue.setText("0.0%");
                    if (savingsRatioCard instanceof MaterialCardView) {
                        ((MaterialCardView) savingsRatioCard).setCardBackgroundColor(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.surface_container_highest)));
                    }
                    savingsRatioValue.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_gray));
                    savingsRatioDescription.setText(R.string.msg_no_income_recorded);
                    savingsRatioDescription.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_gray));
                    if (savingsRatioLabel != null) savingsRatioLabel.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_gray));
                }

                updateTrendUI();
                refreshDetailedBreakdown();
            }
        });

        viewModel.getComparisonProfitLossData().observe(getViewLifecycleOwner(), data -> {
            updateTrendUI();
        });

        viewModel.getIncomeLedgers().observe(getViewLifecycleOwner(), ledgers -> {
            updateAllocationSection(incomePieChart, incomeLegend, ledgers, true);
            refreshDetailedBreakdown();
        });

        viewModel.getExpenseLedgers().observe(getViewLifecycleOwner(), ledgers -> {
            updateAllocationSection(expensesPieChart, expensesLegend, ledgers, false);
            refreshDetailedBreakdown();
        });

        settingsViewModel.getReportingContext().observe(getViewLifecycleOwner(), context -> {
            ProfitLossData data = viewModel.getProfitLossData().getValue();
            if (data != null) {
                totalNetIncomeValue.setText(formatLargeCurrency(data.netProfit));
                refreshDetailedBreakdown();
                updateAllocationSection(incomePieChart, incomeLegend, viewModel.getIncomeLedgers().getValue(), true);
                updateAllocationSection(expensesPieChart, expensesLegend, viewModel.getExpenseLedgers().getValue(), false);
            }
        });

        journalViewModel.getSelectedPeriod().observe(getViewLifecycleOwner(), period -> {
            if (selectedPeriodText != null) {
                selectedPeriodText.setText(DateRangeUtil.getFormattedPeriod(requireContext(), period, true));
            }
            viewModel.selectPeriod(period, journalViewModel.getComparisonPeriod().getValue(), null);
        });

        journalViewModel.getComparisonPeriod().observe(getViewLifecycleOwner(), period -> {
            if (comparisonPeriodText != null) {
                String periodToFormat = period != null ? period : DateRangeUtil.PERIOD_LAST_MONTH;
                comparisonPeriodText.setText(DateRangeUtil.getFormattedPeriod(requireContext(), periodToFormat, true));
            }
            viewModel.selectPeriod(journalViewModel.getSelectedPeriod().getValue(), period, null);
        });

        journalViewModel.getIsComparisonManual().observe(getViewLifecycleOwner(), isManual -> {
            if (btnResetComparison != null) {
                btnResetComparison.setVisibility(isManual ? View.VISIBLE : View.GONE);
            }
        });
    }

    private void updateTrendUI() {
        ProfitLossData current = viewModel.getProfitLossData().getValue();
        ProfitLossData previous = viewModel.getComparisonProfitLossData().getValue();

        if (current != null && previous != null && previous.netProfit.compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal diff = current.netProfit.subtract(previous.netProfit);
            BigDecimal percent = diff.multiply(new BigDecimal(100)).divide(previous.netProfit.abs(), 1, RoundingMode.HALF_UP);

            boolean isPositive = percent.compareTo(BigDecimal.ZERO) >= 0;
            String sign = isPositive ? "+" : "";

            String label = (journalViewModel.getComparisonPeriod().getValue() != null) ? getString(R.string.label_previous) : getString(R.string.label_lm);
            String vsLabelText = getString(R.string.vs_label, label);

            netIncomeTrendText.setText(String.format(Locale.getDefault(), "%s%.1f%% %s", sign, percent.floatValue(), vsLabelText));

            int color = ContextCompat.getColor(requireContext(), isPositive ? R.color.primary : R.color.tertiary);
            int bgColor = ContextCompat.getColor(requireContext(), isPositive ? R.color.primary_fixed : R.color.tertiary_fixed);

            netIncomeTrendIcon.setImageResource(isPositive ? R.drawable.ic_trending_up : R.drawable.ic_trending_down);
            netIncomeTrendIcon.setColorFilter(color);
            netIncomeTrendIcon.setVisibility(View.VISIBLE);

            netIncomeTrendText.setTextColor(color);
            netIncomeTrendCard.setBackgroundTintList(ColorStateList.valueOf(bgColor));
            netIncomeTrendCard.setVisibility(View.VISIBLE);
        } else {
            netIncomeTrendCard.setVisibility(View.GONE);
        }
    }

    private void refreshDetailedBreakdown() {
        ProfitLossData data = viewModel.getProfitLossData().getValue();
        if (data == null || detailsContainer == null) return;

        detailsContainer.removeAllViews();

        addBreakdownCategory(getString(R.string.incomes), getString(R.string.desc_revenue_sources), data.income, viewModel.getIncomeLedgers().getValue(), R.drawable.ic_trending_up, R.color.primary, R.color.primary_fixed);

        addBreakdownCategory(getString(R.string.expenses_label), getString(R.string.desc_operational_spend), data.expenses, viewModel.getExpenseLedgers().getValue(), R.drawable.ic_trending_down, R.color.tertiary, R.color.tertiary_fixed);

        addNetIncomeSummaryCard(data.netProfit);
    }

    private void addNetIncomeSummaryCard(BigDecimal netProfit) {
        View cardView = getLayoutInflater().inflate(R.layout.item_analysis_breakdown_group, detailsContainer, false);

        ((TextView) cardView.findViewById(R.id.group_title)).setText(R.string.net_income);
        ((TextView) cardView.findViewById(R.id.group_subtitle)).setText(R.string.desc_net_result);
        ((TextView) cardView.findViewById(R.id.group_total)).setText(formatCurrency(netProfit));

        ImageView icon = cardView.findViewById(R.id.group_icon);
        boolean isPositive = netProfit.compareTo(BigDecimal.ZERO) >= 0;
        icon.setImageResource(isPositive ? R.drawable.ic_trending_up : R.drawable.ic_trending_down);

        int color = ContextCompat.getColor(requireContext(), isPositive ? R.color.primary : R.color.tertiary);
        int bgColor = ContextCompat.getColor(requireContext(), isPositive ? R.color.primary_fixed : R.color.tertiary_fixed);

        icon.setColorFilter(color);
        ((MaterialCardView) cardView.findViewById(R.id.icon_container)).setCardBackgroundColor(bgColor);

        cardView.findViewById(R.id.expand_icon).setVisibility(View.GONE);

        TextView totalText = cardView.findViewById(R.id.group_total);
        totalText.setTextColor(color);
        totalText.setTextSize(18);

        detailsContainer.addView(cardView);
    }

    private void updateAllocationSection(PieChart chart, LinearLayout legend, List<CategorySummary> list, boolean isIncome) {
        List<PieEntry> entries = new ArrayList<>();
        legend.removeAllViews();

        if (list == null) {
            chart.clear();
            chart.setCenterText("");
            return;
        }

        BigDecimal total = BigDecimal.ZERO;
        List<CategorySummary> activeItems = new ArrayList<>();
        for (CategorySummary summary : list) {
            if (summary.getTotalAmount().abs().compareTo(BigDecimal.ZERO) > 0) {
                total = total.add(summary.getTotalAmount().abs());
                activeItems.add(summary);
            }
        }

        if (!activeItems.isEmpty() && total.compareTo(BigDecimal.ZERO) > 0) {
            int baseColor = ContextCompat.getColor(requireContext(), isIncome ? R.color.color_income : R.color.color_expenses);
            boolean isDarkMode = (requireContext().getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES;

            int[] colors = ChartColorUtils.generateMonochromaticPalette(baseColor, activeItems.size(), isDarkMode);
            int colorIndex = 0;

            for (CategorySummary summary : activeItems) {
                float val = summary.getTotalAmount().abs().floatValue();
                entries.add(new PieEntry(val, summary.getCategoryName()));

                float pct = (val / total.floatValue()) * 100;
                addLegendItem(legend, summary.getCategoryName(), String.format(Locale.getDefault(), "%.0f%%", pct), colors[colorIndex]);
                colorIndex++;
            }

            PieDataSet dataSet = new PieDataSet(entries, "");
            dataSet.setSliceSpace(4f);
            dataSet.setColors(colors);
            dataSet.setDrawValues(false);

            PieData data = new PieData(dataSet);
            chart.setData(data);
            chart.setCenterText(generateCenterSpannable(total));
            chart.invalidate();
        } else {
            chart.clear();
            chart.setCenterText("");
        }
    }

    private SpannableString generateCenterSpannable(BigDecimal total) {
        String label = getString(R.string.total).toUpperCase();
        String amount = formatCompactCurrency(total);
        String s = label + "\n" + amount;
        SpannableString res = new SpannableString(s);
        int textColor = ContextCompat.getColor(requireContext(), R.color.on_surface);
        int labelColor = ContextCompat.getColor(requireContext(), R.color.text_gray);

        int labelEnd = label.length();
        res.setSpan(new ForegroundColorSpan(labelColor), 0, labelEnd, 0);
        res.setSpan(new RelativeSizeSpan(0.7f), 0, labelEnd, 0);
        res.setSpan(new ForegroundColorSpan(textColor), labelEnd + 1, s.length(), 0);
        res.setSpan(new StyleSpan(Typeface.BOLD), labelEnd + 1, s.length(), 0);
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

        ((MaterialCardView) cardView.findViewById(R.id.icon_container)).setCardBackgroundColor(ContextCompat.getColor(requireContext(), bgColorRes));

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

    private String formatLargeCurrency(BigDecimal amount) {
        BigDecimal val = amount != null ? amount : BigDecimal.ZERO;
        ReportingContext context = settingsViewModel.getReportingContext().getValue();
        String code = context != null ? context.currencyCode : "USD";
        BigDecimal rate = context != null ? context.rate : BigDecimal.ONE;
        return CurrencyUtils.formatLargeAmount(val.multiply(rate), code);
    }

    private String formatCompactCurrency(BigDecimal amount) {
        BigDecimal val = amount != null ? amount : BigDecimal.ZERO;
        ReportingContext context = settingsViewModel.getReportingContext().getValue();
        String code = context != null ? context.currencyCode : "USD";
        BigDecimal rate = context != null ? context.rate : BigDecimal.ONE;
        return CurrencyUtils.formatCompactAmount(val.multiply(rate), code);
    }

    private String formatCurrency(BigDecimal amount) {
        BigDecimal val = amount != null ? amount : BigDecimal.ZERO;
        ReportingContext context = settingsViewModel.getReportingContext().getValue();
        String code = context != null ? context.currencyCode : "USD";
        BigDecimal rate = context != null ? context.rate : BigDecimal.ONE;
        return CurrencyUtils.formatAmount(val.multiply(rate), code);
    }
}
