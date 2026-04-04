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
import com.tdn.personalaccounting.model.LedgerWithBalance;
import com.tdn.personalaccounting.ui.DateRangePickerDialog;
import com.tdn.personalaccounting.util.DateRangeUtil;
import com.tdn.personalaccounting.util.IconUtils;
import com.tdn.personalaccounting.viewmodel.BalanceSheetViewModel;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BalanceSheetFragment extends Fragment {

    private BalanceSheetViewModel mViewModel;
    private JournalViewModel mJournalViewModel;
    private PieChart mAssetsPieChart, mLiabilitiesPieChart;
    private LinearLayout mAssetsLegend, mLiabilitiesLegend, mDetailsContainer;
    private TextView mTotalNetWorthValue, mNetWorthTrendText, mRatioValue, mRatioDescription, mSelectedPeriodText;
    private ImageView mNetWorthTrendIcon;
    private View mNetWorthTrendCard;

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

        initViews(view);
        setupCharts();
        setupObservers();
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

        mDetailsContainer = view.findViewById(R.id.balance_sheet_details_container);
        
        mSelectedPeriodText = view.findViewById(R.id.selected_period_text);
        View periodSelectorCard = view.findViewById(R.id.period_selector_card);
        periodSelectorCard.setOnClickListener(v -> DateRangePickerDialog.show(requireContext(), true, (start, end) -> {
            mJournalViewModel.setNetWorthDateRange(start, end);
        }));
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
                updateNetWorthTrend();
                updateDetailedBreakdown(data);
                
                updateAllocationSection(mAssetsPieChart, mAssetsLegend, data.assetLedgersForChart, true);
                updateAllocationSection(mLiabilitiesPieChart, mLiabilitiesLegend, data.liabilityLedgersForChart, false);
            }
        });

        mViewModel.getPrevMonthEquity().observe(getViewLifecycleOwner(), prev -> updateNetWorthTrend());

        mViewModel.getDebtToAssetsRatio().observe(getViewLifecycleOwner(), ratio -> {
            if (ratio != null) {
                float percent = ratio.multiply(new BigDecimal(100)).floatValue();
                mRatioValue.setText(String.format(Locale.getDefault(), "%.1f%%", percent));
                mRatioDescription.setText(percent < 40 ? 
                    "Your ratio is in a healthy sovereign position." : 
                    "Your ratio is elevated. Consider reducing liabilities.");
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
    }

    private void updateNetWorthTrend() {
        BalanceSheetViewModel.BalanceSheetData data = mViewModel.getBalanceSheetData().getValue();
        BigDecimal current = data != null ? data.totalEquity : null;
        BigDecimal previous = mViewModel.getPrevMonthEquity().getValue();

        if (current != null && previous != null && previous.compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal diff = current.subtract(previous);
            BigDecimal percent = diff.multiply(new BigDecimal(100)).divide(previous.abs(), 1, RoundingMode.HALF_UP);
            
            boolean isPositive = percent.compareTo(BigDecimal.ZERO) >= 0;
            String sign = isPositive ? "+" : "";
            mNetWorthTrendText.setText(String.format(Locale.getDefault(), "%s%.1f%% vs last month", sign, percent.floatValue()));
            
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
        
        BigDecimal netTotal = BigDecimal.ZERO;
        BigDecimal magnitudeTotal = BigDecimal.ZERO;
        if (list != null) {
            for (LedgerWithBalance ledger : list) {
                netTotal = netTotal.add(ledger.balance);
                magnitudeTotal = magnitudeTotal.add(ledger.balance.abs());
            }
        }

        if (list != null && magnitudeTotal.compareTo(BigDecimal.ZERO) > 0) {
            int[] colors = isAsset ? getAssetColors() : getLiabilityColors();
            int colorIndex = 0;

            for (LedgerWithBalance ledger : list) {
                if (ledger.balance.compareTo(BigDecimal.ZERO) != 0) {
                    float val = ledger.balance.abs().floatValue();
                    entries.add(new PieEntry(val, ledger.translatedName));
                    
                    float pct = (val / magnitudeTotal.floatValue()) * 100;
                    addLegendItem(legend, ledger.translatedName, String.format(Locale.getDefault(), "%.0f%%", pct), colors[colorIndex % colors.length]);
                    colorIndex++;
                }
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

    private void updateDetailedBreakdown(BalanceSheetViewModel.BalanceSheetData data) {
        mDetailsContainer.removeAllViews();
        
        // Assets Section
        addBreakdownCategory(getString(R.string.current_assets), "Cash & Liquid Equivalents", 
            data.currentAssetsSubtotal, data.currentAssetLedgers,
            R.drawable.ic_ledger_balance, R.color.secondary, R.color.secondary_container);
        
        addBreakdownCategory(getString(R.string.fixed_assets), "Long-term Investments", 
            data.fixedAssetsSubtotal, data.fixedAssetLedgers,
            R.drawable.ic_assessment_black_24dp, R.color.secondary, R.color.secondary_container);
        
        // Liabilities Section
        addBreakdownCategory(getString(R.string.current_liabilities), "Payable within 1 year", 
            data.currentLiabilitiesSubtotal, data.currentLiabilityLedgers,
            R.drawable.ic_credit_card, R.color.color_liabilities_slate, R.color.surface_container_highest);
        
        addBreakdownCategory(getString(R.string.long_term_liabilities), "Mortgages & Loans", 
            data.longTermLiabilitiesSubtotal, data.longTermLiabilityLedgers,
            R.drawable.ic_ledger_balance, R.color.color_liabilities_slate, R.color.surface_container_highest);
        
        // Equity Section
        addBreakdownCategory(getString(R.string.equity), "Retained Earnings & Capital", 
            data.totalEquity, data.equityLedgers,
            R.drawable.ic_assessment_black_24dp, R.color.primary, R.color.primary_fixed);
    }

    private void addBreakdownCategory(String title, String subtitle, BigDecimal amount, List<LedgerWithBalance> ledgers, int iconRes, int colorRes, int bgColorRes) {
        View cardView = getLayoutInflater().inflate(R.layout.item_balance_sheet_category, mDetailsContainer, false);
        
        ((TextView) cardView.findViewById(R.id.category_title)).setText(title);
        ((TextView) cardView.findViewById(R.id.category_subtitle)).setText(subtitle);
        ((TextView) cardView.findViewById(R.id.category_total)).setText(formatCurrency(amount));
        
        ImageView icon = cardView.findViewById(R.id.category_icon);
        icon.setImageResource(iconRes);
        icon.setColorFilter(ContextCompat.getColor(requireContext(), colorRes));
        
        ((MaterialCardView) cardView.findViewById(R.id.icon_container)).setCardBackgroundColor(
                ContextCompat.getColor(requireContext(), bgColorRes));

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
                    // Try to load custom icon if available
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

    private int[] getAssetColors() {
        return new int[]{
            Color.parseColor("#D97706"), // Amber (Base)
            Color.parseColor("#ffb86c"), // Dark optimized amber
            Color.parseColor("#B45309"), // Deep amber
            Color.parseColor("#F59E0B")
        };
    }

    private int[] getLiabilityColors() {
        return new int[]{
            Color.parseColor("#334155"), // Slate (Base)
            Color.parseColor("#a3b3cc"), // Dark optimized slate
            Color.parseColor("#1E293B"), // Deep slate
            Color.parseColor("#475569")
        };
    }

    private String formatLargeCurrency(BigDecimal amount) {
        if (amount == null) return "$0.00";
        String sign = amount.compareTo(BigDecimal.ZERO) < 0 ? "-" : "";
        return String.format(Locale.getDefault(), "%s$%,.2f", sign, amount.abs());
    }

    private String formatCompactCurrency(BigDecimal amount) {
        if (amount == null) return "$0";
        String sign = amount.compareTo(BigDecimal.ZERO) < 0 ? "-" : "";
        BigDecimal absAmount = amount.abs();
        if (absAmount.compareTo(new BigDecimal(1000000)) >= 0) {
            return String.format(Locale.getDefault(), "%s$%.1fM", sign, absAmount.divide(new BigDecimal(1000000), 1, RoundingMode.HALF_UP));
        } else if (absAmount.compareTo(new BigDecimal(1000)) >= 0) {
            return String.format(Locale.getDefault(), "%s$%.0fK", sign, absAmount.divide(new BigDecimal(1000), 0, RoundingMode.HALF_UP));
        }
        return String.format(Locale.getDefault(), "%s$%.0f", sign, absAmount);
    }

    private String formatCurrency(BigDecimal amount) {
        if (amount == null) return "$0.00";
        String sign = amount.compareTo(BigDecimal.ZERO) < 0 ? "-" : "";
        return String.format(Locale.getDefault(), "%s$%,.2f", sign, amount.abs());
    }
}
