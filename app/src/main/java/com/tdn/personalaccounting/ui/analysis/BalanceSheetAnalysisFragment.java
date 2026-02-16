package com.tdn.personalaccounting.ui.analysis;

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

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.viewmodel.BalanceSheetViewModel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

public class BalanceSheetAnalysisFragment extends Fragment {

    private BalanceSheetViewModel viewModel;
    private LinearLayout container;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_analysis_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(BalanceSheetViewModel.class);
        container = view.findViewById(R.id.analysis_list_container);

        viewModel.getTotalAssets().observe(getViewLifecycleOwner(), v -> updateRatios());
        viewModel.getTotalLiabilities().observe(getViewLifecycleOwner(), v -> updateRatios());
        viewModel.getTotalEquity().observe(getViewLifecycleOwner(), v -> updateRatios());
    }

    private void updateRatios() {
        container.removeAllViews();
        BigDecimal assets = viewModel.getTotalAssets().getValue();
        BigDecimal liabilities = viewModel.getTotalLiabilities().getValue();
        BigDecimal equity = viewModel.getTotalEquity().getValue();

        if (assets == null || liabilities == null || equity == null) return;

        if (liabilities.compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal currentRatio = assets.divide(liabilities, 2, RoundingMode.HALF_UP);
            addRatioItem(getString(R.string.current_ratio), String.format(Locale.getDefault(), "%.2f", currentRatio.floatValue()), getString(R.string.current_ratio_desc));
        }

        if (assets.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal debtToAssets = liabilities.multiply(new BigDecimal(100)).divide(assets, 2, RoundingMode.HALF_UP);
            addRatioItem(getString(R.string.debt_to_assets), String.format(Locale.getDefault(), "%.1f%%", debtToAssets.floatValue()), getString(R.string.debt_to_assets_desc));
        }

        if (equity.compareTo(BigDecimal.ZERO) != 0) {
            BigDecimal debtToEquity = liabilities.divide(equity, 2, RoundingMode.HALF_UP);
            addRatioItem(getString(R.string.debt_to_equity), String.format(Locale.getDefault(), "%.2f", debtToEquity.floatValue()), getString(R.string.debt_to_equity_desc));
        }
    }

    private void addRatioItem(String name, String value, String desc) {
        View view = getLayoutInflater().inflate(R.layout.item_ratio, container, false);
        ((TextView) view.findViewById(R.id.ratio_name)).setText(name);
        ((TextView) view.findViewById(R.id.ratio_value)).setText(value);
        ((TextView) view.findViewById(R.id.ratio_description)).setText(desc);
        container.addView(view);
        
        View spacer = new View(requireContext());
        spacer.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 24));
        container.addView(spacer);
    }
}
