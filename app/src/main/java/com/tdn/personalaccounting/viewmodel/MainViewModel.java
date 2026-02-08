package com.tdn.personalaccounting.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.AccountSummary;
import com.tdn.personalaccounting.model.AccountWithBalance;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.model.CategorySummary;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.entity.TransactionWithJournalEntries;
import com.tdn.personalaccounting.repository.GeneralLedger;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class MainViewModel extends AndroidViewModel {

    private final LiveData<BigDecimal> netWorth;
    private final LiveData<BigDecimal> totalAssets;
    private final LiveData<BigDecimal> totalLiabilities;
    private final LiveData<BigDecimal> totalCurrentAssets;
    private final LiveData<BigDecimal> totalFixedAssets;
    private final LiveData<BigDecimal> totalCurrentLiabilities;
    private final LiveData<BigDecimal> totalLongTermLiabilities;
    private final MediatorLiveData<BigDecimal> totalEquity = new MediatorLiveData<>();
    private final LiveData<BigDecimal> totalIncome;
    private final LiveData<BigDecimal> totalExpenses;
    private final LiveData<List<TransactionWithJournalEntries>> allTransactions;
    private final LiveData<List<Account>> allAccounts;
    private final LiveData<List<AccountWithBalance>> assetAccountsWithBalance;
    private final LiveData<List<AccountWithBalance>> liabilityAccountsWithBalance;

    // Profit and Loss Period Data (In-period activity)
    private final MutableLiveData<String> plSelectedPeriod = new MutableLiveData<>();
    private final LiveData<BigDecimal> plIncome;
    private final LiveData<BigDecimal> plExpenses;
    private final LiveData<List<CategorySummary>> plIncomeAccounts;
    private final LiveData<List<CategorySummary>> plExpenseAccounts;

    // Balance Sheet Period Data (To-date snapshot)
    private final MutableLiveData<String> bsSelectedPeriod = new MutableLiveData<>();
    private final LiveData<BigDecimal> bsNetWorth;
    private final LiveData<BigDecimal> bsTotalAssets;
    private final LiveData<BigDecimal> bsTotalLiabilities;
    private final LiveData<BigDecimal> bsTotalEquity;
    private final LiveData<BigDecimal> bsTotalCurrentAssets;
    private final LiveData<BigDecimal> bsTotalFixedAssets;
    private final LiveData<BigDecimal> bsTotalCurrentLiabilities;
    private final LiveData<BigDecimal> bsTotalLongTermLiabilities;
    private final LiveData<List<AccountWithBalance>> bsAssetAccountsWithBalance;
    private final LiveData<List<AccountWithBalance>> bsLiabilityAccountsWithBalance;

    // General Ledger Summaries
    private final LiveData<List<AccountSummary>> assetSummaries;
    private final LiveData<List<AccountSummary>> liabilitySummaries;
    private final LiveData<List<AccountSummary>> incomeSummaries;
    private final LiveData<List<AccountSummary>> expenseSummaries;

    private final MediatorLiveData<BigDecimal> totalAssetsInPeriod = new MediatorLiveData<>();
    private final MediatorLiveData<BigDecimal> totalLiabilitiesInPeriod = new MediatorLiveData<>();
    private final MediatorLiveData<BigDecimal> totalIncomeInPeriod = new MediatorLiveData<>();
    private final MediatorLiveData<BigDecimal> totalExpensesInPeriod = new MediatorLiveData<>();

    public MainViewModel(@NonNull Application application) {
        super(application);

        GeneralLedger generalLedger = new GeneralLedger(DatabaseClient.getInstance(application).getAppDatabase());

        allAccounts = DatabaseClient.getInstance(application).getAppDatabase().accountDao().getAll();
        allTransactions = DatabaseClient.getInstance(getApplication()).getAppDatabase().transactionDao().getAll();

        // Global/Current state
        totalCurrentAssets = createBalanceLiveData(allAccounts, allTransactions, generalLedger, Account.AccountType.CURRENT_ASSET);
        totalFixedAssets = createBalanceLiveData(allAccounts, allTransactions, generalLedger, Account.AccountType.FIX_ASSET);
        totalCurrentLiabilities = createBalanceLiveData(allAccounts, allTransactions, generalLedger, Account.AccountType.CURRENT_LIABILITY);
        totalLongTermLiabilities = createBalanceLiveData(allAccounts, allTransactions, generalLedger, Account.AccountType.LONG_TERM_LIABILITY);

        totalAssets = createTotalAssetsLiveData(allAccounts, allTransactions, generalLedger);
        totalLiabilities = createTotalLiabilitiesLiveData(allAccounts, allTransactions, generalLedger);

        assetAccountsWithBalance = createAssetAccountBalanceListLiveData(allAccounts, allTransactions, generalLedger);
        liabilityAccountsWithBalance = createLiabilityAccountBalanceListLiveData(allAccounts, allTransactions, generalLedger);

        totalIncome = createBalanceLiveData(allAccounts, allTransactions, generalLedger, Account.AccountType.INCOME);
        totalExpenses = createBalanceLiveData(allAccounts, allTransactions, generalLedger, Account.AccountType.EXPENSE);

        totalEquity.addSource(totalAssets, value -> updateTotalEquity());
        totalEquity.addSource(totalLiabilities, value -> updateTotalEquity());

        netWorth = totalEquity;

        // P&L Period Logic (Reflects activity within the start and end dates)
        plIncome = Transformations.switchMap(plSelectedPeriod, period -> {
            Date startDate = getStartDate(period);
            Date endDate = getEndDate(period);
            return DatabaseClient.getInstance(application).getAppDatabase().transactionDao().getIncomeBetween(startDate, endDate, Account.AccountType.INCOME);
        });

        plExpenses = Transformations.switchMap(plSelectedPeriod, period -> {
            Date startDate = getStartDate(period);
            Date endDate = getEndDate(period);
            return DatabaseClient.getInstance(application).getAppDatabase().transactionDao().getExpensesBetween(startDate, endDate, Account.AccountType.EXPENSE);
        });

        plIncomeAccounts = Transformations.switchMap(plSelectedPeriod, period -> {
            Date startDate = getStartDate(period);
            Date endDate = getEndDate(period);
            return DatabaseClient.getInstance(application).getAppDatabase().transactionDao().getCategorySummaryBetween(startDate, endDate, Account.AccountType.INCOME);
        });

        plExpenseAccounts = Transformations.switchMap(plSelectedPeriod, period -> {
            Date startDate = getStartDate(period);
            Date endDate = getEndDate(period);
            return DatabaseClient.getInstance(application).getAppDatabase().transactionDao().getCategorySummaryBetween(startDate, endDate, Account.AccountType.EXPENSE);
        });

        // Balance Sheet Period Logic (Reflects to-date balance as of the end of the period)
        bsTotalCurrentAssets = Transformations.switchMap(bsSelectedPeriod, period -> createBalanceLiveDataAtDate(allAccounts, allTransactions, generalLedger, Account.AccountType.CURRENT_ASSET, getEndDate(period)));
        bsTotalFixedAssets = Transformations.switchMap(bsSelectedPeriod, period -> createBalanceLiveDataAtDate(allAccounts, allTransactions, generalLedger, Account.AccountType.FIX_ASSET, getEndDate(period)));
        bsTotalCurrentLiabilities = Transformations.switchMap(bsSelectedPeriod, period -> createBalanceLiveDataAtDate(allAccounts, allTransactions, generalLedger, Account.AccountType.CURRENT_LIABILITY, getEndDate(period)));
        bsTotalLongTermLiabilities = Transformations.switchMap(bsSelectedPeriod, period -> createBalanceLiveDataAtDate(allAccounts, allTransactions, generalLedger, Account.AccountType.LONG_TERM_LIABILITY, getEndDate(period)));

        bsTotalAssets = Transformations.switchMap(bsSelectedPeriod, period -> createTotalAssetsLiveDataAtDate(allAccounts, allTransactions, generalLedger, getEndDate(period)));
        bsTotalLiabilities = Transformations.switchMap(bsSelectedPeriod, period -> createTotalLiabilitiesLiveDataAtDate(allAccounts, allTransactions, generalLedger, getEndDate(period)));

        bsAssetAccountsWithBalance = Transformations.switchMap(bsSelectedPeriod, period -> createAssetAccountBalanceListLiveDataAtDate(allAccounts, allTransactions, generalLedger, getEndDate(period)));
        bsLiabilityAccountsWithBalance = Transformations.switchMap(bsSelectedPeriod, period -> createLiabilityAccountBalanceListLiveDataAtDate(allAccounts, allTransactions, generalLedger, getEndDate(period)));

        MediatorLiveData<BigDecimal> bsEquityMediator = new MediatorLiveData<>();
        bsEquityMediator.addSource(bsTotalAssets, assets -> {
            BigDecimal liabilities = bsTotalLiabilities.getValue();
            if (assets != null && liabilities != null) bsEquityMediator.setValue(assets.subtract(liabilities));
        });
        bsEquityMediator.addSource(bsTotalLiabilities, liabilities -> {
            BigDecimal assets = bsTotalAssets.getValue();
            if (assets != null && liabilities != null) bsEquityMediator.setValue(assets.subtract(liabilities));
        });
        bsTotalEquity = bsEquityMediator;
        bsNetWorth = bsTotalEquity;

        // General Ledger Summaries logic
        assetSummaries = Transformations.switchMap(plSelectedPeriod, period -> createSummaryListLiveData(allAccounts, allTransactions, generalLedger, new Account.AccountType[]{Account.AccountType.CURRENT_ASSET, Account.AccountType.FIX_ASSET}, period));
        liabilitySummaries = Transformations.switchMap(plSelectedPeriod, period -> createSummaryListLiveData(allAccounts, allTransactions, generalLedger, new Account.AccountType[]{Account.AccountType.CURRENT_LIABILITY, Account.AccountType.LONG_TERM_LIABILITY}, period));
        incomeSummaries = Transformations.switchMap(plSelectedPeriod, period -> createSummaryListLiveData(allAccounts, allTransactions, generalLedger, new Account.AccountType[]{Account.AccountType.INCOME}, period));
        expenseSummaries = Transformations.switchMap(plSelectedPeriod, period -> createSummaryListLiveData(allAccounts, allTransactions, generalLedger, new Account.AccountType[]{Account.AccountType.EXPENSE}, period));

        totalAssetsInPeriod.addSource(assetSummaries, list -> totalAssetsInPeriod.setValue(calculateTotalFromSummaries(list)));
        totalLiabilitiesInPeriod.addSource(liabilitySummaries, list -> totalLiabilitiesInPeriod.setValue(calculateTotalFromSummaries(list)));
        totalIncomeInPeriod.addSource(incomeSummaries, list -> totalIncomeInPeriod.setValue(calculateTotalFromSummaries(list)));
        totalExpensesInPeriod.addSource(expenseSummaries, list -> totalExpensesInPeriod.setValue(calculateTotalFromSummaries(list)));
    }

    private BigDecimal calculateTotalFromSummaries(List<AccountSummary> list) {
        BigDecimal total = BigDecimal.ZERO;
        if (list != null) {
            for (AccountSummary summary : list) {
                total = total.add(summary.closingBalance);
            }
        }
        return total;
    }

    private LiveData<List<AccountSummary>> createSummaryListLiveData(LiveData<List<Account>> accountsLiveData, LiveData<List<TransactionWithJournalEntries>> transactionsLiveData, GeneralLedger generalLedger, Account.AccountType[] types, String period) {
        MediatorLiveData<List<AccountSummary>> mediator = new MediatorLiveData<>();
        Runnable update = () -> {
            List<Account> accounts = accountsLiveData.getValue();
            Date start = getStartDate(period);
            Date end = getEndDate(period);
            CompletableFuture.supplyAsync(() -> {
                List<AccountSummary> resultList = new ArrayList<>();
                if (accounts != null) {
                    for (Account account : accounts) {
                        for (Account.AccountType type : types) {
                            if (account.getType() == type) {
                                resultList.add(generalLedger.getAccountSummary(account.getId(), start, end));
                                break;
                            }
                        }
                    }
                }
                return resultList;
            }).thenAccept(mediator::postValue);
        };
        mediator.addSource(accountsLiveData, accounts -> update.run());
        mediator.addSource(transactionsLiveData, transactions -> update.run());
        update.run();
        return mediator;
    }

    private void updateTotalEquity() {
        BigDecimal assets = totalAssets.getValue();
        BigDecimal liabilities = totalLiabilities.getValue();
        if (assets != null && liabilities != null) {
            totalEquity.setValue(assets.subtract(liabilities));
        }
    }

    private LiveData<List<AccountWithBalance>> createAssetAccountBalanceListLiveData(LiveData<List<Account>> accountsLiveData, LiveData<List<TransactionWithJournalEntries>> transactionsLiveData, GeneralLedger generalLedger) {
        return createAssetAccountBalanceListLiveDataAtDate(accountsLiveData, transactionsLiveData, generalLedger, new Date());
    }

    private LiveData<List<AccountWithBalance>> createAssetAccountBalanceListLiveDataAtDate(LiveData<List<Account>> accountsLiveData, LiveData<List<TransactionWithJournalEntries>> transactionsLiveData, GeneralLedger generalLedger, Date asOfDate) {
        MediatorLiveData<List<AccountWithBalance>> mediator = new MediatorLiveData<>();
        Runnable update = () -> {
            List<Account> accounts = accountsLiveData.getValue();
            CompletableFuture.supplyAsync(() -> {
                List<AccountWithBalance> resultList = new ArrayList<>();
                if (accounts != null) {
                    for (Account account : accounts) {
                        if (account.getType() == Account.AccountType.CURRENT_ASSET || account.getType() == Account.AccountType.FIX_ASSET) {
                            resultList.add(new AccountWithBalance(account, generalLedger.getBalanceForAccountAtDate(account.getId(), asOfDate)));
                        }
                    }
                }
                return resultList;
            }).thenAccept(mediator::postValue);
        };
        mediator.addSource(accountsLiveData, accounts -> update.run());
        mediator.addSource(transactionsLiveData, transactions -> update.run());
        update.run();
        return mediator;
    }

    private LiveData<List<AccountWithBalance>> createLiabilityAccountBalanceListLiveData(LiveData<List<Account>> accountsLiveData, LiveData<List<TransactionWithJournalEntries>> transactionsLiveData, GeneralLedger generalLedger) {
        return createLiabilityAccountBalanceListLiveDataAtDate(accountsLiveData, transactionsLiveData, generalLedger, new Date());
    }

    private LiveData<List<AccountWithBalance>> createLiabilityAccountBalanceListLiveDataAtDate(LiveData<List<Account>> accountsLiveData, LiveData<List<TransactionWithJournalEntries>> transactionsLiveData, GeneralLedger generalLedger, Date asOfDate) {
        MediatorLiveData<List<AccountWithBalance>> mediator = new MediatorLiveData<>();
        Runnable update = () -> {
            List<Account> accounts = accountsLiveData.getValue();
            CompletableFuture.supplyAsync(() -> {
                List<AccountWithBalance> resultList = new ArrayList<>();
                if (accounts != null) {
                    for (Account account : accounts) {
                        if (account.getType() == Account.AccountType.CURRENT_LIABILITY || account.getType() == Account.AccountType.LONG_TERM_LIABILITY) {
                            resultList.add(new AccountWithBalance(account, generalLedger.getBalanceForAccountAtDate(account.getId(), asOfDate)));
                        }
                    }
                }
                return resultList;
            }).thenAccept(mediator::postValue);
        };
        mediator.addSource(accountsLiveData, accounts -> update.run());
        mediator.addSource(transactionsLiveData, transactions -> update.run());
        update.run();
        return mediator;
    }

    private LiveData<BigDecimal> createBalanceLiveData(LiveData<List<Account>> accountsLiveData, LiveData<List<TransactionWithJournalEntries>> transactionsLiveData, GeneralLedger generalLedger, Account.AccountType type) {
        return createBalanceLiveDataAtDate(accountsLiveData, transactionsLiveData, generalLedger, type, new Date());
    }

    private LiveData<BigDecimal> createBalanceLiveDataAtDate(LiveData<List<Account>> accountsLiveData, LiveData<List<TransactionWithJournalEntries>> transactionsLiveData, GeneralLedger generalLedger, Account.AccountType type, Date asOfDate) {
        MediatorLiveData<BigDecimal> mediator = new MediatorLiveData<>();
        Runnable update = () -> {
            CompletableFuture.supplyAsync(() -> generalLedger.getBalanceForAccountTypeAtDate(type, asOfDate))
                    .thenAccept(mediator::postValue);
        };
        mediator.addSource(accountsLiveData, accounts -> update.run());
        mediator.addSource(transactionsLiveData, transactions -> update.run());
        update.run();
        return mediator;
    }

    private LiveData<BigDecimal> createTotalAssetsLiveData(LiveData<List<Account>> accountsLiveData, LiveData<List<TransactionWithJournalEntries>> transactionsLiveData, GeneralLedger generalLedger) {
        return createTotalAssetsLiveDataAtDate(accountsLiveData, transactionsLiveData, generalLedger, new Date());
    }

    private LiveData<BigDecimal> createTotalAssetsLiveDataAtDate(LiveData<List<Account>> accountsLiveData, LiveData<List<TransactionWithJournalEntries>> transactionsLiveData, GeneralLedger generalLedger, Date asOfDate) {
        MediatorLiveData<BigDecimal> mediator = new MediatorLiveData<>();
        Runnable update = () -> {
            CompletableFuture.supplyAsync(() -> {
                BigDecimal currentAssets = generalLedger.getBalanceForAccountTypeAtDate(Account.AccountType.CURRENT_ASSET, asOfDate);
                BigDecimal fixedAssets = generalLedger.getBalanceForAccountTypeAtDate(Account.AccountType.FIX_ASSET, asOfDate);
                return currentAssets.add(fixedAssets);
            }).thenAccept(mediator::postValue);
        };
        mediator.addSource(accountsLiveData, accounts -> update.run());
        mediator.addSource(transactionsLiveData, transactions -> update.run());
        update.run();
        return mediator;
    }

    private LiveData<BigDecimal> createTotalLiabilitiesLiveData(LiveData<List<Account>> accountsLiveData, LiveData<List<TransactionWithJournalEntries>> transactionsLiveData, GeneralLedger generalLedger) {
        return createTotalLiabilitiesLiveDataAtDate(accountsLiveData, transactionsLiveData, generalLedger, new Date());
    }

    private LiveData<BigDecimal> createTotalLiabilitiesLiveDataAtDate(LiveData<List<Account>> accountsLiveData, LiveData<List<TransactionWithJournalEntries>> transactionsLiveData, GeneralLedger generalLedger, Date asOfDate) {
        MediatorLiveData<BigDecimal> mediator = new MediatorLiveData<>();
        Runnable update = () -> {
            CompletableFuture.supplyAsync(() -> {
                BigDecimal currentLiabilities = generalLedger.getBalanceForAccountTypeAtDate(Account.AccountType.CURRENT_LIABILITY, asOfDate);
                BigDecimal longTermLiabilities = generalLedger.getBalanceForAccountTypeAtDate(Account.AccountType.LONG_TERM_LIABILITY, asOfDate);
                return currentLiabilities.add(longTermLiabilities);
            }).thenAccept(mediator::postValue);
        };
        mediator.addSource(accountsLiveData, accounts -> update.run());
        mediator.addSource(transactionsLiveData, transactions -> update.run());
        update.run();
        return mediator;
    }

    public void selectPLPeriod(String period) { plSelectedPeriod.setValue(period); }
    public void selectBSPeriod(String period) { bsSelectedPeriod.setValue(period); }

    public LiveData<BigDecimal> getNetWorth() { return netWorth; }
    public LiveData<BigDecimal> getTotalAssets() { return totalAssets; }
    public LiveData<BigDecimal> getTotalLiabilities() { return totalLiabilities; }
    public LiveData<BigDecimal> getTotalCurrentAssets() { return totalCurrentAssets; }
    public LiveData<BigDecimal> getTotalFixedAssets() { return totalFixedAssets; }
    public LiveData<BigDecimal> getTotalCurrentLiabilities() { return totalCurrentLiabilities; }
    public LiveData<BigDecimal> getTotalLongTermLiabilities() { return totalLongTermLiabilities; }
    public LiveData<BigDecimal> getTotalEquity() { return totalEquity; }
    public LiveData<BigDecimal> getTotalIncome() { return totalIncome; }
    public LiveData<BigDecimal> getTotalExpenses() { return totalExpenses; }
    public LiveData<List<AccountWithBalance>> getAssetAccountsWithBalance() { return assetAccountsWithBalance; }
    public LiveData<List<AccountWithBalance>> getLiabilityAccountsWithBalance() { return liabilityAccountsWithBalance; }
    public LiveData<List<Account>> getAllAccounts() { return allAccounts; }
    
    public LiveData<BigDecimal> getPlIncome() { return plIncome; }
    public LiveData<BigDecimal> getPlExpenses() { return plExpenses; }
    public LiveData<List<CategorySummary>> getPlIncomeAccounts() { return plIncomeAccounts; }
    public LiveData<List<CategorySummary>> getPlExpenseAccounts() { return plExpenseAccounts; }

    public LiveData<BigDecimal> getBsNetWorth() { return bsNetWorth; }
    public LiveData<BigDecimal> getBsTotalAssets() { return bsTotalAssets; }
    public LiveData<BigDecimal> getBsTotalLiabilities() { return bsTotalLiabilities; }
    public LiveData<BigDecimal> getBsTotalEquity() { return bsTotalEquity; }
    public LiveData<BigDecimal> getBsTotalCurrentAssets() { return bsTotalCurrentAssets; }
    public LiveData<BigDecimal> getBsTotalFixedAssets() { return bsTotalFixedAssets; }
    public LiveData<BigDecimal> getBsTotalCurrentLiabilities() { return bsTotalCurrentLiabilities; }
    public LiveData<BigDecimal> getBsTotalLongTermLiabilities() { return bsTotalLongTermLiabilities; }
    public LiveData<List<AccountWithBalance>> getBsAssetAccountsWithBalance() { return bsAssetAccountsWithBalance; }
    public LiveData<List<AccountWithBalance>> getBsLiabilityAccountsWithBalance() { return bsLiabilityAccountsWithBalance; }

    public LiveData<List<AccountSummary>> getAssetSummaries() { return assetSummaries; }
    public LiveData<List<AccountSummary>> getLiabilitySummaries() { return liabilitySummaries; }
    public LiveData<List<AccountSummary>> getIncomeSummaries() { return incomeSummaries; }
    public LiveData<List<AccountSummary>> getExpenseSummaries() { return expenseSummaries; }

    public LiveData<BigDecimal> getTotalAssetsInPeriod() { return totalAssetsInPeriod; }
    public LiveData<BigDecimal> getTotalLiabilitiesInPeriod() { return totalLiabilitiesInPeriod; }
    public LiveData<BigDecimal> getTotalIncomeInPeriod() { return totalIncomeInPeriod; }
    public LiveData<BigDecimal> getTotalExpensesInPeriod() { return totalExpensesInPeriod; }

    private Date getStartDate(String period) {
        if (period == null) return new Date(0);
        Calendar cal = Calendar.getInstance();
        if (period.contains("-")) {
            String[] dates = period.split("-");
            cal.setTimeInMillis(Long.parseLong(dates[0]));
        } else if (period.startsWith("BS_Q_")) {
            String[] parts = period.split("_");
            int year = Integer.parseInt(parts[2]);
            int q = Integer.parseInt(parts[3]);
            cal.set(Calendar.YEAR, year);
            cal.set(Calendar.MONTH, (q - 1) * 3);
            cal.set(Calendar.DAY_OF_MONTH, 1);
        } else {
            if (period.equals(getApplication().getString(R.string.period_this_month))) {
                cal.set(Calendar.DAY_OF_MONTH, 1);
            } else if (period.equals(getApplication().getString(R.string.period_last_month))) {
                cal.add(Calendar.MONTH, -1);
                cal.set(Calendar.DAY_OF_MONTH, 1);
            } else if (period.equals(getApplication().getString(R.string.period_last_3_months))) {
                cal.add(Calendar.MONTH, -3);
            } else if (period.equals(getApplication().getString(R.string.period_this_year))) {
                cal.set(Calendar.MONTH, Calendar.JANUARY);
                cal.set(Calendar.DAY_OF_MONTH, 1);
            } else if (period.equals(getApplication().getString(R.string.period_all_time)) || period.equals("ALL_TIME")) {
                cal.setTimeInMillis(0);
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
        } else if (period.startsWith("BS_Q_")) {
            String[] parts = period.split("_");
            int year = Integer.parseInt(parts[2]);
            int q = Integer.parseInt(parts[3]);
            cal.set(Calendar.YEAR, year);
            switch (q) {
                case 1: cal.set(Calendar.MONTH, Calendar.MARCH); cal.set(Calendar.DAY_OF_MONTH, 31); break;
                case 2: cal.set(Calendar.MONTH, Calendar.JUNE); cal.set(Calendar.DAY_OF_MONTH, 30); break;
                case 3: cal.set(Calendar.MONTH, Calendar.SEPTEMBER); cal.set(Calendar.DAY_OF_MONTH, 30); break;
                case 4: cal.set(Calendar.MONTH, Calendar.DECEMBER); cal.set(Calendar.DAY_OF_MONTH, 31); break;
            }
        } else {
            if (period.equals(getApplication().getString(R.string.period_current))) {
                return new Date();
            } else if (period.equals(getApplication().getString(R.string.period_previous_year))) {
                cal.add(Calendar.YEAR, -1);
                cal.set(Calendar.MONTH, Calendar.DECEMBER);
                cal.set(Calendar.DAY_OF_MONTH, 31);
            } else if (period.equals(getApplication().getString(R.string.period_last_month))) {
                cal.add(Calendar.MONTH, -1);
                cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
            } else if (period.equals(getApplication().getString(R.string.period_all_time)) || period.equals("ALL_TIME")) {
                return new Date();
            }
        }
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTime();
    }
}
