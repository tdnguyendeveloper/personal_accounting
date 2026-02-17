package com.tdn.personalaccounting.repository.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.tdn.personalaccounting.repository.entity.AccountTranslation;
import java.util.List;

@Dao
public interface AccountTranslationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(AccountTranslation translation);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<AccountTranslation> translations);

    @Query("SELECT name FROM account_translations WHERE accountId = :accountId AND locale = :locale")
    String getTranslation(long accountId, String locale);
}
