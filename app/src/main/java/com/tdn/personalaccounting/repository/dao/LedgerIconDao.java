package com.tdn.personalaccounting.repository.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.tdn.personalaccounting.repository.entity.LedgerIcon;

import java.util.List;

@Dao
public interface LedgerIconDao {
    @Query("SELECT * FROM ledger_icons")
    List<LedgerIcon> getAll();

    @Query("SELECT * FROM ledger_icons WHERE id = :id")
    LedgerIcon getById(long id);

    @Query("SELECT * FROM ledger_icons WHERE name = :name")
    LedgerIcon getByName(String name);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(LedgerIcon icon);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<LedgerIcon> icons);
}
