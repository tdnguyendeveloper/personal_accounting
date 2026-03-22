package com.tdn.personalaccounting.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.tdn.personalaccounting.model.AccountWithTranslation;
import com.tdn.personalaccounting.model.LedgerEntry;
import com.tdn.personalaccounting.repository.AppDatabase;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.GeneralLedger;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.repository.entity.Category;
import com.tdn.personalaccounting.repository.entity.JournalEntry;
import com.tdn.personalaccounting.repository.entity.TransactionWithJournalEntries;
import com.tdn.personalaccounting.util.DateRangeUtil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class LedgerViewModel extends AndroidViewModel {

    public static class LedgerSummary {
        public BigDecimal openingBalance = BigDecimal.ZERO;
        public BigDecimal totalDebits = BigDecimal.ZERO;
        public BigDecimal totalCredits = BigDecimal.ZERO;
        public BigDecimal closingBalance = BigDecimal.ZERO;
    }

    private final MediatorLiveData<List<LedgerEntry>> ledgerEntries = new MediatorLiveData<>();
    private final MutableLiveData<LedgerSummary> ledgerSummary = new MutableLiveData<>(new LedgerSummary());
    private final MediatorLiveData<List<TransactionWithJournalEntries>> transactions = new MediatorLiveData<>();
    private final GeneralLedger generalLedger;
    private final AppDatabase db;
    private LiveData<List<TransactionWithJournalEntries>> currentSource;
    
    private long currentAccountId = -1;

    public LedgerViewModel(@NonNull Application application) {
        super(application);
        db = DatabaseClient.getInstance(application).getAppDatabase();
        generalLedger = new GeneralLedger(db);
    }

    public LiveData<List<LedgerEntry>> getLedgerEntries() { return ledgerEntries; }
    public LiveData<LedgerSummary> getLedgerSummary() { return ledgerSummary; }
    public LiveData<List<TransactionWithJournalEntries>> getTransactions() { return transactions; }
    public long getCurrentAccountId() { return currentAccountId; }

    public void loadTransactions(String period, long accountId) {
        this.currentAccountId = accountId;
        if (currentSource != null) {
            ledgerEntries.removeSource(currentSource);
            transactions.removeSource(currentSource);
        }

        if (period == null) return;
        Date startDate = DateRangeUtil.getStartDate(getApplication(), period);
        Date endDate = DateRangeUtil.getEndDate(getApplication(), period);

        if (accountId != -1) {
            currentSource = db.transactionDao().getTransactionsForAccountBetween(accountId, startDate, endDate);
            ledgerEntries.addSource(currentSource, list -> 
                CompletableFuture.supplyAsync(() -> calculateLedgerData(list, accountId, startDate))
                        .thenAccept(data -> {
                            ledgerEntries.postValue(data.entries);
                            ledgerSummary.postValue(data.summary);
                        })
            );
            transactions.addSource(currentSource, transactions::setValue);
        } else {
            currentSource = db.transactionDao().getTransactionsBetween(startDate, endDate);
            ledgerEntries.addSource(currentSource, list -> 
                CompletableFuture.supplyAsync(() -> calculateGeneralLedgerData(list))
                        .thenAccept(data -> {
                            ledgerEntries.postValue(data.entries);
                            ledgerSummary.postValue(data.summary);
                        })
            );
            transactions.addSource(currentSource, transactions::setValue);
        }
    }

    private static class LedgerData {
        List<LedgerEntry> entries;
        LedgerSummary summary;
    }

    private LedgerData calculateGeneralLedgerData(List<TransactionWithJournalEntries> list) {
        LedgerData data = new LedgerData();
        data.entries = new ArrayList<>();
        data.summary = new LedgerSummary();

        if (list == null) return data;

        Map<Long, AccountWithTranslation> accountMap = getAccountMap();
        Map<Long, Category> categoryMap = getCategoryMap();
        BigDecimal totalDebits = BigDecimal.ZERO;
        BigDecimal totalCredits = BigDecimal.ZERO;

        for (TransactionWithJournalEntries t : list) {
            BigDecimal tDebits = BigDecimal.ZERO;
            BigDecimal tCredits = BigDecimal.ZERO;
            StringBuilder debitAccs = new StringBuilder();
            StringBuilder creditAccs = new StringBuilder();

            for (JournalEntry je : t.journalEntries) {
                AccountWithTranslation awt = accountMap.get(je.getAccountId());
                String name = awt != null ? awt.translatedName : "Unknown";
                String prefix = awt != null ? getTypePrefix(awt.account.getType()) : "";
                String displayName = prefix.isEmpty() ? name : prefix + ": " + name;

                if (je.getType() == JournalEntry.EntryType.DEBIT) {
                    tDebits = tDebits.add(je.getAmount());
                    if (debitAccs.length() > 0) debitAccs.append(", ");
                    debitAccs.append(displayName);
                } else {
                    tCredits = tCredits.add(je.getAmount());
                    if (creditAccs.length() > 0) creditAccs.append(", ");
                    creditAccs.append(displayName);
                }
            }

            totalDebits = totalDebits.add(tDebits);
            totalCredits = totalCredits.add(tCredits);

            LedgerEntry le = new LedgerEntry(t.journalEntries.get(0), t.transaction.getDate(), t.transaction.getDescription(), t.transaction.getId());
            le.debitAccountName = debitAccs.toString();
            le.creditAccountName = creditAccs.toString();
            le.debitAmount = tDebits;
            le.creditAmount = tCredits;
            le.runningBalance = BigDecimal.ZERO;
            le.primaryParty = LedgerEntry.PrimaryParty.NONE;
            le.accountType = null; // GL view

            if (t.transaction.getCategoryId() != null) {
                Category cat = categoryMap.get(t.transaction.getCategoryId());
                if (cat != null) le.categoryName = cat.getName();
            }

            data.entries.add(le);
        }

        data.summary.totalDebits = totalDebits;
        data.summary.totalCredits = totalCredits;
        data.summary.closingBalance = totalDebits.subtract(totalCredits);

        data.entries.sort((e1, e2) -> e2.date.compareTo(e1.date));
        return data;
    }

    private LedgerData calculateLedgerData(List<TransactionWithJournalEntries> list, long accountId, Date startDate) {
        LedgerData data = new LedgerData();
        data.entries = new ArrayList<>();
        data.summary = new LedgerSummary();

        if (list == null) return data;

        Account account = db.accountDao().getById(accountId);
        if (account == null) return data;

        Map<Long, AccountWithTranslation> accountMap = getAccountMap();
        Map<Long, Category> categoryMap = getCategoryMap();
        BigDecimal openingBalance = (account.getType() == Account.AccountType.INCOME || account.getType() == Account.AccountType.EXPENSE)
                ? BigDecimal.ZERO : generalLedger.getBalanceForAccountAtDate(accountId, startDate);
        
        data.summary.openingBalance = openingBalance;
        
        List<TransactionWithJournalEntries> sorted = new ArrayList<>(list);
        sorted.sort(Comparator.comparing(t -> t.transaction.getDate()));

        BigDecimal runningBalance = openingBalance;
        BigDecimal totalDebits = BigDecimal.ZERO;
        BigDecimal totalCredits = BigDecimal.ZERO;

        for (TransactionWithJournalEntries t : sorted) {
            StringBuilder debitAccs = new StringBuilder();
            StringBuilder creditAccs = new StringBuilder();
            JournalEntry primaryJe = null;

            for (JournalEntry je : t.journalEntries) {
                if (je.getAccountId() == accountId) {
                    primaryJe = je;
                    runningBalance = updateBalance(runningBalance, je, account.getType());
                    if (je.getType() == JournalEntry.EntryType.DEBIT) totalDebits = totalDebits.add(je.getAmount());
                    else totalCredits = totalCredits.add(je.getAmount());
                } else {
                    AccountWithTranslation awt = accountMap.get(je.getAccountId());
                    String name = awt != null ? awt.translatedName : "Unknown";
                    String prefix = awt != null ? getTypePrefix(awt.account.getType()) : "";
                    String displayName = prefix.isEmpty() ? name : prefix + ": " + name;

                    if (je.getType() == JournalEntry.EntryType.DEBIT) {
                        if (debitAccs.length() > 0) debitAccs.append(", ");
                        debitAccs.append(displayName);
                    } else {
                        if (creditAccs.length() > 0) creditAccs.append(", ");
                        creditAccs.append(displayName);
                    }
                }
            }

            if (primaryJe != null) {
                LedgerEntry le = new LedgerEntry(primaryJe, t.transaction.getDate(), t.transaction.getDescription(), t.transaction.getId());
                le.debitAccountName = debitAccs.toString();
                le.creditAccountName = creditAccs.toString();
                
                // Set amounts based on the primary entry for this account
                if (primaryJe.getType() == JournalEntry.EntryType.DEBIT) {
                    le.debitAmount = primaryJe.getAmount();
                    le.creditAmount = BigDecimal.ZERO;
                } else {
                    le.debitAmount = BigDecimal.ZERO;
                    le.creditAmount = primaryJe.getAmount();
                }
                
                le.runningBalance = runningBalance;
                le.primaryParty = primaryJe.getType() == JournalEntry.EntryType.DEBIT ? LedgerEntry.PrimaryParty.DEBIT : LedgerEntry.PrimaryParty.CREDIT;
                le.accountType = account.getType();

                if (t.transaction.getCategoryId() != null) {
                    Category cat = categoryMap.get(t.transaction.getCategoryId());
                    if (cat != null) le.categoryName = cat.getName();
                }

                data.entries.add(le);
            }
        }
        
        data.summary.totalDebits = totalDebits;
        data.summary.totalCredits = totalCredits;
        data.summary.closingBalance = runningBalance;

        Collections.reverse(data.entries);
        return data;
    }

    private Map<Long, AccountWithTranslation> getAccountMap() {
        String locale = Locale.getDefault().getLanguage();
        List<AccountWithTranslation> all = db.accountDao().getAllWithTranslationSync(locale);
        Map<Long, AccountWithTranslation> map = new HashMap<>();
        if (all != null) for (AccountWithTranslation a : all) map.put(a.account.getId(), a);
        return map; 
    }

    private Map<Long, Category> getCategoryMap() {
        List<Category> all = db.categoryDao().getAllSync();
        Map<Long, Category> map = new HashMap<>();
        if (all != null) for (Category c : all) map.put(c.getId(), c);
        return map;
    }

    private String getTypePrefix(Account.AccountType type) {
        switch (type) {
            case INCOME: return "Inc";
            case EXPENSE: return "Exp";
            case CURRENT_ASSET: case FIX_ASSET: return "Ast";
            case CURRENT_LIABILITY: case LONG_TERM_LIABILITY: return "Lia";
            default: return "";
        }
    }

    private BigDecimal updateBalance(BigDecimal current, JournalEntry entry, Account.AccountType type) {
        if (type == Account.AccountType.CURRENT_ASSET || type == Account.AccountType.FIX_ASSET || type == Account.AccountType.EXPENSE) {
            return entry.getType() == JournalEntry.EntryType.DEBIT ? current.add(entry.getAmount()) : current.subtract(entry.getAmount());
        } else {
            return entry.getType() == JournalEntry.EntryType.CREDIT ? current.add(entry.getAmount()) : current.subtract(entry.getAmount());
        }
    }
}
