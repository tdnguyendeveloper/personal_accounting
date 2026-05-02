package com.tdn.personalaccounting.model;

import java.math.BigDecimal;

/**
 * Summary data for a specific ledger during a period.
 */
public class LedgerPeriodSummary {
    public BigDecimal openingBalance = BigDecimal.ZERO;
    public BigDecimal totalDebits = BigDecimal.ZERO;
    public BigDecimal totalCredits = BigDecimal.ZERO;
    public BigDecimal closingBalance = BigDecimal.ZERO;
}
