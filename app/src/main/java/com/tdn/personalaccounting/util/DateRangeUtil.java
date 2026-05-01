package com.tdn.personalaccounting.util;

import android.content.Context;

import com.tdn.personalaccounting.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateRangeUtil {

    public static final String PERIOD_CURRENT = "PERIOD_CURRENT";
    public static final String PERIOD_THIS_MONTH = "PERIOD_THIS_MONTH";
    public static final String PERIOD_PREVIOUS_YEAR = "PERIOD_PREVIOUS_YEAR";
    public static final String PERIOD_THIS_YEAR = "PERIOD_THIS_YEAR";
    public static final String PERIOD_LAST_YEAR = "PERIOD_LAST_YEAR";
    public static final String PERIOD_CUSTOM_RANGE = "PERIOD_CUSTOM_RANGE";

    public static final String PERIOD_LAST_MONTH = "PERIOD_LAST_MONTH";
    public static final String PERIOD_THIS_QUARTER = "PERIOD_THIS_QUARTER";
    public static final String PERIOD_LAST_QUARTER = "PERIOD_LAST_QUARTER";
    public static final String PERIOD_PREVIOUS_QUARTER_END = "PERIOD_PREVIOUS_QUARTER_END";

    public static String getFormattedPeriod(Context context, String period) {
        return getFormattedPeriod(context, period, false);
    }

    public static String getFormattedPeriod(Context context, String period, boolean alwaysShowRange) {
        if (period == null) return "";

        // Check for custom range timestamp-timestamp
        if (period.contains("-") && !period.startsWith("PERIOD_") && !period.startsWith("BS_")) {
            try {
                String[] dates = period.split("-");
                long start = Long.parseLong(dates[0]);
                long end = Long.parseLong(dates[1]);
                SimpleDateFormat sdf = new SimpleDateFormat("MMM d", Locale.getDefault());
                SimpleDateFormat yearSdf = new SimpleDateFormat("yyyy", Locale.getDefault());
                return sdf.format(new Date(start)) + " - " + sdf.format(new Date(end)) + ", " + yearSdf.format(new Date(end));
            } catch (Exception ignored) {
            }
        }

        if (alwaysShowRange) {
            Date start = getStartDate(context, period);
            Date end = getEndDate(context, period);
            SimpleDateFormat sdf = new SimpleDateFormat("MMM d", Locale.getDefault());
            SimpleDateFormat yearSdf = new SimpleDateFormat("yyyy", Locale.getDefault());
            return sdf.format(start) + " - " + sdf.format(end) + ", " + yearSdf.format(end);
        }

        // Handle predefined periods
        switch (period) {
            case PERIOD_CURRENT:
                return context.getString(R.string.period_current);
            case PERIOD_THIS_MONTH:
                return context.getString(R.string.period_this_month);
            case PERIOD_LAST_MONTH:
                return context.getString(R.string.period_last_month);
            case PERIOD_THIS_YEAR:
                return context.getString(R.string.period_this_year);
            case PERIOD_LAST_YEAR:
                return context.getString(R.string.period_last_year);
            case PERIOD_THIS_QUARTER:
                return context.getString(R.string.this_quarter);
            case PERIOD_LAST_QUARTER:
                return context.getString(R.string.last_quarter_nl).replace("\n", " ");
            case PERIOD_PREVIOUS_YEAR:
                return context.getString(R.string.period_previous_year);
            case PERIOD_CUSTOM_RANGE:
                return context.getString(R.string.period_custom_range);
        }

        return period;
    }

    public static String getPreviousPeriod(Context context, String period) {
        if (period == null) return PERIOD_LAST_MONTH;

        if (PERIOD_THIS_MONTH.equals(period)) return PERIOD_LAST_MONTH;
        if (PERIOD_THIS_QUARTER.equals(period)) return PERIOD_LAST_QUARTER;
        if (PERIOD_THIS_YEAR.equals(period)) return PERIOD_LAST_YEAR;

        // For other predefined periods or custom ranges, calculate relative shift
        try {
            Date currentStart = getStartDate(context, period);
            Date currentEnd = getEndDate(context, period);
            
            // Special handling for Last Quarter constant to ensure it goes back correctly
            if (PERIOD_LAST_QUARTER.equals(period)) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(currentStart);
                cal.add(Calendar.MONTH, -3);
                long start = cal.getTimeInMillis();
                cal.add(Calendar.MONTH, 2);
                cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
                setToEndOfDay(cal);
                return start + "-" + cal.getTimeInMillis();
            }

            long duration = currentEnd.getTime() - currentStart.getTime() + 1;

            Calendar cal = Calendar.getInstance();
            cal.setTime(currentStart);
            cal.add(Calendar.MILLISECOND, -1);
            long prevEnd = cal.getTimeInMillis();
            long prevStart = prevEnd - duration + 1;

            return prevStart + "-" + prevEnd;
        } catch (Exception e) {
            return period;
        }
    }

    public static String getPreviousQuarterPeriod(Context context, String period) {
        // Specifically for Net Worth: find the quarter end before the current period's end
        Date end = getEndDate(context, period);
        Calendar cal = Calendar.getInstance();
        cal.setTime(end);
        
        int month = cal.get(Calendar.MONTH);
        // Quarters end at 2, 5, 8, 11 (0-indexed)
        // If we are at a quarter end, go to the previous one
        // If not, go to the nearest quarter end in the past
        
        if (month == Calendar.MARCH || month == Calendar.JUNE || month == Calendar.SEPTEMBER || month == Calendar.DECEMBER) {
            cal.add(Calendar.MONTH, -3);
        } else {
            // Find nearest previous quarter end
            int currentQ = (month / 3); // 0, 1, 2, 3
            if (currentQ == 0) {
                cal.add(Calendar.YEAR, -1);
                cal.set(Calendar.MONTH, Calendar.DECEMBER);
            } else {
                cal.set(Calendar.MONTH, (currentQ * 3) - 1);
            }
        }
        
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        long prevEnd = cal.getTimeInMillis();
        return "0-" + prevEnd; // As of mode uses 0 as start
    }

    public static Date getStartDate(Context context, String period) {
        if (period == null) return new Date(0);
        Calendar cal = Calendar.getInstance();

        if (period.contains("-") && !period.startsWith("PERIOD_") && !period.startsWith("BS_")) {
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
        } else if (PERIOD_THIS_QUARTER.equals(period)) {
            int month = cal.get(Calendar.MONTH);
            cal.set(Calendar.MONTH, (month / 3) * 3);
            cal.set(Calendar.DAY_OF_MONTH, 1);
        } else if (PERIOD_LAST_QUARTER.equals(period)) {
            int month = cal.get(Calendar.MONTH);
            int lastQuarterStartMonth = ((month / 3) - 1) * 3;
            cal.set(Calendar.MONTH, lastQuarterStartMonth);
            cal.set(Calendar.DAY_OF_MONTH, 1);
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
            return new Date(0);
        }

        resetTime(cal);
        return cal.getTime();
    }

    public static Date getEndDate(Context context, String period) {
        if (period == null) return new Date();
        Calendar cal = Calendar.getInstance();

        if (period.contains("-") && !period.startsWith("PERIOD_") && !period.startsWith("BS_")) {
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
                    case 1:
                        cal.set(Calendar.MONTH, Calendar.MARCH);
                        cal.set(Calendar.DAY_OF_MONTH, 31);
                        break;
                    case 2:
                        cal.set(Calendar.MONTH, Calendar.JUNE);
                        cal.set(Calendar.DAY_OF_MONTH, 30);
                        break;
                    case 3:
                        cal.set(Calendar.MONTH, Calendar.SEPTEMBER);
                        cal.set(Calendar.DAY_OF_MONTH, 30);
                        break;
                    case 4:
                        cal.set(Calendar.MONTH, Calendar.DECEMBER);
                        cal.set(Calendar.DAY_OF_MONTH, 31);
                        break;
                }
            }
        } else if (PERIOD_CURRENT.equals(period)) {
            // End of today
        } else if (PERIOD_THIS_MONTH.equals(period)) {
            cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        } else if (PERIOD_THIS_QUARTER.equals(period)) {
            int month = cal.get(Calendar.MONTH);
            cal.set(Calendar.MONTH, (month / 3) * 3 + 2);
            cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        } else if (PERIOD_LAST_QUARTER.equals(period)) {
            int month = cal.get(Calendar.MONTH);
            int lastQuarterStartMonth = ((month / 3) - 1) * 3;
            cal.set(Calendar.MONTH, lastQuarterStartMonth + 2);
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

        setToEndOfDay(cal);
        
        Date result = cal.getTime();
        Date now = new Date();
        if (result.after(now)) {
            return now;
        }
        return result;
    }

    private static void resetTime(Calendar cal) {
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
    }

    private static void setToEndOfDay(Calendar cal) {
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
    }
}
