package com.tdn.personalaccounting.model;

import androidx.room.Embedded;

import com.tdn.personalaccounting.repository.entity.Ledger;
import com.tdn.personalaccounting.repository.entity.JournalEntry;

import java.math.BigDecimal;
import java.util.Date;

public class LedgerEntry {
    @Embedded
    public JournalEntry journalEntry;

    public enum PrimaryParty {DEBIT, CREDIT, NONE}

    public PrimaryParty primaryParty = PrimaryParty.NONE;
    public Ledger.LedgerType ledgerType;

    public Date date;
    public String description;
    public String categoryName;
    public String debitLedgerName;
    public String creditLedgerName;
    public BigDecimal debitAmount;
    public BigDecimal creditAmount;
    public BigDecimal runningBalance;
    public long transactionId;
    public String currency;
    public BigDecimal originalAmount;

    public LedgerEntry(JournalEntry journalEntry, Date date, String description, long transactionId) {
        this.journalEntry = journalEntry;
        this.date = date;
        this.description = description;
        this.transactionId = transactionId;
    }
}
