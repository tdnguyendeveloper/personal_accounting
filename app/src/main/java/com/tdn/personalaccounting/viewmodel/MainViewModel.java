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
    private final MediatorLiveData<BigDecimal> totalEquity = new MediatorLiveData<>();
    private final LiveData<BigDecimal> totalIncome;
    private final LiveData<BigDecimal> totalExpenses;
    private final LiveData<List<TransactionWithJournalEntries>> allTransactions;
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
        allTransactions = DatabaseClient.getInstance(getApplication()).getAppDatabase().transactionDao().getAll();

        // Use MediatorLiveData to trigger updates whenever accounts OR transactions change
        totalAssets = createBalanceLiveData(allAccounts, allTransactions, generalLedger, Account.AccountType.ASSET);
        totalLiabilities = createBalanceLiveData(allAccounts, allTransactions, generalLedger, Account.AccountType.LIABILITY);

        assetAccountsWithBalance = createAccountBalanceListLiveData(allAccounts, allTransactions, generalLedger, Account.AccountType.ASSET);
        liabilityAccountsWithBalance = createAccountBalanceListLiveData(allAccounts, allTransactions, generalLedger, Account.AccountType.LIABILITY);

        totalIncome = createBalanceLiveData(allAccounts, allTransactions, generalLedger, Account.AccountType.INCOME);
        totalExpenses = createBalanceLiveData(allAccounts, allTransactions, generalLedger, Account.AccountType.EXPENSE);

        totalEquity.addSource(totalAssets, value -> updateTotalEquity());
        totalEquity.addSource(totalLiabilities, value -> updateTotalEquity());

        netWorth = totalEquity;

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
        BigDecimal assets = totalAssets.getValue();
        BigDecimal liabilities = totalLiabilities.getValue();

        if (assets != null && liabilities != null) {
            totalEquity.setValue(assets.subtract(liabilities));
        }
    }

    private LiveData<List<AccountWithBalance>> createAccountBalanceListLiveData(LiveData<List<Account>> accountsLiveData, LiveData<List<TransactionWithJournalEntries>> transactionsLiveData, GeneralLedger generalLedger, Account.AccountType type) {
        MediatorLiveData<List<AccountWithBalance>> mediator = new MediatorLiveData<>();
        
        Runnable update = () -> {
            List<Account> accounts = accountsLiveData.getValue();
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
            }).thenAccept(mediator::postValue);
        };

        mediator.addSource(accountsLiveData, accounts -> update.run());
        mediator.addSource(transactionsLiveData, transactions -> update.run());
        
        return mediator;
    }

    private LiveData<BigDecimal> createBalanceLiveData(LiveData<List<Account>> accountsLiveData, LiveData<List<TransactionWithJournalEntries>> transactionsLiveData, GeneralLedger generalLedger, Account.AccountType type) {
        MediatorLiveData<BigDecimal> mediator = new MediatorLiveData<>();
        
        Runnable update = () -> {
            CompletableFuture.supplyAsync(() -> generalLedger.getBalanceForAccountType(type))
                    .thenAccept(mediator::postValue);
        };

        mediator.addSource(accountsLiveData, accounts -> update.run());
        mediator.addSource(transactionsLiveData, transactions -> update.run());
        
        return mediator;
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
