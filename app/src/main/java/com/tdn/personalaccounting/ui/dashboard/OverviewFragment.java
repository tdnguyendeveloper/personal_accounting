package com.tdn.personalaccounting.ui.dashboard;

import android.os.Bundle;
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

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.BalanceSheetData;
import com.tdn.personalaccounting.model.ProfitLossData;
import com.tdn.personalaccounting.model.ReportingContext;
import com.tdn.personalaccounting.ui.settings.ProfileManagementDialog;
import com.tdn.personalaccounting.util.ChartColorUtils;
import com.tdn.personalaccounting.util.DateRangeUtil;
import com.tdn.personalaccounting.viewmodel.BalanceSheetViewModel;
import com.tdn.personalaccounting.viewmodel.ProfitLossViewModel;
import com.tdn.personalaccounting.viewmodel.SettingsViewModel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * High-end "Editorial Ledger" Dashboard.
 * Follows DESIGN_dashboard.md and foundation-based normalization logic.
 */
public class OverviewFragment extends Fragment {

    private static final BigDecimal HUNDRED = new BigDecimal(100);

    private TextView netWorthValue;
    private TextView netWorthLabel;
    private View netWorthCard;
    private TextView netWorthTrendPercentLabel;
    private ImageView netWorthTrendIcon;
    private TextView assetsTrendLabel, liabilitiesTrendLabel;

    private TextView netSavingsValue;
    private TextView netSavingsLabel;
    private TextView netSavingsTrendPercentLabel;
    private ImageView netSavingsTrendIcon;
    private TextView incomeTrendLabel, expensesTrendLabel;

    private TextView flowIncomeTitle, flowIncomeValue, flowExpenseTitle, flowExpenseValue, flowDateRangeLabel;
    private TextView capitalAssetsTitle, capitalLiabilitiesTitle, capitalAssetsValue, capitalLiabilitiesValue;
    private LinearProgressIndicator incomeProgressIndicator, expenseProgressIndicator;
    private TextView flowIncomePercentLabel, negativeSavingsPercentLabel;
    private TextView flowExpensePercentLabel, savingsPercentLabel;

    private LinearProgressIndicator capitalAssetsProgressIndicator, capitalLiabilitiesProgressIndicator;
    private TextView capitalAssetsPercentLabel, negativeNetWorthPercentLabel;
    private TextView capitalLiabilitiesPercentLabel, netWorthPercentLabel;

    private ImageView profileImageView;

    private BalanceSheetViewModel balanceSheetViewModel;
    private ProfitLossViewModel profitLossViewModel;
    private SettingsViewModel settingsViewModel;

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
        settingsViewModel = provider.get(SettingsViewModel.class);

        initViews(view);
        setupObservers();

