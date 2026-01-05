package com.tdn.personalaccounting.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.persistance.DatabaseClient;
import com.tdn.personalaccounting.persistance.TransactionWithJournalEntries;
import com.tdn.personalaccounting.repository.GeneralLedger;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class MainViewModel extends AndroidViewModel {

    private final MutableLiveData<BigDecimal> netWorth = new MutableLiveData<>();
    private final MutableLiveData<BigDecimal> totalAssets = new MutableLiveData<>();
    private final MutableLiveData<BigDecimal> totalLiabilities = new MutableLiveData<>();
    private final MutableLiveData<BigDecimal> income = new MutableLiveData<>();
    private final MutableLiveData<BigDecimal> expenses = new MutableLiveData<>();
    private final MutableLiveData<List<TransactionWithJournalEntries>> recentTransactions = new MutableLiveData<>();
    private final MutableLiveData<List<Account>> allAccounts = new MutableLiveData<>();

    public MainViewModel(@NonNull Application application) {
        super(application);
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

    public void loadDashboardData() {
        CompletableFuture.runAsync(() -> {
            GeneralLedger generalLedger = new GeneralLedger(DatabaseClient.getInstance(getApplication()).getAppDatabase());
            BigDecimal assets = generalLedger.getBalanceForAccountType(Account.AccountType.ASSET);
            BigDecimal liabilities = generalLedger.getBalanceForAccountType(Account.AccountType.LIABILITY);
            totalAssets.postValue(assets);
            totalLiabilities.postValue(liabilities);
            netWorth.postValue(assets.subtract(liabilities));
            income.postValue(generalLedger.getBalanceForAccountType(Account.AccountType.REVENUE));
            expenses.postValue(generalLedger.getBalanceForAccountType(Account.AccountType.EXPENSE));
            recentTransactions.postValue(DatabaseClient.getInstance(getApplication()).getAppDatabase().transactionDao().getAll());
            allAccounts.postValue(DatabaseClient.getInstance(getApplication()).getAppDatabase().accountDao().getAll());
        });
    }
}
