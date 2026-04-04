package com.tdn.personalaccounting.repository;

import android.content.Context;
import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.tdn.personalaccounting.repository.entity.Ledger;
import com.tdn.personalaccounting.repository.entity.JournalEntry;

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
    private long cashLedgerId;
    private long foodLedgerId;
    private long incomeLedgerId;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase.class)
                .allowMainThreadQueries()
                .build();
        generalLedger = new GeneralLedger(db);

        Ledger cashLedger = new Ledger(0, "Cash", Ledger.LedgerType.CURRENT_ASSET);
        Ledger foodLedger = new Ledger(0, "Food", Ledger.LedgerType.EXPENSE);
        Ledger incomeLedger = new Ledger(0, "Income", Ledger.LedgerType.INCOME);

        cashLedgerId = db.ledgerDao().insert(cashLedger);
        foodLedgerId = db.ledgerDao().insert(foodLedger);
        incomeLedgerId = db.ledgerDao().insert(incomeLedger);
    }

    @After
    public void tearDown() {
        db.close();
    }

    @Test
    public void testAddTransaction() {
        List<JournalEntry> entries = new ArrayList<>();
        entries.add(new JournalEntry(foodLedgerId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("20.00")));
        entries.add(new JournalEntry(cashLedgerId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("20.00")));
        
        generalLedger.addTransaction("Bought groceries", entries, new Date());

        assertEquals(0, new BigDecimal("-20.00").compareTo(generalLedger.getBalanceForAccount(cashLedgerId)));
        assertEquals(0, new BigDecimal("20.00").compareTo(generalLedger.getBalanceForAccount(foodLedgerId)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddTransaction_unbalanced() {
        List<JournalEntry> entries = new ArrayList<>();
        entries.add(new JournalEntry(foodLedgerId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("20.00")));
        entries.add(new JournalEntry(cashLedgerId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("19.00")));

        generalLedger.addTransaction("Unbalanced transaction", entries, new Date());
    }

    @Test
    public void testGetAccountBalance_income() {
        List<JournalEntry> entries = new ArrayList<>();
        entries.add(new JournalEntry(cashLedgerId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("1000.00")));
        entries.add(new JournalEntry(incomeLedgerId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("1000.00")));
        
        generalLedger.addTransaction("Paycheck", entries, new Date());

        assertEquals(0, new BigDecimal("1000.00").compareTo(generalLedger.getBalanceForAccount(cashLedgerId)));
        assertEquals(0, new BigDecimal("1000.00").compareTo(generalLedger.getBalanceForAccount(incomeLedgerId)));
    }
}
