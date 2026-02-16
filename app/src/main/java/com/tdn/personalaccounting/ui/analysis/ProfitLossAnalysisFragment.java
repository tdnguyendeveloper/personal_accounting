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
import com.tdn.personalaccounting.viewmodel.ProfitLossViewModel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

public class ProfitLossAnalysisFragment extends Fragment {

    private ProfitLossViewModel viewModel;
    private LinearLayout container;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_analysis_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(ProfitLossViewModel.class);
        container = view.findViewById(R.id.analysis_list_container);

        viewModel.getProfitLossData().observe(getViewLifecycleOwner(), v -> updateRatios());
    }

    private void updateRatios() {
        container.removeAllViews();
        ProfitLossViewModel.ProfitLossData data = viewModel.getProfitLossData().getValue();
        if (data == null || data.income.compareTo(BigDecimal.ZERO) <= 0) return;

        BigDecimal margin = data.netProfit.multiply(new BigDecimal(100)).divide(data.income, 2, RoundingMode.HALF_UP);
        addRatioItem(getString(R.string.net_profit_margin), String.format(Locale.getDefault(), "%.1f%%", margin.floatValue()), getString(R.string.net_profit_margin_desc));
        addRatioItem(getString(R.string.savings_ratio), String.format(Locale.getDefault(), "%.1f%%", margin.floatValue()), getString(R.string.savings_ratio_desc));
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
