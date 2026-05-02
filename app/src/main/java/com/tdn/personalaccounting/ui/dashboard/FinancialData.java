package com.tdn.personalaccounting.ui.dashboard;

import java.math.BigDecimal;

public class FinancialData {
    private BigDecimal inflow = BigDecimal.ZERO;
    private BigDecimal outflow = BigDecimal.ZERO;
    private BigDecimal net = BigDecimal.ZERO;

    public BigDecimal getInflow() {
        return inflow;
    }

    public BigDecimal getOutflow() {
        return outflow;
    }

    public BigDecimal getNet() {
        return net;
    }

    public static class Builder {
        private final FinancialData data = new FinancialData();

        public Builder inflow(BigDecimal val) {
            if (val != null) data.inflow = val;
            return this;
        }

        public Builder outflow(BigDecimal val) {
            if (val != null) data.outflow = val;
            return this;
        }

        public Builder net(BigDecimal val) {
            if (val != null) data.net = val;
            return this;
        }

        public FinancialData build() {
            return data;
        }
    }
}
