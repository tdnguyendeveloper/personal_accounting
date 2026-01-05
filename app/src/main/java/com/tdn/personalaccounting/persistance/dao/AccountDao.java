package com.tdn.personalaccounting.persistance.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.tdn.personalaccounting.persistance.Account;
import java.util.List;

@Dao
public interface AccountDao {
    @Query("SELECT * FROM accounts")
    List<Account> getAll();

    @Query("SELECT * FROM accounts WHERE id = :accountId")
    Account getById(long accountId);

    @Query("SELECT * FROM accounts WHERE type = :type")
    List<Account> getAccountsByType(String type);

    @Insert
    long insert(Account account);

    @Insert
    void insertAll(Account... accounts);
}
