package com.tdn.personalaccounting.repository.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

import java.math.BigDecimal;

@Entity(tableName = "journal_entries",
        foreignKeys = {
                @ForeignKey(entity = Account.class,
                        parentColumns = "id",
                        childColumns = "accountId",
                        onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Transaction.class,
                        parentColumns = "id",
                        childColumns = "transactionId",
                        onDelete = ForeignKey.CASCADE)
        })
public class JournalEntry {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private long accountId;
    private long transactionId;
    private EntryType type;
    private BigDecimal amount;

    public enum EntryType {
        DEBIT,
        CREDIT
    }

    public JournalEntry() {}

    public JournalEntry(long accountId, long transactionId, EntryType type, BigDecimal amount) {
        this.accountId = accountId;
        this.transactionId = transactionId;
        this.type = type;
        this.amount = amount;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getAccountId() {
        return accountId;
    }

    public void setAccountId(long accountId) {
        this.accountId = accountId;
    }

    public long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(long transactionId) {
        this.transactionId = transactionId;
    }

    public EntryType getType() {
        return type;
    }

    public void setType(EntryType type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
