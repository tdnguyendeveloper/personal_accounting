package com.tdn.personalaccounting.repository.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.math.BigDecimal;
import java.util.Date;

@Entity(tableName = "transactions",
        foreignKeys = @ForeignKey(entity = Category.class,
                parentColumns = "id",
                childColumns = "categoryId",
                onDelete = ForeignKey.SET_NULL),
        indices = {@Index("categoryId")})
public class Transaction {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private Date date;
    private String description;
    private Long categoryId;
    private TransactionType type;
    private TransactionStatus status;
    private String currency;
    private BigDecimal exchangeRate;
    private BigDecimal originalAmount;

    public Transaction() {
    }

    @Ignore
    public Transaction(long id, Date date, String description, Long categoryId, TransactionType type, TransactionStatus status) {
        this(id, date, description, categoryId, type, status, "USD", BigDecimal.ONE, BigDecimal.ZERO);
    }

    @Ignore
    public Transaction(long id, Date date, String description, Long categoryId, TransactionType type, TransactionStatus status, String currency, BigDecimal exchangeRate, BigDecimal originalAmount) {
        this.id = id;
        this.date = date;
        this.description = description;
        this.categoryId = categoryId;
        this.type = type;
        this.status = status;
        this.currency = currency;
        this.exchangeRate = exchangeRate;
        this.originalAmount = originalAmount;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public BigDecimal getExchangeRate() {
        return exchangeRate;
    }

    public void setExchangeRate(BigDecimal exchangeRate) {
        this.exchangeRate = exchangeRate;
    }

    public BigDecimal getOriginalAmount() {
        return originalAmount;
    }

    public void setOriginalAmount(BigDecimal originalAmount) {
        this.originalAmount = originalAmount;
    }
}
