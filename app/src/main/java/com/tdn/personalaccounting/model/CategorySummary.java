package com.tdn.personalaccounting.model;

import java.math.BigDecimal;

public class CategorySummary {
    private final long ledgerId;
    private final String categoryName;
    private final BigDecimal totalAmount;
    private final int iconResId;
    private final String svgPathData;

    public CategorySummary(long ledgerId, String categoryName, BigDecimal totalAmount, int iconResId, String svgPathData) {
        this.ledgerId = ledgerId;
        this.categoryName = categoryName;
        this.totalAmount = totalAmount;
        this.iconResId = iconResId;
        this.svgPathData = svgPathData;
    }

    public long getLedgerId() {
        return ledgerId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public int getIconResId() {
        return iconResId;
    }

    public String getSvgPathData() {
        return svgPathData;
    }
}
