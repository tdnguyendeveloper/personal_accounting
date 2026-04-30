package com.tdn.personalaccounting.ui.settings;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.SelectCurrencyAdapter;
import com.tdn.personalaccounting.viewmodel.SettingsViewModel;

import java.util.Arrays;
import java.util.List;

public class SelectCurrencyBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_SELECTED_CURRENCY = "selected_currency";

    public interface OnCurrencySelectedListener {
        void onCurrencySelected(String currencyCode);
    }

    private OnCurrencySelectedListener listener;
    private SettingsViewModel viewModel;

    public static SelectCurrencyBottomSheet newInstance(String selectedCurrency) {
        SelectCurrencyBottomSheet fragment = new SelectCurrencyBottomSheet();
        Bundle args = new Bundle();
        args.putString(ARG_SELECTED_CURRENCY, selectedCurrency);
        fragment.setArguments(args);
        return fragment;
    }

    public void setListener(OnCurrencySelectedListener listener) {
        this.listener = listener;
    }

    @Override
    public int getTheme() {
        return R.style.AppBottomSheetDialogTheme;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_select_currency, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(SettingsViewModel.class);

        view.findViewById(R.id.btn_close).setOnClickListener(v -> dismiss());
        view.findViewById(R.id.btn_sync_all).setOnClickListener(v -> {
            viewModel.syncExchangeRates();
            android.widget.Toast.makeText(requireContext(), R.string.msg_syncing, android.widget.Toast.LENGTH_SHORT).show();
        });

        RecyclerView recyclerView = view.findViewById(R.id.currency_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        
        SelectCurrencyAdapter adapter = new SelectCurrencyAdapter(new SelectCurrencyAdapter.OnCurrencyActionListener() {
            @Override
            public void onCurrencySelected(String currencyCode) {
                if (listener != null) {
                    listener.onCurrencySelected(currencyCode);
                }
                dismiss();
            }

            @Override
            public void onSyncIndividual(String currencyCode) {
                viewModel.syncIndividualExchangeRate(currencyCode);
                android.widget.Toast.makeText(requireContext(), getString(R.string.msg_rate_updated, currencyCode), android.widget.Toast.LENGTH_SHORT).show();
            }
        });
        recyclerView.setAdapter(adapter);

        List<String> currencies = Arrays.asList("USD", "VND", "EUR", "JPY", "GBP", "CAD", "AUD", "SGD", "CHF", "CNY");
        
        viewModel.getFunctionalCurrency().observe(getViewLifecycleOwner(), functional -> {
            viewModel.getDefaultCurrency().observe(getViewLifecycleOwner(), display -> {
                viewModel.getExchangeRates().observe(getViewLifecycleOwner(), rates -> {
                    adapter.setData(currencies, display, functional, rates);
                });
            });
        });
    }
}
