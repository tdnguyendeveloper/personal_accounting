package com.tdn.personalaccounting.repository.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.tdn.personalaccounting.model.AccountWithTranslation;
import com.tdn.personalaccounting.repository.entity.Account;
import java.util.List;

@Dao
public interface AccountDao {
    @Query("SELECT * FROM accounts")
    LiveData<List<Account>> getAll();

    @Transaction
    @Query("SELECT a.*, COALESCE(t.name, a.name) as translatedName FROM accounts a " +
           "LEFT JOIN account_translations t ON a.id = t.accountId AND t.locale = :locale")
    LiveData<List<AccountWithTranslation>> getAllWithTranslation(String locale);

    @Transaction
    @Query("SELECT a.*, COALESCE(t.name, a.name) as translatedName FROM accounts a " +
           "LEFT JOIN account_translations t ON a.id = t.accountId AND t.locale = :locale")
    List<AccountWithTranslation> getAllWithTranslationSync(String locale);

    @Query("SELECT * FROM accounts")
    List<Account> getAllSync();

    @Query("SELECT COUNT(*) FROM accounts")
    int count();

    @Query("SELECT * FROM accounts WHERE id = :accountId")
    Account getById(long accountId);

    @Query("SELECT * FROM accounts WHERE type = :type")
    List<Account> getAccountsByType(String type);

    @Insert
    long insert(Account account);

    @Insert
    void insertAll(Account... accounts);

    @Update
    void update(Account account);

    @Delete
    void delete(Account account);
}
