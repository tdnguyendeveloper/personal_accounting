package com.tdn.personalaccounting.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.tdn.personalaccounting.model.AccountSummary;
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

public class GeneralLedgerSummaryViewModel extends AndroidViewModel {

    private final MutableLiveData<String> currentLocale = new MutableLiveData<>();
    private final LiveData<List<AccountWithTranslation>> allAccounts;
    private final LiveData<List<TransactionWithJournalEntries>> allTransactions;
    private final GeneralLedger generalLedger;

    private final MutableLiveData<String> selectedPeriod = new MutableLiveData<>();
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    
    private final LiveData<List<AccountSummary>> assetSummaries;
    private final LiveData<List<AccountSummary>> liabilitySummaries;
    private final LiveData<List<AccountSummary>> equitySummaries;
    private final LiveData<List<AccountSummary>> incomeSummaries;
    private final LiveData<List<AccountSummary>> expenseSummaries;
    
    private final MediatorLiveData<BigDecimal> totalAssetsInPeriod = new MediatorLiveData<>();
    private final MediatorLiveData<BigDecimal> totalLiabilitiesInPeriod = new MediatorLiveData<>();
    private final MediatorLiveData<BigDecimal> totalEquityInPeriod = new MediatorLiveData<>();
    private final MediatorLiveData<BigDecimal> totalIncomeInPeriod = new MediatorLiveData<>();
    private final MediatorLiveData<BigDecimal> totalExpensesInPeriod = new MediatorLiveData<>();

    public GeneralLedgerSummaryViewModel(@NonNull Application application) {
        super(application);
        generalLedger = new GeneralLedger(DatabaseClient.getInstance(application).getAppDatabase());
        
        currentLocale.setValue(Locale.getDefault().getLanguage());
        allAccounts = Transformations.switchMap(currentLocale, locale -> 
            DatabaseClient.getInstance(application).getAppDatabase().accountDao().getAllWithTranslation(locale));
            
        allTransactions = DatabaseClient.getInstance(application).getAppDatabase().transactionDao().getAll();

        assetSummaries = Transformations.switchMap(selectedPeriod, p -> createSummaryListLiveData(new Account.AccountType[]{Account.AccountType.CURRENT_ASSET, Account.AccountType.FIX_ASSET}, p));
        liabilitySummaries = Transformations.switchMap(selectedPeriod, p -> createSummaryListLiveData(new Account.AccountType[]{Account.AccountType.CURRENT_LIABILITY, Account.AccountType.LONG_TERM_LIABILITY}, p));
        equitySummaries = Transformations.switchMap(selectedPeriod, p -> createSummaryListLiveData(new Account.AccountType[]{Account.AccountType.EQUITY}, p));
        incomeSummaries = Transformations.switchMap(selectedPeriod, p -> createSummaryListLiveData(new Account.AccountType[]{Account.AccountType.INCOME}, p));
        expenseSummaries = Transformations.switchMap(selectedPeriod, p -> createSummaryListLiveData(new Account.AccountType[]{Account.AccountType.EXPENSE}, p));

        totalAssetsInPeriod.addSource(assetSummaries, list -> totalAssetsInPeriod.setValue(calculateTotalFromSummaries(list)));
        totalLiabilitiesInPeriod.addSource(liabilitySummaries, list -> totalLiabilitiesInPeriod.setValue(calculateTotalFromSummaries(list)));
        totalEquityInPeriod.addSource(equitySummaries, list -> totalEquityInPeriod.setValue(calculateTotalFromSummaries(list)));
        totalIncomeInPeriod.addSource(incomeSummaries, list -> totalIncomeInPeriod.setValue(calculateTotalFromSummaries(list)));
        totalExpensesInPeriod.addSource(expenseSummaries, list -> totalExpensesInPeriod.setValue(calculateTotalFromSummaries(list)));
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public void refreshLocale() {
        String lang = Locale.getDefault().getLanguage();
        if (!lang.equals(currentLocale.getValue())) {
            currentLocale.setValue(lang);
        }
    }

    private BigDecimal calculateTotalFromSummaries(List<AccountSummary> list) {
        BigDecimal total = BigDecimal.ZERO;
        if (list != null) for (AccountSummary s : list) total = total.add(s.closingBalance);
        return total;
    }

    private LiveData<List<AccountSummary>> createSummaryListLiveData(Account.AccountType[] types, String period) {
        MediatorLiveData<List<AccountSummary>> mediator = new MediatorLiveData<>();
        Runnable update = () -> CompletableFuture.supplyAsync(() -> {
            List<AccountSummary> res = new ArrayList<>();
            String locale = currentLocale.getValue();
            if (locale == null) locale = Locale.getDefault().getLanguage();
            String query = searchQuery.getValue();
            
            List<AccountWithTranslation> accounts = DatabaseClient.getInstance(getApplication()).getAppDatabase().accountDao().getAllWithTranslationSync(locale);
            Date start = DateRangeUtil.getStartDate(getApplication(), period);
            Date end = DateRangeUtil.getEndDate(getApplication(), period);
            if (accounts != null) for (AccountWithTranslation awt : accounts) {
                if (query != null && !query.isEmpty() && !awt.translatedName.toLowerCase().contains(query.toLowerCase())) {
                    continue;
                }
                Account a = awt.account;
                for (Account.AccountType t : types) if (a.getType() == t) {
                    res.add(generalLedger.getAccountSummary(a.getId(), awt.translatedName, start, end, awt.icon));
                    break;
                }
            }
            return res;
        }).thenAccept(mediator::postValue);
        mediator.addSource(allAccounts, a -> update.run());
        mediator.addSource(allTransactions, t -> update.run());
        mediator.addSource(searchQuery, q -> update.run());
        update.run();
        return mediator;
    }

    public void selectPeriod(String p) { selectedPeriod.setValue(p); }
    public LiveData<List<AccountWithTranslation>> getAllAccounts() { return allAccounts; }
    public LiveData<List<AccountSummary>> getAssetSummaries() { return assetSummaries; }
    public LiveData<List<AccountSummary>> getLiabilitySummaries() { return liabilitySummaries; }
    public LiveData<List<AccountSummary>> getEquitySummaries() { return equitySummaries; }
    public LiveData<List<AccountSummary>> getIncomeSummaries() { return incomeSummaries; }
    public LiveData<List<AccountSummary>> getExpenseSummaries() { return expenseSummaries; }
    public LiveData<BigDecimal> getTotalAssetsInPeriod() { return totalAssetsInPeriod; }
    public LiveData<BigDecimal> getTotalLiabilitiesInPeriod() { return totalLiabilitiesInPeriod; }
    public LiveData<BigDecimal> getTotalEquityInPeriod() { return totalEquityInPeriod; }
    public LiveData<BigDecimal> getTotalIncomeInPeriod() { return totalIncomeInPeriod; }
    public LiveData<BigDecimal> getTotalExpensesInPeriod() { return totalExpensesInPeriod; }
}
