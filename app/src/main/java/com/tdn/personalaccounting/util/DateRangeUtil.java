package com.tdn.personalaccounting.util;

import android.content.Context;
import com.tdn.personalaccounting.R;
import java.util.Calendar;
import java.util.Date;

public class DateRangeUtil {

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
        } else if (period.equals(context.getString(R.string.period_current))) {
            // "Current" for range-based views defaults to start of current month
            cal.set(Calendar.DAY_OF_MONTH, 1);
        } else if (period.equals(context.getString(R.string.period_previous_year))) {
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

    /**
     * Determines the end date for a given period tag.
     */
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
        } else if (period.equals(context.getString(R.string.period_current))) {
            // "Current" snapshot is end of today
            cal.set(Calendar.HOUR_OF_DAY, 23);
            cal.set(Calendar.MINUTE, 59);
            cal.set(Calendar.SECOND, 59);
            cal.set(Calendar.MILLISECOND, 999);
            return cal.getTime();
        } else if (period.equals(context.getString(R.string.period_previous_year))) {
            cal.add(Calendar.YEAR, -1);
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
