package com.tdn.personalaccounting.model;

import java.math.BigDecimal;

public class CategorySummary {
    private final long accountId;
    private final String categoryName;
    private final BigDecimal totalAmount;
    private final String iconName;
    private final String svgPathData;

    public CategorySummary(long accountId, String categoryName, BigDecimal totalAmount, String iconName, String svgPathData) {
        this.accountId = accountId;
        this.categoryName = categoryName;
        this.totalAmount = totalAmount;
        this.iconName = iconName;
        this.svgPathData = svgPathData;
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

    public String getIconName() {
        return iconName;
    }

    public String getSvgPathData() {
        return svgPathData;
    }
}
