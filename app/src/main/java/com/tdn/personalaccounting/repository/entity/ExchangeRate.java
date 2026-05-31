package com.tdn.personalaccounting.repository.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.math.BigDecimal;

@Entity(tableName = "exchange_rates")
public class ExchangeRate {
    @PrimaryKey
    @NonNull
    private String currencyCode; // e.g., "VND"
    private BigDecimal rate; // Relative to Base Currency (1 Base = X Local)
    private long lastUpdated;
    private boolean manual;

    public ExchangeRate() {
    }

    public ExchangeRate(@NonNull String currencyCode, BigDecimal rate, long lastUpdated) {
        this(currencyCode, rate, lastUpdated, false);
    }

    public ExchangeRate(@NonNull String currencyCode, BigDecimal rate, long lastUpdated, boolean manual) {
        this.currencyCode = currencyCode;
        this.rate = rate;
        this.lastUpdated = lastUpdated;
        this.manual = manual;
    }

    @NonNull
    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(@NonNull String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }

    public long getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(long lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public boolean isManual() {
        return manual;
    }

    public void setManual(boolean manual) {
        this.manual = manual;
    }
}
