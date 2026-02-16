package com.tdn.personalaccounting.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.tdn.personalaccounting.model.CategorySummary;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.util.DateRangeUtil;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public class ProfitLossViewModel extends AndroidViewModel {

    public static class ProfitLossData {
        public final BigDecimal income;
        public final BigDecimal expenses;
        public final BigDecimal netProfit;

        public ProfitLossData(BigDecimal income, BigDecimal expenses) {
            this.income = income != null ? income : BigDecimal.ZERO;
            this.expenses = expenses != null ? expenses : BigDecimal.ZERO;
            this.netProfit = this.income.subtract(this.expenses);
        }
    }

    private final MutableLiveData<String> selectedPeriod = new MutableLiveData<>();
    private final MutableLiveData<String> selectedModeLabel = new MutableLiveData<>();
    
    private final MediatorLiveData<ProfitLossData> profitLossData = new MediatorLiveData<>();
    private final LiveData<List<CategorySummary>> incomeAccounts;
    private final LiveData<List<CategorySummary>> expenseAccounts;

    public ProfitLossViewModel(@NonNull Application application) {
        super(application);

        LiveData<BigDecimal> incomeSource = Transformations.switchMap(selectedPeriod, p -> {
            Date start = DateRangeUtil.getStartDate(application, p);
            Date end = DateRangeUtil.getEndDate(application, p);
            return DatabaseClient.getInstance(application).getAppDatabase().transactionDao()
                .getIncomeBetween(start, end, Account.AccountType.INCOME);
        });
        
        LiveData<BigDecimal> expensesSource = Transformations.switchMap(selectedPeriod, p -> {
            Date start = DateRangeUtil.getStartDate(application, p);
            Date end = DateRangeUtil.getEndDate(application, p);
            return DatabaseClient.getInstance(application).getAppDatabase().transactionDao()
                .getExpensesBetween(start, end, Account.AccountType.EXPENSE);
        });

        profitLossData.addSource(incomeSource, income -> profitLossData.setValue(new ProfitLossData(income, expensesSource.getValue())));
        profitLossData.addSource(expensesSource, expenses -> profitLossData.setValue(new ProfitLossData(incomeSource.getValue(), expenses)));
        
        incomeAccounts = Transformations.switchMap(selectedPeriod, p -> {
            Date start = DateRangeUtil.getStartDate(application, p);
            Date end = DateRangeUtil.getEndDate(application, p);
            return DatabaseClient.getInstance(application).getAppDatabase().transactionDao()
                .getCategorySummaryBetween(start, end, Account.AccountType.INCOME);
        });
        
        expenseAccounts = Transformations.switchMap(selectedPeriod, p -> {
            Date start = DateRangeUtil.getStartDate(application, p);
            Date end = DateRangeUtil.getEndDate(application, p);
            return DatabaseClient.getInstance(application).getAppDatabase().transactionDao()
                .getCategorySummaryBetween(start, end, Account.AccountType.EXPENSE);
        });
    }

    public void selectPeriod(String p, String modeLabel) {
        if (modeLabel != null) selectedModeLabel.setValue(modeLabel);
        if (p != null) selectedPeriod.setValue(p);
    }

    public LiveData<String> getSelectedPeriod() { return selectedPeriod; }
    public LiveData<String> getSelectedModeLabel() { return selectedModeLabel; }
    public LiveData<ProfitLossData> getProfitLossData() { return profitLossData; }
    public LiveData<List<CategorySummary>> getIncomeAccounts() { return incomeAccounts; }
    public LiveData<List<CategorySummary>> getExpenseAccounts() { return expenseAccounts; }
}
