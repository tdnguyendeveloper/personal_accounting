package com.tdn.personalaccounting.repository.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.tdn.personalaccounting.repository.entity.LedgerTranslation;

import java.util.List;

@Dao
public interface LedgerTranslationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(LedgerTranslation translation);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<LedgerTranslation> translations);

    @Query("SELECT name FROM ledger_translations WHERE ledgerId = :ledgerId AND locale = :locale")
    String getTranslation(long ledgerId, String locale);
}
