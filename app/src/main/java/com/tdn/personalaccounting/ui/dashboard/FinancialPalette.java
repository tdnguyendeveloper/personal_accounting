package com.tdn.personalaccounting.ui.dashboard;

/**
 * Encapsulates selector foundation and track tokens for a financial section.
 * Uses intention-revealing names to comply with Senior Lead standards.
 */
public class FinancialPalette {
    private int inflowColor;
    private int outflowColor;
    private int inflowTrackDefault;
    private int outflowTrackDefault;

    public int getInflowColor() {
        return inflowColor;
    }

    public int getOutflowColor() {
        return outflowColor;
    }

    public int getInflowTrackDefault() {
        return inflowTrackDefault;
    }

    public int getOutflowTrackDefault() {
        return outflowTrackDefault;
    }

    public static class Builder {
        private final FinancialPalette palette = new FinancialPalette();

        public Builder colors(int inflowColor, int outflowColor) {
            palette.inflowColor = inflowColor;
            palette.outflowColor = outflowColor;
            return this;
        }

        public Builder tracks(int inflowTrack, int outflowTrack) {
            palette.inflowTrackDefault = inflowTrack;
            palette.outflowTrackDefault = outflowTrack;
            return this;
        }

        public FinancialPalette build() {
            return palette;
        }
    }
}
