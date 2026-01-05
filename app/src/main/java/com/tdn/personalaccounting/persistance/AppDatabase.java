package com.tdn.personalaccounting.persistance;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import com.tdn.personalaccounting.persistance.converter.AccountTypeConverter;
import com.tdn.personalaccounting.persistance.converter.BigDecimalConverter;
import com.tdn.personalaccounting.persistance.converter.DateConverter;
import com.tdn.personalaccounting.persistance.converter.EntryTypeConverter;
import com.tdn.personalaccounting.persistance.dao.AccountDao;
import com.tdn.personalaccounting.persistance.dao.JournalEntryDao;
import com.tdn.personalaccounting.persistance.dao.TransactionDao;

@Database(entities = {Account.class, Transaction.class, JournalEntry.class}, version = 1)
@TypeConverters({BigDecimalConverter.class, DateConverter.class, AccountTypeConverter.class, EntryTypeConverter.class})
public abstract class AppDatabase extends RoomDatabase {
    public abstract AccountDao accountDao();
    public abstract TransactionDao transactionDao();
    public abstract JournalEntryDao journalEntryDao();
}
