package com.tdn.personalaccounting.repository;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.repository.entity.AccountIcon;
import com.tdn.personalaccounting.repository.entity.AccountTranslation;
import com.tdn.personalaccounting.repository.entity.Category;
import com.tdn.personalaccounting.repository.entity.JournalEntry;
import com.tdn.personalaccounting.repository.entity.Transaction;
import com.tdn.personalaccounting.util.converter.AccountTypeConverter;
import com.tdn.personalaccounting.util.converter.BigDecimalConverter;
import com.tdn.personalaccounting.util.converter.DateConverter;
import com.tdn.personalaccounting.util.converter.EntryTypeConverter;
import com.tdn.personalaccounting.repository.dao.AccountDao;
import com.tdn.personalaccounting.repository.dao.AccountIconDao;
import com.tdn.personalaccounting.repository.dao.AccountTranslationDao;
import com.tdn.personalaccounting.repository.dao.CategoryDao;
import com.tdn.personalaccounting.repository.dao.JournalEntryDao;
import com.tdn.personalaccounting.repository.dao.TransactionDao;

@Database(entities = {Account.class, Transaction.class, JournalEntry.class, AccountTranslation.class, AccountIcon.class, Category.class}, version = 8)
@TypeConverters({BigDecimalConverter.class, DateConverter.class, AccountTypeConverter.class, EntryTypeConverter.class})
public abstract class AppDatabase extends RoomDatabase {
    public abstract AccountDao accountDao();
    public abstract TransactionDao transactionDao();
    public abstract JournalEntryDao journalEntryDao();
    public abstract AccountTranslationDao accountTranslationDao();
    public abstract AccountIconDao accountIconDao();
    public abstract CategoryDao categoryDao();
}
