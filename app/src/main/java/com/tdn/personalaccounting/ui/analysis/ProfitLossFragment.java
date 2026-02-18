package com.tdn.personalaccounting.ui.analysis;

import android.os.Bundle;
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

import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieEntry;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.CategorySummary;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.ui.chart.FinancialBarChartHelper;
import com.tdn.personalaccounting.ui.chart.FinancialPieChartHelper;
import com.tdn.personalaccounting.util.IconUtils;
import com.tdn.personalaccounting.viewmodel.ProfitLossViewModel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProfitLossFragment extends Fragment {

    private ProfitLossViewModel viewModel;
    private HorizontalBarChart performanceChart;
    private TextView totalIncomeText, totalExpensesText, netIncomeText, netIncomeLabelText;
    private LinearLayout incomeContainer, expensesContainer, ratiosContainer;
    private PieChart incomePieChart, expensesPieChart;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profit_loss, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(ProfitLossViewModel.class);

        initViews(view);
        setupCharts();
        setupObservers();
    }

    private void initViews(View view) {
        performanceChart = view.findViewById(R.id.performance_chart);
        totalIncomeText = view.findViewById(R.id.total_income_detail_text_view);
        totalExpensesText = view.findViewById(R.id.total_expenses_detail_text_view);
        netIncomeLabelText = view.findViewById(R.id.net_income_label_text_view);
        netIncomeText = view.findViewById(R.id.net_income_total_text_view);
        incomeContainer = view.findViewById(R.id.income_container);
        expensesContainer = view.findViewById(R.id.expenses_container);
        ratiosContainer = view.findViewById(R.id.pl_ratios_container);
        incomePieChart = view.findViewById(R.id.income_pie_chart);
        expensesPieChart = view.findViewById(R.id.expenses_pie_chart);
    }

    private void setupCharts() {
        String[] labels = {getString(R.string.income_label), getString(R.string.expenses_and_net_income)};
        String[][] stackLabels = {null, {getString(R.string.expenses_label), getString(R.string.net_income)}};
        
        FinancialBarChartHelper.setup(performanceChart, requireContext(), labels);
        FinancialBarChartHelper.setupInteractions(performanceChart, requireContext(), labels, stackLabels, this::formatCurrency);
        
        FinancialPieChartHelper.setup(incomePieChart, requireContext(), this::formatCurrency);
        FinancialPieChartHelper.setup(expensesPieChart, requireContext(), this::formatCurrency);
    }

    private void setupObservers() {
        viewModel.getProfitLossData().observe(getViewLifecycleOwner(), data -> {
            updateBarChart(data);
            if (totalIncomeText != null) totalIncomeText.setText(formatCurrency(data.income));
            if (totalExpensesText != null) totalExpensesText.setText(formatCurrency(data.expenses));
            if (netIncomeText != null) {
                netIncomeText.setText(formatCurrency(data.netProfit));
                int statusColor = ContextCompat.getColor(requireContext(), 
                    data.netProfit.compareTo(BigDecimal.ZERO) >= 0 ? R.color.color_net_income : R.color.color_expenses);
                netIncomeText.setTextColor(statusColor);
                if (netIncomeLabelText != null) {
                    netIncomeLabelText.setTextColor(statusColor);
                }
            }
            updateRatios();
        });

        viewModel.getIncomeAccounts().observe(getViewLifecycleOwner(), accounts -> {
            updatePieChart(incomePieChart, getString(R.string.tab_income), accounts, Account.AccountType.INCOME);
            populateAccountList(incomeContainer, accounts, Account.AccountType.INCOME);
        });

        viewModel.getExpenseAccounts().observe(getViewLifecycleOwner(), accounts -> {
            updatePieChart(expensesPieChart, getString(R.string.tab_expenses), accounts, Account.AccountType.EXPENSE);
            populateAccountList(expensesContainer, accounts, Account.AccountType.EXPENSE);
        });
    }

    private void updateBarChart(ProfitLossViewModel.ProfitLossData data) {
        float incomePct = 0f, expensesPct = 0f, netIncomePct = 0f;
        if (data.income.compareTo(BigDecimal.ZERO) > 0) {
            incomePct = 100f;
            expensesPct = data.expenses.multiply(new BigDecimal(100)).divide(data.income, 2, RoundingMode.HALF_UP).floatValue();
            netIncomePct = data.netProfit.multiply(new BigDecimal(100)).divide(data.income, 2, RoundingMode.HALF_UP).floatValue();
        }

        List<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0f, incomePct, data.income));
        if (data.netProfit.compareTo(BigDecimal.ZERO) >= 0) {
            entries.add(new BarEntry(1f, new float[]{expensesPct, netIncomePct}, new BigDecimal[]{data.expenses, data.netProfit}));
        } else {
            entries.add(new BarEntry(1f, expensesPct, data.expenses));
        }

        int[] colors = {
                ContextCompat.getColor(requireContext(), R.color.color_income),
                ContextCompat.getColor(requireContext(), R.color.color_expenses),
                ContextCompat.getColor(requireContext(), R.color.color_net_income)
        };
        FinancialBarChartHelper.updateData(performanceChart, entries, getString(R.string.performance_summary), colors, ContextCompat.getColor(requireContext(), R.color.chart_text_color));
    }

    private void updatePieChart(PieChart chart, String label, List<CategorySummary> accounts, Account.AccountType type) {
        List<PieEntry> entries = new ArrayList<>();
        if (accounts != null) {
            for (CategorySummary summary : accounts) {
                float val = summary.getTotalAmount().abs().floatValue();
                if (val > 0) {
                    PieEntry entry = new PieEntry(val, summary.getCategoryName());
                    entry.setIcon(IconUtils.getAccountIcon(requireContext(), summary.getSvgPathData(), summary.getIconResId(), type));
                    entries.add(entry);
                }
            }
        }
        FinancialPieChartHelper.updateData(chart, entries, label, ContextCompat.getColor(requireContext(), R.color.chart_text_color));
    }

    private void populateAccountList(LinearLayout container, List<CategorySummary> accounts, Account.AccountType type) {
        container.removeAllViews();
        if (accounts == null) return;
        for (CategorySummary summary : accounts) {
            View itemView = getLayoutInflater().inflate(R.layout.item_balance_sheet_account, container, false);
            ((TextView) itemView.findViewById(R.id.account_name)).setText(summary.getCategoryName());
            ((TextView) itemView.findViewById(R.id.account_balance)).setText(formatCurrency(summary.getTotalAmount()));
            
            ImageView iconView = itemView.findViewById(R.id.account_icon);
            if (iconView != null) {
                iconView.setImageDrawable(IconUtils.getAccountIcon(requireContext(), summary.getSvgPathData(), summary.getIconResId(), type));
            }
            
            container.addView(itemView);
        }
    }

    private void updateRatios() {
        ratiosContainer.removeAllViews();
        ProfitLossViewModel.ProfitLossData data = viewModel.getProfitLossData().getValue();
        if (data == null || data.income.compareTo(BigDecimal.ZERO) <= 0) return;

        BigDecimal margin = data.netProfit.multiply(new BigDecimal(100)).divide(data.income, 2, RoundingMode.HALF_UP);
        addRatioItem(getString(R.string.net_income_margin), String.format(Locale.getDefault(), "%.1f%%", margin.floatValue()), getString(R.string.net_income_margin_desc));
        addRatioItem(getString(R.string.savings_ratio), String.format(Locale.getDefault(), "%.1f%%", margin.floatValue()), getString(R.string.savings_ratio_desc));
    }

    private void addRatioItem(String name, String value, String desc) {
        View view = getLayoutInflater().inflate(R.layout.item_ratio, ratiosContainer, false);
        ((TextView) view.findViewById(R.id.ratio_name)).setText(name);
        ((TextView) view.findViewById(R.id.ratio_value)).setText(value);
        ((TextView) view.findViewById(R.id.ratio_description)).setText(desc);
        ratiosContainer.addView(view);
        
        View spacer = new View(requireContext());
        spacer.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 24));
        ratiosContainer.addView(spacer);
    }

    private String formatCurrency(BigDecimal amount) {
        return String.format(Locale.getDefault(), getString(R.string.currency_format), amount != null ? amount : BigDecimal.ZERO);
    }
}
