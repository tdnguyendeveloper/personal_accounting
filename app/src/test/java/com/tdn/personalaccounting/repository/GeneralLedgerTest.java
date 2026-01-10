package com.tdn.personalaccounting.repository;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.persistance.dao.AccountDao;
import com.tdn.personalaccounting.persistance.AppDatabase;
import com.tdn.personalaccounting.persistance.JournalEntry;
import com.tdn.personalaccounting.persistance.dao.JournalEntryDao;
import com.tdn.personalaccounting.persistance.Transaction;
import com.tdn.personalaccounting.persistance.dao.TransactionDao;

import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class GeneralLedgerTest {

    private AppDatabase db;
    private AccountDao accountDao;
    private TransactionDao transactionDao;
    private JournalEntryDao journalEntryDao;
    private GeneralLedger generalLedger;

    private final long CASH_ACCOUNT_ID = 1L;
    private final long FOOD_ACCOUNT_ID = 2L;

    @Before
    public void setUp() {
        db = mock(AppDatabase.class);
        accountDao = mock(AccountDao.class);
        transactionDao = mock(TransactionDao.class);
        journalEntryDao = mock(JournalEntryDao.class);

        when(db.accountDao()).thenReturn(accountDao);
        when(db.transactionDao()).thenReturn(transactionDao);
        when(db.journalEntryDao()).thenReturn(journalEntryDao);

        generalLedger = new GeneralLedger(db);
    }

    @Test
    public void givenBalancedEntries_whenAddTransaction_thenTransactionAndEntriesAreSaved() {
        List<JournalEntry> entries = new ArrayList<>();
        entries.add(new JournalEntry(FOOD_ACCOUNT_ID, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("20.00")));
        entries.add(new JournalEntry(CASH_ACCOUNT_ID, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("20.00")));

        when(transactionDao.insert(any(Transaction.class))).thenReturn(100L);

        generalLedger.addTransaction("Bought groceries", entries, new Date());

        verify(transactionDao).insert(any(Transaction.class));
        verify(journalEntryDao).insert(entries.get(0));
        verify(journalEntryDao).insert(entries.get(1));
    }

    @Test(expected = IllegalArgumentException.class)
    public void givenUnbalancedEntries_whenAddTransaction_thenThrowIllegalArgumentException() {
        List<JournalEntry> entries = new ArrayList<>();
        entries.add(new JournalEntry(FOOD_ACCOUNT_ID, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("20.00")));
        entries.add(new JournalEntry(CASH_ACCOUNT_ID, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("19.00")));

        generalLedger.addTransaction("Unbalanced transaction", entries, new Date());
    }

    @Test
    public void givenAssetAccountWithEntries_whenGetBalanceForAccount_thenReturnsCorrectBalance() {
        Account cashAccount = new Account(CASH_ACCOUNT_ID, "Cash", Account.AccountType.ASSET);
        when(accountDao.getById(CASH_ACCOUNT_ID)).thenReturn(cashAccount);

        List<JournalEntry> entries = Arrays.asList(
                new JournalEntry(CASH_ACCOUNT_ID, 1, JournalEntry.EntryType.DEBIT, new BigDecimal("100.00")),
                new JournalEntry(CASH_ACCOUNT_ID, 2, JournalEntry.EntryType.CREDIT, new BigDecimal("30.00"))
        );
        when(journalEntryDao.getEntriesForAccount(CASH_ACCOUNT_ID)).thenReturn(entries);

        BigDecimal balance = generalLedger.getBalanceForAccount(CASH_ACCOUNT_ID);
        assertEquals(new BigDecimal("70.00"), balance);
    }

    @Test
    public void givenLiabilityAccountWithEntries_whenGetBalanceForAccount_thenReturnsCorrectBalance() {
        Account creditCard = new Account(3L, "Credit Card", Account.AccountType.LIABILITY);
        long accountId = 3L;
        when(accountDao.getById(accountId)).thenReturn(creditCard);

        List<JournalEntry> entries = Arrays.asList(
                new JournalEntry(accountId, 1, JournalEntry.EntryType.CREDIT, new BigDecimal("50.00")),
                new JournalEntry(accountId, 2, JournalEntry.EntryType.DEBIT, new BigDecimal("10.00"))
        );
        when(journalEntryDao.getEntriesForAccount(accountId)).thenReturn(entries);

        BigDecimal balance = generalLedger.getBalanceForAccount(accountId);
        assertEquals(new BigDecimal("40.00"), balance);
    }
}
