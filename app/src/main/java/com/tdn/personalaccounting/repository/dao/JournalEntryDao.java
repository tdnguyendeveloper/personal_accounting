package com.tdn.personalaccounting.repository.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.tdn.personalaccounting.repository.entity.JournalEntry;

import java.util.Date;
import java.util.List;

@Dao
public interface JournalEntryDao {
    @Insert
    void insertAll(JournalEntry... journalEntries);

    @Insert
    void insert(JournalEntry journalEntry);

    @Update
    void update(JournalEntry journalEntry);

    @Query("DELETE FROM journal_entries WHERE transactionId = :transactionId")
    void deleteByTransactionId(long transactionId);

    @Query("SELECT * FROM journal_entries WHERE ledgerId = :ledgerId")
    List<JournalEntry> getEntriesForLedger(long ledgerId);

    @Query("SELECT je.* FROM journal_entries je JOIN transactions t ON je.transactionId = t.id WHERE je.ledgerId = :ledgerId AND t.date <= :asOfDate")
    List<JournalEntry> getEntriesForLedgerBeforeDate(long ledgerId, Date asOfDate);

    @Query("SELECT je.* FROM journal_entries je JOIN transactions t ON je.transactionId = t.id WHERE je.ledgerId = :ledgerId AND t.date BETWEEN :startDate AND :endDate")
    List<JournalEntry> getEntriesForLedgerBetweenDates(long ledgerId, Date startDate, Date endDate);

    @Query("SELECT * FROM journal_entries")
    List<JournalEntry> getAllSync();
}
