package com.tdn.personalaccounting.repository;

import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.persistance.Journal;
import com.tdn.personalaccounting.persistance.JournalEntry;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;

import static org.junit.Assert.assertEquals;

public class GeneralLedgerTest {

    private GeneralLedger generalLedger;
    private Account cashAccount;
    private Account foodAccount;
    private Account incomeAccount;

    @Before
    public void setUp() {
        Journal journal = new Journal(new ArrayList<>());
        generalLedger = new GeneralLedger(journal);
        cashAccount = new Account(1, "Cash", Account.AccountType.ASSET, BigDecimal.ZERO);
        foodAccount = new Account(2, "Food", Account.AccountType.EXPENSE, BigDecimal.ZERO);
        incomeAccount = new Account(3, "Income", Account.AccountType.REVENUE, BigDecimal.ZERO);
    }

    @Test
    public void testAddTransaction() throws Exception {
        // Test a simple transaction: buying food with cash
        ArrayList<JournalEntry> entries = new ArrayList<>();
        entries.add(new JournalEntry(foodAccount, JournalEntry.EntryType.DEBIT, new BigDecimal("20")));
        entries.add(new JournalEntry(cashAccount, JournalEntry.EntryType.CREDIT, new BigDecimal("20")));
        generalLedger.addTransaction("Bought groceries", entries);

        assertEquals(new BigDecimal("-20"), generalLedger.getAccountBalance(cashAccount));
        assertEquals(new BigDecimal("20"), generalLedger.getAccountBalance(foodAccount));
    }

    @Test
    public void testAddTransaction_unbalanced() {
        ArrayList<JournalEntry> entries = new ArrayList<>();
        entries.add(new JournalEntry(foodAccount, JournalEntry.EntryType.DEBIT, new BigDecimal("20")));
        entries.add(new JournalEntry(cashAccount, JournalEntry.EntryType.CREDIT, new BigDecimal("19")));

        try {
            generalLedger.addTransaction("Unbalanced transaction", entries);
        } catch (Exception e) {
            assertEquals("Debits and credits must be equal", e.getMessage());
        }
    }

    @Test
    public void testGetAccountBalance_income() throws Exception {
        // Test income transaction
        ArrayList<JournalEntry> entries = new ArrayList<>();
        entries.add(new JournalEntry(cashAccount, JournalEntry.EntryType.DEBIT, new BigDecimal("1000")));
        entries.add(new JournalEntry(incomeAccount, JournalEntry.EntryType.CREDIT, new BigDecimal("1000")));
        generalLedger.addTransaction("Paycheck", entries);

        assertEquals(new BigDecimal("1000"), generalLedger.getAccountBalance(cashAccount));
        assertEquals(new BigDecimal("1000"), generalLedger.getAccountBalance(incomeAccount));
    }
}
