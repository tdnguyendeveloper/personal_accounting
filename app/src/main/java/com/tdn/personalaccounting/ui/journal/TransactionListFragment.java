package com.tdn.personalaccounting.ui.journal;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.LedgerPagerAdapter;
import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class TransactionListFragment extends Fragment {

    private LedgerPagerAdapter ledgerPagerAdapter;
    private ViewPager2 viewPager;
    private TabLayout tabLayout;
    private Spinner periodSpinner;
    private TextView dateRangeText;
    private ImageButton dateRangePickerButton;
    private Spinner accountSpinner;
    private JournalViewModel journalViewModel;
    private TextView incomeTextView;
    private TextView expensesTextView;
    private List<Account> accounts;
    private AdapterView.OnItemSelectedListener periodSpinnerListener;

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
                            tab.setText(R.string.tab_all);
                            break;
                        case 1:
                            tab.setText(R.string.tab_income);
                            break;
                        case 2:
                            tab.setText(R.string.tab_expenses);
                            break;
                    }
                }
        ).attach();

        periodSpinner = view.findViewById(R.id.period_spinner);
        dateRangeText = view.findViewById(R.id.date_range_text);
        dateRangePickerButton = view.findViewById(R.id.date_range_picker_button);
        accountSpinner = view.findViewById(R.id.account_spinner);
        incomeTextView = view.findViewById(R.id.income_text_view);
        expensesTextView = view.findViewById(R.id.expenses_text_view);

        ArrayAdapter<CharSequence> periodAdapter = ArrayAdapter.createFromResource(getContext(),
                R.array.period_options, android.R.layout.simple_spinner_item);
        periodAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        periodSpinner.setAdapter(periodAdapter);

        if (savedInstanceState == null) {
            journalViewModel.selectPeriod(periodAdapter.getItem(0).toString());
        }

        periodSpinnerListener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedPeriod = parent.getItemAtPosition(position).toString();
                if (selectedPeriod.isEmpty()) { // This is the blank item
                    return;
                }
                if (journalViewModel.getSelectedPeriod().getValue() == null || !journalViewModel.getSelectedPeriod().getValue().equals(selectedPeriod)) {
                    journalViewModel.selectPeriod(selectedPeriod);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };
        periodSpinner.setOnItemSelectedListener(periodSpinnerListener);

        dateRangePickerButton.setOnClickListener(v -> showDateRangePicker());

        journalViewModel.getAccounts().observe(getViewLifecycleOwner(), accountList -> {
            this.accounts = accountList;
            List<String> accountNames = new ArrayList<>();
            accountNames.add(getString(R.string.all_accounts));
            accountNames.addAll(accounts.stream().map(Account::getName).collect(Collectors.toList()));
            ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, accountNames);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            accountSpinner.setAdapter(adapter);
        });

        accountSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    journalViewModel.selectAccount(-1);
                } else {
                    journalViewModel.selectAccount(accounts.get(position - 1).getId());
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });


        journalViewModel.getSelectedPeriod().observe(getViewLifecycleOwner(), period -> {
            ArrayAdapter<CharSequence> adapter = (ArrayAdapter<CharSequence>) periodSpinner.getAdapter();
            periodSpinner.setOnItemSelectedListener(null); // Detach listener
            if (period != null && period.contains("-")) {
                String[] dates = period.split("-");
                SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy", Locale.getDefault());
                String dateRange = sdf.format(new Date(Long.parseLong(dates[0]))) + " - " + sdf.format(new Date(Long.parseLong(dates[1])));
                dateRangeText.setText(dateRange);
                int blankPosition = adapter.getCount() - 1;
                if (periodSpinner.getSelectedItemPosition() != blankPosition) {
                    periodSpinner.setSelection(blankPosition);
                }
            } else {
                dateRangeText.setText(period);
                if (period != null) {
                    int position = adapter.getPosition(period);
                    if (position >= 0 && periodSpinner.getSelectedItemPosition() != position) {
                        periodSpinner.setSelection(position);
                    }
                }
            }
            periodSpinner.setOnItemSelectedListener(periodSpinnerListener); // Re-attach listener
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
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_date_range_picker, null);

        DatePicker startDatePicker = dialogView.findViewById(R.id.start_date_picker);
        DatePicker endDatePicker = dialogView.findViewById(R.id.end_date_picker);

        Calendar now = Calendar.getInstance();
        startDatePicker.setMaxDate(now.getTimeInMillis());
        endDatePicker.setMaxDate(now.getTimeInMillis());

        startDatePicker.setOnDateChangedListener((view, year, month, dayOfMonth) -> {
            Calendar startDate = Calendar.getInstance();
            startDate.set(year, month, dayOfMonth);
            endDatePicker.setMinDate(startDate.getTimeInMillis());
        });

        endDatePicker.setOnDateChangedListener((view, year, month, dayOfMonth) -> {
            Calendar endDate = Calendar.getInstance();
            endDate.set(year, month, dayOfMonth);
            startDatePicker.setMaxDate(endDate.getTimeInMillis());
        });

        new AlertDialog.Builder(getContext())
                .setView(dialogView)
                .setTitle(R.string.select_date_range)
                .setPositiveButton(R.string.ok, (dialog, which) -> {
                    Calendar startDate = Calendar.getInstance();
                    startDate.set(startDatePicker.getYear(), startDatePicker.getMonth(), startDatePicker.getDayOfMonth());

                    Calendar endDate = Calendar.getInstance();
                    endDate.set(endDatePicker.getYear(), endDatePicker.getMonth(), endDatePicker.getDayOfMonth());

                    journalViewModel.selectPeriod(startDate.getTimeInMillis() + "-" + endDate.getTimeInMillis());
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
