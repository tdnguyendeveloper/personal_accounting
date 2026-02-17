package com.tdn.personalaccounting.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.AccountWithTranslation;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.model.CategorySummary;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.util.DateRangeUtil;
import com.tdn.personalaccounting.util.SingleLiveEvent;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class JournalViewModel extends AndroidViewModel {

    private final MutableLiveData<String> selectedPeriod = new MutableLiveData<>();
    private final MutableLiveData<Long> selectedAccountId = new MutableLiveData<>();
    private final MutableLiveData<String> currentLocale = new MutableLiveData<>();
    private final SingleLiveEvent<Void> showDateRangePicker = new SingleLiveEvent<>();
    private final LiveData<List<AccountWithTranslation>> accounts;
    private final LiveData<BigDecimal> income;
    private final LiveData<BigDecimal> expenses;
    private final LiveData<List<CategorySummary>> categorySummaries;

    public JournalViewModel(@NonNull Application application) {
        super(application);
        currentLocale.setValue(Locale.getDefault().getLanguage());
        
        accounts = Transformations.switchMap(currentLocale, locale -> 
            DatabaseClient.getInstance(application).getAppDatabase().accountDao().getAllWithTranslation(locale));
        
        selectedAccountId.setValue(-1L);

        income = Transformations.switchMap(selectedPeriod, p -> {
            Date start = DateRangeUtil.getStartDate(application, p);
            Date end = DateRangeUtil.getEndDate(application, p);
            return DatabaseClient.getInstance(application).getAppDatabase().transactionDao().getIncomeBetween(start, end, Account.AccountType.INCOME);
        });

        expenses = Transformations.switchMap(selectedPeriod, p -> {
            Date start = DateRangeUtil.getStartDate(application, p);
            Date end = DateRangeUtil.getEndDate(application, p);
            return DatabaseClient.getInstance(application).getAppDatabase().transactionDao().getExpensesBetween(start, end, Account.AccountType.EXPENSE);
        });

        categorySummaries = Transformations.switchMap(selectedPeriod, p -> 
            Transformations.switchMap(currentLocale, l -> {
                Date start = DateRangeUtil.getStartDate(application, p);
                Date end = DateRangeUtil.getEndDate(application, p);
                return DatabaseClient.getInstance(application).getAppDatabase().transactionDao().getCategorySummaryBetween(start, end, Account.AccountType.EXPENSE, l);
            })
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
        }
    }

    public void setCustomDateRange(long startMillis, long endMillis) {
        selectedPeriod.setValue(startMillis + "-" + endMillis);
    }

    public void selectAccount(long accountId) { selectedAccountId.setValue(accountId); }
    public LiveData<String> getSelectedPeriod() { return selectedPeriod; }
    public LiveData<Long> getSelectedAccountId() { return selectedAccountId; }
    public LiveData<List<AccountWithTranslation>> getAccounts() { return accounts; }
    public LiveData<BigDecimal> getIncome() { return income; }
    public LiveData<BigDecimal> getExpenses() { return expenses; }
    public LiveData<List<CategorySummary>> getCategorySummaries() { return categorySummaries; }
    public SingleLiveEvent<Void> getShowDateRangePicker() { return showDateRangePicker; }
}
