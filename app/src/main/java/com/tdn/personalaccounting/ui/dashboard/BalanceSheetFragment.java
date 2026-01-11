package com.tdn.personalaccounting.ui.dashboard;

import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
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
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.AccountWithBalance;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.util.PeriodFilterHelper;
import com.tdn.personalaccounting.viewmodel.MainViewModel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BalanceSheetFragment extends Fragment {

    private MainViewModel viewModel;
    private PeriodFilterHelper periodFilterHelper;
    private TextView netWorthTextView;
    private TextView assetsTextView;
    private TextView liabilitiesTextView;
    private LinearLayout assetsContainer;
    private LinearLayout liabilitiesContainer;
    private TextView totalAssetsTextView;
    private TextView totalLiabilitiesEquityDetailTextView;
    private TextView equityTextView;
    private PieChart assetsPieChart;
    private PieChart liabilitiesPieChart;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_balance_sheet, container, false);

        netWorthTextView = root.findViewById(R.id.net_worth_text_view);
        assetsTextView = root.findViewById(R.id.assets_text_view);
        liabilitiesTextView = root.findViewById(R.id.liabilities_text_view);
        assetsContainer = root.findViewById(R.id.assets_container);
        liabilitiesContainer = root.findViewById(R.id.liabilities_container);
        totalAssetsTextView = root.findViewById(R.id.balance_sheet_total_assets);
        totalLiabilitiesEquityDetailTextView = root.findViewById(R.id.balance_sheet_total_liabilities_equity);
        equityTextView = root.findViewById(R.id.balance_sheet_equity);
        assetsPieChart = root.findViewById(R.id.assets_pie_chart);
        liabilitiesPieChart = root.findViewById(R.id.liabilities_pie_chart);

        setupPieChart(assetsPieChart);
        setupPieChart(liabilitiesPieChart);

        MaterialButtonToggleGroup periodTypeToggleGroup = root.findViewById(R.id.period_type_toggle_group);
        MaterialButtonToggleGroup periodToggleGroup = root.findViewById(R.id.period_toggle_group);
        
        // Hide options not needed for Balance Sheet
        root.findViewById(R.id.btn_weekly).setVisibility(View.GONE);
        root.findViewById(R.id.btn_monthly).setVisibility(View.GONE);
        root.findViewById(R.id.btn_all_time).setVisibility(View.GONE);
        root.findViewById(R.id.custom_date_button).setVisibility(View.GONE);

        periodFilterHelper = new PeriodFilterHelper(requireContext(),
                periodTypeToggleGroup, periodToggleGroup,
                View.NO_ID, View.NO_ID, R.id.btn_quarterly, R.id.btn_yearly, View.NO_ID, View.NO_ID,
                tag -> viewModel.selectBSPeriod(tag));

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

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        viewModel.getBsNetWorth().observe(getViewLifecycleOwner(), netWorth -> 
                netWorthTextView.setText(formatCurrency(netWorth)));

        viewModel.getBsTotalAssets().observe(getViewLifecycleOwner(), assets -> {
            assetsTextView.setText(formatCurrency(assets));
            totalAssetsTextView.setText(formatCurrency(assets));
        });

        viewModel.getBsTotalLiabilities().observe(getViewLifecycleOwner(), liabilities -> {
            liabilitiesTextView.setText(formatCurrency(liabilities));
            updateTotalLiabilitiesEquity();
        });

        viewModel.getBsTotalEquity().observe(getViewLifecycleOwner(), equity -> {
            equityTextView.setText(formatCurrency(equity));
            updateTotalLiabilitiesEquity();
        });

        // Observe accounts and subtotals to refresh the detailed breakdown
        viewModel.getBsAssetAccountsWithBalance().observe(getViewLifecycleOwner(), this::refreshAssets);
        viewModel.getBsTotalCurrentAssets().observe(getViewLifecycleOwner(), v -> triggerAssetsRefresh());
        viewModel.getBsTotalFixedAssets().observe(getViewLifecycleOwner(), v -> triggerAssetsRefresh());

        viewModel.getBsLiabilityAccountsWithBalance().observe(getViewLifecycleOwner(), this::refreshLiabilities);
        viewModel.getBsTotalCurrentLiabilities().observe(getViewLifecycleOwner(), v -> triggerLiabilitiesRefresh());
        viewModel.getBsTotalLongTermLiabilities().observe(getViewLifecycleOwner(), v -> triggerLiabilitiesRefresh());
        
        // Initialize with Quarterly
        View quarterlyBtn = view.findViewById(R.id.btn_quarterly);
        if (quarterlyBtn != null) {
            ((MaterialButtonToggleGroup)quarterlyBtn.getParent()).check(R.id.btn_quarterly);
        }
    }

    private void triggerAssetsRefresh() {
        List<AccountWithBalance> accounts = viewModel.getBsAssetAccountsWithBalance().getValue();
        if (accounts != null) refreshAssets(accounts);
    }

    private void triggerLiabilitiesRefresh() {
        List<AccountWithBalance> accounts = viewModel.getBsLiabilityAccountsWithBalance().getValue();
        if (accounts != null) refreshLiabilities(accounts);
    }

    private void refreshAssets(List<AccountWithBalance> accounts) {
        updateDetailedBreakdown(assetsContainer, accounts, true);
        
        List<PieEntry> entries = new ArrayList<>();
        if (accounts != null) {
            for (AccountWithBalance awb : accounts) {
                float balance = awb.balance.floatValue();
                if (balance > 0) entries.add(new PieEntry(balance, awb.account.getName()));
            }
        }
        updatePieChart(assetsPieChart, getString(R.string.assets), entries, ColorTemplate.MATERIAL_COLORS);
    }

    private void refreshLiabilities(List<AccountWithBalance> accounts) {
        updateDetailedBreakdown(liabilitiesContainer, accounts, false);
        
        List<PieEntry> entries = new ArrayList<>();
        if (accounts != null) {
            for (AccountWithBalance awb : accounts) {
                float balance = awb.balance.floatValue();
                if (balance > 0) entries.add(new PieEntry(balance, awb.account.getName()));
            }
        }
        updatePieChart(liabilitiesPieChart, getString(R.string.liabilities), entries, ColorTemplate.PASTEL_COLORS);
    }

    private void updateDetailedBreakdown(LinearLayout container, List<AccountWithBalance> accounts, boolean isAssets) {
        container.removeAllViews();
        if (accounts == null || accounts.isEmpty()) return;

        if (isAssets) {
            addTypeSubtotal(container, getString(R.string.current_assets), viewModel.getBsTotalCurrentAssets().getValue(), accounts, Account.AccountType.CURRENT_ASSET);
            addTypeSubtotal(container, getString(R.string.fixed_assets), viewModel.getBsTotalFixedAssets().getValue(), accounts, Account.AccountType.FIX_ASSET);
        } else {
            addTypeSubtotal(container, getString(R.string.current_liabilities), viewModel.getBsTotalCurrentLiabilities().getValue(), accounts, Account.AccountType.CURRENT_LIABILITY);
            addTypeSubtotal(container, getString(R.string.long_term_liabilities), viewModel.getBsTotalLongTermLiabilities().getValue(), accounts, Account.AccountType.LONG_TERM_LIABILITY);
        }
    }

    private void addTypeSubtotal(LinearLayout container, String title, BigDecimal subtotal, List<AccountWithBalance> allAccounts, Account.AccountType type) {
        boolean hasAccounts = false;
        for (AccountWithBalance awb : allAccounts) {
            if (awb.account.getType() == type) {
                hasAccounts = true;
                break;
            }
        }
        if (!hasAccounts) return;

        // Header row with title and subtotal
        LinearLayout headerRow = new LinearLayout(getContext());
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setPadding(0, 16, 0, 8);

        TextView titleView = new TextView(getContext());
        titleView.setText(title);
        titleView.setTypeface(null, Typeface.BOLD);
        titleView.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        headerRow.addView(titleView);

        TextView subtotalView = new TextView(getContext());
        subtotalView.setText(formatCurrency(subtotal != null ? subtotal : BigDecimal.ZERO));
        subtotalView.setTypeface(null, Typeface.BOLD);
        headerRow.addView(subtotalView);

        container.addView(headerRow);

        for (AccountWithBalance awb : allAccounts) {
            if (awb.account.getType() == type) {
                container.addView(createAccountBalanceView(awb.account.getName(), awb.balance));
            }
        }
    }

    private View createAccountBalanceView(String name, BigDecimal balance) {
        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setPadding(24, 4, 0, 4);

        TextView nameTextView = new TextView(getContext());
        nameTextView.setText(name);
        nameTextView.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        layout.addView(nameTextView);

        TextView balanceTextView = new TextView(getContext());
        balanceTextView.setText(formatCurrency(balance));
        layout.addView(balanceTextView);

        return layout;
    }

    private void updatePieChart(PieChart pieChart, String label, List<PieEntry> entries, int[] colorTemplate) {
        if (entries == null || entries.isEmpty()) {
            pieChart.clear();
            return;
        }

        PieDataSet dataSet = new PieDataSet(entries, label);
        dataSet.setSliceSpace(3f);
        dataSet.setSelectionShift(5f);

        ArrayList<Integer> colors = new ArrayList<>();
        for (int c : colorTemplate) {
            colors.add(c);
        }
        dataSet.setColors(colors);

        PieData data = new PieData(dataSet);
        data.setValueFormatter(new PercentFormatter(pieChart));
        data.setValueTextSize(11f);
        data.setValueTextColor(Color.WHITE); 
        
        pieChart.setData(data);
        
        // Theme aware colors
        int textColor = isDarkMode() ? Color.WHITE : Color.BLACK;
        pieChart.getLegend().setTextColor(textColor);
        pieChart.setEntryLabelColor(Color.WHITE);
        pieChart.setHoleColor(Color.TRANSPARENT);

        // Highlight colors might cause mismatch if data changes but chart isn't refreshed properly
        pieChart.highlightValues(null);
        pieChart.notifyDataSetChanged();
        pieChart.invalidate();
    }

    private void updateTotalLiabilitiesEquity() {
        BigDecimal liabilities = viewModel.getBsTotalLiabilities().getValue();
        BigDecimal equity = viewModel.getBsTotalEquity().getValue();
        if (liabilities != null && equity != null) {
            totalLiabilitiesEquityDetailTextView.setText(formatCurrency(liabilities.add(equity)));
        }
    }

    private String formatCurrency(BigDecimal amount) {
        double value = amount != null ? amount.doubleValue() : 0.0;
        return String.format(Locale.getDefault(), "$%.2f", value);
    }
    
    private boolean isDarkMode() {
        return (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) 
                == Configuration.UI_MODE_NIGHT_YES;
    }
}
