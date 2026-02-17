package com.tdn.personalaccounting.repository.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.tdn.personalaccounting.repository.entity.AccountIcon;

import java.util.List;

@Dao
public interface AccountIconDao {
    @Query("SELECT * FROM account_icons")
    List<AccountIcon> getAll();

    @Query("SELECT * FROM account_icons")
    LiveData<List<AccountIcon>> getAllLiveData();

    @Query("SELECT * FROM account_icons WHERE id = :id")
    AccountIcon getById(long id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(AccountIcon icon);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<AccountIcon> icons);

    @Update
    void update(AccountIcon icon);
}
