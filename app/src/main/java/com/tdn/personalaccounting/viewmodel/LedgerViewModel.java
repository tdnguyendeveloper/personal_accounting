package com.tdn.personalaccounting.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.LedgerEntry;
import com.tdn.personalaccounting.repository.AppDatabase;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.GeneralLedger;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.repository.entity.JournalEntry;
import com.tdn.personalaccounting.repository.entity.TransactionWithJournalEntries;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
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

    public LiveData<List<LedgerEntry>> getLedgerEntries() {
        return ledgerEntries;
    }

    public LiveData<LedgerSummary> getLedgerSummary() {
        return ledgerSummary;
    }

    public LiveData<List<TransactionWithJournalEntries>> getTransactions() {
        return transactions;
    }

    public void loadTransactions(Account.AccountType accountType, String period, long accountId) {
        if (currentSource != null) {
            ledgerEntries.removeSource(currentSource);
            transactions.removeSource(currentSource);
        }

        if (period == null) return;
        Date startDate = getStartDate(period);
        Date endDate = getEndDate(period);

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

        Map<Long, String> accountNames = getAccountNamesMap();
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
                le.offsetAccountName = accountNames.getOrDefault(je.getAccountId(), "Unknown");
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

        Map<Long, String> accountNames = getAccountNamesMap();
        BigDecimal openingBalance;
        
        // Income and Expense accounts are temporary and always start a period at zero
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
                    
                    if (je.getType() == JournalEntry.EntryType.DEBIT) {
                        totalDebits = totalDebits.add(je.getAmount());
                    } else {
                        totalCredits = totalCredits.add(je.getAmount());
                    }

                    LedgerEntry le = new LedgerEntry(je, t.transaction.getDate(), t.transaction.getDescription(), t.transaction.getId());
                    le.offsetAccountName = getOffsetAccountName(t, accountId, accountNames);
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

    private Map<Long, String> getAccountNamesMap() {
        List<Account> all = db.accountDao().getAllSync();
        Map<Long, String> map = new HashMap<>();
        if (all != null) {
            for (Account a : all) map.put(a.getId(), a.getName());
        }
        return map; 
    }

    private String getOffsetAccountName(TransactionWithJournalEntries t, long accountId, Map<Long, String> nameMap) {
        List<String> offsets = new ArrayList<>();
        for (JournalEntry je : t.journalEntries) {
            if (je.getAccountId() != accountId) {
                String name = nameMap.get(je.getAccountId());
                if (name != null) offsets.add(name);
            }
        }
        if (offsets.isEmpty()) return "Opening Balance";
        if (offsets.size() > 2) return "Multiple Accounts";
        return String.join(", ", offsets);
    }

    private BigDecimal updateBalance(BigDecimal current, JournalEntry entry, Account.AccountType type) {
        if (type == Account.AccountType.CURRENT_ASSET || type == Account.AccountType.FIX_ASSET || type == Account.AccountType.EXPENSE) {
            return entry.getType() == JournalEntry.EntryType.DEBIT ? current.add(entry.getAmount()) : current.subtract(entry.getAmount());
        } else {
            return entry.getType() == JournalEntry.EntryType.CREDIT ? current.add(entry.getAmount()) : current.subtract(entry.getAmount());
        }
    }

    private Date getStartDate(String period) {
        Calendar cal = Calendar.getInstance();
        if (period.contains("-")) {
            String[] dates = period.split("-");
            cal.setTimeInMillis(Long.parseLong(dates[0]));
        } else {
            if (period.equals(getApplication().getString(R.string.period_this_month))) {
                cal.set(Calendar.DAY_OF_MONTH, 1);
            } else if (period.equals(getApplication().getString(R.string.period_last_month))) {
                cal.add(Calendar.MONTH, -1);
                cal.set(Calendar.DAY_OF_MONTH, 1);
            } else if (period.equals(getApplication().getString(R.string.period_last_3_months))) {
                cal.add(Calendar.MONTH, -3);
            } else if (period.equals(getApplication().getString(R.string.period_last_6_months))) {
                cal.add(Calendar.MONTH, -6);
            } else if (period.equals(getApplication().getString(R.string.period_this_year))) {
                cal.set(Calendar.MONTH, Calendar.JANUARY);
                cal.set(Calendar.DAY_OF_MONTH, 1);
            } else if (period.equals(getApplication().getString(R.string.period_all_time))) {
                cal.set(1970, Calendar.JANUARY, 1);
            } else {
                cal.set(1970, Calendar.JANUARY, 1);
            }
        }
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    private Date getEndDate(String period) {
        Calendar cal = Calendar.getInstance();
        if (period.contains("-")) {
            String[] dates = period.split("-");
            cal.setTimeInMillis(Long.parseLong(dates[1]));
        } else if (period.equals(getApplication().getString(R.string.period_last_month))) {
            cal.add(Calendar.MONTH, -1);
            cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        }
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTime();
    }
}
