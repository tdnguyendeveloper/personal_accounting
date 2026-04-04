package com.tdn.personalaccounting.repository.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.tdn.personalaccounting.model.LedgerWithTranslation;
import com.tdn.personalaccounting.repository.entity.Ledger;

import java.util.List;

@Dao
public interface LedgerDao {
    @Query("SELECT * FROM ledgers")
    LiveData<List<Ledger>> getAll();

    @Transaction
    @Query("SELECT l.*, t.name as translatedName, " +
           "i.id as icon_id, i.name as icon_name, i.resId as icon_resId, i.svgPath as icon_svgPath " +
           "FROM ledgers l " +
           "LEFT JOIN ledger_translations t ON l.id = t.ledgerId AND t.locale = :locale " +
           "LEFT JOIN ledger_icons i ON l.iconId = i.id")
    LiveData<List<LedgerWithTranslation>> getAllWithTranslation(String locale);

    @Transaction
    @Query("SELECT a.*, t.name as translatedName, " +
           "i.id as icon_id, i.name as icon_name, i.resId as icon_resId, i.svgPath as icon_svgPath " +
           "FROM ledgers a " +
           "LEFT JOIN ledger_translations t ON a.id = t.ledgerId AND t.locale = :locale " +
           "LEFT JOIN ledger_icons i ON a.iconId = i.id")
    List<LedgerWithTranslation> getAllWithTranslationSync(String locale);

    @Query("SELECT * FROM ledgers")
    List<Ledger> getAllSync();

    @Query("SELECT COUNT(*) FROM ledgers")
    int count();

    @Query("SELECT * FROM ledgers WHERE id = :ledgerId")
    Ledger getById(long ledgerId);

    @Query("SELECT * FROM ledgers WHERE type = :type")
    List<Ledger> getLedgersByType(String type);

    @Insert
    long insert(Ledger ledger);

    @Insert
    void insertAll(Ledger... ledgers);

    @Update
    void update(Ledger ledger);

    @Delete
    void delete(Ledger ledger);
}
