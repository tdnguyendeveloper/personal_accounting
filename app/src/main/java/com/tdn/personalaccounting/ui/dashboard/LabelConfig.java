package com.tdn.personalaccounting.ui.dashboard;

/**
 * Configuration for a set of related financial labels.
 * Complies with the 0-2 argument principle for constructors.
 */
public class LabelConfig {
    private int titleRes;
    private int percentLabelRes;

    public int getTitleRes() {
        return titleRes;
    }

    public int getPercentLabelRes() {
        return percentLabelRes;
    }

    public static class Builder {
        private final LabelConfig config = new LabelConfig();

        public Builder title(int resId) {
            config.titleRes = resId;
            return this;
        }

        public Builder percentLabel(int resId) {
            config.percentLabelRes = resId;
            return this;
        }

        public LabelConfig build() {
            return config;
        }
    }
}
