package com.tdn.personalaccounting.ui.dashboard;

import android.graphics.Color;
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
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.AccountWithBalance;
import com.tdn.personalaccounting.viewmodel.MainViewModel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BalanceSheetFragment extends Fragment {

    private MainViewModel viewModel;
    private TextView netWorthTextView;
    private TextView assetsTextView;
    private TextView liabilitiesTextView;
    private TextView balanceSheetEquityTextView;
    private TextView balanceSheetTotalTextView;
    private TextView balanceSheetTotalAssetsTextView;
    private TextView balanceSheetTotalLiabilitiesTextView;
    private LinearLayout assetsContainer;
    private LinearLayout liabilitiesContainer;
    private PieChart assetsPieChart;
    private PieChart liabilitiesPieChart;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_balance_sheet, container, false);

        netWorthTextView = root.findViewById(R.id.net_worth_text_view);
        assetsTextView = root.findViewById(R.id.assets_text_view);
        liabilitiesTextView = root.findViewById(R.id.liabilities_text_view);
        balanceSheetEquityTextView = root.findViewById(R.id.balance_sheet_equity);
        balanceSheetTotalTextView = root.findViewById(R.id.balance_sheet_total);
        balanceSheetTotalAssetsTextView = root.findViewById(R.id.balance_sheet_total_assets);
        balanceSheetTotalLiabilitiesTextView = root.findViewById(R.id.balance_sheet_total_liabilities);
        assetsContainer = root.findViewById(R.id.assets_container);
        liabilitiesContainer = root.findViewById(R.id.liabilities_container);
        assetsPieChart = root.findViewById(R.id.assets_pie_chart);
        liabilitiesPieChart = root.findViewById(R.id.liabilities_pie_chart);

        setupPieChart(assetsPieChart);
        setupPieChart(liabilitiesPieChart);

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
        
        pieChart.setDrawEntryLabels(false); // Hide labels (names) on the chart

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

        viewModel.getNetWorth().observe(getViewLifecycleOwner(), netWorth -> {
            if (netWorth != null) {
                netWorthTextView.setText(String.format(Locale.getDefault(), "$%.2f", netWorth));
            }
        });

        viewModel.getTotalAssets().observe(getViewLifecycleOwner(), totalAssets -> {
            if (totalAssets != null) {
                assetsTextView.setText(String.format(Locale.getDefault(), "$%.2f", totalAssets));
                balanceSheetTotalAssetsTextView.setText(String.format(Locale.getDefault(), "$%.2f", totalAssets));
            }
            updateBalanceSheetTotal();
        });

        viewModel.getAssetAccountsWithBalance().observe(getViewLifecycleOwner(), accounts -> {
            assetsContainer.removeAllViews();
            updatePieChart(assetsPieChart, "Assets", accounts);
            for (AccountWithBalance account : accounts) {
                assetsContainer.addView(createAccountBalanceView(account.account.getName(), account.balance));
            }
        });

        viewModel.getTotalLiabilities().observe(getViewLifecycleOwner(), totalLiabilities -> {
            if (totalLiabilities != null) {
                liabilitiesTextView.setText(String.format(Locale.getDefault(), "$%.2f", totalLiabilities));
                balanceSheetTotalLiabilitiesTextView.setText(String.format(Locale.getDefault(), "$%.2f", totalLiabilities));
            }
            updateBalanceSheetTotal();
        });

        viewModel.getLiabilityAccountsWithBalance().observe(getViewLifecycleOwner(), accounts -> {
            liabilitiesContainer.removeAllViews();
            updatePieChart(liabilitiesPieChart, "Liabilities", accounts);
            for (AccountWithBalance account : accounts) {
                liabilitiesContainer.addView(createAccountBalanceView(account.account.getName(), account.balance));
            }
        });

        viewModel.getTotalEquity().observe(getViewLifecycleOwner(), totalEquity -> {
            if (totalEquity != null) {
                balanceSheetEquityTextView.setText(String.format(Locale.getDefault(), "$%.2f", totalEquity));
            }
            updateBalanceSheetTotal();
        });
    }

    private void updatePieChart(PieChart pieChart, String label, List<AccountWithBalance> accounts) {
        List<PieEntry> entries = new ArrayList<>();
        for (AccountWithBalance account : accounts) {
            float balance = account.balance.abs().floatValue();
            if (balance > 0) {
                entries.add(new PieEntry(balance, account.account.getName()));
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
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        nameTextView.setLayoutParams(params);
        layout.addView(nameTextView);

        TextView balanceTextView = new TextView(getContext());
        balanceTextView.setText(String.format(Locale.getDefault(), "$%.2f", balance));
        layout.addView(balanceTextView);

        return layout;
    }

    private void updateBalanceSheetTotal() {
        BigDecimal liabilities = viewModel.getTotalLiabilities().getValue();
        BigDecimal equity = viewModel.getTotalEquity().getValue();

        if (liabilities != null && equity != null) {
            BigDecimal total = liabilities.add(equity);
            balanceSheetTotalTextView.setText(String.format(Locale.getDefault(), "$%.2f", total));
        }
    }
}
