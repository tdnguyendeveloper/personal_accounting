package com.tdn.personalaccounting.model;

import androidx.room.Embedded;
import com.tdn.personalaccounting.repository.entity.JournalEntry;

import java.math.BigDecimal;
import java.util.Date;

public class LedgerEntry {
    @Embedded
    public JournalEntry journalEntry;

    public Date date;
    public String description;
    public String offsetAccountName;
    public String offsetAccountTypePrefix;
    public BigDecimal runningBalance;
    public long transactionId;

    public LedgerEntry(JournalEntry journalEntry, Date date, String description, long transactionId) {
        this.journalEntry = journalEntry;
        this.date = date;
        this.description = description;
        this.transactionId = transactionId;
    }
}
