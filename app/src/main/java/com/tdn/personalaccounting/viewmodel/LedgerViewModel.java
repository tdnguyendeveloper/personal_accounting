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
import com.tdn.personalaccounting.repository.entity.JournalEntry;
import com.tdn.personalaccounting.repository.entity.TransactionWithJournalEntries;
import com.tdn.personalaccounting.util.DateRangeUtil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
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

    public LedgerViewModel(@NonNull Application application) {
        super(application);
        db = DatabaseClient.getInstance(application).getAppDatabase();
        generalLedger = new GeneralLedger(db);
    }

    public LiveData<List<LedgerEntry>> getLedgerEntries() { return ledgerEntries; }
    public LiveData<LedgerSummary> getLedgerSummary() { return ledgerSummary; }
    public LiveData<List<TransactionWithJournalEntries>> getTransactions() { return transactions; }

    public void loadTransactions(Account.AccountType accountType, String period, long accountId) {
        if (currentSource != null) {
            ledgerEntries.removeSource(currentSource);
            transactions.removeSource(currentSource);
        }

        if (period == null) return;
        Date startDate = DateRangeUtil.getStartDate(getApplication(), period);
        Date endDate = DateRangeUtil.getEndDate(getApplication(), period);

        if (accountId != -1) {
            currentSource = db.transactionDao().getTransactionsForAccountBetween(accountId, startDate, endDate);
            ledgerEntries.addSource(currentSource, list -> {
                CompletableFuture.supplyAsync(() -> calculateLedgerData(list, accountId, startDate))
                        .thenAccept(data -> {
                            ledgerEntries.postValue(data.entries);
                            ledgerSummary.postValue(data.summary);
                        });
            });
            transactions.addSource(currentSource, transactions::setValue);
        } else {
            currentSource = db.transactionDao().getTransactionsBetween(startDate, endDate);
            ledgerEntries.addSource(currentSource, list -> {
                CompletableFuture.supplyAsync(() -> calculateGeneralLedgerData(list))
                        .thenAccept(data -> {
                            ledgerEntries.postValue(data.entries);
                            ledgerSummary.postValue(data.summary);
                        });
            });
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
        BigDecimal totalDebits = BigDecimal.ZERO;
        BigDecimal totalCredits = BigDecimal.ZERO;

        for (TransactionWithJournalEntries t : list) {
            for (JournalEntry je : t.journalEntries) {
                if (je.getType() == JournalEntry.EntryType.DEBIT) {
                    totalDebits = totalDebits.add(je.getAmount());
                } else {
                    totalCredits = totalCredits.add(je.getAmount());
                }
                
                LedgerEntry le = new LedgerEntry(je, t.transaction.getDate(), t.transaction.getDescription(), t.transaction.getId());
                AccountWithTranslation awt = accountMap.get(je.getAccountId());
                if (awt != null) {
                    le.offsetAccountName = awt.translatedName;
                    le.offsetAccountTypePrefix = getTypePrefix(awt.account.getType());
                } else {
                    le.offsetAccountName = "Unknown";
                }
                le.runningBalance = BigDecimal.ZERO;
                data.entries.add(le);
            }
        }

        data.summary.totalDebits = totalDebits;
        data.summary.totalCredits = totalCredits;
        data.summary.closingBalance = totalDebits.subtract(totalCredits);

        Collections.sort(data.entries, (e1, e2) -> e2.date.compareTo(e1.date));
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
        BigDecimal openingBalance;
        
        if (account.getType() == Account.AccountType.INCOME || account.getType() == Account.AccountType.EXPENSE) {
            openingBalance = BigDecimal.ZERO;
        } else {
            openingBalance = generalLedger.getBalanceForAccountAtDate(accountId, startDate);
        }
        
        data.summary.openingBalance = openingBalance;
        
        List<TransactionWithJournalEntries> sorted = new ArrayList<>(list);
        Collections.sort(sorted, (t1, t2) -> t1.transaction.getDate().compareTo(t2.transaction.getDate()));

        BigDecimal runningBalance = openingBalance;
        BigDecimal totalDebits = BigDecimal.ZERO;
        BigDecimal totalCredits = BigDecimal.ZERO;

        for (TransactionWithJournalEntries t : sorted) {
            for (JournalEntry je : t.journalEntries) {
                if (je.getAccountId() == accountId) {
                    runningBalance = updateBalance(runningBalance, je, account.getType());
                    
                    if (je.getType() == JournalEntry.EntryType.DEBIT) totalDebits = totalDebits.add(je.getAmount());
                    else totalCredits = totalCredits.add(je.getAmount());

                    LedgerEntry le = new LedgerEntry(je, t.transaction.getDate(), t.transaction.getDescription(), t.transaction.getId());
                    populateOffsetInfo(le, t, accountId, accountMap);
                    le.runningBalance = runningBalance;
                    data.entries.add(le);
                }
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

    private void populateOffsetInfo(LedgerEntry le, TransactionWithJournalEntries t, long accountId, Map<Long, AccountWithTranslation> accountMap) {
        List<AccountWithTranslation> offsets = new ArrayList<>();
        for (JournalEntry je : t.journalEntries) {
            if (je.getAccountId() != accountId) {
                AccountWithTranslation awt = accountMap.get(je.getAccountId());
                if (awt != null) offsets.add(awt);
            }
        }
        if (offsets.isEmpty()) {
            le.offsetAccountName = "Opening Balance";
        } else if (offsets.size() > 2) {
            le.offsetAccountName = "Multiple Accounts";
        } else {
            List<String> names = new ArrayList<>();
            List<String> prefixes = new ArrayList<>();
            for (AccountWithTranslation a : offsets) {
                names.add(a.translatedName);
                prefixes.add(getTypePrefix(a.account.getType()));
            }
            le.offsetAccountName = String.join(", ", names);
            le.offsetAccountTypePrefix = String.join(", ", prefixes);
        }
    }

    private String getTypePrefix(Account.AccountType type) {
        switch (type) {
            case INCOME: return "INC";
            case EXPENSE: return "EXP";
            case CURRENT_ASSET: case FIX_ASSET: return "AST";
            case CURRENT_LIABILITY: case LONG_TERM_LIABILITY: return "LIA";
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
