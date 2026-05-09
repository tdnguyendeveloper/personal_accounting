package com.tdn.personalaccounting.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.tdn.personalaccounting.model.LedgerSummary;
import com.tdn.personalaccounting.model.LedgerWithTranslation;
import com.tdn.personalaccounting.repository.AppDatabase;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.GeneralLedger;
import com.tdn.personalaccounting.repository.entity.Ledger;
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
    private final LiveData<AppDatabase> dbObservable;
    private final LiveData<List<LedgerWithTranslation>> allLedgers;
    private final LiveData<List<TransactionWithJournalEntries>> allTransactions;

    private final MutableLiveData<String> selectedPeriod = new MutableLiveData<>();
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");

    private final LiveData<List<LedgerSummary>> assetSummaries;
    private final LiveData<List<LedgerSummary>> liabilitySummaries;
    private final LiveData<List<LedgerSummary>> equitySummaries;
    private final LiveData<List<LedgerSummary>> incomeSummaries;
    private final LiveData<List<LedgerSummary>> expenseSummaries;

    private final MediatorLiveData<BigDecimal> totalAssetsInPeriod = new MediatorLiveData<>();
    private final MediatorLiveData<BigDecimal> totalLiabilitiesInPeriod = new MediatorLiveData<>();
    private final MediatorLiveData<BigDecimal> totalEquityInPeriod = new MediatorLiveData<>();
    private final MediatorLiveData<BigDecimal> totalIncomeInPeriod = new MediatorLiveData<>();
    private final MediatorLiveData<BigDecimal> totalExpensesInPeriod = new MediatorLiveData<>();

    public GeneralLedgerSummaryViewModel(@NonNull Application application) {
        super(application);
        dbObservable = DatabaseClient.getInstance(application).getDbObservable();

        currentLocale.setValue(Locale.getDefault().getLanguage());

        allLedgers = Transformations.switchMap(dbObservable, db -> Transformations.switchMap(currentLocale, locale -> db.ledgerDao().getAllWithTranslation(locale)));

        allTransactions = Transformations.switchMap(dbObservable, db -> db.transactionDao().getAll());

        assetSummaries = Transformations.switchMap(selectedPeriod, p -> createSummaryListLiveData(new Ledger.LedgerType[]{Ledger.LedgerType.CURRENT_ASSET, Ledger.LedgerType.FIX_ASSET}, p));
        liabilitySummaries = Transformations.switchMap(selectedPeriod, p -> createSummaryListLiveData(new Ledger.LedgerType[]{Ledger.LedgerType.CURRENT_LIABILITY, Ledger.LedgerType.LONG_TERM_LIABILITY}, p));
        equitySummaries = Transformations.switchMap(selectedPeriod, p -> createSummaryListLiveData(new Ledger.LedgerType[]{Ledger.LedgerType.EQUITY}, p));
        incomeSummaries = Transformations.switchMap(selectedPeriod, p -> createSummaryListLiveData(new Ledger.LedgerType[]{Ledger.LedgerType.INCOME}, p));
        expenseSummaries = Transformations.switchMap(selectedPeriod, p -> createSummaryListLiveData(new Ledger.LedgerType[]{Ledger.LedgerType.EXPENSE}, p));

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

    private BigDecimal calculateTotalFromSummaries(List<LedgerSummary> list) {
        BigDecimal total = BigDecimal.ZERO;
        if (list != null) for (LedgerSummary s : list) total = total.add(s.closingBalance);
        return total;
    }

    private LiveData<List<LedgerSummary>> createSummaryListLiveData(Ledger.LedgerType[] types, String period) {
        MediatorLiveData<List<LedgerSummary>> mediator = new MediatorLiveData<>();
        Runnable update = () -> {
            AppDatabase db = dbObservable.getValue();
            if (db == null) return;

            CompletableFuture.supplyAsync(() -> {
                List<LedgerSummary> res = new ArrayList<>();
                String locale = currentLocale.getValue();
                if (locale == null) locale = Locale.getDefault().getLanguage();
                String query = searchQuery.getValue();

                List<LedgerWithTranslation> ledgers = db.ledgerDao().getAllWithTranslationSync(locale);
                Date start = DateRangeUtil.getStartDate(getApplication(), period);
                Date end = DateRangeUtil.getEndDate(getApplication(), period);

                GeneralLedger gl = new GeneralLedger(db);

                if (ledgers != null) for (LedgerWithTranslation awt : ledgers) {
                    if (query != null && !query.isEmpty() && !awt.translatedName.toLowerCase().contains(query.toLowerCase())) {
                        continue;
                    }
                    Ledger a = awt.ledger;
                    for (Ledger.LedgerType t : types)
                        if (a.getType() == t) {
                            res.add(gl.getLedgerSummary(a.getId(), awt.translatedName, start, end, awt.icon));
                            break;
                        }
                }
                return res;
            }).thenAccept(mediator::postValue);
        };

        mediator.addSource(dbObservable, db -> update.run());
        mediator.addSource(allLedgers, a -> update.run());
        mediator.addSource(allTransactions, t -> update.run());
        mediator.addSource(searchQuery, q -> update.run());
        update.run();
        return mediator;
    }

    public void selectPeriod(String p) {
        selectedPeriod.setValue(p);
    }

    public void refresh() {
        String p = selectedPeriod.getValue();
        if (p != null) {
            selectedPeriod.setValue(p);
        }
    }

    public LiveData<List<LedgerWithTranslation>> getAllLedgers() {
        return allLedgers;
    }

    public LiveData<List<LedgerSummary>> getAssetSummaries() {
        return assetSummaries;
    }

    public LiveData<List<LedgerSummary>> getLiabilitySummaries() {
        return liabilitySummaries;
    }

    public LiveData<List<LedgerSummary>> getEquitySummaries() {
        return equitySummaries;
    }

    public LiveData<List<LedgerSummary>> getIncomeSummaries() {
        return incomeSummaries;
    }

    public LiveData<List<LedgerSummary>> getExpenseSummaries() {
        return expenseSummaries;
    }

    public LiveData<BigDecimal> getTotalAssetsInPeriod() {
        return totalAssetsInPeriod;
    }

    public LiveData<BigDecimal> getTotalLiabilitiesInPeriod() {
        return totalLiabilitiesInPeriod;
    }

    public LiveData<BigDecimal> getTotalEquityInPeriod() {
        return totalEquityInPeriod;
    }

    public LiveData<BigDecimal> getTotalIncomeInPeriod() {
        return totalIncomeInPeriod;
    }

    public LiveData<BigDecimal> getTotalExpensesInPeriod() {
        return totalExpensesInPeriod;
    }
}
