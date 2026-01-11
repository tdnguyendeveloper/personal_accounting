package com.tdn.personalaccounting.ui.util;

import android.content.Context;
import android.view.View;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.tdn.personalaccounting.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class PeriodFilterHelper {

    public interface PeriodSelectionListener {
        void onPeriodSelected(String periodTag);
    }

    private final Context context;
    private final MaterialButtonToggleGroup typeGroup;
    private final MaterialButtonToggleGroup detailGroup;
    private final PeriodSelectionListener listener;
    private final int weeklyId, monthlyId, quarterlyId, yearlyId, allTimeId, customId;

    public PeriodFilterHelper(Context context,
                              MaterialButtonToggleGroup typeGroup,
                              MaterialButtonToggleGroup detailGroup,
                              int weeklyId, int monthlyId, int quarterlyId, int yearlyId, int allTimeId, int customId,
                              PeriodSelectionListener listener) {
        this.context = context;
        this.typeGroup = typeGroup;
        this.detailGroup = detailGroup;
        this.weeklyId = weeklyId;
        this.monthlyId = monthlyId;
        this.quarterlyId = quarterlyId;
        this.yearlyId = yearlyId;
        this.allTimeId = allTimeId;
        this.customId = customId;
        this.listener = listener;

        setup();
    }

    private void setup() {
        typeGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == weeklyId) {
                    populateWeekly();
                } else if (checkedId == monthlyId) {
                    populateMonthly();
                } else if (checkedId == quarterlyId) {
                    populateQuarterly();
                } else if (checkedId == yearlyId) {
                    populateYearly();
                } else if (checkedId == allTimeId) {
                    detailGroup.removeAllViews();
                    listener.onPeriodSelected("ALL_TIME");
                }
            }
        });

        detailGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                MaterialButton button = group.findViewById(checkedId);
                if (button != null) {
                    String tag = (String) button.getTag();
                    if (tag != null) {
                        listener.onPeriodSelected(tag);
                    }
                }
            }
        });
    }

    public void populateWeekly() {
        detailGroup.removeAllViews();
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("MMM d", Locale.getDefault());

        for (int i = 0; i < 8; i++) {
            Calendar startOfWeek = (Calendar) cal.clone();
            startOfWeek.set(Calendar.DAY_OF_WEEK, startOfWeek.getFirstDayOfWeek());
            Calendar endOfWeek = (Calendar) startOfWeek.clone();
            endOfWeek.add(Calendar.DAY_OF_YEAR, 6);

            String label = i == 0 ? context.getString(R.string.this_week) : sdf.format(startOfWeek.getTime()) + " - " + sdf.format(endOfWeek.getTime());
            String tag = startOfWeek.getTimeInMillis() + "-" + endOfWeek.getTimeInMillis();
            
            addToggleButton(detailGroup, label, tag, i == 0);
            cal.add(Calendar.WEEK_OF_YEAR, -1);
        }
    }

    public void populateMonthly() {
        detailGroup.removeAllViews();
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());

        for (int i = 0; i < 12; i++) {
            String label = i == 0 ? context.getString(R.string.this_month) : sdf.format(cal.getTime());
            Calendar startOfMonth = (Calendar) cal.clone();
            startOfMonth.set(Calendar.DAY_OF_MONTH, 1);
            Calendar endOfMonth = (Calendar) cal.clone();
            endOfMonth.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
            
            String tag = startOfMonth.getTimeInMillis() + "-" + endOfMonth.getTimeInMillis();
            addToggleButton(detailGroup, label, tag, i == 0);
            cal.add(Calendar.MONTH, -1);
        }
    }

    public void populateQuarterly() {
        detailGroup.removeAllViews();
        Calendar cal = Calendar.getInstance();

        for (int i = 0; i < 8; i++) {
            int currentMonth = cal.get(Calendar.MONTH);
            int quarter = (currentMonth / 3) + 1;
            int year = cal.get(Calendar.YEAR);

            Calendar startOfQuarter = (Calendar) cal.clone();
            startOfQuarter.set(Calendar.MONTH, (quarter - 1) * 3);
            startOfQuarter.set(Calendar.DAY_OF_MONTH, 1);

            Calendar endOfQuarter = (Calendar) startOfQuarter.clone();
            endOfQuarter.add(Calendar.MONTH, 2);
            endOfQuarter.set(Calendar.DAY_OF_MONTH, endOfQuarter.getActualMaximum(Calendar.DAY_OF_MONTH));

            String label = i == 0 ? context.getString(R.string.this_quarter) : "Q" + quarter + " " + year;
            String tag = startOfQuarter.getTimeInMillis() + "-" + endOfQuarter.getTimeInMillis();
            
            addToggleButton(detailGroup, label, tag, i == 0);
            cal.add(Calendar.MONTH, -3);
        }
    }

    public void populateYearly() {
        detailGroup.removeAllViews();
        Calendar cal = Calendar.getInstance();
        for (int i = 0; i < 5; i++) {
            int year = cal.get(Calendar.YEAR);
            Calendar startOfYear = (Calendar) cal.clone();
            startOfYear.set(Calendar.MONTH, Calendar.JANUARY);
            startOfYear.set(Calendar.DAY_OF_MONTH, 1);
            Calendar endOfYear = (Calendar) cal.clone();
            endOfYear.set(Calendar.MONTH, Calendar.DECEMBER);
            endOfYear.set(Calendar.DAY_OF_MONTH, 31);

            String tag = startOfYear.getTimeInMillis() + "-" + endOfYear.getTimeInMillis();
            String label = i == 0 ? context.getString(R.string.this_year) : String.valueOf(year);
            addToggleButton(detailGroup, label, tag, i == 0);
            cal.add(Calendar.YEAR, -1);
        }
    }

    public void setCustomRange(long startMillis, long endMillis) {
        String tag = startMillis + "-" + endMillis;
        SimpleDateFormat sdf = new SimpleDateFormat("MMM d, yyyy", Locale.getDefault());
        Calendar start = Calendar.getInstance();
        start.setTimeInMillis(startMillis);
        Calendar end = Calendar.getInstance();
        end.setTimeInMillis(endMillis);
        
        String label = sdf.format(start.getTime()) + " - " + sdf.format(end.getTime());
        detailGroup.removeAllViews();
        addToggleButton(detailGroup, label, tag, true);
        listener.onPeriodSelected(tag);
    }

    private void addToggleButton(MaterialButtonToggleGroup group, String label, String tag, boolean checked) {
        MaterialButton button = new MaterialButton(context, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        button.setId(View.generateViewId());
        button.setText(label);
        button.setTag(tag);
        button.setCheckable(true);
        button.setPadding(24, 0, 24, 0);
        button.setTextSize(12);
        group.addView(button);
        if (checked) {
            group.check(button.getId());
        }
    }
}
