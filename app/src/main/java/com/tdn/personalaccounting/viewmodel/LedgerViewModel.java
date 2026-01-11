package com.tdn.personalaccounting.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.entity.TransactionWithJournalEntries;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class LedgerViewModel extends AndroidViewModel {

    private final MediatorLiveData<List<TransactionWithJournalEntries>> transactions = new MediatorLiveData<>();
    private LiveData<List<TransactionWithJournalEntries>> currentSource;

    public LedgerViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<List<TransactionWithJournalEntries>> getTransactions() {
        return transactions;
    }

    public void loadTransactions(Account.AccountType accountType, String period, long accountId) {
        if (currentSource != null) {
            transactions.removeSource(currentSource);
        }

        if (period == null) return;
        Date startDate = getStartDate(period);
        Date endDate = getEndDate(period);

        if (accountId != -1) {
            currentSource = DatabaseClient.getInstance(getApplication()).getAppDatabase().transactionDao().getTransactionsForAccountBetween(accountId, startDate, endDate);
        } else if (accountType != null) {
            currentSource = DatabaseClient.getInstance(getApplication()).getAppDatabase().transactionDao().getTransactionsForAccountTypeBetween(accountType, startDate, endDate);
        } else {
            currentSource = DatabaseClient.getInstance(getApplication()).getAppDatabase().transactionDao().getTransactionsBetween(startDate, endDate);
        }
        transactions.addSource(currentSource, transactions::setValue);
    }

    private Date getStartDate(String period) {
        Calendar cal = Calendar.getInstance();
        if (period.contains("-")) {
            String[] dates = period.split("-");
            cal.setTimeInMillis(Long.parseLong(dates[0]));
        } else {
            if (period.equals(getApplication().getString(R.string.period_this_month))) {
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
        Calendar cal = Calendar.getInstance();
        if (period.contains("-")) {
            String[] dates = period.split("-");
            cal.setTimeInMillis(Long.parseLong(dates[1]));
        } else if (period.equals(getApplication().getString(R.string.period_last_month))) {
            cal.add(Calendar.MONTH, -1);
            cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        }
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTime();
    }


    public void loadTransactionsForAccount(long accountId) {
        if (currentSource != null) {
            transactions.removeSource(currentSource);
        }
        currentSource = DatabaseClient.getInstance(getApplication()).getAppDatabase().transactionDao().getTransactionsForAccount(accountId);
        transactions.addSource(currentSource, transactions::setValue);
    }
}
