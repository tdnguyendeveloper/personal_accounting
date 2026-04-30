package com.tdn.personalaccounting.repository.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;
import com.tdn.personalaccounting.repository.entity.Ledger;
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
    @Query("SELECT * FROM transactions WHERE id IN (SELECT DISTINCT transactionId FROM journal_entries WHERE ledgerId = :ledgerId) ORDER BY date DESC")
    LiveData<List<TransactionWithJournalEntries>> getTransactionsForAccount(long ledgerId);

    @Transaction
    @Query("SELECT * FROM transactions WHERE id IN (SELECT DISTINCT transactionId FROM journal_entries WHERE ledgerId IN (SELECT id FROM ledgers WHERE type = :ledgerType)) ORDER BY date DESC")
    LiveData<List<TransactionWithJournalEntries>> getTransactionsForAccountType(Ledger.LedgerType ledgerType);

    @Transaction
    @Query("SELECT * FROM transactions WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    LiveData<List<TransactionWithJournalEntries>> getTransactionsBetween(Date startDate, Date endDate);

    @Transaction
    @Query("SELECT * FROM transactions WHERE id IN (SELECT DISTINCT transactionId FROM journal_entries WHERE ledgerId = :ledgerId) AND date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    LiveData<List<TransactionWithJournalEntries>> getTransactionsForLedgerBetween(long ledgerId, Date startDate, Date endDate);


    @Transaction
    @Query("SELECT * FROM transactions WHERE id IN (SELECT DISTINCT transactionId FROM journal_entries WHERE ledgerId IN (SELECT id FROM ledgers WHERE type = :ledgerType)) AND date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    LiveData<List<TransactionWithJournalEntries>> getTransactionsForAccountTypeBetween(Ledger.LedgerType ledgerType, Date startDate, Date endDate);

    @Query("SELECT COALESCE(SUM(amount), 0) FROM journal_entries WHERE ledgerId IN (SELECT id FROM ledgers WHERE type = :incomeType) AND transactionId IN (SELECT id FROM transactions WHERE date BETWEEN :startDate AND :endDate)")
    LiveData<BigDecimal> getIncomeBetween(Date startDate, Date endDate, Ledger.LedgerType incomeType);

    @Query("SELECT COALESCE(SUM(amount), 0) FROM journal_entries WHERE ledgerId IN (SELECT id FROM ledgers WHERE type = :expenseType) AND transactionId IN (SELECT id FROM transactions WHERE date BETWEEN :startDate AND :endDate)")
    LiveData<BigDecimal> getExpensesBetween(Date startDate, Date endDate, Ledger.LedgerType expenseType);

    @Query("SELECT * FROM transactions")
    List<com.tdn.personalaccounting.repository.entity.Transaction> getAllSyncNonLive();

    @Transaction
    @Query("SELECT ledgers.id as ledgerId, COALESCE(translations.name, ledgers.name) as categoryName, SUM(journal_entries.amount) as totalAmount, icons.resId as iconResId, icons.svgPath as svgPathData FROM journal_entries " +
           "JOIN ledgers ON journal_entries.ledgerId = ledgers.id " +
           "JOIN ledger_icons icons ON ledgers.iconId = icons.id " +
           "LEFT JOIN ledger_translations translations ON ledgers.id = translations.ledgerId AND translations.locale = :locale " +
           "WHERE ledgers.type = :ledgerType AND journal_entries.transactionId IN (SELECT id FROM transactions WHERE date BETWEEN :startDate AND :endDate) " +
           "GROUP BY ledgers.id, categoryName, icons.resId, icons.svgPath ORDER BY totalAmount DESC")
    LiveData<List<CategorySummary>> getCategorySummaryBetween(Date startDate, Date endDate, Ledger.LedgerType ledgerType, String locale);
}
