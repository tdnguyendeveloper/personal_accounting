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
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointBackward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.util.DateRangeUtil;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateRangePickerDialog {

    public interface OnDateRangeSelectedListener {
        void onDateRangeSelected(long startMillis, long endMillis);
        default void onPresetSelected(String presetKey) {
            // Optional override
        }
    }

    private final Context context;
    private final OnDateRangeSelectedListener listener;
    private AlertDialog dialog;

    private long currentStart;
    private long currentEnd;

    private TextView fromDateText;
    private TextView toDateText;
    private boolean isAsOfMode = false;
    private boolean showSmartComparison = true;
    private String title = null;

    private int selectedYear;
    private final int actualCurrentYear;
    private final int actualCurrentMonth;
    private TextView selectedYearText;

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

    public DateRangePickerDialog(Context context, OnDateRangeSelectedListener listener) {
        this.context = context;
        this.listener = listener;

        Calendar cal = Calendar.getInstance();
        actualCurrentYear = cal.get(Calendar.YEAR);
        actualCurrentMonth = cal.get(Calendar.MONTH);
        selectedYear = actualCurrentYear;

        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        currentEnd = cal.getTimeInMillis();

        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        currentStart = cal.getTimeInMillis();
    }

    public DateRangePickerDialog(Context context, boolean isAsOfMode, OnDateRangeSelectedListener listener) {
        this(context, listener);
        this.isAsOfMode = isAsOfMode;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setShowSmartComparison(boolean show) {
        this.showSmartComparison = show;
    }

    public static void show(Context context, OnDateRangeSelectedListener listener) {
        new DateRangePickerDialog(context, listener).show();
    }

    public static void show(Context context, boolean isAsOfMode, OnDateRangeSelectedListener listener) {
        new DateRangePickerDialog(context, isAsOfMode, listener).show();
    }

    public void show() {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_date_range_picker, null);

        if (title != null) {
            TextView titleView = view.findViewById(R.id.dialog_title);
            if (titleView != null) titleView.setText(title);
        }

        fromDateText = view.findViewById(R.id.from_date_text);
        toDateText = view.findViewById(R.id.to_date_text);
        
        // Hide comparison toggle from the common picker as we are separating them
        View compareToggle = view.findViewById(R.id.compare_toggle_container);
        if (compareToggle != null) compareToggle.setVisibility(View.GONE);

        View smartComparison = view.findViewById(R.id.smart_comparison_card);
        if (smartComparison != null) {
            smartComparison.setVisibility(showSmartComparison ? View.VISIBLE : View.GONE);
        }

        if (isAsOfMode) {
            View labelFrom = view.findViewById(R.id.label_from_date);
            View selectorFrom = view.findViewById(R.id.from_date_selector);
            if (labelFrom != null) labelFrom.setVisibility(View.GONE);
            if (selectorFrom != null) selectorFrom.setVisibility(View.GONE);

            View customRangeTitle = view.findViewById(R.id.custom_range_title);
            if (customRangeTitle != null) customRangeTitle.setVisibility(View.GONE);

            View customRangeContainer = view.findViewById(R.id.custom_range_container);
            if (customRangeContainer != null) customRangeContainer.setVisibility(View.GONE);

            TextView labelTo = view.findViewById(R.id.label_to_date);
            if (labelTo != null) {
                labelTo.setText("AS OF DATE");
            }

            setupYearSelector(view);
        }

        updateDateDisplays();

        setupPresets(view);
        setupCustomSelectors(view);

        view.findViewById(R.id.btn_cancel).setOnClickListener(v -> dialog.dismiss());
        view.findViewById(R.id.btn_apply).setOnClickListener(v -> {
            long start = isAsOfMode ? 0 : currentStart;
            listener.onDateRangeSelected(start, currentEnd);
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

    private void setupYearSelector(View view) {
        View container = view.findViewById(R.id.year_selector_container);
        if (container == null) return;
        container.setVisibility(View.VISIBLE);

        selectedYearText = view.findViewById(R.id.selected_year_text);
        selectedYearText.setText(String.valueOf(selectedYear));

        view.findViewById(R.id.btn_prev_year).setOnClickListener(v -> {
            selectedYear--;
            selectedYearText.setText(String.valueOf(selectedYear));
            updatePresetsForYear(view);
        });

        view.findViewById(R.id.btn_next_year).setOnClickListener(v -> {
            if (selectedYear < actualCurrentYear) {
                selectedYear++;
                selectedYearText.setText(String.valueOf(selectedYear));
                updatePresetsForYear(view);
            }
        });

        updatePresetsForYear(view);
    }

    private void updatePresetsForYear(View view) {
        if (!isAsOfMode) return;

        ((TextView) view.findViewById(R.id.preset_text_1)).setText("Q1\nMar 31");
        ((TextView) view.findViewById(R.id.preset_text_2)).setText("Q2\nJun 30");
        ((TextView) view.findViewById(R.id.preset_text_3)).setText("Q3\nSep 30");
        ((TextView) view.findViewById(R.id.preset_text_4)).setText("Q4\nDec 31");

        view.findViewById(R.id.preset_slot_5).setVisibility(View.GONE);
        view.findViewById(R.id.preset_slot_6).setVisibility(View.GONE);

        if (selectedYear == actualCurrentYear) {
            int currentQ = (actualCurrentMonth / 3) + 1;
            view.findViewById(R.id.preset_slot_1).setVisibility(currentQ >= 1 ? View.VISIBLE : View.GONE);
            view.findViewById(R.id.preset_slot_2).setVisibility(currentQ >= 2 ? View.VISIBLE : View.GONE);
            view.findViewById(R.id.preset_slot_3).setVisibility(currentQ >= 3 ? View.VISIBLE : View.GONE);
            view.findViewById(R.id.preset_slot_4).setVisibility(currentQ >= 4 ? View.VISIBLE : View.GONE);
        } else {
            view.findViewById(R.id.preset_slot_1).setVisibility(View.VISIBLE);
            view.findViewById(R.id.preset_slot_2).setVisibility(View.VISIBLE);
            view.findViewById(R.id.preset_slot_3).setVisibility(View.VISIBLE);
            view.findViewById(R.id.preset_slot_4).setVisibility(View.VISIBLE);
        }
    }

    private void setupPresets(View view) {
        if (isAsOfMode) {
            setupPreset(view.findViewById(R.id.preset_slot_1), () -> selectQuarterEnd(selectedYear, 1));
            setupPreset(view.findViewById(R.id.preset_slot_2), () -> selectQuarterEnd(selectedYear, 2));
            setupPreset(view.findViewById(R.id.preset_slot_3), () -> selectQuarterEnd(selectedYear, 3));
            setupPreset(view.findViewById(R.id.preset_slot_4), () -> selectQuarterEnd(selectedYear, 4));
        } else {
            setupPreset(view.findViewById(R.id.preset_slot_1), DateRangeUtil.PERIOD_THIS_MONTH);
            setupPreset(view.findViewById(R.id.preset_slot_2), DateRangeUtil.PERIOD_LAST_MONTH);
            setupPreset(view.findViewById(R.id.preset_slot_3), DateRangeUtil.PERIOD_THIS_QUARTER);
            setupPreset(view.findViewById(R.id.preset_slot_4), DateRangeUtil.PERIOD_LAST_QUARTER);
            setupPreset(view.findViewById(R.id.preset_slot_5), DateRangeUtil.PERIOD_THIS_YEAR);
            setupPreset(view.findViewById(R.id.preset_slot_6), DateRangeUtil.PERIOD_LAST_YEAR);
        }
    }

    private void selectQuarterEnd(int year, int quarter) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.YEAR, year);
        switch (quarter) {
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
        currentEnd = cal.getTimeInMillis();
        currentStart = 0;
    }

    private void setupPreset(MaterialCardView card, Runnable action) {
        if (card == null) return;
        card.setOnClickListener(v -> {
            resetPresets(v.getRootView());
            card.setStrokeWidth(4);
            card.setStrokeColor(ContextCompat.getColor(context, R.color.primary));
            action.run();
            updateDateDisplays();

            if (isAsOfMode) {
                listener.onDateRangeSelected(0, currentEnd);
                dialog.dismiss();
            }
        });
    }

    private void setupPreset(MaterialCardView card, String presetKey) {
        if (card == null) return;
        card.setOnClickListener(v -> {
            listener.onPresetSelected(presetKey);
            dialog.dismiss();
        });
    }

    private void resetPresets(View root) {
        int[] ids = {R.id.preset_slot_1, R.id.preset_slot_2, R.id.preset_slot_3,
                R.id.preset_slot_4, R.id.preset_slot_5, R.id.preset_slot_6};
        for (int id : ids) {
            MaterialCardView card = root.findViewById(id);
            if (card != null) card.setStrokeWidth(0);
        }
    }

    private void setupCustomSelectors(View view) {
        View fromSelector = view.findViewById(R.id.from_date_selector);
        if (fromSelector != null) {
            fromSelector.setOnClickListener(v -> showPicker(true));
        }
        View toSelector = view.findViewById(R.id.to_date_selector);
        if (toSelector != null) {
            toSelector.setOnClickListener(v -> showPicker(false));
        }
    }

    private void showPicker(boolean isStart) {
        CalendarConstraints constraints = new CalendarConstraints.Builder()
                .setValidator(DateValidatorPointBackward.now())
                .build();

        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setSelection(isStart ? currentStart : currentEnd)
                .setCalendarConstraints(constraints)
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
        if (fromDateText != null) {
            fromDateText.setText(dateFormat.format(new Date(currentStart)));
        }
        if (toDateText != null) {
            toDateText.setText(dateFormat.format(new Date(currentEnd)));
        }
    }

    private void selectThisMonth() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        currentEnd = cal.getTimeInMillis();

        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        currentStart = cal.getTimeInMillis();
    }

    private void selectLastMonth() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, -1);

        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        currentStart = cal.getTimeInMillis();

        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        currentEnd = cal.getTimeInMillis();
    }

    private void selectThisQuarter() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        currentEnd = cal.getTimeInMillis();

        int month = cal.get(Calendar.MONTH);
        cal.set(Calendar.MONTH, (month / 3) * 3);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        currentStart = cal.getTimeInMillis();
    }

    private void selectLastQuarter() {
        Calendar cal = Calendar.getInstance();
        int month = cal.get(Calendar.MONTH);
        int lastQuarterStartMonth = ((month / 3) - 1) * 3;

        cal.set(Calendar.MONTH, lastQuarterStartMonth);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        currentStart = cal.getTimeInMillis();

        cal.add(Calendar.MONTH, 2);
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        currentEnd = cal.getTimeInMillis();
    }

    private void selectYTD() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        currentEnd = cal.getTimeInMillis();

        cal.set(Calendar.MONTH, Calendar.JANUARY);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        currentStart = cal.getTimeInMillis();
    }

    private void selectFullYear() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.MONTH, Calendar.DECEMBER);
        cal.set(Calendar.DAY_OF_MONTH, 31);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        currentEnd = cal.getTimeInMillis();

        cal.set(Calendar.MONTH, Calendar.JANUARY);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        currentStart = cal.getTimeInMillis();
    }
}
