package com.tdn.personalaccounting.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.tdn.personalaccounting.model.LedgerWithBalance;
import com.tdn.personalaccounting.model.LedgerWithTranslation;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.GeneralLedger;
import com.tdn.personalaccounting.repository.entity.Ledger;
import com.tdn.personalaccounting.repository.entity.TransactionWithJournalEntries;
import com.tdn.personalaccounting.util.DateRangeUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public class BalanceSheetViewModel extends AndroidViewModel {

    public static class BalanceSheetData {
        public BigDecimal totalAssets = BigDecimal.ZERO;
        public BigDecimal totalLiabilities = BigDecimal.ZERO;
        public BigDecimal totalEquity = BigDecimal.ZERO;
        public BigDecimal currentAssetsSubtotal = BigDecimal.ZERO;
        public BigDecimal fixedAssetsSubtotal = BigDecimal.ZERO;
        public BigDecimal currentLiabilitiesSubtotal = BigDecimal.ZERO;
        public BigDecimal longTermLiabilitiesSubtotal = BigDecimal.ZERO;
        public BigDecimal equitySubtotal = BigDecimal.ZERO;

        public List<LedgerWithBalance> currentAssetLedgers = new ArrayList<>();
        public List<LedgerWithBalance> fixedAssetLedgers = new ArrayList<>();
        public List<LedgerWithBalance> currentLiabilityLedgers = new ArrayList<>();
        public List<LedgerWithBalance> longTermLiabilityLedgers = new ArrayList<>();
        public List<LedgerWithBalance> equityLedgers = new ArrayList<>();

        public List<LedgerWithBalance> assetLedgersForChart = new ArrayList<>();
        public List<LedgerWithBalance> liabilityLedgersForChart = new ArrayList<>();
    }

    private final MutableLiveData<String> currentLocale = new MutableLiveData<>();
    private final LiveData<List<LedgerWithTranslation>> allLedgers;
    private final LiveData<List<TransactionWithJournalEntries>> allTransactions;
    private final GeneralLedger generalLedger;

    private final MutableLiveData<String> selectedPeriod = new MutableLiveData<>();
    private final MutableLiveData<Date> snapshotDate = new MutableLiveData<>(new Date());

    private final MediatorLiveData<BalanceSheetData> balanceSheetData = new MediatorLiveData<>();
    private final LiveData<BigDecimal> prevMonthEquity;
    private final LiveData<BigDecimal> debtToAssetsRatio;

    public BalanceSheetViewModel(@NonNull Application application) {
        super(application);
        generalLedger = new GeneralLedger(DatabaseClient.getInstance(application).getAppDatabase());

        currentLocale.setValue(Locale.getDefault().getLanguage());
        allLedgers = Transformations.switchMap(currentLocale, locale ->
                DatabaseClient.getInstance(application).getAppDatabase().ledgerDao().getAllWithTranslation(locale));

        allTransactions = DatabaseClient.getInstance(application).getAppDatabase().transactionDao().getAll();

        balanceSheetData.addSource(snapshotDate, date -> updateBalanceSheetData());
        balanceSheetData.addSource(allLedgers, ledgers -> updateBalanceSheetData());
        balanceSheetData.addSource(allTransactions, transactions -> updateBalanceSheetData());

        prevMonthEquity = Transformations.switchMap(snapshotDate, date -> {
            Calendar cal = Calendar.getInstance();
            cal.setTime(date);
            cal.add(Calendar.MONTH, -1);
            return createTotalEquityLiveDataAtDate(cal.getTime());
        });

        debtToAssetsRatio = Transformations.map(balanceSheetData, data -> {
            if (data.totalAssets.compareTo(BigDecimal.ZERO) != 0) {
                return data.totalLiabilities.divide(data.totalAssets, 4, RoundingMode.HALF_UP);
            }
            return BigDecimal.ZERO;
        });
    }

    private void updateBalanceSheetData() {
        Date date = snapshotDate.getValue();
        List<LedgerWithTranslation> ledgers = allLedgers.getValue();
        if (date == null || ledgers == null) return;

        CompletableFuture.runAsync(() -> {
            BalanceSheetData data = new BalanceSheetData();

            for (LedgerWithTranslation awt : ledgers) {
                BigDecimal balance = generalLedger.getBalanceForLedgerAtDate(awt.ledger.getId(), date);
                LedgerWithBalance awb = new LedgerWithBalance(awt.ledger, awt.translatedName, balance, awt.icon);

                switch (awt.ledger.getType()) {
                    case CURRENT_ASSET:
                        data.currentAssetLedgers.add(awb);
                        data.currentAssetsSubtotal = data.currentAssetsSubtotal.add(balance);
                        data.assetLedgersForChart.add(awb);
                        break;
                    case FIX_ASSET:
                        data.fixedAssetLedgers.add(awb);
                        data.fixedAssetsSubtotal = data.fixedAssetsSubtotal.add(balance);
                        data.assetLedgersForChart.add(awb);
                        break;
                    case CURRENT_LIABILITY:
                        data.currentLiabilityLedgers.add(awb);
                        data.currentLiabilitiesSubtotal = data.currentLiabilitiesSubtotal.add(balance);
                        data.liabilityLedgersForChart.add(awb);
                        break;
                    case LONG_TERM_LIABILITY:
                        data.longTermLiabilityLedgers.add(awb);
                        data.longTermLiabilitiesSubtotal = data.longTermLiabilitiesSubtotal.add(balance);
                        data.liabilityLedgersForChart.add(awb);
                        break;
                    case EQUITY:
                        data.equityLedgers.add(awb);
                        data.equitySubtotal = data.equitySubtotal.add(balance);
                        break;
                }
            }

            data.totalAssets = data.currentAssetsSubtotal.add(data.fixedAssetsSubtotal);
            data.totalLiabilities = data.currentLiabilitiesSubtotal.add(data.longTermLiabilitiesSubtotal);
            data.totalEquity = data.totalAssets.subtract(data.totalLiabilities);

            balanceSheetData.postValue(data);
        });
    }

    private LiveData<BigDecimal> createTotalEquityLiveDataAtDate(Date asOfDate) {
        MediatorLiveData<BigDecimal> mediator = new MediatorLiveData<>();
        Runnable update = () -> CompletableFuture.supplyAsync(() -> {
            BigDecimal assets = generalLedger.getBalanceForLedgerTypeAtDate(Ledger.LedgerType.CURRENT_ASSET, asOfDate)
                    .add(generalLedger.getBalanceForLedgerTypeAtDate(Ledger.LedgerType.FIX_ASSET, asOfDate));
            BigDecimal liabs = generalLedger.getBalanceForLedgerTypeAtDate(Ledger.LedgerType.CURRENT_LIABILITY, asOfDate)
                    .add(generalLedger.getBalanceForLedgerTypeAtDate(Ledger.LedgerType.LONG_TERM_LIABILITY, asOfDate));
            return assets.subtract(liabs);
        }).thenAccept(mediator::postValue);
        mediator.addSource(allLedgers, a -> update.run());
        mediator.addSource(allTransactions, t -> update.run());
        update.run();
        return mediator;
    }

    public void refreshLocale() {
        String lang = Locale.getDefault().getLanguage();
        if (!lang.equals(currentLocale.getValue())) {
            currentLocale.setValue(lang);
        }
    }

    private LiveData<BigDecimal> createTotalAssetsLiveDataAtDate(Date asOfDate) {
        MediatorLiveData<BigDecimal> mediator = new MediatorLiveData<>();
        Runnable update = () -> CompletableFuture.supplyAsync(() -> {
            BigDecimal assets = generalLedger.getBalanceForLedgerTypeAtDate(Ledger.LedgerType.CURRENT_ASSET, asOfDate)
                    .add(generalLedger.getBalanceForLedgerTypeAtDate(Ledger.LedgerType.FIX_ASSET, asOfDate));
            return assets;
        }).thenAccept(mediator::postValue);
        mediator.addSource(allLedgers, a -> update.run());
        mediator.addSource(allTransactions, t -> update.run());
        update.run();
        return mediator;
    }

    private LiveData<BigDecimal> createTotalLiabilitiesLiveDataAtDate(Date asOfDate) {
        MediatorLiveData<BigDecimal> mediator = new MediatorLiveData<>();
        Runnable update = () -> CompletableFuture.supplyAsync(() -> {
            BigDecimal liabs = generalLedger.getBalanceForLedgerTypeAtDate(Ledger.LedgerType.CURRENT_LIABILITY, asOfDate)
                    .add(generalLedger.getBalanceForLedgerTypeAtDate(Ledger.LedgerType.LONG_TERM_LIABILITY, asOfDate));
            return liabs;
        }).thenAccept(mediator::postValue);
        mediator.addSource(allLedgers, a -> update.run());
        mediator.addSource(allTransactions, t -> update.run());
        update.run();
        return mediator;
    }

    public void setSnapshotDate(Date date) {
        snapshotDate.setValue(date);
    }

    public LiveData<Date> getSnapshotDate() {
        return snapshotDate;
    }

    public LiveData<BalanceSheetData> getBalanceSheetData() {
        return balanceSheetData;
    }

    public LiveData<BigDecimal> getPrevMonthEquity() {
        return prevMonthEquity;
    }

    public LiveData<BigDecimal> getDebtToAssetsRatio() {
        return debtToAssetsRatio;
    }

    public void selectPeriod(String p) {
        selectedPeriod.setValue(p);
    }

    public LiveData<String> getSelectedPeriod() {
        return selectedPeriod;
    }

    // Compatibility methods for OverviewFragment
    public LiveData<BigDecimal> getTotalEquity() {
        return Transformations.map(balanceSheetData, data -> data.totalEquity);
    }

    public LiveData<BigDecimal> getTotalAssets() {
        return Transformations.map(balanceSheetData, data -> data.totalAssets);
    }

    public LiveData<BigDecimal> getTotalLiabilities() {
        return Transformations.map(balanceSheetData, data -> data.totalLiabilities);
    }

    public LiveData<BigDecimal> getPrevQuarterAssets() {
        return createTotalAssetsLiveDataAtDate(DateRangeUtil.getEndDate(getApplication(), DateRangeUtil.PERIOD_PREVIOUS_QUARTER_END));
    }

    public LiveData<BigDecimal> getPrevQuarterLiabilities() {
        return createTotalLiabilitiesLiveDataAtDate(DateRangeUtil.getEndDate(getApplication(), DateRangeUtil.PERIOD_PREVIOUS_QUARTER_END));
    }
}
