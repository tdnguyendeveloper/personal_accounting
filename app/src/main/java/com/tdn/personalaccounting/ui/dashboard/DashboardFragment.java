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
import com.tdn.personalaccounting.viewmodel.BalanceSheetViewModel;
import com.tdn.personalaccounting.viewmodel.GeneralLedgerSummaryViewModel;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;
import com.tdn.personalaccounting.viewmodel.ProfitLossViewModel;

import java.text.DateFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DashboardFragment extends Fragment {

    private JournalViewModel journalViewModel;
    private ProfitLossViewModel profitLossViewModel;
    private BalanceSheetViewModel balanceSheetViewModel;
    private GeneralLedgerSummaryViewModel glSummaryViewModel;

    private View snapshotFilterView;
    private TextView snapshotPeriodText;
    private TextView snapshotRangeDisplay;
    private List<PeriodOption> snapshotOptions;
    private String[] snapshotDisplayStrings;
    private View rangeFilterContainer;
    private TextView tier1PeriodText;
    private TextView tier1RangeDisplay;
    private HorizontalScrollView tier2ScrollView;
    private MaterialButtonToggleGroup tier2ToggleGroup;

    private boolean isInternalUpdate = false;
    private final String[] monthNames = new DateFormatSymbols().getMonths();
    private SimpleDateFormat fullDateFormat;

    private static class PeriodOption {
        final String display;
        final String tag;
        final String rangeLabel;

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
        fullDateFormat = new SimpleDateFormat(getString(R.string.date_format_full), Locale.getDefault());
        
        initViewModels();
        setupFilterViews(view);
        setupSnapshotFilter();
        setupRangeFilter();
        setupViewPager(view);
        setupObservers();
        initDefaultPeriods();
    }

    private void initViewModels() {
        ViewModelProvider provider = new ViewModelProvider(requireActivity());
        journalViewModel = provider.get(JournalViewModel.class);
        profitLossViewModel = provider.get(ProfitLossViewModel.class);
        balanceSheetViewModel = provider.get(BalanceSheetViewModel.class);
        glSummaryViewModel = provider.get(GeneralLedgerSummaryViewModel.class);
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
                if (button != null && button.getTag() != null) {
                    journalViewModel.selectPeriod((String) button.getTag());
                }
            }
        });
    }

    private void setupViewPager(View view) {
        ViewPager2 viewPager = view.findViewById(R.id.dashboard_view_pager);
        viewPager.setAdapter(new DashboardPagerAdapter(this));

        TabLayout tabLayout = view.findViewById(R.id.dashboard_tab_layout);
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            int[] titles = {R.string.tab_net_worth, R.string.tab_net_income, R.string.tab_journal, R.string.tab_ledger};
            tab.setText(titles[position]);
        }).attach();

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                boolean isSnapshot = position == 0;
                snapshotFilterView.setVisibility(isSnapshot ? View.VISIBLE : View.GONE);
                rangeFilterContainer.setVisibility(isSnapshot ? View.GONE : View.VISIBLE);
            }
        });
    }

    private void setupObservers() {
        journalViewModel.getSelectedPeriod().observe(getViewLifecycleOwner(), period -> {
            if (period == null) return;
            String mode = profitLossViewModel.getSelectedModeLabel().getValue();
            profitLossViewModel.selectPeriod(period, mode);
            glSummaryViewModel.selectPeriod(period);
            updateRangePeriodLabel(period, mode);
        });

        balanceSheetViewModel.getSelectedPeriod().observe(getViewLifecycleOwner(), period -> {
            if (period != null) updateSnapshotPeriodLabel(period);
        });
    }

    private void initDefaultPeriods() {
        if (balanceSheetViewModel.getSelectedPeriod().getValue() == null) {
            balanceSheetViewModel.selectPeriod(getString(R.string.period_current));
        }
        if (journalViewModel.getSelectedPeriod().getValue() == null) {
            handleYearSelection(Calendar.getInstance().get(Calendar.YEAR), getString(R.string.period_this_year));
        }
    }

    private void showTier1Dropdown() {
        String[] options = {getString(R.string.period_this_year), getString(R.string.period_last_year), getString(R.string.period_custom_range)};
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.select_period)
                .setItems(options, (dialog, which) -> {
                    Calendar cal = Calendar.getInstance();
                    if (which == 0) handleYearSelection(cal.get(Calendar.YEAR), options[0]);
                    else if (which == 1) handleYearSelection(cal.get(Calendar.YEAR) - 1, options[1]);
                    else showCustomRangePicker();
                }).show();
    }

    private void handleYearSelection(int year, String label) {
        profitLossViewModel.selectPeriod(null, label);
        tier1PeriodText.setText(label);
        tier2ScrollView.setVisibility(View.VISIBLE);
        populateTier2(year);

        Calendar cal = Calendar.getInstance();
        if (year == cal.get(Calendar.YEAR)) selectTier2ByMonth(cal.get(Calendar.MONTH));
        else selectTier2FullYear();
    }

    private void populateTier2(int year) {
        isInternalUpdate = true;
        tier2ToggleGroup.removeAllViews();
        addTier2Button(getString(R.string.full_year), getYearRangeTag(year));

        Calendar cal = Calendar.getInstance();
        int currentYear = cal.get(Calendar.YEAR);
        int limit = (year == currentYear) ? cal.get(Calendar.MONTH) : 11;

        for (int m = limit; m >= 0; m--) {
            addTier2Button(monthNames[m], getMonthRangeTag(year, m));
        }
        isInternalUpdate = false;
    }

    private void selectTier2ByMonth(int month) {
        String target = monthNames[month];
        for (int i = 0; i < tier2ToggleGroup.getChildCount(); i++) {
            MaterialButton btn = (MaterialButton) tier2ToggleGroup.getChildAt(i);
            if (btn.getText().toString().equalsIgnoreCase(target)) {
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
        cal.set(Calendar.MILLISECOND, 0);
        long start = cal.getTimeInMillis();
        cal.set(year, Calendar.DECEMBER, 31, 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return start + "-" + cal.getTimeInMillis();
    }

    private String getMonthRangeTag(int year, int month) {
        Calendar cal = Calendar.getInstance();
        cal.set(year, month, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long start = cal.getTimeInMillis();
        cal.set(year, month, cal.getActualMaximum(Calendar.DAY_OF_MONTH), 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return start + "-" + cal.getTimeInMillis();
    }

    private void showCustomRangePicker() {
        DateRangePickerDialog.show(requireContext(), (start, end) -> {
            profitLossViewModel.selectPeriod(null, getString(R.string.period_custom_range));
            journalViewModel.setCustomDateRange(start, end);
            tier2ScrollView.setVisibility(View.GONE);
        });
    }

    private void generateSnapshotOptions() {
        snapshotOptions = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        int curYear = cal.get(Calendar.YEAR);
        int curQuarter = (cal.get(Calendar.MONTH) / 3) + 1;

        snapshotOptions.add(new PeriodOption(getString(R.string.period_current), getString(R.string.period_current), getString(R.string.as_of, fullDateFormat.format(new Date()))));

        addQuarterOptions(curYear, curQuarter - 1);
        addQuarterOptions(curYear - 1, 4);

        snapshotOptions.add(new PeriodOption((curYear - 1) + " " + getString(R.string.period_previous_year), getString(R.string.period_previous_year), getString(R.string.as_of_with_year, "Dec 31", curYear - 1)));
        snapshotOptions.add(new PeriodOption(getString(R.string.period_custom_to_date), "CUSTOM_SNAPSHOT", ""));

        snapshotDisplayStrings = new String[snapshotOptions.size()];
        for (int i = 0; i < snapshotOptions.size(); i++) snapshotDisplayStrings[i] = snapshotOptions.get(i).display;
    }

    private void addQuarterOptions(int year, int maxQuarter) {
        for (int q = maxQuarter; q >= 1; q--) {
            String date = getQuarterEndDate(q);
            snapshotOptions.add(new PeriodOption(year + " Q" + q + " (" + date + ")", "BS_Q_" + year + "_" + q, getString(R.string.as_of_with_year, date, year)));
        }
    }

    private String getQuarterEndDate(int q) {
        String[] dates = {"Mar 31", "Jun 30", "Sep 30", "Dec 31"};
        return (q >= 1 && q <= 4) ? dates[q - 1] : "";
    }

    private void showSnapshotPeriodDropdown() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.select_period)
                .setItems(snapshotDisplayStrings, (dialog, which) -> {
                    PeriodOption opt = snapshotOptions.get(which);
                    if ("CUSTOM_SNAPSHOT".equals(opt.tag)) showCustomSnapshotPicker();
                    else balanceSheetViewModel.selectPeriod(opt.tag);
                }).show();
    }

    private void showCustomSnapshotPicker() {
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker().setTitleText(R.string.select_period).build();
        picker.addOnPositiveButtonClickListener(selection -> balanceSheetViewModel.selectPeriod("0-" + selection));
        picker.show(getChildFragmentManager(), "SNAPSHOT_PICKER");
    }

    private void updateSnapshotPeriodLabel(String period) {
        if (period.contains("-")) {
            long end = Long.parseLong(period.split("-")[1]);
            snapshotPeriodText.setText(R.string.period_custom_range);
            snapshotRangeDisplay.setText(getString(R.string.as_of, fullDateFormat.format(new Date(end))));
        } else {
            for (PeriodOption opt : snapshotOptions) {
                if (opt.tag.equals(period)) {
                    snapshotPeriodText.setText(opt.display);
                    snapshotRangeDisplay.setText(opt.rangeLabel);
                    break;
                }
            }
        }
    }

    private void updateRangePeriodLabel(String period, String mode) {
        tier1PeriodText.setText(mode == null || mode.isEmpty() ? getString(R.string.period_custom_range) : mode);
        if (!period.contains("-")) {
            tier1RangeDisplay.setText("");
            return;
        }

        String[] dates = period.split("-");
        long start = Long.parseLong(dates[0]);
        long end = Long.parseLong(dates[1]);

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(start);
        int sDay = cal.get(Calendar.DAY_OF_MONTH);
        int sMonth = cal.get(Calendar.MONTH);
        int sYear = cal.get(Calendar.YEAR);

        cal.setTimeInMillis(end);
        if (sDay == 1 && sMonth == cal.get(Calendar.MONTH) && cal.get(Calendar.DAY_OF_MONTH) >= 28) {
            tier1RangeDisplay.setText(monthNames[sMonth] + " " + sYear);
        } else {
            tier1RangeDisplay.setText(fullDateFormat.format(new Date(start)) + " - " + fullDateFormat.format(new Date(end)));
        }
    }
}
