package com.tdn.personalaccounting.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.tdn.personalaccounting.model.LedgerWithTranslation;
import com.tdn.personalaccounting.model.LedgerEntry;
import com.tdn.personalaccounting.repository.AppDatabase;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.GeneralLedger;
import com.tdn.personalaccounting.repository.entity.Ledger;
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
    private final LiveData<AppDatabase> dbObservable;
    private LiveData<List<TransactionWithJournalEntries>> currentSource;

    private long currentLedgerId = -1;
    private String currentPeriod;

    public LedgerViewModel(@NonNull Application application) {
        super(application);
        dbObservable = DatabaseClient.getInstance(application).getDbObservable();
        
        // React to DB changes (profile switches)
        ledgerEntries.addSource(dbObservable, db -> {
            if (currentPeriod != null) loadTransactions(currentPeriod, currentLedgerId);
        });
    }

    public LiveData<List<LedgerEntry>> getLedgerEntries() {
        return ledgerEntries;
    }

    public LiveData<LedgerSummary> getLedgerSummary() {
        return ledgerSummary;
    }

    public LiveData<List<TransactionWithJournalEntries>> getTransactions() {
        return transactions;
    }

    public long getCurrentLedgerId() {
        return currentLedgerId;
    }

    public void loadTransactions(String period, long ledgerId) {
        this.currentPeriod = period;
        this.currentLedgerId = ledgerId;
        
        AppDatabase db = dbObservable.getValue();
        if (db == null) return;

        if (currentSource != null) {
            ledgerEntries.removeSource(currentSource);
            transactions.removeSource(currentSource);
        }

        if (period == null) return;
        Date startDate = DateRangeUtil.getStartDate(getApplication(), period);
        Date endDate = DateRangeUtil.getEndDate(getApplication(), period);

        if (ledgerId != -1) {
            currentSource = db.transactionDao().getTransactionsForLedgerBetween(ledgerId, startDate, endDate);
            ledgerEntries.addSource(currentSource, list ->
                    CompletableFuture.supplyAsync(() -> calculateLedgerData(db, list, ledgerId, startDate))
                            .thenAccept(data -> {
                                ledgerEntries.postValue(data.entries);
                                ledgerSummary.postValue(data.summary);
                            })
            );
            transactions.addSource(currentSource, transactions::setValue);
        } else {
            currentSource = db.transactionDao().getTransactionsBetween(startDate, endDate);
            ledgerEntries.addSource(currentSource, list ->
                    CompletableFuture.supplyAsync(() -> calculateGeneralLedgerData(db, list))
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

    private LedgerData calculateGeneralLedgerData(AppDatabase db, List<TransactionWithJournalEntries> list) {
        LedgerData data = new LedgerData();
        data.entries = new ArrayList<>();
        data.summary = new LedgerSummary();

        if (list == null) return data;

        Map<Long, LedgerWithTranslation> ledgerMap = getLedgerMap(db);
        Map<Long, Category> categoryMap = getCategoryMap(db);
        BigDecimal totalDebits = BigDecimal.ZERO;
        BigDecimal totalCredits = BigDecimal.ZERO;

        for (TransactionWithJournalEntries t : list) {
            BigDecimal tDebits = BigDecimal.ZERO;
            BigDecimal tCredits = BigDecimal.ZERO;
            StringBuilder debitLedgers = new StringBuilder();
            StringBuilder creditLedgers = new StringBuilder();

            for (JournalEntry je : t.journalEntries) {
                LedgerWithTranslation awt = ledgerMap.get(je.getLedgerId());
                String name = awt != null ? awt.translatedName : "Unknown";
                String prefix = awt != null ? getTypePrefix(awt.ledger.getType()) : "";
                String displayName = prefix.isEmpty() ? name : prefix + ": " + name;

                if (je.getType() == JournalEntry.EntryType.DEBIT) {
                    tDebits = tDebits.add(je.getAmount());
                    if (debitLedgers.length() > 0) debitLedgers.append(", ");
                    debitLedgers.append(displayName);
                } else {
                    tCredits = tCredits.add(je.getAmount());
                    if (creditLedgers.length() > 0) creditLedgers.append(", ");
                    creditLedgers.append(displayName);
                }
            }

            totalDebits = totalDebits.add(tDebits);
            totalCredits = totalCredits.add(tCredits);

            LedgerEntry le = new LedgerEntry(t.journalEntries.get(0), t.transaction.getDate(), t.transaction.getDescription(), t.transaction.getId());
            le.debitLedgerName = debitLedgers.toString();
            le.creditLedgerName = creditLedgers.toString();
            le.debitAmount = tDebits;
            le.creditAmount = tCredits;
            le.runningBalance = BigDecimal.ZERO;
            le.primaryParty = LedgerEntry.PrimaryParty.NONE;
            le.ledgerType = null; // GL view
            le.currency = t.transaction.getCurrency();
            le.originalAmount = t.transaction.getOriginalAmount();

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

    private LedgerData calculateLedgerData(AppDatabase db, List<TransactionWithJournalEntries> list, long ledgerId, Date startDate) {
        LedgerData data = new LedgerData();
        data.entries = new ArrayList<>();
        data.summary = new LedgerSummary();

        if (list == null) return data;

        Ledger ledger = db.ledgerDao().getById(ledgerId);
        if (ledger == null) return data;

        GeneralLedger gl = new GeneralLedger(db);
        Map<Long, LedgerWithTranslation> ledgerMap = getLedgerMap(db);
        Map<Long, Category> categoryMap = getCategoryMap(db);
        BigDecimal openingBalance = (ledger.getType() == Ledger.LedgerType.INCOME || ledger.getType() == Ledger.LedgerType.EXPENSE)
                ? BigDecimal.ZERO : gl.getBalanceForLedgerAtDate(ledgerId, startDate);

        data.summary.openingBalance = openingBalance;

        List<TransactionWithJournalEntries> sorted = new ArrayList<>(list);
        sorted.sort(Comparator.comparing(t -> t.transaction.getDate()));

        BigDecimal runningBalance = openingBalance;
        BigDecimal totalDebits = BigDecimal.ZERO;
        BigDecimal totalCredits = BigDecimal.ZERO;

        for (TransactionWithJournalEntries t : sorted) {
            StringBuilder debitLedgers = new StringBuilder();
            StringBuilder creditLedgers = new StringBuilder();
            JournalEntry primaryJe = null;

            for (JournalEntry je : t.journalEntries) {
                if (je.getLedgerId() == ledgerId) {
                    primaryJe = je;
                    runningBalance = updateBalance(runningBalance, je, ledger.getType());
                    if (je.getType() == JournalEntry.EntryType.DEBIT)
                        totalDebits = totalDebits.add(je.getAmount());
                    else totalCredits = totalCredits.add(je.getAmount());
                } else {
                    LedgerWithTranslation awt = ledgerMap.get(je.getLedgerId());
                    String name = awt != null ? awt.translatedName : "Unknown";
                    String prefix = awt != null ? getTypePrefix(awt.ledger.getType()) : "";
                    String displayName = prefix.isEmpty() ? name : prefix + ": " + name;

                    if (je.getType() == JournalEntry.EntryType.DEBIT) {
                        if (debitLedgers.length() > 0) debitLedgers.append(", ");
                        debitLedgers.append(displayName);
                    } else {
                        if (creditLedgers.length() > 0) creditLedgers.append(", ");
                        creditLedgers.append(displayName);
                    }
                }
            }

            if (primaryJe != null) {
                LedgerEntry le = new LedgerEntry(primaryJe, t.transaction.getDate(), t.transaction.getDescription(), t.transaction.getId());
                le.debitLedgerName = debitLedgers.toString();
                le.creditLedgerName = creditLedgers.toString();
                le.currency = t.transaction.getCurrency();
                le.originalAmount = t.transaction.getOriginalAmount();

                // Set amounts based on the primary entry for this ledger
                if (primaryJe.getType() == JournalEntry.EntryType.DEBIT) {
                    le.debitAmount = primaryJe.getAmount();
                    le.creditAmount = BigDecimal.ZERO;
                } else {
                    le.debitAmount = BigDecimal.ZERO;
                    le.creditAmount = primaryJe.getAmount();
                }

                le.runningBalance = runningBalance;
                le.primaryParty = primaryJe.getType() == JournalEntry.EntryType.DEBIT ? LedgerEntry.PrimaryParty.DEBIT : LedgerEntry.PrimaryParty.CREDIT;
                le.ledgerType = ledger.getType();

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

    private Map<Long, LedgerWithTranslation> getLedgerMap(AppDatabase db) {
        String locale = Locale.getDefault().getLanguage();
        List<LedgerWithTranslation> all = db.ledgerDao().getAllWithTranslationSync(locale);
        Map<Long, LedgerWithTranslation> map = new HashMap<>();
        if (all != null) for (LedgerWithTranslation a : all) map.put(a.ledger.getId(), a);
        return map;
    }

    private Map<Long, Category> getCategoryMap(AppDatabase db) {
        List<Category> all = db.categoryDao().getAllSync();
        Map<Long, Category> map = new HashMap<>();
        if (all != null) for (Category c : all) map.put(c.getId(), c);
        return map;
    }

    private String getTypePrefix(Ledger.LedgerType type) {
        switch (type) {
            case INCOME:
                return "Inc";
            case EXPENSE:
                return "Exp";
            case CURRENT_ASSET:
            case FIX_ASSET:
                return "Ast";
            case CURRENT_LIABILITY:
            case LONG_TERM_LIABILITY:
                return "Lia";
            default:
                return "";
        }
    }

    private BigDecimal updateBalance(BigDecimal current, JournalEntry entry, Ledger.LedgerType type) {
        if (type == Ledger.LedgerType.CURRENT_ASSET || type == Ledger.LedgerType.FIX_ASSET || type == Ledger.LedgerType.EXPENSE) {
            return entry.getType() == JournalEntry.EntryType.DEBIT ? current.add(entry.getAmount()) : current.subtract(entry.getAmount());
        } else {
            return entry.getType() == JournalEntry.EntryType.CREDIT ? current.add(entry.getAmount()) : current.subtract(entry.getAmount());
        }
    }
}
