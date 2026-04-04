package com.tdn.personalaccounting.repository.entity;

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

    @Relation(
            parentColumn = "categoryId",
            entityColumn = "id"
    )
    public Category category;
}
