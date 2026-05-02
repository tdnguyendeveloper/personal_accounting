package com.tdn.personalaccounting.model;

import java.math.BigDecimal;

/**
 * Context for currency reporting, combining code and exchange rate.
 */
public class ReportingContext {
    public final String currencyCode;
    public final BigDecimal rate;

    public ReportingContext(String currencyCode, BigDecimal rate) {
        this.currencyCode = currencyCode;
        this.rate = rate;
    }
}
