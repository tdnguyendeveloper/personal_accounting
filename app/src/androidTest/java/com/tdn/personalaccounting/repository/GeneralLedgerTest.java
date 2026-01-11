package com.tdn.personalaccounting.repository;

import android.content.Context;
import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.persistance.AppDatabase;
import com.tdn.personalaccounting.persistance.JournalEntry;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;

@RunWith(AndroidJUnit4.class)
public class GeneralLedgerTest {

    private AppDatabase db;
    private GeneralLedger generalLedger;
    private long cashAccountId;
    private long foodAccountId;
    private long incomeAccountId;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase.class)
                .allowMainThreadQueries()
                .build();
        generalLedger = new GeneralLedger(db);

        Account cashAccount = new Account(0, "Cash", Account.AccountType.CURRENT_ASSET);
        Account foodAccount = new Account(0, "Food", Account.AccountType.EXPENSE);
        Account incomeAccount = new Account(0, "Income", Account.AccountType.INCOME);

        cashAccountId = db.accountDao().insert(cashAccount);
        foodAccountId = db.accountDao().insert(foodAccount);
        incomeAccountId = db.accountDao().insert(incomeAccount);
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void testAddTransaction() {
        List<JournalEntry> entries = new ArrayList<>();
        entries.add(new JournalEntry(foodAccountId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("20.00")));
        entries.add(new JournalEntry(cashAccountId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("20.00")));
        
        generalLedger.addTransaction("Bought groceries", entries, new Date());

        assertEquals(0, new BigDecimal("-20.00").compareTo(generalLedger.getBalanceForAccount(cashAccountId)));
        assertEquals(0, new BigDecimal("20.00").compareTo(generalLedger.getBalanceForAccount(foodAccountId)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransaction_unbalanced() {
        List<JournalEntry> entries = new ArrayList<>();
        entries.add(new JournalEntry(foodAccountId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("20.00")));
        entries.add(new JournalEntry(cashAccountId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("19.00")));

        generalLedger.addTransaction("Unbalanced transaction", entries, new Date());
    }

    @Test
    public void testGetAccountBalance_income() {
        List<JournalEntry> entries = new ArrayList<>();
        entries.add(new JournalEntry(cashAccountId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("1000.00")));
        entries.add(new JournalEntry(incomeAccountId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("1000.00")));
        
        generalLedger.addTransaction("Paycheck", entries, new Date());

        assertEquals(0, new BigDecimal("1000.00").compareTo(generalLedger.getBalanceForAccount(cashAccountId)));
        assertEquals(0, new BigDecimal("1000.00").compareTo(generalLedger.getBalanceForAccount(incomeAccountId)));
    }
}
