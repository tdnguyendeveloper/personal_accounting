package com.tdn.personalaccounting.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.model.CategorySummary;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.util.SingleLiveEvent;
import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class JournalViewModel extends AndroidViewModel {

    private final MutableLiveData<String> selectedPeriod = new MutableLiveData<>();
    private final MutableLiveData<Long> selectedAccountId = new MutableLiveData<>();
    private final SingleLiveEvent<Void> showDateRangePicker = new SingleLiveEvent<>();
    private final LiveData<List<Account>> accounts;
    private final LiveData<BigDecimal> income;
    private final LiveData<BigDecimal> expenses;
    private final LiveData<List<CategorySummary>> categorySummaries;

    public JournalViewModel(@NonNull Application application) {
        super(application);

        accounts = DatabaseClient.getInstance(application).getAppDatabase().accountDao().getAll();

        // Default to "Current" for to-date snapshots (Net Worth)
        selectedPeriod.setValue(application.getString(R.string.period_current));
        
        selectedAccountId.setValue(-1L);

        income = Transformations.switchMap(selectedPeriod, period -> {
            Date startDate = getStartDate(period);
            Date endDate = getEndDate(period);
            return DatabaseClient.getInstance(application).getAppDatabase().transactionDao().getIncomeBetween(startDate, endDate, Account.AccountType.INCOME);
        });

        expenses = Transformations.switchMap(selectedPeriod, period -> {
            Date startDate = getStartDate(period);
            Date endDate = getEndDate(period);
            return DatabaseClient.getInstance(application).getAppDatabase().transactionDao().getExpensesBetween(startDate, endDate, Account.AccountType.EXPENSE);
        });

        categorySummaries = Transformations.switchMap(selectedPeriod, period -> {
            Date startDate = getStartDate(period);
            Date endDate = getEndDate(period);
            return DatabaseClient.getInstance(application).getAppDatabase().transactionDao().getCategorySummaryBetween(startDate, endDate, Account.AccountType.EXPENSE);
        });
    }

    public void selectPeriod(String period) {
        if (period.equals(getApplication().getString(R.string.period_custom_to_date))) {
            showDateRangePicker.call();
        } else {
            selectedPeriod.setValue(period);
        }
    }

    public void setCustomDateRange(long startMillis, long endMillis) {
        selectedPeriod.setValue(startMillis + "-" + endMillis);
    }

    public void selectAccount(long accountId) {
        selectedAccountId.setValue(accountId);
    }

    public LiveData<String> getSelectedPeriod() {
        return selectedPeriod;
    }

    public LiveData<Long> getSelectedAccountId() {
        return selectedAccountId;
    }

    public LiveData<List<Account>> getAccounts() {
        return accounts;
    }

    public LiveData<BigDecimal> getIncome() {
        return income;
    }

    public LiveData<BigDecimal> getExpenses() {
        return expenses;
    }

    public LiveData<List<CategorySummary>> getCategorySummaries() {
        return categorySummaries;
    }

    public SingleLiveEvent<Void> getShowDateRangePicker() {
        return showDateRangePicker;
    }

    private Date getStartDate(String period) {
        if (period == null) return new Date(0);
        Calendar cal = Calendar.getInstance();
        if (period.contains("-")) {
            String[] dates = period.split("-");
            cal.setTimeInMillis(Long.parseLong(dates[0]));
        } else {
            if (period.equals(getApplication().getString(R.string.period_current))) {
                cal.set(1970, Calendar.JANUARY, 1);
            } else if (period.equals(getApplication().getString(R.string.period_this_month))) {
                cal.set(Calendar.DAY_OF_MONTH, 1);
            } else if (period.equals(getApplication().getString(R.string.period_last_month))) {
                cal.add(Calendar.MONTH, -1);
                cal.set(Calendar.DAY_OF_MONTH, 1);
            } else if (period.equals(getApplication().getString(R.string.period_last_3_months))) {
                cal.add(Calendar.MONTH, -3);
            } else if (period.equals(getApplication().getString(R.string.period_last_6_months))) {
                cal.add(Calendar.MONTH, -6);
            } else if (period.equals(getApplication().getString(R.string.period_this_year))) {
                cal.set(Calendar.MONTH, Calendar.JANUARY);
                cal.set(Calendar.DAY_OF_MONTH, 1);
            } else if (period.equals(getApplication().getString(R.string.period_all_time))) {
                cal.set(1970, Calendar.JANUARY, 1);
            } else {
                cal.set(1970, Calendar.JANUARY, 1);
            }
        }
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    private Date getEndDate(String period) {
        if (period == null) return new Date();
        Calendar cal = Calendar.getInstance();
        if (period.contains("-")) {
            String[] dates = period.split("-");
            cal.setTimeInMillis(Long.parseLong(dates[1]));
        } else {
            if (period.equals(getApplication().getString(R.string.period_last_month))) {
                cal.add(Calendar.MONTH, -1);
                cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
            }
        }
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTime();
    }
}
