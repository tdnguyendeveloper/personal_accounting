package com.tdn.personalaccounting.ui.dashboard;

import android.widget.TextView;

import com.google.android.material.progressindicator.LinearProgressIndicator;

/**
 * Encapsulates the UI components for a financial dashboard section.
 * Uses intention-revealing names to comply with Senior Lead standards.
 */
public class FinancialViews {
    private LinearProgressIndicator inflowBar;
    private LinearProgressIndicator outflowBar;
    private TextView inflowTitle;
    private TextView outflowTitle;
    private TextView inflowPercentLabel;
    private TextView outflowPercentLabel;
    private TextView netPlusLabel;
    private TextView netMinusLabel;

    public LinearProgressIndicator getInflowBar() {
        return inflowBar;
    }

    public LinearProgressIndicator getOutflowBar() {
        return outflowBar;
    }

    public TextView getInflowTitle() {
        return inflowTitle;
    }

    public TextView getOutflowTitle() {
        return outflowTitle;
    }

    public TextView getInflowPercentLabel() {
        return inflowPercentLabel;
    }

    public TextView getOutflowPercentLabel() {
        return outflowPercentLabel;
    }

    public TextView getNetPlusLabel() {
        return netPlusLabel;
    }

    public TextView getNetMinusLabel() {
        return netMinusLabel;
    }

    public static class Builder {
        private final FinancialViews views = new FinancialViews();

        public Builder bars(LinearProgressIndicator inflowBar, LinearProgressIndicator outflowBar) {
            views.inflowBar = inflowBar;
            views.outflowBar = outflowBar;
            return this;
        }

        public Builder titles(TextView inflowTitle, TextView outflowTitle) {
            views.inflowTitle = inflowTitle;
            views.outflowTitle = outflowTitle;
            return this;
        }

        public Builder labels(TextView inflowPercentLabel, TextView outflowPercentLabel) {
            views.inflowPercentLabel = inflowPercentLabel;
            views.outflowPercentLabel = outflowPercentLabel;
            return this;
        }

        public Builder netLabels(TextView plus, TextView minus) {
            views.netPlusLabel = plus;
            views.netMinusLabel = minus;
            return this;
        }

        public FinancialViews build() {
            return views;
        }
    }
}
