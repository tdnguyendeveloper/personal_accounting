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
import com.tdn.personalaccounting.persistance.DatabaseClient;
import com.tdn.personalaccounting.persistance.TransactionWithJournalEntries;
import com.tdn.personalaccounting.repository.GeneralLedger;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class MainViewModel extends AndroidViewModel {

    private final LiveData<BigDecimal> netWorth;
    private final LiveData<BigDecimal> totalAssets;
    private final LiveData<BigDecimal> totalLiabilities;
    private final LiveData<BigDecimal> baseEquity;
    private final MediatorLiveData<BigDecimal> totalEquity = new MediatorLiveData<>();
    private final LiveData<BigDecimal> income;
    private final LiveData<BigDecimal> expenses;
    private final LiveData<List<TransactionWithJournalEntries>> recentTransactions;
    private final LiveData<List<Account>> allAccounts;
    private final LiveData<List<AccountWithBalance>> assetAccountsWithBalance;
    private final LiveData<List<AccountWithBalance>> liabilityAccountsWithBalance;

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

        income = createBalanceLiveData(allAccounts, generalLedger, Account.AccountType.REVENUE);
        expenses = createBalanceLiveData(allAccounts, generalLedger, Account.AccountType.EXPENSE);

        totalEquity.addSource(baseEquity, value -> updateTotalEquity());
        totalEquity.addSource(income, value -> updateTotalEquity());
        totalEquity.addSource(expenses, value -> updateTotalEquity());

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
    }

    private void updateTotalEquity() {
        BigDecimal base = baseEquity.getValue();
        BigDecimal inc = income.getValue();
        BigDecimal exp = expenses.getValue();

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

    public LiveData<BigDecimal> getNetWorth() {
        return netWorth;
    }

    public LiveData<BigDecimal> getTotalAssets() {
        return totalAssets;
    }

    public LiveData<BigDecimal> getTotalLiabilities() {
        return totalLiabilities;
    }

    public LiveData<BigDecimal> getTotalEquity() {
        return totalEquity;
    }

    public LiveData<BigDecimal> getIncome() {
        return income;
    }

    public LiveData<BigDecimal> getExpenses() {
        return expenses;
    }

    public LiveData<List<TransactionWithJournalEntries>> getRecentTransactions() {
        return recentTransactions;
    }

    public LiveData<List<Account>> getAllAccounts() {
        return allAccounts;
    }

    public LiveData<List<AccountWithBalance>> getAssetAccountsWithBalance() {
        return assetAccountsWithBalance;
    }

    public LiveData<List<AccountWithBalance>> getLiabilityAccountsWithBalance() {
        return liabilityAccountsWithBalance;
    }


    public void loadDashboardData() {
        // This is now handled automatically by LiveData
    }
}
