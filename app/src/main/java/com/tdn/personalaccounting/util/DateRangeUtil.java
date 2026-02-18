package com.tdn.personalaccounting.util;

import android.content.Context;
import java.util.Calendar;
import java.util.Date;

public class DateRangeUtil {

    public static final String PERIOD_CURRENT = "PERIOD_CURRENT";
    public static final String PERIOD_THIS_MONTH = "PERIOD_THIS_MONTH";
    public static final String PERIOD_PREVIOUS_YEAR = "PERIOD_PREVIOUS_YEAR";
    public static final String PERIOD_THIS_YEAR = "PERIOD_THIS_YEAR";
    public static final String PERIOD_LAST_YEAR = "PERIOD_LAST_YEAR";
    public static final String PERIOD_CUSTOM_RANGE = "PERIOD_CUSTOM_RANGE";
    
    public static final String PERIOD_LAST_MONTH = "PERIOD_LAST_MONTH";
    public static final String PERIOD_PREVIOUS_QUARTER_END = "PERIOD_PREVIOUS_QUARTER_END";

    public static Date getStartDate(Context context, String period) {
        if (period == null) return new Date(0);
        Calendar cal = Calendar.getInstance();

        if (period.contains("-")) {
            String[] dates = period.split("-");
            try {
                long startMillis = Long.parseLong(dates[0]);
                if (startMillis == 0) return new Date(0);
                cal.setTimeInMillis(startMillis);
            } catch (NumberFormatException e) {
                return new Date(0);
            }
        } else if (period.startsWith("BS_Q_")) {
            String[] parts = period.split("_");
            if (parts.length >= 4) {
                int year = Integer.parseInt(parts[2]);
                int q = Integer.parseInt(parts[3]);
                cal.set(Calendar.YEAR, year);
                cal.set(Calendar.MONTH, (q - 1) * 3);
                cal.set(Calendar.DAY_OF_MONTH, 1);
            }
        } else if (PERIOD_CURRENT.equals(period) || PERIOD_THIS_MONTH.equals(period)) {
            cal.set(Calendar.DAY_OF_MONTH, 1);
        } else if (PERIOD_LAST_MONTH.equals(period)) {
            cal.add(Calendar.MONTH, -1);
            cal.set(Calendar.DAY_OF_MONTH, 1);
        } else if (PERIOD_PREVIOUS_YEAR.equals(period)) {
            cal.add(Calendar.YEAR, -1);
            cal.set(Calendar.MONTH, Calendar.JANUARY);
            cal.set(Calendar.DAY_OF_MONTH, 1);
        } else if (PERIOD_THIS_YEAR.equals(period)) {
            cal.set(Calendar.MONTH, Calendar.JANUARY);
            cal.set(Calendar.DAY_OF_MONTH, 1);
        } else if (PERIOD_LAST_YEAR.equals(period)) {
            cal.add(Calendar.YEAR, -1);
            cal.set(Calendar.MONTH, Calendar.JANUARY);
            cal.set(Calendar.DAY_OF_MONTH, 1);
        } else {
            // Default to all-time start if tag is unknown
            return new Date(0);
        }

        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    public static Date getEndDate(Context context, String period) {
        if (period == null) return new Date();
        Calendar cal = Calendar.getInstance();

        if (period.contains("-")) {
            String[] dates = period.split("-");
            try {
                cal.setTimeInMillis(Long.parseLong(dates[1]));
            } catch (NumberFormatException e) {
                return new Date();
            }
        } else if (period.startsWith("BS_Q_")) {
            String[] parts = period.split("_");
            if (parts.length >= 4) {
                int year = Integer.parseInt(parts[2]);
                int q = Integer.parseInt(parts[3]);
                cal.set(Calendar.YEAR, year);
                switch (q) {
                    case 1: cal.set(Calendar.MONTH, Calendar.MARCH); cal.set(Calendar.DAY_OF_MONTH, 31); break;
                    case 2: cal.set(Calendar.MONTH, Calendar.JUNE); cal.set(Calendar.DAY_OF_MONTH, 30); break;
                    case 3: cal.set(Calendar.MONTH, Calendar.SEPTEMBER); cal.set(Calendar.DAY_OF_MONTH, 30); break;
                    case 4: cal.set(Calendar.MONTH, Calendar.DECEMBER); cal.set(Calendar.DAY_OF_MONTH, 31); break;
                }
            }
        } else if (PERIOD_CURRENT.equals(period)) {
            // Snapshots (Net Worth) use end of today
            cal.set(Calendar.HOUR_OF_DAY, 23);
            cal.set(Calendar.MINUTE, 59);
            cal.set(Calendar.SECOND, 59);
            cal.set(Calendar.MILLISECOND, 999);
            return cal.getTime();
        } else if (PERIOD_THIS_MONTH.equals(period)) {
            // Performance (Net Income) uses full month
            cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        } else if (PERIOD_LAST_MONTH.equals(period)) {
            cal.add(Calendar.MONTH, -1);
            cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        } else if (PERIOD_PREVIOUS_QUARTER_END.equals(period)) {
            int currentMonth = cal.get(Calendar.MONTH);
            int currentQuarter = (currentMonth / 3) + 1;
            
            if (currentQuarter == 1) {
                cal.add(Calendar.YEAR, -1);
                cal.set(Calendar.MONTH, Calendar.DECEMBER);
                cal.set(Calendar.DAY_OF_MONTH, 31);
            } else if (currentQuarter == 2) {
                cal.set(Calendar.MONTH, Calendar.MARCH);
                cal.set(Calendar.DAY_OF_MONTH, 31);
            } else if (currentQuarter == 3) {
                cal.set(Calendar.MONTH, Calendar.JUNE);
                cal.set(Calendar.DAY_OF_MONTH, 30);
            } else {
                cal.set(Calendar.MONTH, Calendar.SEPTEMBER);
                cal.set(Calendar.DAY_OF_MONTH, 30);
            }
        } else if (PERIOD_PREVIOUS_YEAR.equals(period) || PERIOD_LAST_YEAR.equals(period)) {
            cal.add(Calendar.YEAR, -1);
            cal.set(Calendar.MONTH, Calendar.DECEMBER);
            cal.set(Calendar.DAY_OF_MONTH, 31);
        } else if (PERIOD_THIS_YEAR.equals(period)) {
            cal.set(Calendar.MONTH, Calendar.DECEMBER);
            cal.set(Calendar.DAY_OF_MONTH, 31);
        } else {
            return new Date();
        }

        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTime();
    }
}
