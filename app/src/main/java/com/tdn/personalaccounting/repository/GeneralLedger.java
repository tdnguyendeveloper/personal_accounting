package com.tdn.personalaccounting.repository;

import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.persistance.AppDatabase;
import com.tdn.personalaccounting.persistance.JournalEntry;
import com.tdn.personalaccounting.persistance.Transaction;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public class GeneralLedger {

    private final AppDatabase db;

    public GeneralLedger(AppDatabase db) {
        this.db = db;
    }

    public void addTransaction(String description, List<JournalEntry> entries, Date date) {
        BigDecimal totalDebits = BigDecimal.ZERO;
        BigDecimal totalCredits = BigDecimal.ZERO;

        for (JournalEntry entry : entries) {
            if (entry.getType() == JournalEntry.EntryType.DEBIT) {
                totalDebits = totalDebits.add(entry.getAmount());
            } else {
                totalCredits = totalCredits.add(entry.getAmount());
            }
        }

        if (totalDebits.compareTo(totalCredits) != 0) {
            throw new IllegalArgumentException("Debits and credits do not balance");
        }

        long transactionId = db.transactionDao().insert(new Transaction(0, date, description));

        for (JournalEntry entry : entries) {
            entry.setTransactionId(transactionId);
            db.journalEntryDao().insert(entry);
        }
    }

    public void updateTransaction(long transactionId, String description, List<JournalEntry> entries, Date date) {
        BigDecimal totalDebits = BigDecimal.ZERO;
        BigDecimal totalCredits = BigDecimal.ZERO;

        for (JournalEntry entry : entries) {
            if (entry.getType() == JournalEntry.EntryType.DEBIT) {
                totalDebits = totalDebits.add(entry.getAmount());
            } else {
                totalCredits = totalCredits.add(entry.getAmount());
            }
        }

        if (totalDebits.compareTo(totalCredits) != 0) {
            throw new IllegalArgumentException("Debits and credits do not balance");
        }

        db.transactionDao().update(new Transaction(transactionId, date, description));
        db.journalEntryDao().deleteByTransactionId(transactionId);

        for (JournalEntry entry : entries) {
            entry.setTransactionId(transactionId);
            db.journalEntryDao().insert(entry);
        }
    }

    public BigDecimal getBalanceForAccount(long accountId) {
        Account account = db.accountDao().getById(accountId);
        if (account == null) {
            return BigDecimal.ZERO;
        }

        List<JournalEntry> entries = db.journalEntryDao().getEntriesForAccount(accountId);
        BigDecimal balance = account.getOpeningBalance() != null ? account.getOpeningBalance() : BigDecimal.ZERO;

        for (JournalEntry entry : entries) {
            if (account.getType() == Account.AccountType.ASSET || account.getType() == Account.AccountType.EXPENSE) {
                if (entry.getType() == JournalEntry.EntryType.DEBIT) {
                    balance = balance.add(entry.getAmount());
                } else {
                    balance = balance.subtract(entry.getAmount());
                }
            } else { // LIABILITY, INCOME
                if (entry.getType() == JournalEntry.EntryType.CREDIT) {
                    balance = balance.add(entry.getAmount());
                } else {
                    balance = balance.subtract(entry.getAmount());
                }
            }
        }
        return balance;
    }

    public BigDecimal getBalanceForAccountType(Account.AccountType type) {
        List<Account> accounts = db.accountDao().getAccountsByType(type.name());
        BigDecimal totalBalance = BigDecimal.ZERO;
        for (Account account : accounts) {
            totalBalance = totalBalance.add(getBalanceForAccount(account.getId()));
        }
        return totalBalance;
    }
}
