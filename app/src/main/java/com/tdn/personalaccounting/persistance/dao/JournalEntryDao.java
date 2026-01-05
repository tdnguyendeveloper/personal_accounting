package com.tdn.personalaccounting.persistance.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.tdn.personalaccounting.persistance.JournalEntry;

import java.util.List;

@Dao
public interface JournalEntryDao {
    @Insert
    void insertAll(JournalEntry... journalEntries);

    @Insert
    void insert(JournalEntry journalEntry);

    @Query("SELECT * FROM journal_entries WHERE accountId = :accountId")
    List<JournalEntry> getEntriesForAccount(long accountId);
}
