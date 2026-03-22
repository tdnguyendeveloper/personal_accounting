package com.tdn.personalaccounting.ui.dashboard;

import android.os.Bundle;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.util.DateRangeUtil;
import com.tdn.personalaccounting.viewmodel.BalanceSheetViewModel;
import com.tdn.personalaccounting.viewmodel.ProfitLossViewModel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * High-end "Editorial Ledger" Dashboard.
 * Strictly follows DESIGN_dashboard.md and dashboard.png.
 */
public class OverviewFragment extends Fragment {

    private ShapeableImageView profileImage;
    private TextView netWorthValue, netWorthTrendPercent;
    private ImageView netWorthTrendIcon;
    private TextView assetsTrend, liabilitiesTrend;
    
    private TextView netSavingsValue, netSavingsTrendPercent;
    private ImageView netSavingsTrendIcon;
    private TextView incomeTrend, expensesTrend;

    private TextView flowIncomeLabel, flowIncomeValue, flowOutflowSavingsLabel, flowOutflowSavingsValue, flowDateRange;
    private LinearProgressIndicator incomeProgress, outflowSavingsProgress;
    private TextView totalIncomePercentLabel, negativeSavingsPercentLabel;
    private TextView expensePercentLabel, savingsPercentLabel;

    private TextView totalAssetsValue, liabNetWorthValue;
    private LinearProgressIndicator totalAssetsProgress, liabNetWorthProgress;
    private TextView totalAssetsPercentLabel, negativeNetWorthPercentLabel;
    private TextView liabPercentLabel, netWorthPercentLabel;
    
    private BalanceSheetViewModel balanceSheetViewModel;
    private ProfitLossViewModel profitLossViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_overview, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ViewModelProvider provider = new ViewModelProvider(requireActivity());
        balanceSheetViewModel = provider.get(BalanceSheetViewModel.class);
        profitLossViewModel = provider.get(ProfitLossViewModel.class);

        initViews(view);
        setupObservers();

