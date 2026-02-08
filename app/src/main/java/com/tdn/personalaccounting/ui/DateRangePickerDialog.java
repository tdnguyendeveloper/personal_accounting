package com.tdn.personalaccounting.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.DatePicker;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.FragmentManager;

import com.tdn.personalaccounting.R;

import java.util.Calendar;

public class DateRangePickerDialog {

    public interface OnDateRangeSelectedListener {
        void onDateRangeSelected(long startMillis, long endMillis);
    }

    public static void show(FragmentManager fragmentManager, OnDateRangeSelectedListener listener) {
        // Overload for compatibility
    }

    /**
     * Shows the side-by-side calendar date range picker with dynamic constraints.
     */
    public static void show(Context context, OnDateRangeSelectedListener listener) {
        if (context == null) return;
        
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_date_range_picker, null);
        DatePicker startPicker = view.findViewById(R.id.start_date_picker);
        DatePicker endPicker = view.findViewById(R.id.end_date_picker);

        long today = System.currentTimeMillis();
        
        // Initial Constraints
        startPicker.setMaxDate(today);
        endPicker.setMaxDate(today);

        Calendar startCal = Calendar.getInstance();
        Calendar endCal = Calendar.getInstance();

        // Sync "To" min date with "From" selection
        startPicker.init(startCal.get(Calendar.YEAR), startCal.get(Calendar.MONTH), startCal.get(Calendar.DAY_OF_MONTH), 
            (view1, year, monthOfYear, dayOfMonth) -> {
                Calendar c = Calendar.getInstance();
                c.set(year, monthOfYear, dayOfMonth, 0, 0, 0);
                c.set(Calendar.MILLISECOND, 0);
                endPicker.setMinDate(c.getTimeInMillis());
            });

        // Sync "From" max date with "To" selection
        endPicker.init(endCal.get(Calendar.YEAR), endCal.get(Calendar.MONTH), endCal.get(Calendar.DAY_OF_MONTH), 
            (view1, year, monthOfYear, dayOfMonth) -> {
                Calendar c = Calendar.getInstance();
                c.set(year, monthOfYear, dayOfMonth, 23, 59, 59);
                c.set(Calendar.MILLISECOND, 999);
                long newMax = Math.min(c.getTimeInMillis(), today);
                startPicker.setMaxDate(newMax);
            });

        new AlertDialog.Builder(context)
                .setTitle("Select Date Range")
                .setView(view)
                .setPositiveButton("OK", (dialog, which) -> {
                    Calendar start = Calendar.getInstance();
                    start.set(startPicker.getYear(), startPicker.getMonth(), startPicker.getDayOfMonth(), 0, 0, 0);
                    start.set(Calendar.MILLISECOND, 0);

                    Calendar end = Calendar.getInstance();
                    end.set(endPicker.getYear(), endPicker.getMonth(), endPicker.getDayOfMonth(), 23, 59, 59);
                    end.set(Calendar.MILLISECOND, 999);

                    listener.onDateRangeSelected(start.getTimeInMillis(), end.getTimeInMillis());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
