package com.tdn.personalaccounting.ui.chart;

import android.content.Context;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.listener.OnChartValueSelectedListener;
import com.tdn.personalaccounting.R;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

public class FinancialBarChartHelper {

    public interface ValueFormatterProvider {
        String formatCurrency(BigDecimal value);
    }

    public static void setup(HorizontalBarChart chart, Context context, String[] labels) {
        int textColor = ContextCompat.getColor(context, R.color.chart_text_color);

        chart.setDrawBarShadow(false);
        chart.setDrawValueAboveBar(false);
        chart.getDescription().setEnabled(false);
        chart.setPinchZoom(false);
        chart.setDrawGridBackground(false);
        
        chart.setFitBars(true);
        chart.setExtraLeftOffset(0f);
        chart.setExtraRightOffset(10f);

        setupXAxis(chart, labels, textColor);
        setupYAxis(chart, textColor);

        chart.getLegend().setEnabled(false);
    }

    public static void setupXAxis(HorizontalBarChart chart, String[] labels, int textColor) {
        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setGranularityEnabled(true);

        xAxis.setAxisMinimum(-0.5f);
        xAxis.setAxisMaximum(labels.length - 0.5f);
        xAxis.setLabelCount(labels.length);
        xAxis.setLabelRotationAngle(0f);
        
        xAxis.setXOffset(10f);
        xAxis.setTextSize(10f);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setTextColor(textColor);
    }

    public static void setupYAxis(HorizontalBarChart chart, int textColor) {
        chart.getAxisLeft().setEnabled(false);
        YAxis rightAxis = chart.getAxisRight();
        rightAxis.setDrawGridLines(false);
        rightAxis.setTextColor(textColor);
        rightAxis.setAxisMinimum(0f);
        rightAxis.setAxisMaximum(100f);
        rightAxis.setLabelCount(5, true);
        rightAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.format(Locale.getDefault(), "%.0f%%", value);
            }
        });
    }

    public static void updateData(HorizontalBarChart chart, List<BarEntry> entries, String label, int[] colors, int textColor) {
        BarDataSet dataSet = new BarDataSet(entries, label);
        dataSet.setColors(colors);
        dataSet.setValueTextColor(textColor);
        dataSet.setValueTextSize(10f);
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                if (value < 5f) return "";
                return String.format(Locale.getDefault(), "%.1f%%", value);
            }
        });

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.6f);
        chart.setData(data);
        chart.invalidate();
    }

    public static void setupInteractions(HorizontalBarChart chart, Context context, String[] labels, String[][] stackLabels, ValueFormatterProvider formatter) {
        chart.setOnChartValueSelectedListener(new OnChartValueSelectedListener() {
            @Override
            public void onValueSelected(Entry e, Highlight h) {
                if (!(e instanceof BarEntry)) return;
                BarEntry be = (BarEntry) e;
                String label = "";
                BigDecimal value = null;

                int x = (int) be.getX();
                if (be.getYVals() == null) {
                    label = (x >= 0 && x < labels.length) ? labels[x] : "";
                    value = (BigDecimal) be.getData();
                } else {
                    BigDecimal[] vals = (BigDecimal[]) be.getData();
                    int idx = h.getStackIndex();
                    if (idx >= 0 && stackLabels != null && x < stackLabels.length && stackLabels[x] != null && idx < stackLabels[x].length) {
                        label = stackLabels[x][idx];
                        value = (vals != null && idx < vals.length) ? vals[idx] : null;
                    } else {
                        label = (x >= 0 && x < labels.length) ? labels[x] : "";
                        if (be.getData() instanceof BigDecimal) value = (BigDecimal) be.getData();
                    }
                }
                if (value != null && formatter != null) {
                    Toast.makeText(context, label + ": " + formatter.formatCurrency(value), Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onNothingSelected() {}
        });
    }
}
