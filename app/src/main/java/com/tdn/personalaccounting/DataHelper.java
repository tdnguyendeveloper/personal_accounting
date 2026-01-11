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
        long checkingAccountId = accountDao.insert(new Account(0, "Checking Account", Account.AccountType.CURRENT_ASSET));
        long savingsAccountId = accountDao.insert(new Account(0, "Savings Account", Account.AccountType.CURRENT_ASSET));
        long investmentAccountId = accountDao.insert(new Account(0, "Investment Account", Account.AccountType.FIX_ASSET));
        long creditCardId = accountDao.insert(new Account(0, "Credit Card", Account.AccountType.CURRENT_LIABILITY));
        long studentLoanId = accountDao.insert(new Account(0, "Student Loan", Account.AccountType.LONG_TERM_LIABILITY));

        long salaryId = accountDao.insert(new Account(0, "Salary", Account.AccountType.INCOME));
        long freelanceIncomeId = accountDao.insert(new Account(0, "Freelance Income", Account.AccountType.INCOME));
        long initialBalanceAccountId = accountDao.insert(new Account(0, "Owner Fund", Account.AccountType.INCOME));
        long investmentDividendsId = accountDao.insert(new Account(0, "Investment Dividends", Account.AccountType.INCOME));

        long rentId = accountDao.insert(new Account(0, "Rent", Account.AccountType.EXPENSE));
        long groceriesId = accountDao.insert(new Account(0, "Groceries", Account.AccountType.EXPENSE));
        long utilitiesId = accountDao.insert(new Account(0, "Utilities", Account.AccountType.EXPENSE));
        long transportId = accountDao.insert(new Account(0, "Transportation", Account.AccountType.EXPENSE));
        long entertainmentId = accountDao.insert(new Account(0, "Entertainment", Account.AccountType.EXPENSE));
        long insuranceId = accountDao.insert(new Account(0, "Insurance", Account.AccountType.EXPENSE));
        long diningOutId = accountDao.insert(new Account(0, "Dining Out", Account.AccountType.EXPENSE));
        long shoppingId = accountDao.insert(new Account(0, "Shopping", Account.AccountType.EXPENSE));

        Calendar cal = Calendar.getInstance();
        
        // --- 1. Opening Balances (Start of Last Year) ---
        cal.add(Calendar.YEAR, -1);
        cal.set(Calendar.MONTH, Calendar.JANUARY);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        Date openingDate = cal.getTime();
        
        addSimpleTransaction(generalLedger, "Initial Checking Balance", checkingAccountId, initialBalanceAccountId, new BigDecimal("5000"), openingDate);
        addSimpleTransaction(generalLedger, "Initial Savings Balance", savingsAccountId, initialBalanceAccountId, new BigDecimal("10000"), openingDate);
        
        // Student loan is a liability, so Credit StudentLoan, Debit InitialBalance
        ArrayList<JournalEntry> loanInit = new ArrayList<>();
        loanInit.add(new JournalEntry(initialBalanceAccountId, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("15000")));
        loanInit.add(new JournalEntry(studentLoanId, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("15000")));
        generalLedger.addTransaction("Initial Loan Balance", loanInit, openingDate);

        // --- 2. Recurring Transactions for the Last 12 Months ---
        for (int i = 0; i < 12; i++) {
            Calendar mCal = Calendar.getInstance();
            mCal.add(Calendar.MONTH, -i);
            
            // Salary on the 1st
            mCal.set(Calendar.DAY_OF_MONTH, 1);
            addSimpleTransaction(generalLedger, "Monthly Salary", checkingAccountId, salaryId, new BigDecimal("3500"), mCal.getTime());
            
            // Rent on the 3rd
            mCal.set(Calendar.DAY_OF_MONTH, 3);
            addSimpleTransaction(generalLedger, "Rent Payment", rentId, checkingAccountId, new BigDecimal("1200"), mCal.getTime());
            
            // Insurance on the 10th
            mCal.set(Calendar.DAY_OF_MONTH, 10);
            addSimpleTransaction(generalLedger, "Insurance", insuranceId, checkingAccountId, new BigDecimal("150"), mCal.getTime());

            // Utilities on the 15th
            mCal.set(Calendar.DAY_OF_MONTH, 15);
            addSimpleTransaction(generalLedger, "Utilities Bill", utilitiesId, checkingAccountId, new BigDecimal("180"), mCal.getTime());
        }

        // --- 3. Quarterly Transactions ---
        for (int i = 0; i < 4; i++) {
            Calendar qCal = Calendar.getInstance();
            qCal.add(Calendar.MONTH, -i * 3);
            qCal.set(Calendar.DAY_OF_MONTH, 20);
            addSimpleTransaction(generalLedger, "Investment Dividends", checkingAccountId, investmentDividendsId, new BigDecimal("300"), qCal.getTime());
        }

        // --- 4. Weekly Transactions for the Last 4 Weeks ---
        for (int i = 0; i < 4; i++) {
            Calendar wCal = Calendar.getInstance();
            wCal.add(Calendar.WEEK_OF_YEAR, -i);
            
            // Weekly Groceries
            wCal.set(Calendar.DAY_OF_WEEK, Calendar.SATURDAY);
            addSimpleTransaction(generalLedger, "Weekly Groceries", groceriesId, creditCardId, new BigDecimal("200"), wCal.getTime());
            
            // Weekly Transport
            wCal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
            addSimpleTransaction(generalLedger, "Commute Costs", transportId, checkingAccountId, new BigDecimal("60"), wCal.getTime());
        }

        // --- 5. Random Recent Transactions ---
        Calendar rCal = Calendar.getInstance();
        
        rCal.add(Calendar.DAY_OF_YEAR, -5);
        addSimpleTransaction(generalLedger, "Weekend Trip", entertainmentId, checkingAccountId, new BigDecimal("450"), rCal.getTime());
        
        rCal.add(Calendar.DAY_OF_YEAR, -2);
        addSimpleTransaction(generalLedger, "Freelance Project", checkingAccountId, freelanceIncomeId, new BigDecimal("800"), rCal.getTime());
        
        rCal.add(Calendar.DAY_OF_YEAR, -1);
        addSimpleTransaction(generalLedger, "New Clothes", shoppingId, creditCardId, new BigDecimal("120"), rCal.getTime());
        
        addSimpleTransaction(generalLedger, "Dinner Out", diningOutId, checkingAccountId, new BigDecimal("85"), new Date());

        // --- 6. Transfers & Debt Payments ---
        rCal = Calendar.getInstance();
        rCal.add(Calendar.DAY_OF_YEAR, -15);
        addSimpleTransaction(generalLedger, "Savings Transfer", savingsAccountId, checkingAccountId, new BigDecimal("500"), rCal.getTime());
        
        rCal.add(Calendar.DAY_OF_YEAR, -10);
        addSimpleTransaction(generalLedger, "Loan Repayment", studentLoanId, checkingAccountId, new BigDecimal("300"), rCal.getTime());
    }

    private static void addSimpleTransaction(GeneralLedger gl, String desc, long debitAcc, long creditAcc, BigDecimal amount, Date date) {
        ArrayList<JournalEntry> entries = new ArrayList<>();
        entries.add(new JournalEntry(debitAcc, 0, JournalEntry.EntryType.DEBIT, amount));
        entries.add(new JournalEntry(creditAcc, 0, JournalEntry.EntryType.CREDIT, amount));
        gl.addTransaction(desc, entries, date);
    }
}
