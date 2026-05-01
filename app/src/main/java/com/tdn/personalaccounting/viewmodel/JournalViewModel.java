package com.tdn.personalaccounting.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.LedgerWithTranslation;
import com.tdn.personalaccounting.model.CategorySummary;
import com.tdn.personalaccounting.repository.AppDatabase;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.entity.Ledger;
import com.tdn.personalaccounting.util.DateRangeUtil;
import com.tdn.personalaccounting.util.SingleLiveEvent;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class JournalViewModel extends AndroidViewModel {

    private final MutableLiveData<String> selectedPeriod = new MutableLiveData<>();
    private final MutableLiveData<String> comparisonPeriod = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isComparisonManual = new MutableLiveData<>(false);
    private final MutableLiveData<String> netWorthPeriod = new MutableLiveData<>();
    private final MutableLiveData<Long> selectedLedgerId = new MutableLiveData<>();
    private final MutableLiveData<String> currentLocale = new MutableLiveData<>();
    private final SingleLiveEvent<Void> showDateRangePicker = new SingleLiveEvent<>();
    private final LiveData<AppDatabase> dbObservable;
    
    private final LiveData<List<LedgerWithTranslation>> ledgers;
    private final LiveData<BigDecimal> income;
    private final LiveData<BigDecimal> expenses;
    private final LiveData<BigDecimal> prevIncome;
    private final LiveData<BigDecimal> prevExpenses;
    private final LiveData<List<CategorySummary>> categorySummaries;

    public JournalViewModel(@NonNull Application application) {
        super(application);
        dbObservable = DatabaseClient.getInstance(application).getDbObservable();
        currentLocale.setValue(Locale.getDefault().getLanguage());

        ledgers = Transformations.switchMap(dbObservable, db -> 
            Transformations.switchMap(currentLocale, locale -> db.ledgerDao().getAllWithTranslation(locale))
        );

        selectedLedgerId.setValue(-1L);

        income = Transformations.switchMap(dbObservable, db -> 
            Transformations.switchMap(selectedPeriod, p -> {
                Date start = DateRangeUtil.getStartDate(application, p);
                Date end = DateRangeUtil.getEndDate(application, p);
                return db.transactionDao().getIncomeBetween(start, end, Ledger.LedgerType.INCOME);
            })
        );

        expenses = Transformations.switchMap(dbObservable, db ->
            Transformations.switchMap(selectedPeriod, p -> {
                Date start = DateRangeUtil.getStartDate(application, p);
                Date end = DateRangeUtil.getEndDate(application, p);
                return db.transactionDao().getExpensesBetween(start, end, Ledger.LedgerType.EXPENSE);
            })
        );

        prevIncome = Transformations.switchMap(dbObservable, db ->
            Transformations.switchMap(selectedPeriod, p -> {
                String prevPeriod = DateRangeUtil.getPreviousPeriod(application, p);
                Date start = DateRangeUtil.getStartDate(application, prevPeriod);
                Date end = DateRangeUtil.getEndDate(application, prevPeriod);
                return db.transactionDao().getIncomeBetween(start, end, Ledger.LedgerType.INCOME);
            })
        );

        prevExpenses = Transformations.switchMap(dbObservable, db ->
            Transformations.switchMap(selectedPeriod, p -> {
                String prevPeriod = DateRangeUtil.getPreviousPeriod(application, p);
                Date start = DateRangeUtil.getStartDate(application, prevPeriod);
                Date end = DateRangeUtil.getEndDate(application, prevPeriod);
                return db.transactionDao().getExpensesBetween(start, end, Ledger.LedgerType.EXPENSE);
            })
        );

        categorySummaries = Transformations.switchMap(dbObservable, db ->
            Transformations.switchMap(selectedPeriod, p ->
                Transformations.switchMap(currentLocale, l -> {
                    Date start = DateRangeUtil.getStartDate(application, p);
                    Date end = DateRangeUtil.getEndDate(application, p);
                    return db.transactionDao().getCategorySummaryBetween(start, end, Ledger.LedgerType.EXPENSE, l);
                })
            )
        );
    }

    public void refreshLocale() {
        String lang = Locale.getDefault().getLanguage();
        if (!lang.equals(currentLocale.getValue())) {
            currentLocale.setValue(lang);
        }
    }

    public void selectPeriod(String period) {
        if (period != null && period.equals(getApplication().getString(R.string.period_custom_to_date))) {
            showDateRangePicker.call();
        } else {
            selectedPeriod.setValue(period);
            updateAutoComparison(period, false);
        }
    }

    public void selectNetWorthPreset(String period) {
        netWorthPeriod.setValue(period);
        updateAutoComparison(period, true);
    }

    public void setCustomDateRange(long startMillis, long endMillis) {
        String period = startMillis + "-" + endMillis;
        selectedPeriod.setValue(period);
        updateAutoComparison(period, false);
    }

    public void setCustomDateRange(long startMillis, long endMillis, long compStartMillis, long compEndMillis) {
        selectedPeriod.setValue(startMillis + "-" + endMillis);
        if (compStartMillis != -1 && compEndMillis != -1) {
            setComparisonPeriod(compStartMillis + "-" + compEndMillis);
        } else {
            resetComparisonPeriod();
        }
    }

    public void setComparisonPeriod(String period) {
        comparisonPeriod.setValue(period);
        isComparisonManual.setValue(period != null);
    }

    public void resetComparisonPeriod() {
        isComparisonManual.setValue(false);
        // Determine which period to use for auto-reset based on what's active
        // But since this VM handles both, we might need a flag.
        // For now, check if netWorthPeriod is more recent or non-null.
        updateAutoComparison(selectedPeriod.getValue(), false);
    }

    private void updateAutoComparison(String mainPeriod, boolean isNetWorth) {
        if (Boolean.FALSE.equals(isComparisonManual.getValue())) {
            if (isNetWorth) {
                comparisonPeriod.setValue(DateRangeUtil.getPreviousQuarterPeriod(getApplication(), mainPeriod));
            } else {
                comparisonPeriod.setValue(DateRangeUtil.getPreviousPeriod(getApplication(), mainPeriod));
            }
        }
    }

    public void setNetWorthDateRange(long startMillis, long endMillis) {
        String period = startMillis + "-" + endMillis;
        netWorthPeriod.setValue(period);
        updateAutoComparison(period, true);
    }

    public void selectLedger(long ledgerId) {
        selectedLedgerId.setValue(ledgerId);
    }

    public LiveData<String> getSelectedPeriod() {
        return selectedPeriod;
    }

    public LiveData<String> getComparisonPeriod() {
        return comparisonPeriod;
    }

    public LiveData<Boolean> getIsComparisonManual() {
        return isComparisonManual;
    }

    public LiveData<String> getNetWorthPeriod() {
        return netWorthPeriod;
    }

    public LiveData<Long> getSelectedLedgerId() {
        return selectedLedgerId;
    }

    public LiveData<List<LedgerWithTranslation>> getLedgers() {
        return ledgers;
    }

    public LiveData<BigDecimal> getIncome() {
        return income;
    }

    public LiveData<BigDecimal> getExpenses() {
        return expenses;
    }

    public LiveData<BigDecimal> getPrevIncome() {
        return prevIncome;
    }

    public LiveData<BigDecimal> getPrevExpenses() {
        return prevExpenses;
    }

    public LiveData<List<CategorySummary>> getCategorySummaries() {
        return categorySummaries;
    }

    public SingleLiveEvent<Void> getShowDateRangePicker() {
        return showDateRangePicker;
    }
}
