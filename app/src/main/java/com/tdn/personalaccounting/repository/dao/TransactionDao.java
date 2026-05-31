package com.tdn.personalaccounting.repository.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.tdn.personalaccounting.model.CategorySummary;
import com.tdn.personalaccounting.repository.entity.Ledger;
import com.tdn.personalaccounting.repository.entity.TransactionWithJournalEntries;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Dao
public interface TransactionDao {
    @Transaction
    @Query("SELECT DISTINCT t.* FROM transactions t JOIN journal_entries je ON t.id = je.transactionId ORDER BY t.date DESC")
    LiveData<List<TransactionWithJournalEntries>> getAll();

    @Transaction
    @Query("SELECT * FROM transactions WHERE id = :id")
    LiveData<TransactionWithJournalEntries> get(long id);

    @Query("SELECT COUNT(*) FROM transactions")
    int count();

    @Insert
    long insert(com.tdn.personalaccounting.repository.entity.Transaction transaction);

    @Update
    void update(com.tdn.personalaccounting.repository.entity.Transaction transaction);

    @Delete
    void delete(com.tdn.personalaccounting.repository.entity.Transaction transaction);

    @Transaction
    @Query("SELECT DISTINCT t.* FROM transactions t JOIN journal_entries je ON t.id = je.transactionId WHERE t.date BETWEEN :startDate AND :endDate ORDER BY t.date DESC")
    LiveData<List<TransactionWithJournalEntries>> getTransactionsBetween(Date startDate, Date endDate);

    @Transaction
    @Query("SELECT DISTINCT t.* FROM transactions t JOIN journal_entries je ON t.id = je.transactionId WHERE je.ledgerId = :ledgerId AND t.date BETWEEN :startDate AND :endDate ORDER BY t.date DESC")
    LiveData<List<TransactionWithJournalEntries>> getTransactionsForLedgerBetween(long ledgerId, Date startDate, Date endDate);


    @Transaction
    @Query("SELECT DISTINCT t.* FROM transactions t JOIN journal_entries je ON t.id = je.transactionId JOIN ledgers l ON je.ledgerId = l.id WHERE l.type = :ledgerType AND t.date BETWEEN :startDate AND :endDate ORDER BY t.date DESC")
    LiveData<List<TransactionWithJournalEntries>> getTransactionsForAccountTypeBetween(Ledger.LedgerType ledgerType, Date startDate, Date endDate);

    @Query("SELECT COALESCE(SUM(je.amount), 0) FROM journal_entries je JOIN transactions t ON je.transactionId = t.id JOIN ledgers l ON je.ledgerId = l.id WHERE l.type = :incomeType AND t.date BETWEEN :startDate AND :endDate")
    LiveData<BigDecimal> getIncomeBetween(Date startDate, Date endDate, Ledger.LedgerType incomeType);

    @Query("SELECT COALESCE(SUM(je.amount), 0) FROM journal_entries je JOIN transactions t ON je.transactionId = t.id JOIN ledgers l ON je.ledgerId = l.id WHERE l.type = :expenseType AND t.date BETWEEN :startDate AND :endDate")
    LiveData<BigDecimal> getExpensesBetween(Date startDate, Date endDate, Ledger.LedgerType expenseType);

    @Query("SELECT COALESCE(SUM(CASE WHEN je.type = 'DEBIT' THEN je.amount ELSE -je.amount END), 0) FROM journal_entries je JOIN transactions t ON je.transactionId = t.id JOIN ledgers l ON je.ledgerId = l.id WHERE l.type IN (:types) AND t.date <= :asOfDate")
    LiveData<BigDecimal> getBalanceForLedgerTypesAtDate(List<Ledger.LedgerType> types, Date asOfDate);

    @Transaction
    @Query("SELECT ledgers.id as ledgerId, COALESCE(translations.name, ledgers.name) as categoryName, SUM(journal_entries.amount) as totalAmount, icons.resId as iconResId, icons.svgPath as svgPathData FROM journal_entries " +
            "JOIN ledgers ON journal_entries.ledgerId = ledgers.id " +
            "JOIN transactions ON journal_entries.transactionId = transactions.id " +
            "JOIN ledger_icons icons ON ledgers.iconId = icons.id " +
            "LEFT JOIN ledger_translations translations ON ledgers.id = translations.ledgerId AND translations.locale = :locale " +
            "WHERE ledgers.type = :ledgerType AND transactions.date BETWEEN :startDate AND :endDate " +
            "GROUP BY ledgers.id, categoryName, icons.resId, icons.svgPath ORDER BY totalAmount DESC")
    LiveData<List<CategorySummary>> getCategorySummaryBetween(Date startDate, Date endDate, Ledger.LedgerType ledgerType, String locale);
}
