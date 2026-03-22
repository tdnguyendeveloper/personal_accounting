package com.tdn.personalaccounting.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.tdn.personalaccounting.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateRangePickerDialog {

    public interface OnDateRangeSelectedListener {
        void onDateRangeSelected(long startMillis, long endMillis);
    }

    private final Context context;
    private final OnDateRangeSelectedListener listener;
    private AlertDialog dialog;
    
    private long currentStart;
    private long currentEnd;
    
    private TextView fromDateText;
    private TextView toDateText;
    
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

    public DateRangePickerDialog(Context context, OnDateRangeSelectedListener listener) {
        this.context = context;
        this.listener = listener;
        
        Calendar cal = Calendar.getInstance();
        currentEnd = cal.getTimeInMillis();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        currentStart = cal.getTimeInMillis();
    }

    public static void show(Context context, OnDateRangeSelectedListener listener) {
        new DateRangePickerDialog(context, listener).show();
    }

    public void show() {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_date_range_picker, null);
        
        fromDateText = view.findViewById(R.id.from_date_text);
        toDateText = view.findViewById(R.id.to_date_text);
        
        updateDateDisplays();

        setupPresets(view);
        setupCustomSelectors(view);

        view.findViewById(R.id.btn_cancel).setOnClickListener(v -> dialog.dismiss());
        view.findViewById(R.id.btn_apply).setOnClickListener(v -> {
            listener.onDateRangeSelected(currentStart, currentEnd);
            dialog.dismiss();
        });

        dialog = new MaterialAlertDialogBuilder(context)
                .setView(view)
                .create();
        
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        
        dialog.show();
    }

    private void setupPresets(View view) {
        setupPreset(view.findViewById(R.id.preset_this_month), this::selectThisMonth);
        setupPreset(view.findViewById(R.id.preset_last_month), this::selectLastMonth);
        setupPreset(view.findViewById(R.id.preset_this_quarter), this::selectThisQuarter);
        setupPreset(view.findViewById(R.id.preset_last_quarter), this::selectLastQuarter);
        setupPreset(view.findViewById(R.id.preset_ytd), this::selectYTD);
        setupPreset(view.findViewById(R.id.preset_full_year), this::selectFullYear);
    }

    private void setupPreset(MaterialCardView card, Runnable action) {
        card.setOnClickListener(v -> {
            resetPresets(v.getRootView());
            card.setStrokeWidth(4);
            card.setStrokeColor(ContextCompat.getColor(context, R.color.primary));
            action.run();
            updateDateDisplays();
        });
    }

    private void resetPresets(View root) {
        int[] ids = {R.id.preset_this_month, R.id.preset_last_month, R.id.preset_this_quarter, 
                     R.id.preset_last_quarter, R.id.preset_ytd, R.id.preset_full_year};
        for (int id : ids) {
            MaterialCardView card = root.findViewById(id);
            card.setStrokeWidth(0);
        }
    }

    private void setupCustomSelectors(View view) {
        view.findViewById(R.id.from_date_selector).setOnClickListener(v -> showPicker(true));
        view.findViewById(R.id.to_date_selector).setOnClickListener(v -> showPicker(false));
    }

    private void showPicker(boolean isStart) {
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setSelection(isStart ? currentStart : currentEnd)
                .setTheme(R.style.AppMaterialAlertDialogTheme)
                .build();
        
        picker.addOnPositiveButtonClickListener(selection -> {
            if (selection != null) {
                if (isStart) currentStart = selection;
                else currentEnd = selection;
                updateDateDisplays();
            }
        });
        
        if (context instanceof androidx.fragment.app.FragmentActivity) {
            picker.show(((androidx.fragment.app.FragmentActivity) context).getSupportFragmentManager(), "DATE_PICKER");
        }
    }

    private void updateDateDisplays() {
        fromDateText.setText(dateFormat.format(new Date(currentStart)));
        toDateText.setText(dateFormat.format(new Date(currentEnd)));
    }

    private void selectThisMonth() {
        Calendar cal = Calendar.getInstance();
        currentEnd = cal.getTimeInMillis();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        currentStart = cal.getTimeInMillis();
    }

    private void selectLastMonth() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, -1);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        currentStart = cal.getTimeInMillis();
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        currentEnd = cal.getTimeInMillis();
    }

    private void selectThisQuarter() {
        Calendar cal = Calendar.getInstance();
        currentEnd = cal.getTimeInMillis();
        int month = cal.get(Calendar.MONTH);
        cal.set(Calendar.MONTH, (month / 3) * 3);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        currentStart = cal.getTimeInMillis();
    }

    private void selectLastQuarter() {
        Calendar cal = Calendar.getInstance();
        int month = cal.get(Calendar.MONTH);
        int lastQuarterStartMonth = ((month / 3) - 1) * 3;
        cal.set(Calendar.MONTH, lastQuarterStartMonth);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        currentStart = cal.getTimeInMillis();
        cal.add(Calendar.MONTH, 2);
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        currentEnd = cal.getTimeInMillis();
    }

    private void selectYTD() {
        Calendar cal = Calendar.getInstance();
        currentEnd = cal.getTimeInMillis();
        cal.set(Calendar.MONTH, Calendar.JANUARY);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        currentStart = cal.getTimeInMillis();
    }

    private void selectFullYear() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.MONTH, Calendar.DECEMBER);
        cal.set(Calendar.DAY_OF_MONTH, 31);
        currentEnd = cal.getTimeInMillis();
        cal.set(Calendar.MONTH, Calendar.JANUARY);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        currentStart = cal.getTimeInMillis();
    }
}
