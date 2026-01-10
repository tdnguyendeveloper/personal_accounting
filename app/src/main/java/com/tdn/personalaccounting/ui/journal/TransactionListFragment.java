package com.tdn.personalaccounting.ui.journal;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.LedgerPagerAdapter;
import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TransactionListFragment extends Fragment {

    private LedgerPagerAdapter ledgerPagerAdapter;
    private ViewPager2 viewPager;
    private TabLayout tabLayout;
    private ChipGroup periodChipGroup;
    private ImageButton customDateButton;
    private ChipGroup accountChipGroup;
    private JournalViewModel journalViewModel;
    private TextView incomeTextView;
    private TextView expensesTextView;
    private List<Account> accounts;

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
                        case 3:
                            tab.setText(R.string.tab_analysis);
                            break;
                    }
                }
        ).attach();

        periodChipGroup = view.findViewById(R.id.period_chip_group);
        customDateButton = view.findViewById(R.id.custom_date_button);
        accountChipGroup = view.findViewById(R.id.account_chip_group);
        incomeTextView = view.findViewById(R.id.income_text_view);
        expensesTextView = view.findViewById(R.id.expenses_text_view);

        setupPeriodChips();

        customDateButton.setOnClickListener(v -> showDateRangePicker());

        journalViewModel.getAccounts().observe(getViewLifecycleOwner(), accountList -> {
            this.accounts = accountList;
            populateAccountChips();
        });

        journalViewModel.getSelectedPeriod().observe(getViewLifecycleOwner(), period -> {
            updatePeriodSelection(period);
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

    private void setupPeriodChips() {
        String[] periods = getResources().getStringArray(R.array.period_options);
        periodChipGroup.removeAllViews();
        for (String period : periods) {
            if (period.isEmpty()) continue;
            Chip chip = new Chip(getContext());
            chip.setText(period);
            chip.setCheckable(true);
            chip.setCheckedIconVisible(false);
            chip.setId(View.generateViewId());
            chip.setTag(period);
            periodChipGroup.addView(chip);
        }

        periodChipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            Chip chip = group.findViewById(checkedId);
            if (chip != null) {
                String period = (String) chip.getTag();
                if (period != null && !period.equals(journalViewModel.getSelectedPeriod().getValue())) {
                    journalViewModel.selectPeriod(period);
                }
            }
        });

        // Set initial selection
        if (journalViewModel.getSelectedPeriod().getValue() == null) {
            journalViewModel.selectPeriod(periods[0]);
        }
    }

    private void updatePeriodSelection(String period) {
        if (period == null) return;

        boolean found = false;
        for (int i = 0; i < periodChipGroup.getChildCount(); i++) {
            Chip chip = (Chip) periodChipGroup.getChildAt(i);
            if (period.equals(chip.getTag())) {
                if (!chip.isChecked()) {
                    chip.setChecked(true);
                }
                found = true;
                break;
            }
        }

        if (!found) {
            periodChipGroup.clearCheck();
            // If it's a custom range, we could potentially add a temporary chip or just show the icon as active
        }
    }

    private void populateAccountChips() {
        accountChipGroup.removeAllViews();

        Chip allChip = new Chip(getContext());
        allChip.setText(R.string.all_accounts);
        allChip.setCheckable(true);
        allChip.setCheckedIconVisible(false);
        allChip.setId(View.generateViewId());
        allChip.setTag(-1L);
        accountChipGroup.addView(allChip);

        if (accounts != null) {
            for (Account account : accounts) {
                Chip chip = new Chip(getContext());
                chip.setText(account.getName());
                chip.setCheckable(true);
                chip.setCheckedIconVisible(false);
                chip.setId(View.generateViewId());
                chip.setTag(account.getId());
                accountChipGroup.addView(chip);
            }
        }

        accountChipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            Chip chip = group.findViewById(checkedId);
            if (chip != null) {
                Long accountId = (Long) chip.getTag();
                if (accountId != null) {
                    journalViewModel.selectAccount(accountId.intValue());
                }
            }
        });

        if (accountChipGroup.getCheckedChipId() == View.NO_ID) {
            allChip.setChecked(true);
        }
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
