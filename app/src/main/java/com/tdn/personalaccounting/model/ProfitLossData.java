package com.tdn.personalaccounting.model;

import java.math.BigDecimal;

/**
 * Data structure for Profit & Loss (Income Statement) snapshots.
 */
public class ProfitLossData {
    public final BigDecimal income;
    public final BigDecimal expenses;
    public final BigDecimal netProfit;

    public ProfitLossData(BigDecimal income, BigDecimal expenses) {
        this.income = income != null ? income : BigDecimal.ZERO;
        this.expenses = expenses != null ? expenses : BigDecimal.ZERO;
        this.netProfit = this.income.subtract(this.expenses);
    }
}
