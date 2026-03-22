package com.tdn.personalaccounting.ui.chart;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.widget.Toast;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.listener.OnChartValueSelectedListener;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class FinancialPieChartHelper {

    public interface ValueFormatterProvider {
        String formatCurrency(BigDecimal value);
    }

    public static void setup(PieChart chart, Context context, ValueFormatterProvider formatter) {
        chart.setUsePercentValues(true);
        chart.getDescription().setEnabled(false);

        // Increased offsets to accommodate labels outside the slices
        chart.setExtraOffsets(5, 5, 5, 5);

        chart.setDragDecelerationFrictionCoef(0.95f);
        chart.setDrawHoleEnabled(true);
        chart.setHoleColor(Color.TRANSPARENT);
        chart.setTransparentCircleColor(Color.WHITE);
        chart.setTransparentCircleAlpha(110);
        chart.setHoleRadius(50f);
        chart.setTransparentCircleRadius(53f);

        chart.setDrawCenterText(true);
        chart.setRotationAngle(0);
        chart.setRotationEnabled(true);
        chart.setHighlightPerTapEnabled(true);
        chart.getLegend().setEnabled(false);

        // Enable entry labels (account names)
        chart.setDrawEntryLabels(true);

        chart.setOnChartValueSelectedListener(new OnChartValueSelectedListener() {
            @Override
            public void onValueSelected(Entry e, Highlight h) {
                if (e instanceof PieEntry && formatter != null) {
                    PieEntry pe = (PieEntry) e;
                    Toast.makeText(context, pe.getLabel() + ": " + formatter.formatCurrency(new BigDecimal(Float.toString(pe.getValue()))), Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onNothingSelected() {}
        });
    }

    public static void updateData(PieChart chart, List<PieEntry> entries, String label, int textColor) {
        ArrayList<Integer> defaultColors = new ArrayList<>();
        for (int c : ColorTemplate.VORDIPLOM_COLORS) defaultColors.add(c);
        for (int c : ColorTemplate.JOYFUL_COLORS) defaultColors.add(c);
        for (int c : ColorTemplate.COLORFUL_COLORS) defaultColors.add(c);
        for (int c : ColorTemplate.LIBERTY_COLORS) defaultColors.add(c);
        for (int c : ColorTemplate.PASTEL_COLORS) defaultColors.add(c);
        updateData(chart, entries, label, textColor, defaultColors);
    }

    public static void updateData(PieChart chart, List<PieEntry> entries, String label, int textColor, List<Integer> colors) {
        if (entries == null || entries.isEmpty()) {
            chart.setData(null);
            chart.invalidate();
            return;
        }

        PieDataSet dataSet = new PieDataSet(entries, label);
        dataSet.setSliceSpace(3f);
        dataSet.setSelectionShift(8f);

        // Move labels outside for better visibility
        dataSet.setXValuePosition(PieDataSet.ValuePosition.INSIDE_SLICE);
        dataSet.setYValuePosition(PieDataSet.ValuePosition.INSIDE_SLICE);

        // Enable value labels (percentages)
        dataSet.setDrawValues(true);

        // Style connector lines
        dataSet.setValueLineColor(textColor);
        dataSet.setValueLineWidth(1.5f);
        dataSet.setValueLinePart1OffsetPercentage(80f);
        dataSet.setValueLinePart1Length(0.4f);
        dataSet.setValueLinePart2Length(0.4f);
        dataSet.setUsingSliceColorAsValueLineColor(false);

        // Remove icons from the pie chart
        dataSet.setDrawIcons(false);

        dataSet.setColors(colors);

        // Styling for entry labels (account names)
        chart.setEntryLabelColor(textColor);
        chart.setEntryLabelTextSize(11f);
        chart.setEntryLabelTypeface(Typeface.DEFAULT_BOLD);

        PieData data = new PieData(dataSet);
        data.setValueTextSize(11f);
        data.setValueTextColor(textColor);
        data.setValueTypeface(Typeface.DEFAULT_BOLD);

        chart.setData(data);
        chart.highlightValues(null);
        chart.invalidate();
    }
}
