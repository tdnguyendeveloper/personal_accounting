package com.tdn.personalaccounting.ui.journal;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.LedgerPagerAdapter;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TransactionListFragment extends Fragment {

    private LedgerPagerAdapter ledgerPagerAdapter;
    private ViewPager2 viewPager;
    private TabLayout tabLayout;
    private Spinner periodSpinner;
    private JournalViewModel journalViewModel;
    private TextView selectedPeriodTextView;
    private TextView incomeTextView;
    private TextView expensesTextView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_transaction_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        journalViewModel = new ViewModelProvider(requireActivity()).get(JournalViewModel.class);

        ledgerPagerAdapter = new LedgerPagerAdapter(this);
        viewPager = view.findViewById(R.id.view_pager);
        viewPager.setAdapter(ledgerPagerAdapter);

        tabLayout = view.findViewById(R.id.tab_layout);
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> {
                    switch (position) {
                        case 0:
                            tab.setText("All");
                            break;
                        case 1:
                            tab.setText("Income");
                            break;
                        case 2:
                            tab.setText("Expenses");
                            break;
                    }
                }
        ).attach();

        periodSpinner = view.findViewById(R.id.period_spinner);
        selectedPeriodTextView = view.findViewById(R.id.selected_period_text_view);
        incomeTextView = view.findViewById(R.id.income_text_view);
        expensesTextView = view.findViewById(R.id.expenses_text_view);

        periodSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedPeriod = parent.getItemAtPosition(position).toString();
                if (selectedPeriod.equals("Custom Range")) {
                    showDateRangePicker();
                } else {
                    journalViewModel.selectPeriod(selectedPeriod);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        journalViewModel.getSelectedPeriod().observe(getViewLifecycleOwner(), period -> {
            selectedPeriodTextView.setText(formatPeriod(period));
        });

        journalViewModel.getIncome().observe(getViewLifecycleOwner(), income -> {
            if (income != null) {
                incomeTextView.setText(String.format(Locale.getDefault(), "$%.2f", income));
            } else {
                incomeTextView.setText("$0.00");
            }
        });

        journalViewModel.getExpenses().observe(getViewLifecycleOwner(), expenses -> {
            if (expenses != null) {
                expensesTextView.setText(String.format(Locale.getDefault(), "$%.2f", expenses));
            } else {
                expensesTextView.setText("$0.00");
            }
        });
    }

    private void showDateRangePicker() {
        MaterialDatePicker.Builder<androidx.core.util.Pair<Long, Long>> builder = MaterialDatePicker.Builder.dateRangePicker();
        builder.setTitleText("Select a date range");
        MaterialDatePicker<androidx.core.util.Pair<Long, Long>> picker = builder.build();
        picker.show(getChildFragmentManager(), picker.toString());

        picker.addOnPositiveButtonClickListener(selection -> {
            journalViewModel.selectPeriod(selection.first + "-" + selection.second);
        });
    }

    private String formatPeriod(String period) {
        if (period == null) return "";
        if (period.contains("-")) {
            String[] dates = period.split("-");
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            return sdf.format(new Date(Long.parseLong(dates[0]))) + " - " + sdf.format(new Date(Long.parseLong(dates[1])));
        }
        return period;
    }
}
