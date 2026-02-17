package com.tdn.personalaccounting.repository.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.model.CategorySummary;
import com.tdn.personalaccounting.repository.entity.TransactionWithJournalEntries;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Dao
public interface TransactionDao {
    @Transaction
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    LiveData<List<TransactionWithJournalEntries>> getAll();

    @Transaction
    @Query("SELECT * FROM transactions WHERE id = :id")
    LiveData<TransactionWithJournalEntries> get(long id);

    @Insert
    long insert(com.tdn.personalaccounting.repository.entity.Transaction transaction);

    @Update
    void update(com.tdn.personalaccounting.repository.entity.Transaction transaction);

    @Delete
    void delete(com.tdn.personalaccounting.repository.entity.Transaction transaction);

    @Transaction
    @Query("SELECT * FROM transactions WHERE id IN (SELECT DISTINCT transactionId FROM journal_entries WHERE accountId = :accountId) ORDER BY date DESC")
    LiveData<List<TransactionWithJournalEntries>> getTransactionsForAccount(long accountId);

    @Transaction
    @Query("SELECT * FROM transactions WHERE id IN (SELECT DISTINCT transactionId FROM journal_entries WHERE accountId IN (SELECT id FROM accounts WHERE type = :accountType)) ORDER BY date DESC")
    LiveData<List<TransactionWithJournalEntries>> getTransactionsForAccountType(Account.AccountType accountType);

    @Transaction
    @Query("SELECT * FROM transactions WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    LiveData<List<TransactionWithJournalEntries>> getTransactionsBetween(Date startDate, Date endDate);

    @Transaction
    @Query("SELECT * FROM transactions WHERE id IN (SELECT DISTINCT transactionId FROM journal_entries WHERE accountId = :accountId) AND date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    LiveData<List<TransactionWithJournalEntries>> getTransactionsForAccountBetween(long accountId, Date startDate, Date endDate);


    @Transaction
    @Query("SELECT * FROM transactions WHERE id IN (SELECT DISTINCT transactionId FROM journal_entries WHERE accountId IN (SELECT id FROM accounts WHERE type = :accountType)) AND date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    LiveData<List<TransactionWithJournalEntries>> getTransactionsForAccountTypeBetween(Account.AccountType accountType, Date startDate, Date endDate);

    @Query("SELECT COALESCE(SUM(amount), 0) FROM journal_entries WHERE accountId IN (SELECT id FROM accounts WHERE type = :incomeType) AND transactionId IN (SELECT id FROM transactions WHERE date BETWEEN :startDate AND :endDate)")
    LiveData<BigDecimal> getIncomeBetween(Date startDate, Date endDate, Account.AccountType incomeType);

    @Query("SELECT COALESCE(SUM(amount), 0) FROM journal_entries WHERE accountId IN (SELECT id FROM accounts WHERE type = :expenseType) AND transactionId IN (SELECT id FROM transactions WHERE date BETWEEN :startDate AND :endDate)")
    LiveData<BigDecimal> getExpensesBetween(Date startDate, Date endDate, Account.AccountType expenseType);

    @Query("SELECT accounts.id as accountId, COALESCE(translations.name, accounts.name) as categoryName, SUM(journal_entries.amount) as totalAmount, icons.resId as iconResId, icons.svgPath as svgPathData FROM journal_entries " +
           "JOIN accounts ON journal_entries.accountId = accounts.id " +
           "JOIN account_icons icons ON accounts.iconId = icons.id " +
           "LEFT JOIN account_translations translations ON accounts.id = translations.accountId AND translations.locale = :locale " +
           "WHERE accounts.type = :accountType AND journal_entries.transactionId IN (SELECT id FROM transactions WHERE date BETWEEN :startDate AND :endDate) " +
           "GROUP BY accounts.id, categoryName, icons.resId, icons.svgPath ORDER BY totalAmount DESC")
    LiveData<List<CategorySummary>> getCategorySummaryBetween(Date startDate, Date endDate, Account.AccountType accountType, String locale);
}
