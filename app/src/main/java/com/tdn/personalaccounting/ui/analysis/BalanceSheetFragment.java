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
import com.tdn.personalaccounting.model.BalanceSheetData;
import com.tdn.personalaccounting.model.LedgerWithBalance;
import com.tdn.personalaccounting.model.ReportingContext;
import com.tdn.personalaccounting.ui.DateRangePickerDialog;
import com.tdn.personalaccounting.util.ChartColorUtils;
import com.tdn.personalaccounting.util.CurrencyUtils;
import com.tdn.personalaccounting.util.DateRangeUtil;
import com.tdn.personalaccounting.util.IconUtils;
import com.tdn.personalaccounting.viewmodel.BalanceSheetViewModel;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;
import com.tdn.personalaccounting.viewmodel.SettingsViewModel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BalanceSheetFragment extends Fragment {

    private BalanceSheetViewModel mViewModel;
    private JournalViewModel mJournalViewModel;
    private SettingsViewModel mSettingsViewModel;
    private PieChart mAssetsPieChart, mLiabilitiesPieChart;
    private LinearLayout mAssetsLegend, mLiabilitiesLegend, mDetailsContainer;
    private TextView mTotalNetWorthValue, mNetWorthTrendText, mRatioValue, mRatioDescription, mSelectedPeriodText, mComparisonPeriodText, mRatioLabel;
    private ImageView mNetWorthTrendIcon, mBtnResetComparison;
    private View mNetWorthTrendCard, mRatioCard;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_balance_sheet, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mViewModel = new ViewModelProvider(requireActivity()).get(BalanceSheetViewModel.class);
        mJournalViewModel = new ViewModelProvider(requireActivity()).get(JournalViewModel.class);
        mSettingsViewModel = new ViewModelProvider(requireActivity()).get(SettingsViewModel.class);

        initViews(view);
        setupCharts();
        setupObservers();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mViewModel != null) mViewModel.refresh();
        if (mJournalViewModel != null) mJournalViewModel.refresh();
    }

    private void initViews(View view) {
        mTotalNetWorthValue = view.findViewById(R.id.total_net_worth_value);
        mNetWorthTrendText = view.findViewById(R.id.net_worth_trend_text);
        mNetWorthTrendIcon = view.findViewById(R.id.net_worth_trend_icon);
        mNetWorthTrendCard = view.findViewById(R.id.net_worth_trend_card);

        mAssetsPieChart = view.findViewById(R.id.assets_pie_chart);
        mAssetsLegend = view.findViewById(R.id.assets_legend);
        mLiabilitiesPieChart = view.findViewById(R.id.liabilities_pie_chart);
        mLiabilitiesLegend = view.findViewById(R.id.liabilities_legend);

        mRatioValue = view.findViewById(R.id.debt_to_asset_ratio_value);
        mRatioDescription = view.findViewById(R.id.ratio_description);
        mRatioCard = view.findViewById(R.id.ratio_card);
        mRatioLabel = view.findViewById(R.id.debt_to_assets_label);

        mDetailsContainer = view.findViewById(R.id.balance_sheet_details_container);

        mSelectedPeriodText = view.findViewById(R.id.selected_period_text);
        View periodSelectorCard = view.findViewById(R.id.period_selector_card);
        periodSelectorCard.setOnClickListener(v -> {
            DateRangePickerDialog picker = new DateRangePickerDialog(requireContext(), true, new DateRangePickerDialog.OnDateRangeSelectedListener() {
                @Override
                public void onDateRangeSelected(long start, long end) {
                    mJournalViewModel.setNetWorthDateRange(start, end);
                }

                @Override
                public void onPresetSelected(String presetKey) {
                    mJournalViewModel.selectNetWorthPreset(presetKey);
                }
            });
            picker.setTitle(getString(R.string.select_period));
            picker.show();
        });

        mComparisonPeriodText = view.findViewById(R.id.comparison_period_text);
        mBtnResetComparison = view.findViewById(R.id.btn_reset_comparison);

        View comparisonSelectorCard = view.findViewById(R.id.comparison_selector_card);
        comparisonSelectorCard.setOnClickListener(v -> {
            DateRangePickerDialog picker = new DateRangePickerDialog(requireContext(), true, new DateRangePickerDialog.OnDateRangeSelectedListener() {
                @Override
                public void onDateRangeSelected(long start, long end) {
                    mJournalViewModel.setComparisonPeriod(start + "-" + end);
                }

                @Override
                public void onPresetSelected(String presetKey) {
                    mJournalViewModel.setComparisonPeriod(presetKey);
                }
            });
            picker.setTitle(getString(R.string.label_compare_period));
            picker.show();
        });

        if (mBtnResetComparison != null) {
            mBtnResetComparison.setOnClickListener(v -> mJournalViewModel.resetComparisonPeriod());
        }
    }

    private void setupCharts() {
        configureDonutChart(mAssetsPieChart);
        configureDonutChart(mLiabilitiesPieChart);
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
        mViewModel.getBalanceSheetData().observe(getViewLifecycleOwner(), data -> {
            if (data != null) {
                mTotalNetWorthValue.setText(formatLargeCurrency(data.totalEquity));

                int color;
                if (data.totalEquity.compareTo(BigDecimal.ZERO) > 0) {
                    color = ContextCompat.getColor(requireContext(), R.color.color_assets);
                } else if (data.totalEquity.compareTo(BigDecimal.ZERO) < 0) {
                    color = ContextCompat.getColor(requireContext(), R.color.color_liabilities);
                } else {
                    color = ContextCompat.getColor(requireContext(), R.color.on_surface);
                }
                mTotalNetWorthValue.setTextColor(color);

                updateNetWorthTrend();
                updateDetailedBreakdown(data);

                updateAllocationSection(mAssetsPieChart, mAssetsLegend, data.assetLedgersForChart, true);
                updateAllocationSection(mLiabilitiesPieChart, mLiabilitiesLegend, data.liabilityLedgersForChart, false);
            }
        });

        mViewModel.getComparisonBalanceSheetData().observe(getViewLifecycleOwner(), data -> updateNetWorthTrend());

        mViewModel.getDebtToAssetsRatio().observe(getViewLifecycleOwner(), ratio -> {
            if (ratio != null) {
                float percent = ratio.multiply(new BigDecimal(100)).floatValue();
                mRatioValue.setText(String.format(Locale.getDefault(), "%.1f%%", percent));

                int color;
                if (percent < 40) {
                    color = ContextCompat.getColor(requireContext(), R.color.color_income); // Healthy
                    mRatioDescription.setText(R.string.msg_ratio_healthy);
                } else if (percent < 70) {
                    color = ContextCompat.getColor(requireContext(), R.color.secondary); // Caution
                    mRatioDescription.setText(R.string.msg_ratio_elevated);
                } else {
                    color = ContextCompat.getColor(requireContext(), R.color.color_expenses); // Warning
                    mRatioDescription.setText(R.string.msg_ratio_elevated);
                }
                if (mRatioCard instanceof MaterialCardView) {
                    ((MaterialCardView) mRatioCard).setCardBackgroundColor(ColorStateList.valueOf(color));
                }
                mRatioValue.setTextColor(Color.WHITE);
                mRatioDescription.setTextColor(Color.WHITE);
                if (mRatioLabel != null) mRatioLabel.setTextColor(Color.WHITE);
            }
        });

        mJournalViewModel.getNetWorthPeriod().observe(getViewLifecycleOwner(), period -> {
            if (mSelectedPeriodText != null && period != null) {
                Date end = DateRangeUtil.getEndDate(requireContext(), period);
                String asOfDate = new java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(end);
                mSelectedPeriodText.setText(getString(R.string.as_of, asOfDate));
                mViewModel.setSnapshotDate(end);
            }
        });

        mSettingsViewModel.getReportingContext().observe(getViewLifecycleOwner(), context -> {
            BalanceSheetData data = mViewModel.getBalanceSheetData().getValue();
            if (data != null) {
                mTotalNetWorthValue.setText(formatLargeCurrency(data.totalEquity));
                updateDetailedBreakdown(data);
                updateAllocationSection(mAssetsPieChart, mAssetsLegend, data.assetLedgersForChart, true);
                updateAllocationSection(mLiabilitiesPieChart, mLiabilitiesLegend, data.liabilityLedgersForChart, false);
            }
        });

        mJournalViewModel.getComparisonPeriod().observe(getViewLifecycleOwner(), period -> {
            if (mComparisonPeriodText != null) {
                String periodToFormat = period != null ? period : DateRangeUtil.PERIOD_PREVIOUS_QUARTER_END;
                Date end = DateRangeUtil.getEndDate(requireContext(), periodToFormat);
                String asOfDate = new java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(end);
                mComparisonPeriodText.setText(getString(R.string.as_of, asOfDate));

                // Always set comparison snapshot date if a period is available to ensure trend calculation
                mViewModel.setComparisonSnapshotDate(end);
            }
        });

        mJournalViewModel.getIsComparisonManual().observe(getViewLifecycleOwner(), isManual -> {
            if (mBtnResetComparison != null) {
                mBtnResetComparison.setVisibility(isManual ? View.VISIBLE : View.GONE);
            }
        });
    }

    private void updateNetWorthTrend() {
        BalanceSheetData data = mViewModel.getBalanceSheetData().getValue();
        BalanceSheetData compData = mViewModel.getComparisonBalanceSheetData().getValue();

        BigDecimal current = data != null ? data.totalEquity : null;
        BigDecimal previous = compData != null ? compData.totalEquity : null;

        if (current != null && previous != null && previous.compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal diff = current.subtract(previous);
            BigDecimal percent = diff.multiply(new BigDecimal(100)).divide(previous.abs(), 1, RoundingMode.HALF_UP);

            boolean isPositive = percent.compareTo(BigDecimal.ZERO) >= 0;
            String sign = isPositive ? "+" : "";

            String label;
            if (mJournalViewModel.getComparisonPeriod().getValue() != null) {
                label = getString(R.string.label_previous);
            } else {
                label = getString(R.string.label_lq);
            }

            mNetWorthTrendText.setText(String.format(Locale.getDefault(), "%s%.1f%% %s", sign, percent.floatValue(), getString(R.string.vs_label, label)));

            int color = ContextCompat.getColor(requireContext(), isPositive ? R.color.primary : R.color.tertiary);
            int bgColor = ContextCompat.getColor(requireContext(), isPositive ? R.color.primary_fixed : R.color.tertiary_fixed);

            mNetWorthTrendIcon.setImageResource(isPositive ? R.drawable.ic_trending_up : R.drawable.ic_trending_down);
            mNetWorthTrendIcon.setColorFilter(color);
            mNetWorthTrendIcon.setVisibility(View.VISIBLE);

            mNetWorthTrendText.setTextColor(color);
            mNetWorthTrendCard.setBackgroundTintList(ColorStateList.valueOf(bgColor));
            mNetWorthTrendCard.setVisibility(View.VISIBLE);
        } else {
            mNetWorthTrendCard.setVisibility(View.GONE);
        }
    }

    private void updateAllocationSection(PieChart chart, LinearLayout legend, List<LedgerWithBalance> list, boolean isAsset) {
        List<PieEntry> entries = new ArrayList<>();
        legend.removeAllViews();

        if (list == null) {
            chart.clear();
            chart.setCenterText("");
            return;
        }

        BigDecimal netTotal = BigDecimal.ZERO;
        BigDecimal magnitudeTotal = BigDecimal.ZERO;
        List<LedgerWithBalance> activeLedgers = new ArrayList<>();

        for (LedgerWithBalance ledger : list) {
            netTotal = netTotal.add(ledger.balance);
            if (ledger.balance.compareTo(BigDecimal.ZERO) != 0) {
                magnitudeTotal = magnitudeTotal.add(ledger.balance.abs());
                activeLedgers.add(ledger);
            }
        }

        if (!activeLedgers.isEmpty() && magnitudeTotal.compareTo(BigDecimal.ZERO) > 0) {
            int baseColor = ContextCompat.getColor(requireContext(), isAsset ? R.color.color_assets : R.color.color_liabilities);
            boolean isDarkMode = (requireContext().getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES;

            int[] colors = ChartColorUtils.generateMonochromaticPalette(baseColor, activeLedgers.size(), isDarkMode);
            int colorIndex = 0;

            for (LedgerWithBalance ledger : activeLedgers) {
                float val = ledger.balance.abs().floatValue();
                entries.add(new PieEntry(val, ledger.translatedName));

                float pct = (val / magnitudeTotal.floatValue()) * 100;
                addLegendItem(legend, ledger.translatedName, String.format(Locale.getDefault(), "%.0f%%", pct), colors[colorIndex]);
                colorIndex++;
            }

            PieDataSet dataSet = new PieDataSet(entries, "");
            dataSet.setSliceSpace(4f);
            dataSet.setColors(colors);
            dataSet.setDrawValues(false);

            PieData data = new PieData(dataSet);
            chart.setData(data);
            chart.setCenterText(generateCenterSpannable(netTotal));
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

    private void updateDetailedBreakdown(BalanceSheetData data) {
        mDetailsContainer.removeAllViews();

        addBreakdownCategory(getString(R.string.current_assets), getString(R.string.desc_cash_liquid), data.currentAssetsSubtotal, data.currentAssetLedgers, R.drawable.ic_ledger_balance, R.color.secondary, R.color.secondary_container);

        addBreakdownCategory(getString(R.string.fixed_assets), getString(R.string.desc_investments), data.fixedAssetsSubtotal, data.fixedAssetLedgers, R.drawable.ic_assessment_black_24dp, R.color.secondary, R.color.secondary_container);

        addBreakdownCategory(getString(R.string.current_liabilities), getString(R.string.desc_payable_short), data.currentLiabilitiesSubtotal, data.currentLiabilityLedgers, R.drawable.ic_credit_card, R.color.liabilities_slate, R.color.surface_container_highest);

        addBreakdownCategory(getString(R.string.long_term_liabilities), getString(R.string.desc_loans_mortgages), data.longTermLiabilitiesSubtotal, data.longTermLiabilityLedgers, R.drawable.ic_ledger_balance, R.color.liabilities_slate, R.color.surface_container_highest);

        int equityColor;
        int equityBg;
        if (data.totalEquity.compareTo(BigDecimal.ZERO) > 0) {
            equityColor = R.color.secondary;
            equityBg = R.color.secondary_container;
        } else if (data.totalEquity.compareTo(BigDecimal.ZERO) < 0) {
            equityColor = R.color.liabilities_slate;
            equityBg = R.color.surface_container_highest;
        } else {
            equityColor = R.color.on_surface;
            equityBg = R.color.surface_container_low;
        }

        addBreakdownCategory(getString(R.string.equity), getString(R.string.desc_retained_earnings), data.totalEquity, data.equityLedgers, R.drawable.ic_assessment_black_24dp, equityColor, equityBg);
    }

    private void addBreakdownCategory(String title, String subtitle, BigDecimal amount, List<LedgerWithBalance> ledgers, int iconRes, int colorRes, int bgColorRes) {
        View cardView = getLayoutInflater().inflate(R.layout.item_balance_sheet_category, mDetailsContainer, false);

        ((TextView) cardView.findViewById(R.id.category_title)).setText(title);
        ((TextView) cardView.findViewById(R.id.category_subtitle)).setText(subtitle);
        ((TextView) cardView.findViewById(R.id.category_total)).setText(formatCurrency(amount));

        ImageView icon = cardView.findViewById(R.id.category_icon);
        icon.setImageResource(iconRes);
        icon.setColorFilter(ContextCompat.getColor(requireContext(), colorRes));

        ((MaterialCardView) cardView.findViewById(R.id.icon_container)).setCardBackgroundColor(ContextCompat.getColor(requireContext(), bgColorRes));

        LinearLayout ledgersList = cardView.findViewById(R.id.ledgers_container);
        ImageView expandIcon = cardView.findViewById(R.id.expand_icon);

        if (ledgers != null && !ledgers.isEmpty()) {
            for (LedgerWithBalance ledger : ledgers) {
                View ledgerItem = getLayoutInflater().inflate(R.layout.item_balance_sheet_ledger, ledgersList, false);
                ((TextView) ledgerItem.findViewById(R.id.ledger_name)).setText(ledger.translatedName);
                ((TextView) ledgerItem.findViewById(R.id.ledger_balance)).setText(formatCurrency(ledger.balance));

                ImageView ledgerIcon = ledgerItem.findViewById(R.id.ledger_icon);
                if (ledgerIcon != null) {
                    ledgerIcon.setColorFilter(ContextCompat.getColor(requireContext(), colorRes));
                    String svgPath = (ledger.icon != null) ? ledger.icon.getSvgPath() : null;
                    int resId = (ledger.icon != null) ? ledger.icon.getResId() : R.drawable.ic_account_circle;
                    ledgerIcon.setImageDrawable(IconUtils.getLedgerIcon(requireContext(), svgPath, resId, ContextCompat.getColor(requireContext(), colorRes)));
                }

                ledgersList.addView(ledgerItem);
            }
            cardView.findViewById(R.id.category_header).setOnClickListener(v -> {
                boolean isExpanded = ledgersList.getVisibility() == View.VISIBLE;
                ledgersList.setVisibility(isExpanded ? View.GONE : View.VISIBLE);
                expandIcon.animate().rotation(isExpanded ? 0 : 180).start();
            });
        } else {
            expandIcon.setVisibility(View.GONE);
        }

        mDetailsContainer.addView(cardView);
    }

    private String formatLargeCurrency(BigDecimal amount) {
        BigDecimal val = amount != null ? amount : BigDecimal.ZERO;
        ReportingContext context = mSettingsViewModel.getReportingContext().getValue();
        String code = context != null ? context.currencyCode : "USD";
        BigDecimal rate = context != null ? context.rate : BigDecimal.ONE;
        return CurrencyUtils.formatLargeAmount(val.multiply(rate), code);
    }

    private String formatCompactCurrency(BigDecimal amount) {
        BigDecimal val = amount != null ? amount : BigDecimal.ZERO;
        ReportingContext context = mSettingsViewModel.getReportingContext().getValue();
        String code = context != null ? context.currencyCode : "USD";
        BigDecimal rate = context != null ? context.rate : BigDecimal.ONE;
        return CurrencyUtils.formatCompactAmount(val.multiply(rate), code);
    }

    private String formatCurrency(BigDecimal amount) {
        BigDecimal val = amount != null ? amount : BigDecimal.ZERO;
        ReportingContext context = mSettingsViewModel.getReportingContext().getValue();
        String code = context != null ? context.currencyCode : "USD";
        BigDecimal rate = context != null ? context.rate : BigDecimal.ONE;
        return CurrencyUtils.formatAmount(val.multiply(rate), code);
    }
}
