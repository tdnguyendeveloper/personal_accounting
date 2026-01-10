package com.tdn.personalaccounting.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import com.tdn.personalaccounting.model.AccountWithBalance;
import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.persistance.CategorySummary;
import com.tdn.personalaccounting.persistance.DatabaseClient;
import com.tdn.personalaccounting.persistance.TransactionWithJournalEntries;
import com.tdn.personalaccounting.repository.GeneralLedger;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class MainViewModel extends AndroidViewModel {

    private final LiveData<BigDecimal> netWorth;
    private final LiveData<BigDecimal> totalAssets;
    private final LiveData<BigDecimal> totalLiabilities;
    private final LiveData<BigDecimal> baseEquity;
    private final MediatorLiveData<BigDecimal> totalEquity = new MediatorLiveData<>();
    private final LiveData<BigDecimal> totalIncome;
    private final LiveData<BigDecimal> totalExpenses;
    private final LiveData<List<TransactionWithJournalEntries>> recentTransactions;
    private final LiveData<List<Account>> allAccounts;
    private final LiveData<List<AccountWithBalance>> assetAccountsWithBalance;
    private final LiveData<List<AccountWithBalance>> liabilityAccountsWithBalance;

    // Profit and Loss Period Data
    private final MutableLiveData<String> plSelectedPeriod = new MutableLiveData<>();
    private final LiveData<BigDecimal> plIncome;
    private final LiveData<BigDecimal> plExpenses;
    private final LiveData<List<CategorySummary>> plIncomeAccounts;
    private final LiveData<List<CategorySummary>> plExpenseAccounts;

    public MainViewModel(@NonNull Application application) {
        super(application);

        GeneralLedger generalLedger = new GeneralLedger(DatabaseClient.getInstance(application).getAppDatabase());

        allAccounts = DatabaseClient.getInstance(application).getAppDatabase().accountDao().getAll();
        recentTransactions = DatabaseClient.getInstance(getApplication()).getAppDatabase().transactionDao().getAll();

        totalAssets = createBalanceLiveData(allAccounts, generalLedger, Account.AccountType.ASSET);
        totalLiabilities = createBalanceLiveData(allAccounts, generalLedger, Account.AccountType.LIABILITY);
        baseEquity = createBalanceLiveData(allAccounts, generalLedger, Account.AccountType.EQUITY);

        assetAccountsWithBalance = createAccountBalanceListLiveData(allAccounts, generalLedger, Account.AccountType.ASSET);
        liabilityAccountsWithBalance = createAccountBalanceListLiveData(allAccounts, generalLedger, Account.AccountType.LIABILITY);

        totalIncome = createBalanceLiveData(allAccounts, generalLedger, Account.AccountType.INCOME);
        totalExpenses = createBalanceLiveData(allAccounts, generalLedger, Account.AccountType.EXPENSE);

        totalEquity.addSource(baseEquity, value -> updateTotalEquity());
        totalEquity.addSource(totalIncome, value -> updateTotalEquity());
        totalEquity.addSource(totalExpenses, value -> updateTotalEquity());

        netWorth = new MediatorLiveData<>();
        ((MediatorLiveData<BigDecimal>) netWorth).addSource(totalAssets, assets -> {
            BigDecimal liabilities = totalLiabilities.getValue();
            if (assets != null && liabilities != null) {
                ((MediatorLiveData<BigDecimal>) netWorth).setValue(assets.subtract(liabilities));
            }
        });
        ((MediatorLiveData<BigDecimal>) netWorth).addSource(totalLiabilities, liabilities -> {
            BigDecimal assets = totalAssets.getValue();
            if (assets != null && liabilities != null) {
                ((MediatorLiveData<BigDecimal>) netWorth).setValue(assets.subtract(liabilities));
            }
        });

        // P&L Period Logic
        plIncome = Transformations.switchMap(plSelectedPeriod, period -> {
            Date startDate = getStartDate(period);
            Date endDate = getEndDate(period);
            return DatabaseClient.getInstance(application).getAppDatabase().transactionDao().getIncomeBetween(startDate, endDate, Account.AccountType.INCOME);
        });

        plExpenses = Transformations.switchMap(plSelectedPeriod, period -> {
            Date startDate = getStartDate(period);
            Date endDate = getEndDate(period);
            return DatabaseClient.getInstance(application).getAppDatabase().transactionDao().getExpensesBetween(startDate, endDate, Account.AccountType.EXPENSE);
        });

        plIncomeAccounts = Transformations.switchMap(plSelectedPeriod, period -> {
            Date startDate = getStartDate(period);
            Date endDate = getEndDate(period);
            return DatabaseClient.getInstance(application).getAppDatabase().transactionDao().getCategorySummaryBetween(startDate, endDate, Account.AccountType.INCOME);
        });

        plExpenseAccounts = Transformations.switchMap(plSelectedPeriod, period -> {
            Date startDate = getStartDate(period);
            Date endDate = getEndDate(period);
            return DatabaseClient.getInstance(application).getAppDatabase().transactionDao().getCategorySummaryBetween(startDate, endDate, Account.AccountType.EXPENSE);
        });
    }

    private void updateTotalEquity() {
        BigDecimal base = baseEquity.getValue();
        BigDecimal inc = totalIncome.getValue();
        BigDecimal exp = totalExpenses.getValue();

        if (base != null && inc != null && exp != null) {
            BigDecimal total = base.add(inc).subtract(exp);
            totalEquity.setValue(total);
        }
    }

    private LiveData<List<AccountWithBalance>> createAccountBalanceListLiveData(LiveData<List<Account>> accountsLiveData, GeneralLedger generalLedger, Account.AccountType type) {
        return Transformations.switchMap(accountsLiveData, accounts -> {
            MutableLiveData<List<AccountWithBalance>> liveData = new MutableLiveData<>();
            CompletableFuture.supplyAsync(() -> {
                List<AccountWithBalance> resultList = new ArrayList<>();
                if (accounts != null) {
                    for (Account account : accounts) {
                        if (account.getType() == type) {
                            resultList.add(new AccountWithBalance(account, generalLedger.getBalanceForAccount(account.getId())));
                        }
                    }
                }
                return resultList;
            }).thenAccept(liveData::postValue);
            return liveData;
        });
    }

    private LiveData<BigDecimal> createBalanceLiveData(LiveData<List<Account>> accountsLiveData, GeneralLedger generalLedger, Account.AccountType type) {
        return Transformations.switchMap(accountsLiveData, accounts -> {
            MutableLiveData<BigDecimal> balanceLiveData = new MutableLiveData<>();
            CompletableFuture.supplyAsync(() -> generalLedger.getBalanceForAccountType(type))
                    .thenAccept(balanceLiveData::postValue);
            return balanceLiveData;
        });
    }

    public void selectPLPeriod(String period) {
        plSelectedPeriod.setValue(period);
    }

    public LiveData<BigDecimal> getNetWorth() { return netWorth; }
    public LiveData<BigDecimal> getTotalAssets() { return totalAssets; }
    public LiveData<BigDecimal> getTotalLiabilities() { return totalLiabilities; }
    public LiveData<BigDecimal> getTotalEquity() { return totalEquity; }
    public LiveData<BigDecimal> getTotalIncome() { return totalIncome; }
    public LiveData<BigDecimal> getTotalExpenses() { return totalExpenses; }
    public LiveData<List<AccountWithBalance>> getAssetAccountsWithBalance() { return assetAccountsWithBalance; }
    public LiveData<List<AccountWithBalance>> getLiabilityAccountsWithBalance() { return liabilityAccountsWithBalance; }
    public LiveData<List<Account>> getAllAccounts() { return allAccounts; }
    
    public LiveData<BigDecimal> getPlIncome() { return plIncome; }
    public LiveData<BigDecimal> getPlExpenses() { return plExpenses; }
    public LiveData<List<CategorySummary>> getPlIncomeAccounts() { return plIncomeAccounts; }
    public LiveData<List<CategorySummary>> getPlExpenseAccounts() { return plExpenseAccounts; }

    private Date getStartDate(String period) {
        if (period == null || period.equals("ALL_TIME")) return new Date(0);
        Calendar cal = Calendar.getInstance();
        if (period.contains("-")) {
            String[] dates = period.split("-");
            cal.setTimeInMillis(Long.parseLong(dates[0]));
        }
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    private Date getEndDate(String period) {
        if (period == null || period.equals("ALL_TIME")) return new Date();
        Calendar cal = Calendar.getInstance();
        if (period.contains("-")) {
            String[] dates = period.split("-");
            cal.setTimeInMillis(Long.parseLong(dates[1]));
        }
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTime();
    }
}
