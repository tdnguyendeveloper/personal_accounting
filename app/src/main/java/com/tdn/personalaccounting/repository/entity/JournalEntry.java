package com.tdn.personalaccounting.repository.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.math.BigDecimal;

@Entity(tableName = "journal_entries",
        foreignKeys = {
                @ForeignKey(entity = Ledger.class,
                        parentColumns = "id",
                        childColumns = "ledgerId",
                        onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Transaction.class,
                        parentColumns = "id",
                        childColumns = "transactionId",
                        onDelete = ForeignKey.CASCADE)
        },
        indices = {
                @Index("ledgerId"),
                @Index("transactionId")
        })
public class JournalEntry {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private long ledgerId;
    private long transactionId;
    private EntryType type;
    private BigDecimal amount;

    public enum EntryType {
        DEBIT,
        CREDIT
    }

    public JournalEntry() {
    }

    @Ignore
    public JournalEntry(long ledgerId, long transactionId, EntryType type, BigDecimal amount) {
        this.ledgerId = ledgerId;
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

    public long getLedgerId() {
        return ledgerId;
    }

    public void setLedgerId(long ledgerId) {
        this.ledgerId = ledgerId;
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
