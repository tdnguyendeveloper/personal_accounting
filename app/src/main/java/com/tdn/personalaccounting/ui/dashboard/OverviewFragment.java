package com.tdn.personalaccounting.ui.dashboard;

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
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.ViewModelProvider;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.util.DateRangeUtil;
import com.tdn.personalaccounting.viewmodel.BalanceSheetViewModel;
import com.tdn.personalaccounting.viewmodel.ProfitLossViewModel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class OverviewFragment extends Fragment {

    private TextView netWorthValue, totalAssetsValue, totalLiabilitiesValue;
    private TextView netWorthTrend, totalAssetsTrend, totalLiabilitiesTrend;
    private TextView snapshotComparisonNote;
    
    private TextView netIncomeValue, incomeValue, expenseValue;
    private TextView netIncomeTrend, totalIncomeTrend, totalExpensesTrend;
    private TextView performanceComparisonNote;
    private TextView performanceTitle;
    
    private LinearLayout ratiosContainer;
    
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

        balanceSheetViewModel.selectPeriod(DateRangeUtil.PERIOD_CURRENT);
        profitLossViewModel.selectPeriod(DateRangeUtil.PERIOD_THIS_MONTH, getString(R.string.period_this_month));
    }

    private void initViews(View view) {
        netWorthValue = view.findViewById(R.id.net_worth_value);
        netWorthTrend = view.findViewById(R.id.net_worth_trend);
        totalAssetsValue = view.findViewById(R.id.total_assets_value);
        totalAssetsTrend = view.findViewById(R.id.total_assets_trend);
        totalLiabilitiesValue = view.findViewById(R.id.total_liabilities_value);
        totalLiabilitiesTrend = view.findViewById(R.id.total_liabilities_trend);
        snapshotComparisonNote = view.findViewById(R.id.snapshot_comparison_note);
        
        performanceTitle = view.findViewById(R.id.performance_title);
        netIncomeValue = view.findViewById(R.id.net_income_value);
        netIncomeTrend = view.findViewById(R.id.net_income_trend);
        incomeValue = view.findViewById(R.id.income_value);
        totalIncomeTrend = view.findViewById(R.id.total_income_trend);
        expenseValue = view.findViewById(R.id.expense_value);
        totalExpensesTrend = view.findViewById(R.id.total_expenses_trend);
        performanceComparisonNote = view.findViewById(R.id.performance_comparison_note);
        
        ratiosContainer = view.findViewById(R.id.dashboard_ratios_container);

        if (performanceTitle != null) {
            performanceTitle.setText(R.string.net_income_this_month);
        }
    }

    private void setupObservers() {
        balanceSheetViewModel.getTotalAssets().observe(getViewLifecycleOwner(), assets -> {
            totalAssetsValue.setText(formatCurrency(assets));
            updateRatios();
        });
        balanceSheetViewModel.getTotalLiabilities().observe(getViewLifecycleOwner(), liabs -> {
            totalLiabilitiesValue.setText(formatCurrency(liabs));
            updateRatios();
        });
        balanceSheetViewModel.getTotalEquity().observe(getViewLifecycleOwner(), equity -> 
            netWorthValue.setText(formatCurrency(equity)));

        // Observe ProfitLossData from switchMap based on selectedPeriod
        profitLossViewModel.getProfitLossData().observe(getViewLifecycleOwner(), data -> {
            if (data != null) {
                netIncomeValue.setText(formatCurrency(data.netProfit));
                incomeValue.setText(formatCurrency(data.income));
                expenseValue.setText(formatCurrency(data.expenses));
                
                // Set color based on profit or loss
                netIncomeValue.setTextColor(ContextCompat.getColor(requireContext(), 
                    data.netProfit.compareTo(BigDecimal.ZERO) >= 0 ? R.color.color_income : R.color.color_expenses));
                
                updateRatios();
            }
        });

        setupTrendObservers();
    }

    private void setupTrendObservers() {
        String lastQuarterLabel = getLastQuarterLabel();
        String lastMonthLabel = getLastMonthLabel();
        
        snapshotComparisonNote.setText(getString(R.string.vs_label, lastQuarterLabel));
        performanceComparisonNote.setText(getString(R.string.vs_label, lastMonthLabel));

        // Assets Trend
        observeTrend(balanceSheetViewModel.getTotalAssets(), 
                   balanceSheetViewModel.getPrevQuarterAssets(),
                   totalAssetsTrend, false);
        
        // Liabilities Trend
        observeTrend(balanceSheetViewModel.getTotalLiabilities(), 
                   balanceSheetViewModel.getPrevQuarterLiabilities(),
                   totalLiabilitiesTrend, true);

        // Net Worth Trend
        observeNetWorthTrend();

        // P&L Trends - compare current month vs last month
        LiveData<ProfitLossViewModel.ProfitLossData> curPL = profitLossViewModel.getProfitLossData();
        LiveData<ProfitLossViewModel.ProfitLossData> prevPL = profitLossViewModel.getLastMonthProfitLossData();
        
        MediatorLiveData<Void> plTrendMediator = new MediatorLiveData<>();
        plTrendMediator.addSource(curPL, data -> updatePLTrends(curPL.getValue(), prevPL.getValue()));
        plTrendMediator.addSource(prevPL, data -> updatePLTrends(curPL.getValue(), prevPL.getValue()));
        plTrendMediator.observe(getViewLifecycleOwner(), v -> {});
    }

    private void observeTrend(LiveData<BigDecimal> current, LiveData<BigDecimal> previous, TextView view, boolean isLiability) {
        MediatorLiveData<Void> mediator = new MediatorLiveData<>();
        mediator.addSource(current, v -> updateTrend(view, current.getValue(), previous.getValue(), isLiability));
        mediator.addSource(previous, v -> updateTrend(view, current.getValue(), previous.getValue(), isLiability));
        mediator.observe(getViewLifecycleOwner(), v -> {});
    }

    private void observeNetWorthTrend() {
        LiveData<BigDecimal> curAssets = balanceSheetViewModel.getTotalAssets();
        LiveData<BigDecimal> curLiabs = balanceSheetViewModel.getTotalLiabilities();
        LiveData<BigDecimal> prevAssets = balanceSheetViewModel.getPrevQuarterAssets();
        LiveData<BigDecimal> prevLiabs = balanceSheetViewModel.getPrevQuarterLiabilities();

        MediatorLiveData<Void> mediator = new MediatorLiveData<>();
        Runnable update = () -> {
            if (curAssets.getValue() != null && curLiabs.getValue() != null && prevAssets.getValue() != null && prevLiabs.getValue() != null) {
                BigDecimal curNW = curAssets.getValue().subtract(curLiabs.getValue());
                BigDecimal prevNW = prevAssets.getValue().subtract(prevLiabs.getValue());
                updateTrend(netWorthTrend, curNW, prevNW, false);
            }
        };
        mediator.addSource(curAssets, v -> update.run());
        mediator.addSource(curLiabs, v -> update.run());
        mediator.addSource(prevAssets, v -> update.run());
        mediator.addSource(prevLiabs, v -> update.run());
        mediator.observe(getViewLifecycleOwner(), v -> {});
    }

    private void updatePLTrends(ProfitLossViewModel.ProfitLossData cur, ProfitLossViewModel.ProfitLossData prev) {
        if (cur != null && prev != null) {
            updateTrend(netIncomeTrend, cur.netProfit, prev.netProfit, false);
            updateTrend(totalIncomeTrend, cur.income, prev.income, false);
            updateTrend(totalExpensesTrend, cur.expenses, prev.expenses, true);
        }
    }

    private String getLastQuarterLabel() {
        Calendar cal = Calendar.getInstance();
        int currentQuarter = (cal.get(Calendar.MONTH) / 3) + 1;
        if (currentQuarter == 1) return "Q4 " + (cal.get(Calendar.YEAR) - 1);
        return "Q" + (currentQuarter - 1) + " " + cal.get(Calendar.YEAR);
    }

    private String getLastMonthLabel() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, -1);
        return new SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(cal.getTime());
    }

    private void updateTrend(TextView trendView, BigDecimal current, BigDecimal previous, boolean isLiabilityOrExpense) {
        if (current == null || previous == null || previous.compareTo(BigDecimal.ZERO) == 0) {
            trendView.setText("");
            return;
        }

        BigDecimal diff = current.subtract(previous);
        BigDecimal pctChange = diff.multiply(new BigDecimal(100)).divide(previous.abs(), 1, RoundingMode.HALF_UP);
        
        String sign = diff.compareTo(BigDecimal.ZERO) >= 0 ? "+" : "";
        trendView.setText(String.format(Locale.getDefault(), "%s%.1f%%", sign, pctChange.floatValue()));

        boolean isPositive = diff.compareTo(BigDecimal.ZERO) >= 0;
        boolean isGood = isLiabilityOrExpense ? !isPositive : isPositive;
        trendView.setTextColor(ContextCompat.getColor(requireContext(), isGood ? R.color.color_income : R.color.color_expenses));
    }

    private void updateRatios() {
        ratiosContainer.removeAllViews();
        BigDecimal assets = balanceSheetViewModel.getTotalAssets().getValue();
        BigDecimal liabs = balanceSheetViewModel.getTotalLiabilities().getValue();
        BigDecimal equity = balanceSheetViewModel.getTotalEquity().getValue();
        ProfitLossViewModel.ProfitLossData plData = profitLossViewModel.getProfitLossData().getValue();

        if (assets != null && assets.compareTo(BigDecimal.ZERO) > 0 && liabs != null) {
            addRatioItem(getString(R.string.current_ratio), 
                       String.format(Locale.getDefault(), "%.2f", assets.divide(liabs.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ONE : liabs, 2, RoundingMode.HALF_UP).floatValue()), 
                       getString(R.string.current_ratio_desc));
            
            addRatioItem(getString(R.string.debt_to_assets), 
                       String.format(Locale.getDefault(), "%.1f%%", liabs.multiply(new BigDecimal(100)).divide(assets, 1, RoundingMode.HALF_UP).floatValue()), 
                       getString(R.string.debt_to_assets_desc));
        }
        if (equity != null && equity.compareTo(BigDecimal.ZERO) > 0 && liabs != null) {
            addRatioItem(getString(R.string.debt_to_equity), 
                       String.format(Locale.getDefault(), "%.1f%%", liabs.multiply(new BigDecimal(100)).divide(equity, 1, RoundingMode.HALF_UP).floatValue()), 
                       getString(R.string.debt_to_equity_desc));
        }
        if (plData != null && plData.income.compareTo(BigDecimal.ZERO) > 0) {
            addRatioItem(getString(R.string.savings_ratio), 
                       String.format(Locale.getDefault(), "%.1f%%", plData.netProfit.multiply(new BigDecimal(100)).divide(plData.income, 1, RoundingMode.HALF_UP).floatValue()), 
                       getString(R.string.savings_ratio_desc));
        }
    }

    private void addRatioItem(String name, String value, String desc) {
        View view = getLayoutInflater().inflate(R.layout.item_ratio, ratiosContainer, false);
        ((TextView) view.findViewById(R.id.ratio_name)).setText(name);
        ((TextView) view.findViewById(R.id.ratio_value)).setText(value);
        ((TextView) view.findViewById(R.id.ratio_description)).setText(desc);
        ratiosContainer.addView(view);
    }

    private String formatCurrency(BigDecimal amount) {
        return String.format(Locale.getDefault(), getString(R.string.currency_format), amount != null ? amount : BigDecimal.ZERO);
    }
}
