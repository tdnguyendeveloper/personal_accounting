package com.tdn.personalaccounting.persistance;

import java.math.BigDecimal;

public class CategorySummary {
    private String categoryName;
    private BigDecimal totalAmount;

    public CategorySummary(String categoryName, BigDecimal totalAmount) {
        this.categoryName = categoryName;
        this.totalAmount = totalAmount;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
}
