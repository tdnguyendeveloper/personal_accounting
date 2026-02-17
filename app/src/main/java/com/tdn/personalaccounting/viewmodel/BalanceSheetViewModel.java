package com.tdn.personalaccounting.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.tdn.personalaccounting.model.AccountWithBalance;
import com.tdn.personalaccounting.model.AccountWithTranslation;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.GeneralLedger;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.repository.entity.TransactionWithJournalEntries;
import com.tdn.personalaccounting.util.DateRangeUtil;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public class BalanceSheetViewModel extends AndroidViewModel {

    private final MutableLiveData<String> currentLocale = new MutableLiveData<>();
    private final LiveData<List<AccountWithTranslation>> allAccounts;
    private final LiveData<List<TransactionWithJournalEntries>> allTransactions;
    private final GeneralLedger generalLedger;

    private final MutableLiveData<String> selectedPeriod = new MutableLiveData<>();
    private final LiveData<BigDecimal> totalAssets;
    private final LiveData<BigDecimal> totalLiabilities;
    private final LiveData<BigDecimal> totalEquity;
    
    private final LiveData<BigDecimal> prevQuarterAssets;
    private final LiveData<BigDecimal> prevQuarterLiabilities;
    
    private final LiveData<List<AccountWithBalance>> assetAccountsWithBalance;
    private final LiveData<List<AccountWithBalance>> liabilityAccountsWithBalance;
    private final Application application;

    public BalanceSheetViewModel(@NonNull Application application) {
        super(application);
        this.application = application;
        generalLedger = new GeneralLedger(DatabaseClient.getInstance(application).getAppDatabase());
        
        currentLocale.setValue(Locale.getDefault().getLanguage());
        allAccounts = Transformations.switchMap(currentLocale, locale -> 
            DatabaseClient.getInstance(application).getAppDatabase().accountDao().getAllWithTranslation(locale));
        
        allTransactions = DatabaseClient.getInstance(application).getAppDatabase().transactionDao().getAll();

        totalAssets = Transformations.switchMap(selectedPeriod, p -> createTotalAssetsLiveDataAtDate(DateRangeUtil.getEndDate(application, p)));
        totalLiabilities = Transformations.switchMap(selectedPeriod, p -> createTotalLiabilitiesLiveDataAtDate(DateRangeUtil.getEndDate(application, p)));
        
        prevQuarterAssets = createTotalAssetsLiveDataAtDate(DateRangeUtil.getEndDate(application, DateRangeUtil.PERIOD_PREVIOUS_QUARTER_END));
        prevQuarterLiabilities = createTotalLiabilitiesLiveDataAtDate(DateRangeUtil.getEndDate(application, DateRangeUtil.PERIOD_PREVIOUS_QUARTER_END));

        assetAccountsWithBalance = Transformations.switchMap(selectedPeriod, p -> createAccountBalanceListLiveData(DateRangeUtil.getEndDate(application, p), true));
        liabilityAccountsWithBalance = Transformations.switchMap(selectedPeriod, p -> createAccountBalanceListLiveData(DateRangeUtil.getEndDate(application, p), false));

        MediatorLiveData<BigDecimal> equityMediator = new MediatorLiveData<>();
        equityMediator.addSource(totalAssets, assets -> calculateEquity(equityMediator, assets, totalLiabilities.getValue()));
        equityMediator.addSource(totalLiabilities, liabs -> calculateEquity(equityMediator, totalAssets.getValue(), liabs));
        totalEquity = equityMediator;
    }

    public void refreshLocale() {
        String lang = Locale.getDefault().getLanguage();
        if (!lang.equals(currentLocale.getValue())) {
            currentLocale.setValue(lang);
        }
    }

    private void calculateEquity(MediatorLiveData<BigDecimal> mediator, BigDecimal assets, BigDecimal liabs) {
        if (assets != null && liabs != null) mediator.setValue(assets.subtract(liabs));
    }

    public LiveData<BigDecimal> getTotalAssetsAtDate(Date date) {
        return createTotalAssetsLiveDataAtDate(date);
    }

    public LiveData<BigDecimal> getTotalLiabilitiesAtDate(Date date) {
        return createTotalLiabilitiesLiveDataAtDate(date);
    }

    private LiveData<BigDecimal> createTotalAssetsLiveDataAtDate(Date asOfDate) {
        MediatorLiveData<BigDecimal> mediator = new MediatorLiveData<>();
        Runnable update = () -> CompletableFuture.supplyAsync(() -> {
            BigDecimal c = generalLedger.getBalanceForAccountTypeAtDate(Account.AccountType.CURRENT_ASSET, asOfDate);
            BigDecimal f = generalLedger.getBalanceForAccountTypeAtDate(Account.AccountType.FIX_ASSET, asOfDate);
            return c.add(f);
        }).thenAccept(mediator::postValue);
        mediator.addSource(allAccounts, a -> update.run());
        mediator.addSource(allTransactions, t -> update.run());
        update.run();
        return mediator;
    }

    private LiveData<BigDecimal> createTotalLiabilitiesLiveDataAtDate(Date asOfDate) {
        MediatorLiveData<BigDecimal> mediator = new MediatorLiveData<>();
        Runnable update = () -> CompletableFuture.supplyAsync(() -> {
            BigDecimal c = generalLedger.getBalanceForAccountTypeAtDate(Account.AccountType.CURRENT_LIABILITY, asOfDate);
            BigDecimal l = generalLedger.getBalanceForAccountTypeAtDate(Account.AccountType.LONG_TERM_LIABILITY, asOfDate);
            return c.add(l);
        }).thenAccept(mediator::postValue);
        mediator.addSource(allAccounts, a -> update.run());
        mediator.addSource(allTransactions, t -> update.run());
        update.run();
        return mediator;
    }

    private LiveData<List<AccountWithBalance>> createAccountBalanceListLiveData(Date asOfDate, boolean isAsset) {
        MediatorLiveData<List<AccountWithBalance>> mediator = new MediatorLiveData<>();
        Runnable update = () -> CompletableFuture.supplyAsync(() -> {
            List<AccountWithBalance> res = new ArrayList<>();
            List<AccountWithTranslation> accounts = allAccounts.getValue();
            if (accounts != null) {
                for (AccountWithTranslation awt : accounts) {
                    Account a = awt.account;
                    boolean match = isAsset ? (a.getType() == Account.AccountType.CURRENT_ASSET || a.getType() == Account.AccountType.FIX_ASSET)
                                            : (a.getType() == Account.AccountType.CURRENT_LIABILITY || a.getType() == Account.AccountType.LONG_TERM_LIABILITY);
                    if (match) res.add(new AccountWithBalance(a, awt.translatedName, generalLedger.getBalanceForAccountAtDate(a.getId(), asOfDate), awt.icon));
                }
            }
            return res;
        }).thenAccept(mediator::postValue);
        mediator.addSource(allAccounts, a -> update.run());
        mediator.addSource(allTransactions, t -> update.run());
        update.run();
        return mediator;
    }

    public void selectPeriod(String p) { if (p != null && !p.equals(selectedPeriod.getValue())) selectedPeriod.setValue(p); }
    public LiveData<String> getSelectedPeriod() { return selectedPeriod; }
    public LiveData<BigDecimal> getTotalAssets() { return totalAssets; }
    public LiveData<BigDecimal> getTotalLiabilities() { return totalLiabilities; }
    public LiveData<BigDecimal> getTotalEquity() { return totalEquity; }
    public LiveData<BigDecimal> getPrevQuarterAssets() { return prevQuarterAssets; }
    public LiveData<BigDecimal> getPrevQuarterLiabilities() { return prevQuarterLiabilities; }
    public LiveData<List<AccountWithBalance>> getAssetAccountsWithBalance() { return assetAccountsWithBalance; }
    public LiveData<List<AccountWithBalance>> getLiabilityAccountsWithBalance() { return liabilityAccountsWithBalance; }
}
