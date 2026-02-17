package com.tdn.personalaccounting.util.data;

import com.tdn.personalaccounting.DefaultAccountIds;
import com.tdn.personalaccounting.repository.GeneralLedger;
import com.tdn.personalaccounting.repository.entity.JournalEntry;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class TransactionDataHelper {

    public static void createTransactions(GeneralLedger generalLedger, DefaultAccountIds ids) {
        Calendar cal = Calendar.getInstance();

        // --- 1. Opening Balances (Start of Last Year) ---
        cal.add(Calendar.YEAR, -1);
        cal.set(Calendar.MONTH, Calendar.JANUARY);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        Date openingDate = cal.getTime();

        addSimpleTransaction(generalLedger, "Initial Cash", ids.cashWallet, ids.ownerFund, new BigDecimal("100"), openingDate);
        addSimpleTransaction(generalLedger, "Initial Checking Balance", ids.checking, ids.ownerFund, new BigDecimal("5000"), openingDate);
        addSimpleTransaction(generalLedger, "Initial Savings Balance", ids.savings, ids.ownerFund, new BigDecimal("10000"), openingDate);

        ArrayList<JournalEntry> loanInit = new ArrayList<>();
        loanInit.add(new JournalEntry(ids.ownerFund, 0, JournalEntry.EntryType.DEBIT, new BigDecimal("15000")));
        loanInit.add(new JournalEntry(ids.studentLoan, 0, JournalEntry.EntryType.CREDIT, new BigDecimal("15000")));
        generalLedger.addTransaction("Initial Loan Balance", loanInit, openingDate);

        // --- 2. Recurring Transactions for the Last 24 Months ---
        for (int i = 0; i < 24; i++) {
            Calendar mCal = Calendar.getInstance();
            mCal.add(Calendar.MONTH, -i);

            // Salary on the 1st
            mCal.set(Calendar.DAY_OF_MONTH, 1);
            addSimpleTransaction(generalLedger, "Monthly Salary", ids.checking, ids.salary, new BigDecimal("3500"), mCal.getTime());

            // Rent on the 3rd
            mCal.set(Calendar.DAY_OF_MONTH, 3);
            addSimpleTransaction(generalLedger, "Rent Payment", ids.rent, ids.checking, new BigDecimal("1200"), mCal.getTime());

            // ATM Withdrawal on the 5th
            mCal.set(Calendar.DAY_OF_MONTH, 5);
            addSimpleTransaction(generalLedger, "ATM Withdrawal", ids.cashWallet, ids.checking, new BigDecimal("300"), mCal.getTime());

            // Insurance on the 10th
            mCal.set(Calendar.DAY_OF_MONTH, 10);
            addSimpleTransaction(generalLedger, "Insurance", ids.insurance, ids.checking, new BigDecimal("150"), mCal.getTime());

            // Utilities on the 15th
            mCal.set(Calendar.DAY_OF_MONTH, 15);
            addSimpleTransaction(generalLedger, "Utilities Bill", ids.utilities, ids.checking, new BigDecimal("180"), mCal.getTime());
        }

        // --- 3. Quarterly Transactions ---
        for (int i = 0; i < 8; i++) {
            Calendar qCal = Calendar.getInstance();
            qCal.add(Calendar.MONTH, -i * 3);
            qCal.set(Calendar.DAY_OF_MONTH, 20);
            addSimpleTransaction(generalLedger, "Investment Dividends", ids.checking, ids.dividends, new BigDecimal("300"), qCal.getTime());
        }

        // --- 4. Weekly Transactions for the Last 4 Weeks ---
        for (int i = 0; i < 8; i++) {
            Calendar wCal = Calendar.getInstance();
            wCal.add(Calendar.WEEK_OF_YEAR, -i);

            // Weekly Groceries
            wCal.set(Calendar.DAY_OF_WEEK, Calendar.SATURDAY);
            addSimpleTransaction(generalLedger, "Weekly Groceries", ids.groceries, ids.creditCard, new BigDecimal("200"), wCal.getTime());

            // Weekly Transport
            wCal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
            addSimpleTransaction(generalLedger, "Commute Costs", ids.transport, ids.checking, new BigDecimal("60"), wCal.getTime());
        }

        // --- 5. Random Recent Transactions ---
        Calendar rCal = Calendar.getInstance();

        rCal.add(Calendar.DAY_OF_YEAR, -5);
        addSimpleTransaction(generalLedger, "Weekend Trip", ids.entertainment, ids.checking, new BigDecimal("450"), rCal.getTime());

        rCal.add(Calendar.DAY_OF_YEAR, -4);
        addSimpleTransaction(generalLedger, "Laundry", ids.utilities, ids.cashWallet, new BigDecimal("15"), rCal.getTime());

        rCal.add(Calendar.DAY_OF_YEAR, -2);
        addSimpleTransaction(generalLedger, "Freelance Project", ids.checking, ids.freelance, new BigDecimal("800"), rCal.getTime());

        rCal.add(Calendar.DAY_OF_YEAR, -1);
        addSimpleTransaction(generalLedger, "New Clothes", ids.shopping, ids.creditCard, new BigDecimal("120"), rCal.getTime());

        addSimpleTransaction(generalLedger, "Coffee", ids.dining, ids.cashWallet, new BigDecimal("5.50"), new Date());
        addSimpleTransaction(generalLedger, "Dinner Out", ids.dining, ids.checking, new BigDecimal("85"), new Date());

        // --- 6. Transfers & Debt Payments ---
        rCal = Calendar.getInstance();
        rCal.add(Calendar.DAY_OF_YEAR, -15);
        addSimpleTransaction(generalLedger, "Savings Transfer", ids.savings, ids.checking, new BigDecimal("500"), rCal.getTime());

        rCal.add(Calendar.DAY_OF_YEAR, -10);
        addSimpleTransaction(generalLedger, "Loan Repayment", ids.studentLoan, ids.checking, new BigDecimal("300"), rCal.getTime());
    }

    private static void addSimpleTransaction(GeneralLedger gl, String desc, long debitAcc, long creditAcc, BigDecimal amount, Date date) {
        ArrayList<JournalEntry> entries = new ArrayList<>();
        entries.add(new JournalEntry(debitAcc, 0, JournalEntry.EntryType.DEBIT, amount));
        entries.add(new JournalEntry(creditAcc, 0, JournalEntry.EntryType.CREDIT, amount));
        gl.addTransaction(desc, entries, date);
    }
}
