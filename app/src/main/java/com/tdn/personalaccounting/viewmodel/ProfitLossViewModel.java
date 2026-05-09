package com.tdn.personalaccounting.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.tdn.personalaccounting.model.CategorySummary;
import com.tdn.personalaccounting.model.ProfitLossData;
import com.tdn.personalaccounting.repository.AppDatabase;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.entity.Ledger;
import com.tdn.personalaccounting.repository.entity.TransactionWithJournalEntries;
import com.tdn.personalaccounting.util.DateRangeUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProfitLossViewModel extends AndroidViewModel {

    private final MutableLiveData<String> currentLocale = new MutableLiveData<>();
    private final MutableLiveData<String> selectedPeriod = new MutableLiveData<>();
    private final MutableLiveData<String> comparisonPeriod = new MutableLiveData<>();
    private final MutableLiveData<String> selectedModeLabel = new MutableLiveData<>();
    private final LiveData<AppDatabase> dbObservable;

    private final LiveData<ProfitLossData> profitLossData;
    private final LiveData<ProfitLossData> comparisonProfitLossData;
    private final LiveData<ProfitLossData> thisMonthProfitLossData;
    private final LiveData<ProfitLossData> lastMonthProfitLossData;
    private final LiveData<List<CategorySummary>> incomeLedgers;
    private final LiveData<List<CategorySummary>> expenseLedgers;

    private final LiveData<BigDecimal> savingsRatio;
    private final LiveData<BigDecimal> netIncomeMargin;

    private final Application application;

    private final LiveData<List<TransactionWithJournalEntries>> allTransactions;

    public ProfitLossViewModel(@NonNull Application application) {
        super(application);
        this.application = application;
        dbObservable = DatabaseClient.getInstance(application).getDbObservable();

        currentLocale.setValue(Locale.getDefault().getLanguage());

        allTransactions = Transformations.switchMap(dbObservable, db -> db.transactionDao().getAll());

        MediatorLiveData<ProfitLossData> mainPLMediator = new MediatorLiveData<>();
        mainPLMediator.addSource(selectedPeriod, p -> refreshMainPL(mainPLMediator));
        mainPLMediator.addSource(allTransactions, t -> refreshMainPL(mainPLMediator));
        profitLossData = mainPLMediator;

        MediatorLiveData<ProfitLossData> compPLMediator = new MediatorLiveData<>();
        compPLMediator.addSource(comparisonPeriod, p -> refreshCompPL(compPLMediator));
        compPLMediator.addSource(allTransactions, t -> refreshCompPL(compPLMediator));
        comparisonProfitLossData = compPLMediator;

        thisMonthProfitLossData = Transformations.switchMap(allTransactions, t -> getProfitLossDataForPeriod(DateRangeUtil.PERIOD_THIS_MONTH));
        lastMonthProfitLossData = Transformations.switchMap(allTransactions, t -> getProfitLossDataForPeriod(DateRangeUtil.PERIOD_LAST_MONTH));

        incomeLedgers = Transformations.switchMap(dbObservable, db -> Transformations.switchMap(selectedPeriod, p -> Transformations.switchMap(currentLocale, locale -> {
            Date start = DateRangeUtil.getStartDate(application, p);
            Date end = DateRangeUtil.getEndDate(application, p);
            return db.transactionDao().getCategorySummaryBetween(start, end, Ledger.LedgerType.INCOME, locale);
        })));

        expenseLedgers = Transformations.switchMap(dbObservable, db -> Transformations.switchMap(selectedPeriod, p -> Transformations.switchMap(currentLocale, locale -> {
            Date start = DateRangeUtil.getStartDate(application, p);
            Date end = DateRangeUtil.getEndDate(application, p);
            return db.transactionDao().getCategorySummaryBetween(start, end, Ledger.LedgerType.EXPENSE, locale);
        })));

        // Savings Ratio: Net Profit / Total Income
        MediatorLiveData<BigDecimal> srMediator = new MediatorLiveData<>();
        srMediator.addSource(profitLossData, data -> calculateRatio(srMediator, data.netProfit, data.income));
        savingsRatio = srMediator;

        // Net Income Margin: Net Profit / Total Income (Same as Savings Ratio for personal finance usually)
        netIncomeMargin = savingsRatio;
    }

    private void calculateRatio(MediatorLiveData<BigDecimal> mediator, BigDecimal numerator, BigDecimal denominator) {
        if (numerator != null && denominator != null && denominator.compareTo(BigDecimal.ZERO) > 0) {
            mediator.setValue(numerator.divide(denominator, 4, RoundingMode.HALF_UP));
        } else {
            mediator.setValue(BigDecimal.ZERO);
        }
    }

    public void refreshLocale() {
        String lang = Locale.getDefault().getLanguage();
        if (!lang.equals(currentLocale.getValue())) {
            currentLocale.setValue(lang);
        }
    }

    private void refreshMainPL(MediatorLiveData<ProfitLossData> mediator) {
        String p = selectedPeriod.getValue();
        if (p != null) {
            LiveData<ProfitLossData> source = getProfitLossDataForPeriod(p);
            mediator.addSource(source, data -> {
                mediator.setValue(data);
                mediator.removeSource(source);
            });
        }
    }

    private void refreshCompPL(MediatorLiveData<ProfitLossData> mediator) {
        String p = comparisonPeriod.getValue();
        if (p != null) {
            LiveData<ProfitLossData> source = getProfitLossDataForPeriod(p);
            mediator.addSource(source, data -> {
                mediator.setValue(data);
                mediator.removeSource(source);
            });
        } else {
            mediator.setValue(new ProfitLossData(BigDecimal.ZERO, BigDecimal.ZERO));
        }
    }

    public final LiveData<ProfitLossData> getProfitLossDataForPeriod(String p) {
        return Transformations.switchMap(dbObservable, db -> {
            // Handle millisecond range format used by FinancialFilterController
            Date start, end;
            if (p != null && p.contains("-")) {
                String[] dates = p.split("-");
                try {
                    start = new Date(Long.parseLong(dates[0]));
                    end = new Date(Long.parseLong(dates[1]));
                } catch (NumberFormatException e) {
                    start = DateRangeUtil.getStartDate(application, p);
                    end = DateRangeUtil.getEndDate(application, p);
                }
            } else {
                start = DateRangeUtil.getStartDate(application, p);
                end = DateRangeUtil.getEndDate(application, p);
            }

            LiveData<BigDecimal> incomeSource = db.transactionDao().getIncomeBetween(start, end, Ledger.LedgerType.INCOME);
            LiveData<BigDecimal> expensesSource = db.transactionDao().getExpensesBetween(start, end, Ledger.LedgerType.EXPENSE);

            MediatorLiveData<ProfitLossData> mediator = new MediatorLiveData<>();
            Runnable update = () -> {
                BigDecimal inc = incomeSource.getValue();
                BigDecimal exp = expensesSource.getValue();
                if (inc != null && exp != null) {
                    mediator.setValue(new ProfitLossData(inc, exp));
                }
            };

            mediator.addSource(incomeSource, v -> update.run());
            mediator.addSource(expensesSource, v -> update.run());

            return mediator;
        });
    }

    public void selectPeriod(String p, String modeLabel) {
        selectPeriod(p, null, modeLabel);
    }

    public void selectPeriod(String p, String cp, String modeLabel) {
        if (modeLabel != null) selectedModeLabel.setValue(modeLabel);
        if (p != null && !p.equals(selectedPeriod.getValue())) selectedPeriod.setValue(p);
        if (cp != null || comparisonPeriod.getValue() != null) comparisonPeriod.setValue(cp);
    }

    public LiveData<String> getSelectedPeriod() {
        return selectedPeriod;
    }

    public LiveData<String> getComparisonPeriod() {
        return comparisonPeriod;
    }

    public LiveData<String> getSelectedModeLabel() {
        return selectedModeLabel;
    }

    public void refresh() {
        String p = selectedPeriod.getValue();
        if (p != null) {
            selectedPeriod.setValue(p);
        }
        String cp = comparisonPeriod.getValue();
        if (cp != null) {
            comparisonPeriod.setValue(cp);
        }
    }

    public LiveData<ProfitLossData> getProfitLossData() {
        return profitLossData;
    }

    public LiveData<ProfitLossData> getComparisonProfitLossData() {
        return comparisonProfitLossData;
    }

    public LiveData<ProfitLossData> getThisMonthProfitLossData() {
        return thisMonthProfitLossData;
    }

    public LiveData<ProfitLossData> getLastMonthProfitLossData() {
        return lastMonthProfitLossData;
    }

    public LiveData<List<CategorySummary>> getIncomeLedgers() {
        return incomeLedgers;
    }

    public LiveData<List<CategorySummary>> getExpenseLedgers() {
        return expenseLedgers;
    }

    public LiveData<BigDecimal> getSavingsRatio() {
        return savingsRatio;
    }

    public LiveData<BigDecimal> getNetIncomeMargin() {
        return netIncomeMargin;
    }
}
