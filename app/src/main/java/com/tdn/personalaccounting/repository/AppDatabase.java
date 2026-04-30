package com.tdn.personalaccounting.repository;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.tdn.personalaccounting.repository.dao.LedgerDao;
import com.tdn.personalaccounting.repository.dao.LedgerIconDao;
import com.tdn.personalaccounting.repository.dao.LedgerTranslationDao;
import com.tdn.personalaccounting.repository.dao.ExchangeRateDao;
import com.tdn.personalaccounting.repository.dao.CategoryDao;
import com.tdn.personalaccounting.repository.dao.CategoryTranslationDao;
import com.tdn.personalaccounting.repository.dao.JournalEntryDao;
import com.tdn.personalaccounting.repository.dao.TransactionDao;
import com.tdn.personalaccounting.repository.entity.Ledger;
import com.tdn.personalaccounting.repository.entity.LedgerIcon;
import com.tdn.personalaccounting.repository.entity.LedgerTranslation;
import com.tdn.personalaccounting.repository.entity.Category;
import com.tdn.personalaccounting.repository.entity.CategoryTranslation;
import com.tdn.personalaccounting.repository.entity.ExchangeRate;
import com.tdn.personalaccounting.repository.entity.JournalEntry;
import com.tdn.personalaccounting.repository.entity.Transaction;
import com.tdn.personalaccounting.util.converter.LedgerTypeConverter;
import com.tdn.personalaccounting.util.converter.BigDecimalConverter;
import com.tdn.personalaccounting.util.converter.DateConverter;
import com.tdn.personalaccounting.util.converter.EntryTypeConverter;
import com.tdn.personalaccounting.util.converter.TransactionStatusConverter;
import com.tdn.personalaccounting.util.converter.TransactionTypeConverter;
import com.tdn.personalaccounting.util.converter.CategoryTypeConverter;

@Database(entities = {Ledger.class, Transaction.class, JournalEntry.class, LedgerTranslation.class, LedgerIcon.class, Category.class, CategoryTranslation.class, ExchangeRate.class}, version = 18, exportSchema = false)
@TypeConverters({BigDecimalConverter.class, DateConverter.class, LedgerTypeConverter.class, EntryTypeConverter.class, TransactionTypeConverter.class, TransactionStatusConverter.class, CategoryTypeConverter.class})
public abstract class AppDatabase extends RoomDatabase {
    public abstract LedgerDao ledgerDao();

    public abstract TransactionDao transactionDao();

    public abstract JournalEntryDao journalEntryDao();

    public abstract LedgerTranslationDao ledgerTranslationDao();

    public abstract LedgerIconDao ledgerIconDao();

    public abstract CategoryDao categoryDao();

    public abstract CategoryTranslationDao categoryTranslationDao();

    public abstract ExchangeRateDao exchangeRateDao();
}