        // Default periods for dashboard
        balanceSheetViewModel.selectPeriod(DateRangeUtil.PERIOD_CURRENT);
        profitLossViewModel.selectPeriod(DateRangeUtil.PERIOD_THIS_MONTH, getString(R.string.period_this_month));
    }

    private void initViews(View view) {
        profileImage = view.findViewById(R.id.profile_image);
        
        // Net Worth Card
        netWorthValue = view.findViewById(R.id.net_worth_value);
        assetsTrend = view.findViewById(R.id.assets_trend);
        liabilitiesTrend = view.findViewById(R.id.liabilities_trend);
        netWorthTrendPercent = view.findViewById(R.id.net_worth_trend_percent);
        netWorthTrendIcon = view.findViewById(R.id.net_worth_trend_icon);

        // Net Savings Card
        netSavingsValue = view.findViewById(R.id.net_savings_value);
        incomeTrend = view.findViewById(R.id.income_trend);
        expensesTrend = view.findViewById(R.id.expenses_trend);
        netSavingsTrendPercent = view.findViewById(R.id.net_savings_trend_percent);
        netSavingsTrendIcon = view.findViewById(R.id.net_savings_trend_icon);

        // Monthly Flow
        flowIncomeLabel = view.findViewById(R.id.flow_income_label);
        flowIncomeValue = view.findViewById(R.id.flow_income_value);
        flowOutflowSavingsLabel = view.findViewById(R.id.flow_outflow_savings_label);
        flowOutflowSavingsValue = view.findViewById(R.id.flow_outflow_savings_value);
        flowDateRange = view.findViewById(R.id.flow_date_range);
        incomeProgress = view.findViewById(R.id.income_progress);
        outflowSavingsProgress = view.findViewById(R.id.outflow_savings_progress);
        totalIncomePercentLabel = view.findViewById(R.id.total_income_percent_label);
        negativeSavingsPercentLabel = view.findViewById(R.id.negative_savings_percent_label);
        expensePercentLabel = view.findViewById(R.id.expense_percent_label);
        savingsPercentLabel = view.findViewById(R.id.savings_percent_label);
        
        // Capital Allocation
        totalAssetsValue = view.findViewById(R.id.total_assets_value);
        liabNetWorthValue = view.findViewById(R.id.liab_net_worth_value);
        totalAssetsProgress = view.findViewById(R.id.total_assets_progress);
        liabNetWorthProgress = view.findViewById(R.id.liab_net_worth_progress);
        totalAssetsPercentLabel = view.findViewById(R.id.total_assets_percent_label);
        negativeNetWorthPercentLabel = view.findViewById(R.id.negative_net_worth_percent_label);
        liabPercentLabel = view.findViewById(R.id.liab_percent_label);
        netWorthPercentLabel = view.findViewById(R.id.net_worth_percent_label);
        
        setCurrentMonthFlowDates();
    }

    private void setCurrentMonthFlowDates() {
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat(getString(R.string.date_format_range), Locale.getDefault());
        cal.set(Calendar.DAY_OF_MONTH, 1);
        String start = sdf.format(cal.getTime());
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        String end = sdf.format(cal.getTime());
        if (flowDateRange != null) {
            flowDateRange.setText(getString(R.string.date_range_format, start, end));
        }
    }

    private void setupObservers() {
        // Observe Net Worth (Equity)
        balanceSheetViewModel.getTotalEquity().observe(getViewLifecycleOwner(), equity -> {
            if (equity != null) {
                updateAllocationProgress();
                updateNetWorthTrend();
            }
        });

        // Observe Assets & Liabilities for Allocation Section
        balanceSheetViewModel.getTotalAssets().observe(getViewLifecycleOwner(), assets -> {
            if (assets != null) {
                totalAssetsValue.setText(formatCurrency(assets));
                totalAssetsValue.setTextColor(getDefaultTextColor());
                updateAllocationProgress();
                updateNetWorthTrend();
            }
        });
        balanceSheetViewModel.getTotalLiabilities().observe(getViewLifecycleOwner(), liabs -> {
            if (liabs != null) {
                updateAllocationProgress();
                updateNetWorthTrend();
            }
        });

        balanceSheetViewModel.getPrevQuarterAssets().observe(getViewLifecycleOwner(), assets -> updateNetWorthTrend());
        balanceSheetViewModel.getPrevQuarterLiabilities().observe(getViewLifecycleOwner(), liabs -> updateNetWorthTrend());

        // Observe Monthly Flow (P&L)
        profitLossViewModel.getProfitLossData().observe(getViewLifecycleOwner(), data -> {
            if (data != null) {
                boolean isNegativeSavings = data.netProfit.compareTo(BigDecimal.ZERO) < 0;
                
                netSavingsValue.setText(formatCurrency(data.netProfit));
                netSavingsValue.setTextColor(getDefaultTextColor());
                
                // Flow Bar Titles & Values
                flowIncomeLabel.setText(R.string.income_label);
                flowIncomeValue.setText(formatCurrency(data.income));
                flowOutflowSavingsLabel.setText(R.string.expenses_label);
                flowOutflowSavingsValue.setText(formatCurrency(data.expenses));

                flowIncomeValue.setTextColor(getDefaultTextColor());
                flowOutflowSavingsValue.setTextColor(getDefaultTextColor());
                
                if (data.income.compareTo(BigDecimal.ZERO) > 0 || data.expenses.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal maxVal = data.income.max(data.expenses);
                    
                    incomeProgress.setMax(maxVal.intValue());
                    incomeProgress.setProgress(data.income.intValue());
                    
                    outflowSavingsProgress.setMax(maxVal.intValue());
                    outflowSavingsProgress.setProgress(data.expenses.intValue());

                    int cardSecondaryColor = getThemeAttributeColor(R.attr.cardSecondaryBackgroundColor);
                    int cardBackgroundColor = getThemeAttributeColor(R.attr.cardBackgroundColor);

                    if (isNegativeSavings) {
                        // Highlight deficit in income bar track (similar to assets bar when liab > assets)
                        incomeProgress.setTrackColor(ContextCompat.getColor(requireContext(), R.color.tertiary_fixed));
                        outflowSavingsProgress.setTrackColor(cardBackgroundColor);
                        
                        // Show negative savings on income bar row
                        if (negativeSavingsPercentLabel != null) {
                            negativeSavingsPercentLabel.setVisibility(View.VISIBLE);
                            int savingsPercent = data.netProfit.abs().multiply(new BigDecimal(100))
                                    .divide(data.income.compareTo(BigDecimal.ZERO) > 0 ? data.income : BigDecimal.ONE, RoundingMode.HALF_UP).intValue();
                            negativeSavingsPercentLabel.setText(getString(R.string.label_savings_percent, -savingsPercent));
                        }
                        if (savingsPercentLabel != null) savingsPercentLabel.setVisibility(View.INVISIBLE);
                    } else {
                        // Regular savings in outflow bar track
                        incomeProgress.setTrackColor(cardSecondaryColor);
                        outflowSavingsProgress.setTrackColor(ContextCompat.getColor(requireContext(), R.color.primary_fixed));
                        
                        if (negativeSavingsPercentLabel != null) negativeSavingsPercentLabel.setVisibility(View.GONE);
                        if (savingsPercentLabel != null) {
                            savingsPercentLabel.setVisibility(View.VISIBLE);
                            savingsPercentLabel.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_income));
                        }
                    }

                    // Percentage logic relative to Income (baseline)
                    if (data.income.compareTo(BigDecimal.ZERO) > 0) {
                        int expensePercent = data.expenses.multiply(new BigDecimal(100))
                                .divide(data.income, RoundingMode.HALF_UP).intValue();
                        int savingsPercent = 100 - expensePercent;
                        
                        if (expensePercentLabel != null) {
                            expensePercentLabel.setText(getString(R.string.label_exp_percent, expensePercent));
                        }
                        if (savingsPercentLabel != null && !isNegativeSavings) {
                            savingsPercentLabel.setText(getString(R.string.label_savings_percent, savingsPercent));
                        }
                    } else {
                        if (expensePercentLabel != null) expensePercentLabel.setText(getString(R.string.label_exp_percent, 100));
                        if (savingsPercentLabel != null) savingsPercentLabel.setText(getString(R.string.label_savings_percent, -100));
                    }
                }
            }
        });

        profitLossViewModel.getLastMonthProfitLossData().observe(getViewLifecycleOwner(), lastMonth -> updateProfitLossTrends());
        profitLossViewModel.getThisMonthProfitLossData().observe(getViewLifecycleOwner(), thisMonth -> updateProfitLossTrends());
    }

    private void updateNetWorthTrend() {
        BigDecimal assets = balanceSheetViewModel.getTotalAssets().getValue();
        BigDecimal liabs = balanceSheetViewModel.getTotalLiabilities().getValue();
        BigDecimal prevAssets = balanceSheetViewModel.getPrevQuarterAssets().getValue();
        BigDecimal prevLiabs = balanceSheetViewModel.getPrevQuarterLiabilities().getValue();

        if (assets != null && prevAssets != null) {
            // Asset Increase = Debit (Green)
            applySpannableTrend(assetsTrend, "Assets: ", assets, prevAssets, true, R.color.color_assets);
        }
        if (liabs != null && prevLiabs != null) {
            // Liability Increase = Credit (Red)
            applySpannableTrend(liabilitiesTrend, "Liab: ", liabs, prevLiabs, false, R.color.color_liabilities);
        }
        if (assets != null && liabs != null && prevAssets != null && prevLiabs != null) {
            BigDecimal equity = assets.subtract(liabs);
            BigDecimal prevEquity = prevAssets.subtract(prevLiabs);
            // Net Worth Increase = Debit (Green)
            applyTrendWithIcon(netWorthTrendPercent, netWorthTrendIcon, equity, prevEquity, true, " vs LQ");
        }
    }

    private void updateProfitLossTrends() {
        ProfitLossViewModel.ProfitLossData thisMonth = profitLossViewModel.getThisMonthProfitLossData().getValue();
        ProfitLossViewModel.ProfitLossData lastMonth = profitLossViewModel.getLastMonthProfitLossData().getValue();

        if (thisMonth != null && lastMonth != null) {
            // Income Increase = Debit (Green)
            applySpannableTrend(incomeTrend, "Income: ", thisMonth.income, lastMonth.income, true, R.color.color_income);
            // Expense Increase = Credit (Red)
            applySpannableTrend(expensesTrend, "Exp: ", thisMonth.expenses, lastMonth.expenses, false, R.color.color_expenses);
            // Net Savings Increase = Debit (Green)
            applyTrendWithIcon(netSavingsTrendPercent, netSavingsTrendIcon, thisMonth.netProfit, lastMonth.netProfit, true, " vs LM");
        }
    }

    private void applySpannableTrend(TextView textView, String prefix, BigDecimal current, BigDecimal previous, boolean increaseIsDebit, int prefixColorRes) {
        String trend = calculateTrend(current, previous);
        SpannableStringBuilder builder = new SpannableStringBuilder();
        
        SpannableString prefixSpan = new SpannableString(prefix);
        prefixSpan.setSpan(new ForegroundColorSpan(ContextCompat.getColor(requireContext(), prefixColorRes)), 0, prefix.length(), 0);
        builder.append(prefixSpan);

        BigDecimal diff = current.subtract(previous);
        boolean isIncrease = diff.compareTo(BigDecimal.ZERO) > 0;
        boolean isDecrease = diff.compareTo(BigDecimal.ZERO) < 0;

        int trendColor;
        if (increaseIsDebit) {
            trendColor = isIncrease ? ContextCompat.getColor(requireContext(), R.color.primary) : 
                        (isDecrease ? ContextCompat.getColor(requireContext(), R.color.tertiary) : getDefaultTextColor());
        } else {
            trendColor = isIncrease ? ContextCompat.getColor(requireContext(), R.color.tertiary) : 
                        (isDecrease ? ContextCompat.getColor(requireContext(), R.color.primary) : getDefaultTextColor());
        }

        SpannableString trendSpan = new SpannableString(trend);
        trendSpan.setSpan(new ForegroundColorSpan(trendColor), 0, trend.length(), 0);
        builder.append(trendSpan);

        textView.setText(builder);
    }

    private void applyTrendWithIcon(TextView textView, ImageView iconView, BigDecimal current, BigDecimal previous, boolean increaseIsDebit, String suffix) {
        String trend = calculateTrend(current, previous);
        textView.setText(trend + suffix);
        
        BigDecimal diff = current.subtract(previous);
        boolean isIncrease = diff.compareTo(BigDecimal.ZERO) > 0;
        boolean isDecrease = diff.compareTo(BigDecimal.ZERO) < 0;

        int color;
        if (increaseIsDebit) {
            color = isIncrease ? ContextCompat.getColor(requireContext(), R.color.primary) : 
                    (isDecrease ? ContextCompat.getColor(requireContext(), R.color.tertiary) : getDefaultTextColor());
        } else {
            color = isIncrease ? ContextCompat.getColor(requireContext(), R.color.tertiary) : 
                    (isDecrease ? ContextCompat.getColor(requireContext(), R.color.primary) : getDefaultTextColor());
        }

        textView.setTextColor(color);
        if (iconView != null) {
            if (isIncrease) {
                iconView.setImageResource(R.drawable.ic_trending_up);
            } else if (isDecrease) {
                iconView.setImageResource(R.drawable.ic_trending_down);
            } else {
                iconView.setImageResource(R.drawable.ic_assessment_black_24dp);
            }
            iconView.setColorFilter(color);
            iconView.setRotation(isIncrease || isDecrease ? 0 : 45);
        }
    }

    private String calculateTrend(BigDecimal current, BigDecimal previous) {
        if (previous == null || previous.compareTo(BigDecimal.ZERO) == 0) {
            return "+0.0%";
        }
        BigDecimal diff = current.subtract(previous);
        BigDecimal percent = diff.multiply(new BigDecimal(100)).divide(previous.abs(), 1, RoundingMode.HALF_UP);
        
        String sign = percent.compareTo(BigDecimal.ZERO) > 0 ? "+" : "";
        return sign + percent.toString() + "%";
    }

    private void updateAllocationProgress() {
        BigDecimal assets = balanceSheetViewModel.getTotalAssets().getValue();
        BigDecimal liabs = balanceSheetViewModel.getTotalLiabilities().getValue();
        BigDecimal equity = balanceSheetViewModel.getTotalEquity().getValue();

        if (assets != null && liabs != null && equity != null) {
            boolean isNegativeNetWorth = equity.compareTo(BigDecimal.ZERO) < 0;
            BigDecimal maxVal = assets.max(liabs);

            totalAssetsProgress.setMax(maxVal.intValue());
            totalAssetsProgress.setProgress(assets.intValue());
            
            liabNetWorthProgress.setMax(maxVal.intValue());
            liabNetWorthProgress.setProgress(liabs.intValue());

            netWorthValue.setText(formatCurrency(equity));
            netWorthValue.setTextColor(getDefaultTextColor());

            int cardSecondaryColor = getThemeAttributeColor(R.attr.cardSecondaryBackgroundColor);

            if (isNegativeNetWorth) {
                // Highlight negative net worth in total assets bar track
                totalAssetsProgress.setTrackColor(ContextCompat.getColor(requireContext(), R.color.tertiary_fixed));
                
                // Show negative net worth on assets bar row
                if (negativeNetWorthPercentLabel != null) {
                    negativeNetWorthPercentLabel.setVisibility(View.VISIBLE);
                    int nwPercent = equity.abs().multiply(new BigDecimal(100))
                            .divide(assets.compareTo(BigDecimal.ZERO) > 0 ? assets : BigDecimal.ONE, RoundingMode.HALF_UP).intValue();
                    negativeNetWorthPercentLabel.setText(getString(R.string.label_net_worth_percent, -nwPercent));
                }
                if (netWorthPercentLabel != null) netWorthPercentLabel.setVisibility(View.INVISIBLE);
            } else {
                // Positive net worth in liab/equity bar track
                totalAssetsProgress.setTrackColor(cardSecondaryColor);
                liabNetWorthProgress.setTrackColor(ContextCompat.getColor(requireContext(), R.color.primary_fixed));
                
                if (negativeNetWorthPercentLabel != null) negativeNetWorthPercentLabel.setVisibility(View.GONE);
                if (netWorthPercentLabel != null) {
                    netWorthPercentLabel.setVisibility(View.VISIBLE);
                    netWorthPercentLabel.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_income));
                }
            }

            liabNetWorthValue.setText(formatCurrency(liabs));
            liabNetWorthValue.setTextColor(getDefaultTextColor());
            
            if (assets.compareTo(BigDecimal.ZERO) > 0) {
                int liabPercent = liabs.multiply(new BigDecimal(100))
                        .divide(assets, RoundingMode.HALF_UP).intValue();
                int equityPercent = 100 - liabPercent;
                
                if (liabPercentLabel != null) {
                    liabPercentLabel.setText(getString(R.string.label_liab_percent, liabPercent));
                }
                if (netWorthPercentLabel != null && !isNegativeNetWorth) {
                    netWorthPercentLabel.setText(getString(R.string.label_net_worth_percent, equityPercent));
                }
            }
        }
    }

    private int getThemeAttributeColor(int attr) {
        TypedValue typedValue = new TypedValue();
        requireContext().getTheme().resolveAttribute(attr, typedValue, true);
        return typedValue.data;
    }

    private int getDefaultTextColor() {
        return getThemeAttributeColor(R.attr.textColor);
    }

    private String formatCurrency(BigDecimal amount) {
        if (amount == null) return "$0";
        String formatted = String.format(Locale.getDefault(), "$%,.0f", amount.abs());
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            return "-" + formatted;
        }
        return formatted;
    }
}
