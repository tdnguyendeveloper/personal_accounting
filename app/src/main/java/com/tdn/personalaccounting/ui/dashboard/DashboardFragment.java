package com.tdn.personalaccounting.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.DashboardPagerAdapter;
import com.tdn.personalaccounting.ui.DateRangePickerDialog;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;
import com.tdn.personalaccounting.viewmodel.MainViewModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class DashboardFragment extends Fragment {

    private JournalViewModel journalViewModel;
    private MainViewModel mainViewModel;
    
    // Snapshot Filter Views
    private View snapshotFilterView;
    private TextView snapshotPeriodText;
    private TextView snapshotRangeDisplay;
    private List<PeriodOption> snapshotOptions;
    private String[] snapshotDisplayStrings;

    // Range Filter Views
    private View rangeFilterContainer;
    private TextView tier1PeriodText;
    private TextView tier1RangeDisplay;
    private HorizontalScrollView tier2ScrollView;
    private MaterialButtonToggleGroup tier2ToggleGroup;

    private boolean isInternalUpdate = false;

    private static class PeriodOption {
        String display;
        String tag;
        String rangeLabel;

        PeriodOption(String display, String tag, String rangeLabel) {
            this.display = display;
            this.tag = tag;
            this.rangeLabel = rangeLabel;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        journalViewModel = new ViewModelProvider(requireActivity()).get(JournalViewModel.class);
        mainViewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        setupFilterViews(view);
        setupSnapshotFilter();
        setupRangeFilter();

        DashboardPagerAdapter dashboardPagerAdapter = new DashboardPagerAdapter(this);
        ViewPager2 viewPager = view.findViewById(R.id.dashboard_view_pager);
        viewPager.setAdapter(dashboardPagerAdapter);

        TabLayout tabLayout = view.findViewById(R.id.dashboard_tab_layout);
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> {
                    switch (position) {
                        case 0: tab.setText(R.string.tab_net_worth); break;
                        case 1: tab.setText(R.string.tab_net_income); break;
                        case 2: tab.setText(R.string.tab_journal); break;
                        case 3: tab.setText(R.string.tab_ledger); break;
                    }
                }
        ).attach();

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                boolean isSnapshot = position == 0;
                snapshotFilterView.setVisibility(isSnapshot ? View.VISIBLE : View.GONE);
                rangeFilterContainer.setVisibility(isSnapshot ? View.GONE : View.VISIBLE);
            }
        });

        journalViewModel.getSelectedPeriod().observe(getViewLifecycleOwner(), period -> {
            if (period == null) return;
            updatePeriodDisplay(period);
            mainViewModel.selectBSPeriod(period);
            mainViewModel.selectPLPeriod(period);
        });
    }

    private void setupFilterViews(View view) {
        snapshotFilterView = view.findViewById(R.id.snapshot_filter);
        snapshotPeriodText = snapshotFilterView.findViewById(R.id.selected_period_text);
        snapshotRangeDisplay = snapshotFilterView.findViewById(R.id.period_range_display);

        rangeFilterContainer = view.findViewById(R.id.range_filter_container);
        View tier1Selector = rangeFilterContainer.findViewById(R.id.tier1_selector);
        tier1PeriodText = tier1Selector.findViewById(R.id.selected_period_text);
        tier1RangeDisplay = tier1Selector.findViewById(R.id.period_range_display);
        tier2ScrollView = rangeFilterContainer.findViewById(R.id.tier2_scroll);
        tier2ToggleGroup = rangeFilterContainer.findViewById(R.id.tier2_toggle_group);
    }

    private void setupSnapshotFilter() {
        generateSnapshotOptions();
        snapshotFilterView.setOnClickListener(v -> showSnapshotPeriodDropdown());
    }
    
    private void setupRangeFilter() {
        rangeFilterContainer.findViewById(R.id.tier1_selector).setOnClickListener(v -> showTier1Dropdown());
        
        tier2ToggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked && !isInternalUpdate) {
                MaterialButton button = group.findViewById(checkedId);
                if (button != null) {
                    String tag = (String) button.getTag();
                    if (tag != null) journalViewModel.selectPeriod(tag);
                }
            }
        });
    }

    private void showTier1Dropdown() {
        String[] options = {"This Year", "Last Year", "Custom Range"};
        new AlertDialog.Builder(requireContext())
                .setTitle("Select Period")
                .setItems(options, (dialog, which) -> {
                    Calendar cal = Calendar.getInstance();
                    if (which == 0) {
                        handleYearSelection(cal.get(Calendar.YEAR), "This Year");
                    } else if (which == 1) {
                        handleYearSelection(cal.get(Calendar.YEAR) - 1, "Last Year");
                    } else {
                        showCustomRangePicker();
                    }
                })
                .show();
    }

    private void handleYearSelection(int year, String label) {
        tier1PeriodText.setText(label);
        tier2ScrollView.setVisibility(View.VISIBLE);
        populateTier2(year);
        
        Calendar cal = Calendar.getInstance();
        if (year == cal.get(Calendar.YEAR)) {
            selectTier2ByMonth(cal.get(Calendar.MONTH));
        } else {
            selectTier2FullYear();
        }
    }

    private void populateTier2(int year) {
        isInternalUpdate = true;
        tier2ToggleGroup.removeAllViews();
        addTier2Button("Full Year", getYearRangeTag(year));
        
        Calendar cal = Calendar.getInstance();
        int currentYear = cal.get(Calendar.YEAR);
        String[] monthNames = new java.text.DateFormatSymbols().getMonths();

        if (year == currentYear) {
            int currentMonth = cal.get(Calendar.MONTH);
            addTier2Button(monthNames[currentMonth], getMonthRangeTag(year, currentMonth));
            if (currentMonth > 0) {
                addTier2Button(monthNames[currentMonth - 1], getMonthRangeTag(year, currentMonth - 1));
            }
        } else {
            for (int m = 11; m >= 0; m--) {
                addTier2Button(monthNames[m], getMonthRangeTag(year, m));
            }
        }
        isInternalUpdate = false;
    }

    private void selectTier2ByMonth(int month) {
        for (int i = 0; i < tier2ToggleGroup.getChildCount(); i++) {
            MaterialButton btn = (MaterialButton) tier2ToggleGroup.getChildAt(i);
            if (btn.getText().toString().equalsIgnoreCase(new java.text.DateFormatSymbols().getMonths()[month])) {
                tier2ToggleGroup.check(btn.getId());
                return;
            }
        }
        selectTier2FullYear();
    }

    private void selectTier2FullYear() {
        if (tier2ToggleGroup.getChildCount() > 0) {
            tier2ToggleGroup.check(tier2ToggleGroup.getChildAt(0).getId());
        }
    }

    private void addTier2Button(String label, String tag) {
        MaterialButton button = new MaterialButton(requireContext(), null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        button.setId(View.generateViewId());
        button.setText(label);
        button.setTag(tag);
        button.setCheckable(true);
        button.setPadding(24, 0, 24, 0);
        button.setTextSize(10);
        tier2ToggleGroup.addView(button);
    }

    private String getYearRangeTag(int year) {
        Calendar cal = Calendar.getInstance();
        cal.set(year, Calendar.JANUARY, 1, 0, 0, 0);
        long start = cal.getTimeInMillis();
        cal.set(year, Calendar.DECEMBER, 31, 23, 59, 59);
        long end = cal.getTimeInMillis();
        return start + "-" + end;
    }

    private String getMonthRangeTag(int year, int month) {
        Calendar cal = Calendar.getInstance();
        cal.set(year, month, 1, 0, 0, 0);
        long start = cal.getTimeInMillis();
        cal.set(year, month, cal.getActualMaximum(Calendar.DAY_OF_MONTH), 23, 59, 59);
        long end = cal.getTimeInMillis();
        return start + "-" + end;
    }

    private void showCustomRangePicker() {
        DateRangePickerDialog.show(requireContext(), (startMillis, endMillis) -> {
            tier1PeriodText.setText("Custom Range");
            tier2ScrollView.setVisibility(View.GONE);
            journalViewModel.setCustomDateRange(startMillis, endMillis);
        });
    }

    private void generateSnapshotOptions() {
        snapshotOptions = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        int currentYear = cal.get(Calendar.YEAR);
        int currentMonth = cal.get(Calendar.MONTH);
        int currentQuarter = (currentMonth / 3) + 1;

        snapshotOptions.add(new PeriodOption(getString(R.string.period_current), getString(R.string.period_current), "As of " + new SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(new Date())));
        for (int q = currentQuarter - 1; q >= 1; q--) {
            String label = currentYear + " Q" + q + " (" + getQuarterEndDate(q) + ")";
            String tag = "BS_Q_" + currentYear + "_" + q;
            snapshotOptions.add(new PeriodOption(label, tag, "As of " + getQuarterEndDate(q) + ", " + currentYear));
        }
        int prevYear = currentYear - 1;
        for (int q = 4; q >= 1; q--) {
            String label = prevYear + " Q" + q + " (" + getQuarterEndDate(q) + ")";
            String tag = "BS_Q_" + prevYear + "_" + q;
            snapshotOptions.add(new PeriodOption(label, tag, "As of " + getQuarterEndDate(q) + ", " + prevYear));
        }
        snapshotOptions.add(new PeriodOption(prevYear + " " + getString(R.string.period_previous_year), getString(R.string.period_previous_year), "As of Dec 31, " + prevYear));
        snapshotOptions.add(new PeriodOption(getString(R.string.period_custom_to_date), "CUSTOM_SNAPSHOT", ""));

        snapshotDisplayStrings = new String[snapshotOptions.size()];
        for (int i = 0; i < snapshotOptions.size(); i++) {
            snapshotDisplayStrings[i] = snapshotOptions.get(i).display;
        }
    }

    private String getQuarterEndDate(int q) {
        switch (q) {
            case 1: return "Mar 31";
            case 2: return "Jun 30";
            case 3: return "Sep 30";
            case 4: return "Dec 31";
            default: return "";
        }
    }

    private void showSnapshotPeriodDropdown() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Select Balance Sheet Date")
                .setItems(snapshotDisplayStrings, (dialog, which) -> {
                    PeriodOption selected = snapshotOptions.get(which);
                    if (selected.tag.equals("CUSTOM_SNAPSHOT")) {
                        showSnapshotDatePicker();
                    } else {
                        journalViewModel.selectPeriod(selected.tag);
                    }
                })
                .show();
    }

    private void updatePeriodDisplay(String periodTag) {
        boolean isSnapshotTag = periodTag.startsWith("BS_Q_") || periodTag.equals(getString(R.string.period_current)) || periodTag.equals(getString(R.string.period_previous_year));

        if (isSnapshotTag) {
            updateSnapshotUI(periodTag);
            if (periodTag.equals(getString(R.string.period_current))) {
                handleYearSelection(Calendar.getInstance().get(Calendar.YEAR), "This Year");
            }
        } else if (periodTag.contains("-")) {
            String[] dates = periodTag.split("-");
            long startMillis = Long.parseLong(dates[0]);
            long endMillis = Long.parseLong(dates[1]);
            SimpleDateFormat sdf = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());
            String rangeStr = sdf.format(new Date(startMillis)) + " - " + sdf.format(new Date(endMillis));

            if (periodTag.startsWith("0-")) {
                 snapshotPeriodText.setText("To Date");
                 snapshotRangeDisplay.setText(String.format("As of %s", sdf.format(new Date(endMillis))));
            } else {
                tier1RangeDisplay.setText(rangeStr);
                updateTier2Selection(periodTag);
            }
        }
    }

    private void updateSnapshotUI(String periodTag) {
        for (PeriodOption opt : snapshotOptions) {
            if (opt.tag.equals(periodTag)) {
                snapshotPeriodText.setText(opt.display);
                snapshotRangeDisplay.setText(opt.rangeLabel);
                return;
            }
        }
    }

    private void updateTier2Selection(String tag) {
        isInternalUpdate = true;
        for (int i = 0; i < tier2ToggleGroup.getChildCount(); i++) {
            MaterialButton btn = (MaterialButton) tier2ToggleGroup.getChildAt(i);
            if (tag.equals(btn.getTag())) {
                tier2ToggleGroup.check(btn.getId());
                isInternalUpdate = false;
                return;
            }
        }
        isInternalUpdate = false;
    }

    private void showSnapshotDatePicker() {
        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.period_custom_to_date)
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build();

        datePicker.addOnPositiveButtonClickListener(selection -> {
            Calendar end = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            end.setTimeInMillis(selection);
            end.set(Calendar.HOUR_OF_DAY, 23);
            end.set(Calendar.MINUTE, 59);
            end.set(Calendar.SECOND, 59);
            end.set(Calendar.MILLISECOND, 999);
            String tag = "0-" + end.getTimeInMillis();
            journalViewModel.selectPeriod(tag);
        });

        datePicker.show(getChildFragmentManager(), "SNAPSHOT_DATE_PICKER");
    }
}
