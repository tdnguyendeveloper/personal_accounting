package com.tdn.personalaccounting.persistance.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import com.tdn.personalaccounting.persistance.TransactionWithJournalEntries;
import java.util.List;

@Dao
public interface TransactionDao {
    @Transaction
    @Query("SELECT * FROM transactions")
    List<TransactionWithJournalEntries> getAll();

    @Insert
    long insert(com.tdn.personalaccounting.persistance.Transaction transaction);

    @Transaction
    @Query("SELECT * FROM transactions WHERE id IN (SELECT DISTINCT transactionId FROM journal_entries WHERE accountId = :accountId)")
    List<TransactionWithJournalEntries> getTransactionsForAccount(long accountId);

    @Transaction
    @Query("SELECT * FROM transactions WHERE id IN (SELECT DISTINCT transactionId FROM journal_entries WHERE accountId IN (SELECT id FROM accounts WHERE type = :accountType))")
    List<TransactionWithJournalEntries> getTransactionsForAccountType(String accountType);
}
