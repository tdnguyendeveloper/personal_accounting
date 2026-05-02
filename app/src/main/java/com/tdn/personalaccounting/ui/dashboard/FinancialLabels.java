package com.tdn.personalaccounting.ui.dashboard;

/**
 * Groups string resource IDs for financial section labels.
 * Uses intention-revealing names to comply with Senior Lead standards.
 */
public class FinancialLabels {
    private int inflowFoundationTitle;
    private int inflowRelativeTitle;
    private int inflowFoundationPercentLabel;
    private int inflowRelativePercentLabel;
    private int outflowFoundationTitle;
    private int outflowRelativeTitle;
    private int outflowFoundationPercentLabel;
    private int outflowRelativePercentLabel;
    private int netResultLabel;

    public int getInflowFoundationTitle() {
        return inflowFoundationTitle;
    }

    public int getInflowRelativeTitle() {
        return inflowRelativeTitle;
    }

    public int getInflowFoundationPercentLabel() {
        return inflowFoundationPercentLabel;
    }

    public int getInflowRelativePercentLabel() {
        return inflowRelativePercentLabel;
    }

    public int getOutflowFoundationTitle() {
        return outflowFoundationTitle;
    }

    public int getOutflowRelativeTitle() {
        return outflowRelativeTitle;
    }

    public int getOutflowFoundationPercentLabel() {
        return outflowFoundationPercentLabel;
    }

    public int getOutflowRelativePercentLabel() {
        return outflowRelativePercentLabel;
    }

    public int getNetResultLabel() {
        return netResultLabel;
    }

    public static class Builder {
        private final FinancialLabels labels = new FinancialLabels();

        public Builder inflow(int foundationTitle, int relativeTitle, int foundationPercent, int relativePercent) {
            labels.inflowFoundationTitle = foundationTitle;
            labels.inflowRelativeTitle = relativeTitle;
            labels.inflowFoundationPercentLabel = foundationPercent;
            labels.inflowRelativePercentLabel = relativePercent;
            return this;
        }

        public Builder outflow(int foundationTitle, int relativeTitle, int foundationPercent, int relativePercent) {
            labels.outflowFoundationTitle = foundationTitle;
            labels.outflowRelativeTitle = relativeTitle;
            labels.outflowFoundationPercentLabel = foundationPercent;
            labels.outflowRelativePercentLabel = relativePercent;
            return this;
        }

        public Builder net(int resId) {
            labels.netResultLabel = resId;
            return this;
        }

        public FinancialLabels build() {
            return labels;
        }
    }
}
