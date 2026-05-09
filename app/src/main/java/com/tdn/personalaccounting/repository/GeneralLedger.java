package com.tdn.personalaccounting.repository;

import com.tdn.personalaccounting.model.LedgerSummary;
import com.tdn.personalaccounting.repository.entity.JournalEntry;
import com.tdn.personalaccounting.repository.entity.Ledger;
import com.tdn.personalaccounting.repository.entity.LedgerIcon;
import com.tdn.personalaccounting.repository.entity.Transaction;
import com.tdn.personalaccounting.repository.entity.TransactionStatus;
import com.tdn.personalaccounting.repository.entity.TransactionType;

import java.math.BigDecimal;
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
        addTransaction(description, entries, date, categoryId, TransactionType.EXPENSE);
    }

    public void addTransaction(String description, List<JournalEntry> entries, Date date, Long categoryId, TransactionType type) {
        addTransaction(description, entries, date, categoryId, type, TransactionStatus.CLEARED, "USD", BigDecimal.ONE, BigDecimal.ZERO);
    }

    public void addTransaction(String description, List<JournalEntry> entries, Date date, Long categoryId, TransactionType type, TransactionStatus status, String currency, BigDecimal exchangeRate, BigDecimal originalAmount) {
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

        db.runInTransaction(() -> {
            long transactionId = db.transactionDao().insert(new Transaction(0L, date, description, categoryId, type, status, currency, exchangeRate, originalAmount));

            for (JournalEntry entry : entries) {
                entry.setTransactionId(transactionId);
                db.journalEntryDao().insert(entry);
            }
        });
    }

    public void updateTransaction(long transactionId, String description, List<JournalEntry> entries, Date date) {
        updateTransaction(transactionId, description, entries, date, null);
    }

    public void updateTransaction(long transactionId, String description, List<JournalEntry> entries, Date date, Long categoryId) {
        updateTransaction(transactionId, description, entries, date, categoryId, TransactionType.EXPENSE);
    }

    public void updateTransaction(long transactionId, String description, List<JournalEntry> entries, Date date, Long categoryId, TransactionType type) {
        updateTransaction(transactionId, description, entries, date, categoryId, type, TransactionStatus.CLEARED, "USD", BigDecimal.ONE, BigDecimal.ZERO);
    }

    public void updateTransaction(long transactionId, String description, List<JournalEntry> entries, Date date, Long categoryId, TransactionType type, TransactionStatus status, String currency, BigDecimal exchangeRate, BigDecimal originalAmount) {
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

        db.runInTransaction(() -> {
            db.transactionDao().update(new Transaction(transactionId, date, description, categoryId, type, status, currency, exchangeRate, originalAmount));
            db.journalEntryDao().deleteByTransactionId(transactionId);

            for (JournalEntry entry : entries) {
                entry.setTransactionId(transactionId);
                db.journalEntryDao().insert(entry);
            }
        });
    }

    public BigDecimal getBalanceForLedgerAtDate(long ledgerId, Date asOfDate) {
        Ledger ledger = db.ledgerDao().getById(ledgerId);
        if (ledger == null) return BigDecimal.ZERO;
        List<JournalEntry> entries = db.journalEntryDao().getEntriesForLedgerBeforeDate(ledgerId, asOfDate);
        return calculateBalanceFromEntries(ledger, entries);
    }

    public BigDecimal getBalanceForLedgerTypeAtDate(Ledger.LedgerType type, Date asOfDate) {
        List<Ledger> ledgers = db.ledgerDao().getLedgersByType(type.name());
        BigDecimal totalBalance = BigDecimal.ZERO;
        for (Ledger ledger : ledgers) {
            totalBalance = totalBalance.add(getBalanceForLedgerAtDate(ledger.getId(), asOfDate));
        }
        return totalBalance;
    }

    public LedgerSummary getLedgerSummary(long ledgerId, String translatedName, Date startDate, Date endDate, LedgerIcon icon) {
        Ledger ledger = db.ledgerDao().getById(ledgerId);
        if (ledger == null) return null;

        BigDecimal openingBalance;
        if (ledger.getType() == Ledger.LedgerType.INCOME || ledger.getType() == Ledger.LedgerType.EXPENSE) {
            openingBalance = BigDecimal.ZERO;
        } else {
            openingBalance = getBalanceForLedgerAtDate(ledgerId, new Date(startDate.getTime() - 1));
        }

        List<JournalEntry> entriesInPeriod = db.journalEntryDao().getEntriesForLedgerBetweenDates(ledgerId, startDate, endDate);
        BigDecimal debitTotal = BigDecimal.ZERO;
        BigDecimal creditTotal = BigDecimal.ZERO;

        for (JournalEntry entry : entriesInPeriod) {
            if (entry.getType() == JournalEntry.EntryType.DEBIT) {
                debitTotal = debitTotal.add(entry.getAmount());
            } else {
                creditTotal = creditTotal.add(entry.getAmount());
            }
        }

        BigDecimal closingBalance = calculateClosingBalance(ledger, openingBalance, debitTotal, creditTotal);

        return new LedgerSummary(ledger, translatedName, openingBalance, debitTotal, creditTotal, closingBalance, icon);
    }

    private BigDecimal calculateClosingBalance(Ledger ledger, BigDecimal opening, BigDecimal debits, BigDecimal credits) {
        boolean isDebitPositive = switch (ledger.getType()) {
            case CURRENT_ASSET, FIX_ASSET, EXPENSE -> true;
            case CURRENT_LIABILITY, LONG_TERM_LIABILITY, EQUITY, INCOME -> false;
        };

        if (isDebitPositive) {
            return opening.add(debits).subtract(credits);
        } else {
            return opening.add(credits).subtract(debits);
        }
    }

    private BigDecimal calculateBalanceFromEntries(Ledger ledger, List<JournalEntry> entries) {
        BigDecimal balance = BigDecimal.ZERO;
        for (JournalEntry entry : entries) {
            boolean isDebit = entry.getType() == JournalEntry.EntryType.DEBIT;
            boolean isIncrease = switch (ledger.getType()) {
                case CURRENT_ASSET, FIX_ASSET, EXPENSE -> isDebit;
                case CURRENT_LIABILITY, LONG_TERM_LIABILITY, EQUITY, INCOME -> !isDebit;
            };

            if (isIncrease) {
                balance = balance.add(entry.getAmount());
            } else {
                balance = balance.subtract(entry.getAmount());
            }
        }
        return balance;
    }
}
