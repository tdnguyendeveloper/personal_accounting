package com.tdn.personalaccounting.ui;

import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LifecycleOwner;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.util.DateRangeUtil;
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

public class FinancialFilterController {

    private final Fragment fragment;
    private final JournalViewModel journalViewModel;
    private final ProfitLossViewModel profitLossViewModel;
    private final BalanceSheetViewModel balanceSheetViewModel;
    private final GeneralLedgerSummaryViewModel glSummaryViewModel;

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
    private final SimpleDateFormat fullDateFormat;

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

    public FinancialFilterController(Fragment fragment,
                                    JournalViewModel journalViewModel,
                                    ProfitLossViewModel profitLossViewModel,
                                    BalanceSheetViewModel balanceSheetViewModel,
                                    GeneralLedgerSummaryViewModel glSummaryViewModel) {
        this.fragment = fragment;
        this.journalViewModel = journalViewModel;
        this.profitLossViewModel = profitLossViewModel;
        this.balanceSheetViewModel = balanceSheetViewModel;
        this.glSummaryViewModel = glSummaryViewModel;
        this.fullDateFormat = new SimpleDateFormat(fragment.getString(R.string.date_format_full), Locale.getDefault());
    }

    public void setup(View view, LifecycleOwner lifecycleOwner) {
        setupFilterViews(view);
        setupSnapshotFilter();
        setupRangeFilter();
        setupObservers(lifecycleOwner);
        initDefaultPeriods();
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

    private void setupObservers(LifecycleOwner lifecycleOwner) {
        journalViewModel.getSelectedPeriod().observe(lifecycleOwner, period -> {
            if (period == null) return;
            String mode = profitLossViewModel.getSelectedModeLabel().getValue();
            profitLossViewModel.selectPeriod(period, mode);
            glSummaryViewModel.selectPeriod(period);
            updateRangePeriodLabel(period, mode);
            updateTiersVisibility(mode, period);
        });

        balanceSheetViewModel.getSelectedPeriod().observe(lifecycleOwner, period -> {
            if (period != null) updateSnapshotPeriodLabel(period);
        });
    }

    private void initDefaultPeriods() {
        if (balanceSheetViewModel.getSelectedPeriod().getValue() == null) {
            balanceSheetViewModel.selectPeriod(DateRangeUtil.PERIOD_CURRENT);
        }
        
        String currentPeriod = journalViewModel.getSelectedPeriod().getValue();
        String currentMode = profitLossViewModel.getSelectedModeLabel().getValue();
        
        if (currentPeriod == null) {
            handleYearSelection(Calendar.getInstance().get(Calendar.YEAR), DateRangeUtil.PERIOD_THIS_YEAR);
        } else {
            // Already have a state, ensure UI matches
            updateTiersVisibility(currentMode, currentPeriod);
            updateRangePeriodLabel(currentPeriod, currentMode);
        }
    }

    public void toggleFilterVisibility(boolean isSnapshot) {
        snapshotFilterView.setVisibility(isSnapshot ? View.VISIBLE : View.GONE);
        rangeFilterContainer.setVisibility(isSnapshot ? View.GONE : View.VISIBLE);
    }

    private void showTier1Dropdown() {
        String[] options = {
            fragment.getString(R.string.period_this_year),
            fragment.getString(R.string.period_last_year),
            fragment.getString(R.string.period_custom_range)
        };
        new AlertDialog.Builder(fragment.requireContext())
                .setTitle(R.string.select_period)
                .setItems(options, (dialog, which) -> {
                    Calendar cal = Calendar.getInstance();
                    if (which == 0) handleYearSelection(cal.get(Calendar.YEAR), DateRangeUtil.PERIOD_THIS_YEAR);
                    else if (which == 1) handleYearSelection(cal.get(Calendar.YEAR) - 1, DateRangeUtil.PERIOD_LAST_YEAR);
                    else showCustomRangePicker();
                }).show();
    }

    private void handleYearSelection(int year, String tag) {
        String label = fragment.getString(tag.equals(DateRangeUtil.PERIOD_THIS_YEAR) ? R.string.period_this_year : R.string.period_last_year);
        profitLossViewModel.selectPeriod(null, tag); 
        tier1PeriodText.setText(label);
        
        updateTiersVisibility(tag, null);
        populateTier2(year);

        Calendar cal = Calendar.getInstance();
        if (year == cal.get(Calendar.YEAR)) selectTier2ByMonth(cal.get(Calendar.MONTH));
        else selectTier2FullYear();
    }

    private void updateTiersVisibility(String mode, String period) {
        if (DateRangeUtil.PERIOD_THIS_YEAR.equals(mode) || DateRangeUtil.PERIOD_LAST_YEAR.equals(mode)) {
            tier2ScrollView.setVisibility(View.VISIBLE);
            // If the view was just recreated, buttons might be missing
            if (tier2ToggleGroup.getChildCount() == 0) {
                int year = Calendar.getInstance().get(Calendar.YEAR);
                if (DateRangeUtil.PERIOD_LAST_YEAR.equals(mode)) year--;
                populateTier2(year);
                if (period != null) selectTier2ButtonByTag(period);
            }
        } else {
            tier2ScrollView.setVisibility(View.GONE);
        }
    }

    private void populateTier2(int year) {
        isInternalUpdate = true;
        tier2ToggleGroup.removeAllViews();
        addTier2Button(fragment.getString(R.string.full_year), getYearRangeTag(year));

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

    private void selectTier2ButtonByTag(String tag) {
        isInternalUpdate = true;
        for (int i = 0; i < tier2ToggleGroup.getChildCount(); i++) {
            MaterialButton btn = (MaterialButton) tier2ToggleGroup.getChildAt(i);
            if (tag.equals(btn.getTag())) {
                tier2ToggleGroup.check(btn.getId());
                break;
            }
        }
        isInternalUpdate = false;
    }

    private void addTier2Button(String label, String tag) {
        MaterialButton button = new MaterialButton(fragment.requireContext(), null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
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
        DateRangePickerDialog.show(fragment.requireContext(), (start, end) -> {
            profitLossViewModel.selectPeriod(null, DateRangeUtil.PERIOD_CUSTOM_RANGE);
            journalViewModel.setCustomDateRange(start, end);
            tier2ScrollView.setVisibility(View.GONE);
        });
    }

    private void generateSnapshotOptions() {
        snapshotOptions = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        int curYear = cal.get(Calendar.YEAR);
        int curQuarter = (cal.get(Calendar.MONTH) / 3) + 1;

        snapshotOptions.add(new PeriodOption(fragment.getString(R.string.period_current), DateRangeUtil.PERIOD_CURRENT, fragment.getString(R.string.as_of, fullDateFormat.format(new Date()))));

        addQuarterOptions(curYear, curQuarter - 1);
        addQuarterOptions(curYear - 1, 4);

        snapshotOptions.add(new PeriodOption((curYear - 1) + " " + fragment.getString(R.string.period_previous_year), DateRangeUtil.PERIOD_PREVIOUS_YEAR, fragment.getString(R.string.as_of_with_year, "Dec 31", curYear - 1)));
        snapshotOptions.add(new PeriodOption(fragment.getString(R.string.period_custom_to_date), "CUSTOM_SNAPSHOT", ""));

        snapshotDisplayStrings = new String[snapshotOptions.size()];
        for (int i = 0; i < snapshotOptions.size(); i++) snapshotDisplayStrings[i] = snapshotOptions.get(i).display;
    }

    private void addQuarterOptions(int year, int maxQuarter) {
        for (int q = maxQuarter; q >= 1; q--) {
            String date = getQuarterEndDate(q);
            snapshotOptions.add(new PeriodOption(year + " Q" + q + " (" + date + ")", "BS_Q_" + year + "_" + q, fragment.getString(R.string.as_of_with_year, date, year)));
        }
    }

    private String getQuarterEndDate(int q) {
        String[] dates = {"Mar 31", "Jun 30", "Sep 30", "Dec 31"};
        return (q >= 1 && q <= 4) ? dates[q - 1] : "";
    }

    private void showSnapshotPeriodDropdown() {
        new AlertDialog.Builder(fragment.requireContext())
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
        picker.show(fragment.getChildFragmentManager(), "SNAPSHOT_PICKER");
    }

    private void updateSnapshotPeriodLabel(String period) {
        if (period.contains("-") && period.startsWith("0-")) {
            long end = Long.parseLong(period.split("-")[1]);
            snapshotPeriodText.setText(R.string.period_custom_range);
            snapshotRangeDisplay.setText(fragment.getString(R.string.as_of, fullDateFormat.format(new Date(end))));
        } else {
            for (PeriodOption opt : snapshotOptions) {
                if (opt.tag.equals(period)) {
                    // Update display string from resources for current locale
                    String display = opt.display;
                    if (DateRangeUtil.PERIOD_CURRENT.equals(opt.tag)) display = fragment.getString(R.string.period_current);
                    snapshotPeriodText.setText(display);
                    snapshotRangeDisplay.setText(opt.rangeLabel);
                    break;
                }
            }
        }
    }

    private void updateRangePeriodLabel(String period, String modeTag) {
        int labelResId = R.string.period_custom_range;
        if (DateRangeUtil.PERIOD_THIS_YEAR.equals(modeTag)) labelResId = R.string.period_this_year;
        else if (DateRangeUtil.PERIOD_LAST_YEAR.equals(modeTag)) labelResId = R.string.period_last_year;
        
        tier1PeriodText.setText(fragment.getString(labelResId));
        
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
