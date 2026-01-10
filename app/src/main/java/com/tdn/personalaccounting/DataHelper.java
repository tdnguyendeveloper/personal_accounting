package com.tdn.personalaccounting;

import android.content.Context;

import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.persistance.DatabaseClient;
import com.tdn.personalaccounting.persistance.JournalEntry;
import com.tdn.personalaccounting.persistance.dao.AccountDao;
import com.tdn.personalaccounting.repository.GeneralLedger;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.CompletableFuture;

public class DataHelper {

    public static void init (Context context){

        CompletableFuture.runAsync(() -> {
            if (DatabaseClient.getInstance(context).getAppDatabase().accountDao().count() == 0) {
                DataHelper.addSampleData(context);
            }
        });
    }

    public static void addSampleData(Context context) {
        GeneralLedger generalLedger = new GeneralLedger(DatabaseClient.getInstance(context).getAppDatabase());
        AccountDao accountDao = DatabaseClient.getInstance(context).getAppDatabase().accountDao();

        // Account Creation
        long checkingAccountId = accountDao.insert(new Account(0, "Checking Account", Account.AccountType.ASSET));
        long savingsAccountId = accountDao.insert(new Account(0, "Savings Account", Account.AccountType.ASSET));
        long investmentAccountId = accountDao.insert(new Account(0, "Investment Account", Account.AccountType.ASSET));
        long creditCardId = accountDao.insert(new Account(0, "Credit Card", Account.AccountType.LIABILITY));
        long studentLoanId = accountDao.insert(new Account(0, "Student Loan", Account.AccountType.LIABILITY));
        long openingBalanceId = accountDao.insert(new Account(0, "Opening Balance", Account.AccountType.EQUITY));
        long salaryId = accountDao.insert(new Account(0, "Salary", Account.AccountType.INCOME));
        long freelanceIncomeId = accountDao.insert(new Account(0, "Freelance Income", Account.AccountType.INCOME));
        long rentId = accountDao.insert(new Account(0, "Rent", Account.AccountType.EXPENSE));
        long groceriesId = accountDao.insert(new Account(0, "Groceries", Account.AccountType.EXPENSE));
        long utilitiesId = accountDao.insert(new Account(0, "Utilities", Account.AccountType.EXPENSE));
        long transportId = accountDao.insert(new Account(0, "Transportation", Account.AccountType.EXPENSE));
        long entertainmentId = accountDao.insert(new Account(0, "Entertainment", Account.AccountType.EXPENSE));
        long insuranceId = accountDao.insert(new Account(0, "Insurance", Account.AccountType.EXPENSE));
        long diningOutId = accountDao.insert(new Account(0, "Dining Out", Account.AccountType.EXPENSE));
        long shoppingId = accountDao.insert(new Account(0, "Shopping", Account.AccountType.EXPENSE));
        long investmentDividendsId = accountDao.insert(new Account(0, "Investment Dividends", Account.AccountType.INCOME));

        Calendar cal = Calendar.getInstance();
        Date today = cal.getTime();

        cal.add(Calendar.MONTH, -2);
        Date twoMonthsAgo = cal.getTime();

        // Initial Balances
        ArrayList<JournalEntry> entries1 = new ArrayList<>();
        entries1.add(new JournalEntry(checkingAccountId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("5000")));
        entries1.add(new JournalEntry(openingBalanceId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("5000")));
        generalLedger.addTransaction("Initial checking balance", entries1, twoMonthsAgo);

        ArrayList<JournalEntry> entries2 = new ArrayList<>();
        entries2.add(new JournalEntry(savingsAccountId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("10000")));
        entries2.add(new JournalEntry(openingBalanceId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("10000")));
        generalLedger.addTransaction("Initial savings balance", entries2, twoMonthsAgo);

        ArrayList<JournalEntry> entries3 = new ArrayList<>();
        entries3.add(new JournalEntry(openingBalanceId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("15000")));
        entries3.add(new JournalEntry(studentLoanId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("15000")));
        generalLedger.addTransaction("Initial student loan balance", entries3, twoMonthsAgo);

        // Transactions
        cal.setTime(today);
        cal.add(Calendar.MONTH, -1);
        Date lastMonth = cal.getTime();

        cal.setTime(today);
        cal.add(Calendar.DAY_OF_MONTH, -10);
        Date tenDaysAgo = cal.getTime();

        cal.setTime(today);
        cal.add(Calendar.DAY_OF_MONTH, -5);
        Date fiveDaysAgo = cal.getTime();

        ArrayList<JournalEntry> t1 = new ArrayList<>();
        t1.add(new JournalEntry(checkingAccountId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("3000")));
        t1.add(new JournalEntry(salaryId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("3000")));
        generalLedger.addTransaction("Monthly salary", t1, lastMonth);

        ArrayList<JournalEntry> t2 = new ArrayList<>();
        t2.add(new JournalEntry(rentId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("1200")));
        t2.add(new JournalEntry(checkingAccountId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("1200")));
        generalLedger.addTransaction("Monthly rent", t2, lastMonth);

        ArrayList<JournalEntry> t3 = new ArrayList<>();
        t3.add(new JournalEntry(groceriesId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("150")));
        t3.add(new JournalEntry(creditCardId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("150")));
        generalLedger.addTransaction("Weekly groceries", t3, tenDaysAgo);

        ArrayList<JournalEntry> t4 = new ArrayList<>();
        t4.add(new JournalEntry(utilitiesId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("80")));
        t4.add(new JournalEntry(checkingAccountId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("80")));
        generalLedger.addTransaction("Gas bill", t4, tenDaysAgo);

        ArrayList<JournalEntry> t5 = new ArrayList<>();
        t5.add(new JournalEntry(checkingAccountId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("500")));
        t5.add(new JournalEntry(freelanceIncomeId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("500")));
        generalLedger.addTransaction("Freelance work payment", t5, fiveDaysAgo);

        ArrayList<JournalEntry> t6 = new ArrayList<>();
        t6.add(new JournalEntry(entertainmentId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("40")));
        t6.add(new JournalEntry(creditCardId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("40")));
        generalLedger.addTransaction("Movie night", t6, fiveDaysAgo);

        ArrayList<JournalEntry> t7 = new ArrayList<>();
        t7.add(new JournalEntry(insuranceId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("120")));
        t7.add(new JournalEntry(checkingAccountId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("120")));
        generalLedger.addTransaction("Monthly car insurance", t7, lastMonth);

        ArrayList<JournalEntry> t8 = new ArrayList<>();
        t8.add(new JournalEntry(transportId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("60")));
        t8.add(new JournalEntry(checkingAccountId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("60")));
        generalLedger.addTransaction("Bus pass", t8, today);

        ArrayList<JournalEntry> t9 = new ArrayList<>();
        t9.add(new JournalEntry(diningOutId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("75")));
        t9.add(new JournalEntry(creditCardId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("75")));
        generalLedger.addTransaction("Dinner with friends", t9, today);

        ArrayList<JournalEntry> t10 = new ArrayList<>();
        t10.add(new JournalEntry(savingsAccountId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("500")));
        t10.add(new JournalEntry(checkingAccountId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("500")));
        generalLedger.addTransaction("Transfer to savings", t10, lastMonth);

        ArrayList<JournalEntry> t11 = new ArrayList<>();
        t11.add(new JournalEntry(investmentAccountId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("1000")));
        t11.add(new JournalEntry(checkingAccountId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("1000")));
        generalLedger.addTransaction("Invest in stocks", t11, lastMonth);

        ArrayList<JournalEntry> t12 = new ArrayList<>();
        t12.add(new JournalEntry(creditCardId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("265")));
        t12.add(new JournalEntry(checkingAccountId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("265")));
        generalLedger.addTransaction("Credit card payment", t12, fiveDaysAgo);

        ArrayList<JournalEntry> t13 = new ArrayList<>();
        t13.add(new JournalEntry(studentLoanId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("250")));
        t13.add(new JournalEntry(checkingAccountId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("250")));
        generalLedger.addTransaction("Student loan payment", t13, today);

        ArrayList<JournalEntry> t14 = new ArrayList<>();
        t14.add(new JournalEntry(shoppingId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("125")));
        t14.add(new JournalEntry(creditCardId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("125")));
        generalLedger.addTransaction("New clothes", t14, tenDaysAgo);

        ArrayList<JournalEntry> t15 = new ArrayList<>();
        t15.add(new JournalEntry(investmentAccountId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("50")));
        t15.add(new JournalEntry(investmentDividendsId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("50")));
        generalLedger.addTransaction("Stock dividends", t15, today);
    }
}
