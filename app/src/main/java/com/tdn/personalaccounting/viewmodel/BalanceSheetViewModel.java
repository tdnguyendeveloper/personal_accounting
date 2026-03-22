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
import java.math.RoundingMode;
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
    
    private final LiveData<BigDecimal> currentAssetsSubtotal;
    private final LiveData<BigDecimal> fixedAssetsSubtotal;
    private final LiveData<BigDecimal> currentLiabilitiesSubtotal;
    private final LiveData<BigDecimal> longTermLiabilitiesSubtotal;

    private final LiveData<List<AccountWithBalance>> currentAssetAccounts;
    private final LiveData<List<AccountWithBalance>> fixedAssetAccounts;
    private final LiveData<List<AccountWithBalance>> currentLiabilityAccounts;
    private final LiveData<List<AccountWithBalance>> longTermLiabilityAccounts;

    private final LiveData<List<AccountWithBalance>> assetAccountsWithBalance;
    private final LiveData<List<AccountWithBalance>> liabilityAccountsWithBalance;
    
    private final LiveData<BigDecimal> prevQuarterAssets;
    private final LiveData<BigDecimal> prevQuarterLiabilities;

    private final LiveData<BigDecimal> currentRatio;
    private final LiveData<BigDecimal> debtToAssetsRatio;
    private final LiveData<BigDecimal> debtToEquityRatio;

    public BalanceSheetViewModel(@NonNull Application application) {
        super(application);
        generalLedger = new GeneralLedger(DatabaseClient.getInstance(application).getAppDatabase());
        
        currentLocale.setValue(Locale.getDefault().getLanguage());
        allAccounts = Transformations.switchMap(currentLocale, locale -> 
            DatabaseClient.getInstance(application).getAppDatabase().accountDao().getAllWithTranslation(locale));
        
        allTransactions = DatabaseClient.getInstance(application).getAppDatabase().transactionDao().getAll();

        totalAssets = Transformations.switchMap(selectedPeriod, p -> createTotalAssetsLiveDataAtDate(DateRangeUtil.getEndDate(application, p)));
        totalLiabilities = Transformations.switchMap(selectedPeriod, p -> createTotalLiabilitiesLiveDataAtDate(DateRangeUtil.getEndDate(application, p)));
        
        currentAssetsSubtotal = Transformations.switchMap(selectedPeriod, p -> createSubtotalLiveData(DateRangeUtil.getEndDate(application, p), Account.AccountType.CURRENT_ASSET));
        fixedAssetsSubtotal = Transformations.switchMap(selectedPeriod, p -> createSubtotalLiveData(DateRangeUtil.getEndDate(application, p), Account.AccountType.FIX_ASSET));
        currentLiabilitiesSubtotal = Transformations.switchMap(selectedPeriod, p -> createSubtotalLiveData(DateRangeUtil.getEndDate(application, p), Account.AccountType.CURRENT_LIABILITY));
        longTermLiabilitiesSubtotal = Transformations.switchMap(selectedPeriod, p -> createSubtotalLiveData(DateRangeUtil.getEndDate(application, p), Account.AccountType.LONG_TERM_LIABILITY));

        currentAssetAccounts = Transformations.switchMap(selectedPeriod, p -> createAccountBalanceListLiveData(DateRangeUtil.getEndDate(application, p), Account.AccountType.CURRENT_ASSET));
        fixedAssetAccounts = Transformations.switchMap(selectedPeriod, p -> createAccountBalanceListLiveData(DateRangeUtil.getEndDate(application, p), Account.AccountType.FIX_ASSET));
        currentLiabilityAccounts = Transformations.switchMap(selectedPeriod, p -> createAccountBalanceListLiveData(DateRangeUtil.getEndDate(application, p), Account.AccountType.CURRENT_LIABILITY));
        longTermLiabilityAccounts = Transformations.switchMap(selectedPeriod, p -> createAccountBalanceListLiveData(DateRangeUtil.getEndDate(application, p), Account.AccountType.LONG_TERM_LIABILITY));

        assetAccountsWithBalance = Transformations.switchMap(selectedPeriod, p -> createCombinedAccountBalanceListLiveData(DateRangeUtil.getEndDate(application, p), true));
        liabilityAccountsWithBalance = Transformations.switchMap(selectedPeriod, p -> createCombinedAccountBalanceListLiveData(DateRangeUtil.getEndDate(application, p), false));

        prevQuarterAssets = createTotalAssetsLiveDataAtDate(DateRangeUtil.getEndDate(application, DateRangeUtil.PERIOD_PREVIOUS_QUARTER_END));
        prevQuarterLiabilities = createTotalLiabilitiesLiveDataAtDate(DateRangeUtil.getEndDate(application, DateRangeUtil.PERIOD_PREVIOUS_QUARTER_END));

        MediatorLiveData<BigDecimal> equityMediator = new MediatorLiveData<>();
        equityMediator.addSource(totalAssets, assets -> calculateEquity(equityMediator, assets, totalLiabilities.getValue()));
        equityMediator.addSource(totalLiabilities, liabs -> calculateEquity(equityMediator, totalAssets.getValue(), liabs));
        totalEquity = equityMediator;

        // Ratios
        MediatorLiveData<BigDecimal> crMediator = new MediatorLiveData<>();
        crMediator.addSource(currentAssetsSubtotal, ca -> calculateRatio(crMediator, ca, currentLiabilitiesSubtotal.getValue()));
        crMediator.addSource(currentLiabilitiesSubtotal, cl -> calculateRatio(crMediator, currentAssetsSubtotal.getValue(), cl));
        currentRatio = crMediator;

        MediatorLiveData<BigDecimal> dtaMediator = new MediatorLiveData<>();
        dtaMediator.addSource(totalLiabilities, tl -> calculateRatio(dtaMediator, tl, totalAssets.getValue()));
        dtaMediator.addSource(totalAssets, ta -> calculateRatio(dtaMediator, totalLiabilities.getValue(), ta));
        debtToAssetsRatio = dtaMediator;

        MediatorLiveData<BigDecimal> dteMediator = new MediatorLiveData<>();
        dteMediator.addSource(totalLiabilities, tl -> calculateRatio(dteMediator, tl, totalEquity.getValue()));
        dteMediator.addSource(totalEquity, te -> calculateRatio(dteMediator, totalLiabilities.getValue(), te));
        debtToEquityRatio = dteMediator;
    }

    private void calculateRatio(MediatorLiveData<BigDecimal> mediator, BigDecimal numerator, BigDecimal denominator) {
        if (numerator != null && denominator != null && denominator.compareTo(BigDecimal.ZERO) != 0) {
            mediator.setValue(numerator.divide(denominator, 2, RoundingMode.HALF_UP));
        } else if (numerator != null && denominator != null && denominator.compareTo(BigDecimal.ZERO) == 0) {
            mediator.setValue(BigDecimal.ZERO);
        }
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

    private LiveData<BigDecimal> createSubtotalLiveData(Date asOfDate, Account.AccountType type) {
        MediatorLiveData<BigDecimal> mediator = new MediatorLiveData<>();
        Runnable update = () -> CompletableFuture.supplyAsync(() -> 
            generalLedger.getBalanceForAccountTypeAtDate(type, asOfDate)
        ).thenAccept(mediator::postValue);
        mediator.addSource(allAccounts, a -> update.run());
        mediator.addSource(allTransactions, t -> update.run());
        update.run();
        return mediator;
    }

    private LiveData<List<AccountWithBalance>> createAccountBalanceListLiveData(Date asOfDate, Account.AccountType type) {
        MediatorLiveData<List<AccountWithBalance>> mediator = new MediatorLiveData<>();
        Runnable update = () -> CompletableFuture.supplyAsync(() -> {
            List<AccountWithBalance> res = new ArrayList<>();
            List<AccountWithTranslation> accounts = allAccounts.getValue();
            if (accounts != null) {
                for (AccountWithTranslation awt : accounts) {
                    if (awt.account.getType() == type) {
                        res.add(new AccountWithBalance(awt.account, awt.translatedName, generalLedger.getBalanceForAccountAtDate(awt.account.getId(), asOfDate), awt.icon));
                    }
                }
            }
            return res;
        }).thenAccept(mediator::postValue);
        mediator.addSource(allAccounts, a -> update.run());
        mediator.addSource(allTransactions, t -> update.run());
        update.run();
        return mediator;
    }

    private LiveData<List<AccountWithBalance>> createCombinedAccountBalanceListLiveData(Date asOfDate, boolean isAsset) {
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
    
    public LiveData<BigDecimal> getCurrentAssetsSubtotal() { return currentAssetsSubtotal; }
    public LiveData<BigDecimal> getFixedAssetsSubtotal() { return fixedAssetsSubtotal; }
    public LiveData<BigDecimal> getCurrentLiabilitiesSubtotal() { return currentLiabilitiesSubtotal; }
    public LiveData<BigDecimal> getLongTermLiabilitiesSubtotal() { return longTermLiabilitiesSubtotal; }

    public LiveData<List<AccountWithBalance>> getCurrentAssetAccounts() { return currentAssetAccounts; }
    public LiveData<List<AccountWithBalance>> getFixedAssetAccounts() { return fixedAssetAccounts; }
    public LiveData<List<AccountWithBalance>> getCurrentLiabilityAccounts() { return currentLiabilityAccounts; }
    public LiveData<List<AccountWithBalance>> getLongTermLiabilityAccounts() { return longTermLiabilityAccounts; }

    public LiveData<List<AccountWithBalance>> getAssetAccountsWithBalance() { return assetAccountsWithBalance; }
    public LiveData<List<AccountWithBalance>> getLiabilityAccountsWithBalance() { return liabilityAccountsWithBalance; }

    public LiveData<BigDecimal> getCurrentRatio() { return currentRatio; }
    public LiveData<BigDecimal> getDebtToAssetsRatio() { return debtToAssetsRatio; }
    public LiveData<BigDecimal> getDebtToEquityRatio() { return debtToEquityRatio; }
}
