package com.tdn.personalaccounting.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.persistance.DatabaseClient;
import com.tdn.personalaccounting.repository.GeneralLedger;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;

public class DashboardViewModel extends AndroidViewModel {

    private final MutableLiveData<BigDecimal> totalAssets = new MutableLiveData<>();
    private final MutableLiveData<BigDecimal> totalLiabilities = new MutableLiveData<>();
    private final MutableLiveData<BigDecimal> totalEquity = new MutableLiveData<>();
    private final MutableLiveData<BigDecimal> netIncome = new MutableLiveData<>();

    public DashboardViewModel(@NonNull Application application) {
        super(application);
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

    public LiveData<BigDecimal> getNetIncome() {
        return netIncome;
    }

    public void loadDashboardData() {
        CompletableFuture.runAsync(() -> {
            GeneralLedger generalLedger = new GeneralLedger(DatabaseClient.getInstance(getApplication()).getAppDatabase());
            totalAssets.postValue(generalLedger.getBalanceForAccountType(Account.AccountType.ASSET));
            totalLiabilities.postValue(generalLedger.getBalanceForAccountType(Account.AccountType.LIABILITY));
            totalEquity.postValue(generalLedger.getBalanceForAccountType(Account.AccountType.EQUITY));
            BigDecimal totalRevenue = generalLedger.getBalanceForAccountType(Account.AccountType.REVENUE);
            BigDecimal totalExpenses = generalLedger.getBalanceForAccountType(Account.AccountType.EXPENSE);
            netIncome.postValue(totalRevenue.subtract(totalExpenses));
        });
    }
}
