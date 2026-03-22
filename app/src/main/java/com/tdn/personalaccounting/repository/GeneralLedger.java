package com.tdn.personalaccounting.repository;

import com.tdn.personalaccounting.model.AccountSummary;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.repository.entity.AccountIcon;
import com.tdn.personalaccounting.repository.entity.JournalEntry;
import com.tdn.personalaccounting.repository.entity.Transaction;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class GeneralLedger {

    private final AppDatabase db;

    public GeneralLedger(AppDatabase db) {
        this.db = db;
    }

    public void addTransaction(String description, List<JournalEntry> entries, Date date) {
        addTransaction(description, entries, date, null);
    }

    public void addTransaction(String description, List<JournalEntry> entries, Date date, Long categoryId) {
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

        long transactionId = db.transactionDao().insert(new Transaction(0, date, description, categoryId));

        for (JournalEntry entry : entries) {
            entry.setTransactionId(transactionId);
            db.journalEntryDao().insert(entry);
        }
    }

    public void updateTransaction(long transactionId, String description, List<JournalEntry> entries, Date date) {
        updateTransaction(transactionId, description, entries, date, null);
    }

    public void updateTransaction(long transactionId, String description, List<JournalEntry> entries, Date date, Long categoryId) {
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

        db.transactionDao().update(new Transaction(transactionId, date, description, categoryId));
        db.journalEntryDao().deleteByTransactionId(transactionId);

        for (JournalEntry entry : entries) {
            entry.setTransactionId(transactionId);
            db.journalEntryDao().insert(entry);
        }
    }

    public BigDecimal getBalanceForAccountAtDate(long accountId, Date asOfDate) {
        Account account = db.accountDao().getById(accountId);
        if (account == null) return BigDecimal.ZERO;
        List<JournalEntry> entries = db.journalEntryDao().getEntriesForAccountBeforeDate(accountId, asOfDate);
        return calculateBalanceFromEntries(account, entries);
    }

    public BigDecimal getBalanceForAccountTypeAtDate(Account.AccountType type, Date asOfDate) {
        List<Account> accounts = db.accountDao().getAccountsByType(type.name());
        BigDecimal totalBalance = BigDecimal.ZERO;
        for (Account account : accounts) {
            totalBalance = totalBalance.add(getBalanceForAccountAtDate(account.getId(), asOfDate));
        }
        return totalBalance;
    }

    public AccountSummary getAccountSummary(long accountId, String translatedName, Date startDate, Date endDate, AccountIcon icon) {
        Account account = db.accountDao().getById(accountId);
        if (account == null) return null;

        BigDecimal openingBalance;
        if (account.getType() == Account.AccountType.INCOME || account.getType() == Account.AccountType.EXPENSE) {
            openingBalance = BigDecimal.ZERO;
        } else {
            openingBalance = getBalanceForAccountAtDate(accountId, new Date(startDate.getTime() - 1));
        }
        
        List<JournalEntry> entriesInPeriod = db.journalEntryDao().getEntriesForAccountBetweenDates(accountId, startDate, endDate);
        BigDecimal debitTotal = BigDecimal.ZERO;
        BigDecimal creditTotal = BigDecimal.ZERO;
        
        for (JournalEntry entry : entriesInPeriod) {
            if (entry.getType() == JournalEntry.EntryType.DEBIT) {
                debitTotal = debitTotal.add(entry.getAmount());
            } else {
                creditTotal = creditTotal.add(entry.getAmount());
            }
        }

        BigDecimal closingBalance = calculateClosingBalance(account, openingBalance, debitTotal, creditTotal);
        
        return new AccountSummary(account, translatedName, openingBalance, debitTotal, creditTotal, closingBalance, icon);
    }

    private BigDecimal calculateClosingBalance(Account account, BigDecimal opening, BigDecimal debits, BigDecimal credits) {
        if (account.getType() == Account.AccountType.CURRENT_ASSET || 
            account.getType() == Account.AccountType.FIX_ASSET || 
            account.getType() == Account.AccountType.EXPENSE) {
            return opening.add(debits).subtract(credits);
        } else { // LIABILITIES and INCOME
            return opening.add(credits).subtract(debits);
        }
    }

    private BigDecimal calculateBalanceFromEntries(Account account, List<JournalEntry> entries) {
        BigDecimal balance = BigDecimal.ZERO;
        for (JournalEntry entry : entries) {
            if (account.getType() == Account.AccountType.CURRENT_ASSET || 
                account.getType() == Account.AccountType.FIX_ASSET || 
                account.getType() == Account.AccountType.EXPENSE) {
                if (entry.getType() == JournalEntry.EntryType.DEBIT) {
                    balance = balance.add(entry.getAmount());
                } else {
                    balance = balance.subtract(entry.getAmount());
                }
            } else { 
                if (entry.getType() == JournalEntry.EntryType.CREDIT) {
                    balance = balance.add(entry.getAmount());
                } else {
                    balance = balance.subtract(entry.getAmount());
                }
            }
        }
        return balance;
    }
}
