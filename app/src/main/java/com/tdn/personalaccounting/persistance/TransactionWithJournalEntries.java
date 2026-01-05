package com.tdn.personalaccounting.persistance;

import androidx.room.Embedded;
import androidx.room.Relation;

import java.util.List;

public class TransactionWithJournalEntries {
    @Embedded
    public Transaction transaction;

    @Relation(
            parentColumn = "id",
            entityColumn = "transactionId"
    )
    public List<JournalEntry> journalEntries;
}
