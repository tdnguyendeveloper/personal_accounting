package com.tdn.personalaccounting;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.view.WindowCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.persistance.DatabaseClient;
import com.tdn.personalaccounting.persistance.JournalEntry;
import com.tdn.personalaccounting.persistance.dao.AccountDao;
import com.tdn.personalaccounting.repository.GeneralLedger;
import com.tdn.personalaccounting.ui.dashboard.DashboardFragment;
import com.tdn.personalaccounting.ui.journal.TransactionListFragment;
import com.tdn.personalaccounting.ui.settings.SettingsFragment;
import com.tdn.personalaccounting.viewmodel.MainViewModel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.concurrent.CompletableFuture;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "PersonalAccountingPrefs";
    private static final String DARK_MODE_KEY = "darkMode";

    private MainViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        if (sharedPreferences.getBoolean(DARK_MODE_KEY, false)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        setContentView(R.layout.activity_main);

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation_view);
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_overview) {
                selectedFragment = new DashboardFragment();
            } else if (itemId == R.id.navigation_journal) {
                selectedFragment = new TransactionListFragment();
            } else if (itemId == R.id.navigation_settings) {
                selectedFragment = new SettingsFragment();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, selectedFragment).commit();
            }
            return true;
        });

        // Set default fragment
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new DashboardFragment()).commit();
        }

        FloatingActionButton fab = findViewById(R.id.add_transaction_fab);
        fab.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, AddTransactionActivity.class);
            startActivity(intent);
        });

        CompletableFuture.runAsync(() -> {
            if (DatabaseClient.getInstance(this).getAppDatabase().accountDao().getAll().isEmpty()) {
                addSampleData();
            }
            viewModel.loadDashboardData();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.loadDashboardData();
    }

    private void addSampleData() {
        GeneralLedger generalLedger = new GeneralLedger(DatabaseClient.getInstance(this).getAppDatabase());
        AccountDao accountDao = DatabaseClient.getInstance(this).getAppDatabase().accountDao();

        // Account Creation
        long checkingAccountId = accountDao.insert(new Account(0, "Checking Account", Account.AccountType.ASSET));
        long savingsAccountId = accountDao.insert(new Account(0, "Savings Account", Account.AccountType.ASSET));
        long investmentAccountId = accountDao.insert(new Account(0, "Investment Account", Account.AccountType.ASSET));
        long creditCardId = accountDao.insert(new Account(0, "Credit Card", Account.AccountType.LIABILITY));
        long studentLoanId = accountDao.insert(new Account(0, "Student Loan", Account.AccountType.LIABILITY));
        long openingBalanceId = accountDao.insert(new Account(0, "Opening Balance", Account.AccountType.EQUITY));
        long salaryId = accountDao.insert(new Account(0, "Salary", Account.AccountType.REVENUE));
        long freelanceIncomeId = accountDao.insert(new Account(0, "Freelance Income", Account.AccountType.REVENUE));
        long rentId = accountDao.insert(new Account(0, "Rent", Account.AccountType.EXPENSE));
        long groceriesId = accountDao.insert(new Account(0, "Groceries", Account.AccountType.EXPENSE));
        long utilitiesId = accountDao.insert(new Account(0, "Utilities", Account.AccountType.EXPENSE));
        long transportId = accountDao.insert(new Account(0, "Transportation", Account.AccountType.EXPENSE));
        long entertainmentId = accountDao.insert(new Account(0, "Entertainment", Account.AccountType.EXPENSE));
        long insuranceId = accountDao.insert(new Account(0, "Insurance", Account.AccountType.EXPENSE));
        long diningOutId = accountDao.insert(new Account(0, "Dining Out", Account.AccountType.EXPENSE));
        long shoppingId = accountDao.insert(new Account(0, "Shopping", Account.AccountType.EXPENSE));
        long investmentDividendsId = accountDao.insert(new Account(0, "Investment Dividends", Account.AccountType.REVENUE));

        Date date = new Date();
        // Initial Balances
        ArrayList<JournalEntry> entries1 = new ArrayList<>();
        entries1.add(new JournalEntry(checkingAccountId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("5000")));
        entries1.add(new JournalEntry(openingBalanceId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("5000")));
        generalLedger.addTransaction("Initial checking balance", entries1, date);

        ArrayList<JournalEntry> entries2 = new ArrayList<>();
        entries2.add(new JournalEntry(savingsAccountId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("10000")));
        entries2.add(new JournalEntry(openingBalanceId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("10000")));
        generalLedger.addTransaction("Initial savings balance", entries2, date);

        ArrayList<JournalEntry> entries3 = new ArrayList<>();
        entries3.add(new JournalEntry(openingBalanceId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("15000")));
        entries3.add(new JournalEntry(studentLoanId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("15000")));
        generalLedger.addTransaction("Initial student loan balance", entries3, date);

        // Transactions
        ArrayList<JournalEntry> t1 = new ArrayList<>();
        t1.add(new JournalEntry(checkingAccountId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("3000")));
        t1.add(new JournalEntry(salaryId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("3000")));
        generalLedger.addTransaction("Monthly salary", t1, date);

        ArrayList<JournalEntry> t2 = new ArrayList<>();
        t2.add(new JournalEntry(rentId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("1200")));
        t2.add(new JournalEntry(checkingAccountId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("1200")));
        generalLedger.addTransaction("Monthly rent", t2, date);

        ArrayList<JournalEntry> t3 = new ArrayList<>();
        t3.add(new JournalEntry(groceriesId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("150")));
        t3.add(new JournalEntry(creditCardId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("150")));
        generalLedger.addTransaction("Weekly groceries", t3, date);

        ArrayList<JournalEntry> t4 = new ArrayList<>();
        t4.add(new JournalEntry(utilitiesId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("80")));
        t4.add(new JournalEntry(checkingAccountId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("80")));
        generalLedger.addTransaction("Gas bill", t4, date);

        ArrayList<JournalEntry> t5 = new ArrayList<>();
        t5.add(new JournalEntry(checkingAccountId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("500")));
        t5.add(new JournalEntry(freelanceIncomeId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("500")));
        generalLedger.addTransaction("Freelance work payment", t5, date);

        ArrayList<JournalEntry> t6 = new ArrayList<>();
        t6.add(new JournalEntry(entertainmentId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("40")));
        t6.add(new JournalEntry(creditCardId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("40")));
        generalLedger.addTransaction("Movie night", t6, date);

        ArrayList<JournalEntry> t7 = new ArrayList<>();
        t7.add(new JournalEntry(insuranceId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("120")));
        t7.add(new JournalEntry(checkingAccountId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("120")));
        generalLedger.addTransaction("Monthly car insurance", t7, date);

        ArrayList<JournalEntry> t8 = new ArrayList<>();
        t8.add(new JournalEntry(transportId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("60")));
        t8.add(new JournalEntry(checkingAccountId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("60")));
        generalLedger.addTransaction("Bus pass", t8, date);

        ArrayList<JournalEntry> t9 = new ArrayList<>();
        t9.add(new JournalEntry(diningOutId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("75")));
        t9.add(new JournalEntry(creditCardId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("75")));
        generalLedger.addTransaction("Dinner with friends", t9, date);

        ArrayList<JournalEntry> t10 = new ArrayList<>();
        t10.add(new JournalEntry(savingsAccountId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("500")));
        t10.add(new JournalEntry(checkingAccountId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("500")));
        generalLedger.addTransaction("Transfer to savings", t10, date);

        ArrayList<JournalEntry> t11 = new ArrayList<>();
        t11.add(new JournalEntry(investmentAccountId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("1000")));
        t11.add(new JournalEntry(checkingAccountId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("1000")));
        generalLedger.addTransaction("Invest in stocks", t11, date);

        ArrayList<JournalEntry> t12 = new ArrayList<>();
        t12.add(new JournalEntry(creditCardId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("265")));
        t12.add(new JournalEntry(checkingAccountId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("265")));
        generalLedger.addTransaction("Credit card payment", t12, date);

        ArrayList<JournalEntry> t13 = new ArrayList<>();
        t13.add(new JournalEntry(studentLoanId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("250")));
        t13.add(new JournalEntry(checkingAccountId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("250")));
        generalLedger.addTransaction("Student loan payment", t13, date);

        ArrayList<JournalEntry> t14 = new ArrayList<>();
        t14.add(new JournalEntry(shoppingId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("125")));
        t14.add(new JournalEntry(creditCardId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("125")));
        generalLedger.addTransaction("New clothes", t14, date);

        ArrayList<JournalEntry> t15 = new ArrayList<>();
        t15.add(new JournalEntry(investmentAccountId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("50")));
        t15.add(new JournalEntry(investmentDividendsId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("50")));
        generalLedger.addTransaction("Stock dividends", t15, date);
    }
}