        balanceSheetViewModel.selectPeriod(DateRangeUtil.PERIOD_CURRENT);
        profitLossViewModel.selectPeriod(DateRangeUtil.PERIOD_THIS_MONTH, getString(R.string.period_this_month));
    }

    @Override
    public void onResume() {
        super.onResume();
        if (balanceSheetViewModel != null) balanceSheetViewModel.refresh();
        if (profitLossViewModel != null) profitLossViewModel.refresh();
    }

    private void initViews(View view) {
        profileImageView = view.findViewById(R.id.profile_image);
        View profileImageContainer = view.findViewById(R.id.profile_image_container);
        if (profileImageContainer != null) {
            profileImageContainer.setOnClickListener(v -> {
                ProfileManagementDialog dialog = ProfileManagementDialog.newInstance(false);
                dialog.setViewModel(settingsViewModel);
                dialog.show(getChildFragmentManager(), "PROFILE_MGMT");
            });
        }
        netWorthValue = view.findViewById(R.id.net_worth_value);
        netWorthLabel = view.findViewById(R.id.net_worth_label);
        netWorthCard = view.findViewById(R.id.net_worth_card);
        netWorthTrendPercentLabel = view.findViewById(R.id.net_worth_trend_percent);
        netWorthTrendIcon = view.findViewById(R.id.net_worth_trend_icon);
        assetsTrendLabel = view.findViewById(R.id.assets_trend);
        liabilitiesTrendLabel = view.findViewById(R.id.liabilities_trend);

        netSavingsValue = view.findViewById(R.id.net_savings_value);
        netSavingsLabel = view.findViewById(R.id.net_savings_label);
        netSavingsTrendPercentLabel = view.findViewById(R.id.net_savings_trend_percent);
        netSavingsTrendIcon = view.findViewById(R.id.net_savings_trend_icon);
        incomeTrendLabel = view.findViewById(R.id.income_trend);
        expensesTrendLabel = view.findViewById(R.id.expenses_trend);

        flowIncomeTitle = view.findViewById(R.id.flow_income_label);
        flowIncomeValue = view.findViewById(R.id.flow_income_value);
        flowExpenseTitle = view.findViewById(R.id.flow_outflow_savings_label);
        flowExpenseValue = view.findViewById(R.id.flow_outflow_savings_value);
        flowDateRangeLabel = view.findViewById(R.id.flow_date_range);
        incomeProgressIndicator = view.findViewById(R.id.income_progress);
        expenseProgressIndicator = view.findViewById(R.id.outflow_savings_progress);
        flowIncomePercentLabel = view.findViewById(R.id.total_income_percent_label);
        negativeSavingsPercentLabel = view.findViewById(R.id.negative_savings_percent_label);
        flowExpensePercentLabel = view.findViewById(R.id.expense_percent_label);
        savingsPercentLabel = view.findViewById(R.id.savings_percent_label);

        capitalAssetsTitle = view.findViewById(R.id.capital_assets_label);
        capitalAssetsValue = view.findViewById(R.id.total_assets_value);
        capitalLiabilitiesTitle = view.findViewById(R.id.capital_liabilities_label);
        capitalLiabilitiesValue = view.findViewById(R.id.liab_net_worth_value);
        capitalAssetsProgressIndicator = view.findViewById(R.id.total_assets_progress);
        capitalLiabilitiesProgressIndicator = view.findViewById(R.id.liab_net_worth_progress);
        capitalAssetsPercentLabel = view.findViewById(R.id.total_assets_percent_label);
        negativeNetWorthPercentLabel = view.findViewById(R.id.negative_net_worth_percent_label);
        capitalLiabilitiesPercentLabel = view.findViewById(R.id.liab_percent_label);
        netWorthPercentLabel = view.findViewById(R.id.net_worth_percent_label);
        setCurrentMonthFlowDates();
    }

    private void setCurrentMonthFlowDates() {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat(getString(R.string.date_format_range), Locale.getDefault());
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        String startDate = dateFormat.format(calendar.getTime());
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
        String endDate = dateFormat.format(calendar.getTime());
        if (flowDateRangeLabel != null) {
            flowDateRangeLabel.setText(getString(R.string.date_range_format, startDate, endDate));
        }
    }

    private void setupObservers() {
        settingsViewModel.getProfileIcon().observe(getViewLifecycleOwner(), iconName -> {
            if (profileImageView != null && iconName != null) {
                com.tdn.personalaccounting.util.IconUtils.setProfileIcon(profileImageView, iconName);
            }
        });

        balanceSheetViewModel.getBalanceSheetData().observe(getViewLifecycleOwner(), data -> {
            updateAllocationProgress(data);
            updateNetWorthTrend(data);
        });

        balanceSheetViewModel.getPrevQuarterAssets().observe(getViewLifecycleOwner(), assets -> updateNetWorthTrend(balanceSheetViewModel.getBalanceSheetData().getValue()));
        balanceSheetViewModel.getPrevQuarterLiabilities().observe(getViewLifecycleOwner(), liabilities -> updateNetWorthTrend(balanceSheetViewModel.getBalanceSheetData().getValue()));

        profitLossViewModel.getProfitLossData().observe(getViewLifecycleOwner(), this::updateMonthlyFlow);
        
        profitLossViewModel.getLastMonthProfitLossData().observe(getViewLifecycleOwner(), data -> updateProfitLossTrends());
        profitLossViewModel.getThisMonthProfitLossData().observe(getViewLifecycleOwner(), data -> updateProfitLossTrends());

        settingsViewModel.getReportingContext().observe(getViewLifecycleOwner(), context -> {
            com.tdn.personalaccounting.model.BalanceSheetData bsData = balanceSheetViewModel.getBalanceSheetData().getValue();
            if (bsData != null) {
                updateAllocationProgress(bsData);
                updateNetWorthTrend(bsData);
            }
            updateMonthlyFlow(profitLossViewModel.getProfitLossData().getValue());
            updateProfitLossTrends();
        });
    }

    private void updateMonthlyFlow(ProfitLossData profitLossData) {
        if (profitLossData == null) return;

        FinancialData financialMetrics = new FinancialData.Builder()
                .inflow(profitLossData.income)
                .outflow(profitLossData.expenses)
                .net(profitLossData.netProfit)
                .build();

        FinancialViews financialViews = new FinancialViews.Builder().bars(incomeProgressIndicator, expenseProgressIndicator).titles(flowIncomeTitle, flowExpenseTitle).labels(flowIncomePercentLabel, flowExpensePercentLabel).netLabels(savingsPercentLabel, negativeSavingsPercentLabel).build();

        FinancialLabels financialStrings = new FinancialLabels.Builder().inflow(R.string.total_income, R.string.income_label, R.string.label_total_income_percent, R.string.label_income_percent).outflow(R.string.total_expenses, R.string.expenses_label, R.string.label_total_expenses_percent, R.string.label_exp_percent).net(R.string.label_savings_percent).build();

        FinancialPalette financialPalette = new FinancialPalette.Builder().colors(ContextCompat.getColor(requireContext(), R.color.color_income), ContextCompat.getColor(requireContext(), R.color.color_expenses)).tracks(getThemeAttributeColor(R.attr.cardSecondaryBackgroundColor), getThemeAttributeColor(R.attr.cardBackgroundColor)).build();

        renderFinancialSection(financialMetrics, financialViews, financialStrings, financialPalette);

        boolean isNegative = profitLossData.netProfit.signum() < 0;
        netSavingsValue.setText(formatCurrency(profitLossData.netProfit));
        netSavingsValue.setTextColor(isNegative ? ContextCompat.getColor(requireContext(), R.color.color_expenses) : ContextCompat.getColor(requireContext(), R.color.color_income));

        if (netSavingsLabel != null) {
            netSavingsLabel.setText(isNegative ? R.string.desc_net_result : R.string.net_savings_label_caps);
        }

        flowIncomeValue.setText(formatCurrency(profitLossData.income));
        flowExpenseValue.setText(formatCurrency(profitLossData.expenses));
        flowIncomeValue.setTextColor(getDefaultTextColor());
        flowExpenseValue.setTextColor(getDefaultTextColor());
    }

    private void updateAllocationProgress(com.tdn.personalaccounting.model.BalanceSheetData data) {
        if (data == null) return;
        BigDecimal totalAssets = data.totalAssets;
        BigDecimal totalLiabilities = data.totalLiabilities;
        BigDecimal netWorth = data.totalEquity;

        FinancialData financialMetrics = new FinancialData.Builder().inflow(totalAssets).outflow(totalLiabilities).net(netWorth).build();

        FinancialViews financialViews = new FinancialViews.Builder().bars(capitalAssetsProgressIndicator, capitalLiabilitiesProgressIndicator).titles(capitalAssetsTitle, capitalLiabilitiesTitle).labels(capitalAssetsPercentLabel, capitalLiabilitiesPercentLabel).netLabels(netWorthPercentLabel, negativeNetWorthPercentLabel).build();

        FinancialLabels financialStrings = new FinancialLabels.Builder().inflow(R.string.total_assets, R.string.assets, R.string.label_total_assets_percent, R.string.label_assets_percent).outflow(R.string.total_liabilities, R.string.liabilities, R.string.label_total_liabilities_percent, R.string.label_liab_percent).net(R.string.label_net_worth_percent).build();

        FinancialPalette financialPalette = new FinancialPalette.Builder().colors(ContextCompat.getColor(requireContext(), R.color.color_assets), ContextCompat.getColor(requireContext(), R.color.color_liabilities)).tracks(getThemeAttributeColor(R.attr.cardSecondaryBackgroundColor), ContextCompat.getColor(requireContext(), R.color.liabilities_fixed)).build();

        renderFinancialSection(financialMetrics, financialViews, financialStrings, financialPalette);

        boolean isNegative = netWorth.signum() < 0;
        int netWorthTextColor = isNegative ? ContextCompat.getColor(requireContext(), R.color.color_expenses) : ContextCompat.getColor(requireContext(), R.color.color_assets);
        netWorthValue.setText(formatCurrency(netWorth));
        netWorthValue.setTextColor(netWorthTextColor);

        if (netWorthLabel != null) {
            netWorthLabel.setText(isNegative ? R.string.net_deficit_label_caps : R.string.net_worth_label_caps);
        }

        if (netWorthCard instanceof MaterialCardView) {
            int bgColor = isNegative ? ContextCompat.getColor(requireContext(), R.color.tertiary_fixed) : getThemeAttributeColor(R.attr.cardBackgroundColor);
            ((MaterialCardView) netWorthCard).setCardBackgroundColor(bgColor);
        }

        capitalAssetsValue.setText(formatCurrency(totalAssets));
        capitalLiabilitiesValue.setText(formatCurrency(totalLiabilities));
    }

    private void renderFinancialSection(FinancialData metrics, FinancialViews views, FinancialLabels labels, FinancialPalette palette) {
        BigDecimal absInflow = metrics.getInflow().abs();
        BigDecimal absOutflow = metrics.getOutflow().abs();
        BigDecimal absNetResult = metrics.getNet().abs();
        BigDecimal maxMagnitude = absInflow.max(absOutflow).max(absNetResult);

        if (maxMagnitude.signum() <= 0) {
            views.getInflowBar().setProgress(0);
            views.getOutflowBar().setProgress(0);
            return;
        }

        int inflowPercentValue = absInflow.multiply(HUNDRED).divide(maxMagnitude, RoundingMode.HALF_UP).intValue();
        int outflowPercentValue = absOutflow.multiply(HUNDRED).divide(maxMagnitude, RoundingMode.HALF_UP).intValue();
        int netPercentValue = absNetResult.multiply(HUNDRED).divide(maxMagnitude, RoundingMode.HALF_UP).intValue();

        if (metrics.getNet().signum() >= 0) {
            // SURPLUS Case: Inflow is the foundation
            int indicatorColor1 = (metrics.getInflow().signum() >= 0) ? palette.getInflowColor() : palette.getOutflowColor();
            int trackColor1 = (metrics.getInflow().signum() >= 0) ? palette.getInflowTrackDefault() : ChartColorUtils.getAlphaColor(palette.getOutflowColor(), 0.2f);
            configureProgress(views.getInflowBar(), indicatorColor1, trackColor1, inflowPercentValue);

            int indicatorColor2 = (metrics.getOutflow().signum() >= 0) ? palette.getOutflowColor() : palette.getInflowColor();
            int trackColor2 = palette.getOutflowTrackDefault();
            configureProgress(views.getOutflowBar(), indicatorColor2, trackColor2, outflowPercentValue);

            syncLabels(views, labels.getInflowFoundationTitle(), labels.getOutflowRelativeTitle(), labels.getInflowFoundationPercentLabel(), inflowPercentValue, labels.getOutflowRelativePercentLabel(), outflowPercentValue, views.getNetPlusLabel(), views.getNetMinusLabel(), labels.getNetResultLabel(), netPercentValue);
        } else {
            // DEFICIT Case: Outflow is the foundation
            int indicatorColor1 = palette.getInflowColor();
            int trackColor1 = ChartColorUtils.getAlphaColor(palette.getOutflowColor(), 0.2f);
            configureProgress(views.getInflowBar(), indicatorColor1, trackColor1, inflowPercentValue);

            int indicatorColor2 = palette.getOutflowColor();
            int trackColor2 = palette.getOutflowTrackDefault();
            configureProgress(views.getOutflowBar(), indicatorColor2, trackColor2, outflowPercentValue);

            syncLabels(views, labels.getInflowRelativeTitle(), labels.getOutflowFoundationTitle(), labels.getInflowRelativePercentLabel(), inflowPercentValue, labels.getOutflowFoundationPercentLabel(), outflowPercentValue, views.getNetMinusLabel(), views.getNetPlusLabel(), labels.getNetResultLabel(), -netPercentValue);
        }
    }

    private void syncLabels(FinancialViews views, int inflowTitleRes, int outflowTitleRes, int inflowLabelRes, int inflowPercent, int outflowLabelRes, int outflowPercent, TextView activeNetLabel, TextView inactiveNetLabel, int netLabelResourceId, int netPercentValue) {
        if (views.getInflowTitle() != null)
            views.getInflowTitle().setText(getString(inflowTitleRes));
        if (views.getOutflowTitle() != null)
            views.getOutflowTitle().setText(getString(outflowTitleRes));

        views.getInflowPercentLabel().setText(getString(inflowLabelRes, inflowPercent));
        views.getOutflowPercentLabel().setText(getString(outflowLabelRes, outflowPercent));

        if (activeNetLabel != null) {
            activeNetLabel.setVisibility(View.VISIBLE);
            activeNetLabel.setText(getString(netLabelResourceId, netPercentValue));
        }
        if (inactiveNetLabel != null) inactiveNetLabel.setVisibility(View.GONE);
    }

    private void configureProgress(LinearProgressIndicator progressIndicator, int indicatorColor, int trackColor, int progressValue) {
        progressIndicator.setIndicatorColor(indicatorColor);
        progressIndicator.setTrackColor(trackColor);
        progressIndicator.setProgress(progressValue);
    }

    private void updateNetWorthTrend(com.tdn.personalaccounting.model.BalanceSheetData data) {
        if (data == null) return;
        BigDecimal totalAssets = data.totalAssets;
        BigDecimal totalLiabilities = data.totalLiabilities;
        BigDecimal previousAssets = balanceSheetViewModel.getPrevQuarterAssets().getValue();
        BigDecimal previousLiabilities = balanceSheetViewModel.getPrevQuarterLiabilities().getValue();

        if (totalAssets != null && totalLiabilities != null && previousAssets != null && previousLiabilities != null) {
            applyTrendWithIcon(netWorthTrendPercentLabel, netWorthTrendIcon, totalAssets.subtract(totalLiabilities), previousAssets.subtract(previousLiabilities), " " + getString(R.string.vs_label, getString(R.string.label_lq)));
            
            applySecondaryTrendLabel(assetsTrendLabel, R.string.assets, totalAssets, previousAssets, true);
            applySecondaryTrendLabel(liabilitiesTrendLabel, R.string.liabilities, totalLiabilities, previousLiabilities, false);
        }
    }

    private void updateProfitLossTrends() {
        ProfitLossData currentMonthData = profitLossViewModel.getThisMonthProfitLossData().getValue();
        ProfitLossData lastMonthData = profitLossViewModel.getLastMonthProfitLossData().getValue();
        if (currentMonthData != null && lastMonthData != null) {
            applyTrendWithIcon(netSavingsTrendPercentLabel, netSavingsTrendIcon, currentMonthData.netProfit, lastMonthData.netProfit, " " + getString(R.string.vs_label, getString(R.string.label_lm)));

            applySecondaryTrendLabel(incomeTrendLabel, R.string.income_label, currentMonthData.income, lastMonthData.income, true);
            applySecondaryTrendLabel(expensesTrendLabel, R.string.expenses_label, currentMonthData.expenses, lastMonthData.expenses, false);
        }
    }

    private void applySecondaryTrendLabel(TextView label, int titleRes, BigDecimal current, BigDecimal previous, boolean isPositiveGood) {
        if (label == null || current == null || previous == null) return;
        
        String trend = calculateTrendPercentageString(current, previous);
        // Display only the percentage trend as requested by the user
        String text = getString(titleRes) + " (" + trend + ")";
        label.setText(text);

        int signum = current.subtract(previous).signum();
        int color;
        if (signum == 0) {
            color = getDefaultTextColor();
        } else {
            boolean isGood = (signum > 0) == isPositiveGood;
            color = ContextCompat.getColor(requireContext(), isGood ? R.color.primary : R.color.tertiary);
        }
        label.setTextColor(color);
    }

    private void applyTrendWithIcon(TextView trendPercentLabel, ImageView trendIconView, BigDecimal currentValue, BigDecimal previousValue, String periodSuffix) {
        String trendPercentageString = calculateTrendPercentageString(currentValue, previousValue);
        trendPercentLabel.setText(getString(R.string.concatenated_text, trendPercentageString, periodSuffix));
        int trendSignum = currentValue.subtract(previousValue).signum();
        int trendColor = trendSignum > 0 ? ContextCompat.getColor(requireContext(), R.color.primary) : (trendSignum < 0 ? ContextCompat.getColor(requireContext(), R.color.tertiary) : getDefaultTextColor());
        trendPercentLabel.setTextColor(trendColor);
        if (trendIconView != null) {
            trendIconView.setImageResource(trendSignum > 0 ? R.drawable.ic_trending_up : (trendSignum < 0 ? R.drawable.ic_trending_down : R.drawable.ic_assessment_black_24dp));
            trendIconView.setColorFilter(trendColor);
        }
    }

    private String calculateTrendPercentageString(BigDecimal currentValue, BigDecimal previousValue) {
        if (previousValue == null || previousValue.signum() == 0) return "+0.0%";
        BigDecimal percentageValue = currentValue.subtract(previousValue).multiply(HUNDRED).divide(previousValue.abs(), 1, RoundingMode.HALF_UP);
        return (percentageValue.signum() > 0 ? "+" : "") + percentageValue + "%";
    }

    private int getThemeAttributeColor(int attributeResourceId) {
        TypedValue typedValue = new TypedValue();
        requireContext().getTheme().resolveAttribute(attributeResourceId, typedValue, true);
        return typedValue.data;
    }

    private int getDefaultTextColor() {
        return getThemeAttributeColor(R.attr.textColor);
    }

    private String formatCurrency(BigDecimal amountValue) {
        if (amountValue == null) amountValue = BigDecimal.ZERO;

        ReportingContext context = settingsViewModel.getReportingContext().getValue();
        String currencyCode = context != null ? context.currencyCode : "USD";
        BigDecimal rate = context != null ? context.rate : BigDecimal.ONE;

        BigDecimal displayAmount = amountValue.multiply(rate);

        return com.tdn.personalaccounting.util.CurrencyUtils.formatAmount(displayAmount, currencyCode);
    }
}
