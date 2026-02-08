package com.tdn.personalaccounting.model;

import java.math.BigDecimal;

public class CategorySummary {
    private final long accountId;
    private final String categoryName;
    private final BigDecimal totalAmount;

    public CategorySummary(long accountId, String categoryName, BigDecimal totalAmount) {
        this.accountId = accountId;
        this.categoryName = categoryName;
        this.totalAmount = totalAmount;
    }

    public long getAccountId() {
        return accountId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
}
