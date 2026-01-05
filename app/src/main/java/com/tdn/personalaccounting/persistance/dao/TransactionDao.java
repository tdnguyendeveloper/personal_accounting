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
}
