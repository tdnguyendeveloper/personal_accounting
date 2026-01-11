package com.tdn.personalaccounting.util.data;

import com.tdn.personalaccounting.DefaultAccountIds;
import com.tdn.personalaccounting.repository.dao.AccountDao;
import com.tdn.personalaccounting.repository.entity.Account;

public class AccountDataHelper {

    public static DefaultAccountIds createAccounts(AccountDao accountDao) {
        DefaultAccountIds ids = new DefaultAccountIds();

        // Assets
        ids.checking = accountDao.insert(new Account(0, "Checking Account", Account.AccountType.CURRENT_ASSET));
        ids.savings = accountDao.insert(new Account(0, "Savings Account", Account.AccountType.CURRENT_ASSET));
        ids.investment = accountDao.insert(new Account(0, "Investment Account", Account.AccountType.FIX_ASSET));

        // Liabilities
        ids.creditCard = accountDao.insert(new Account(0, "Credit Card", Account.AccountType.CURRENT_LIABILITY));
        ids.studentLoan = accountDao.insert(new Account(0, "Student Loan", Account.AccountType.LONG_TERM_LIABILITY));

        // Incomes
        ids.salary = accountDao.insert(new Account(0, "Salary", Account.AccountType.INCOME));
        ids.freelance = accountDao.insert(new Account(0, "Freelance Income", Account.AccountType.INCOME));
        ids.ownerFund = accountDao.insert(new Account(0, "Owner Fund", Account.AccountType.INCOME));
        ids.dividends = accountDao.insert(new Account(0, "Investment Dividends", Account.AccountType.INCOME));

        // Expenses
        ids.rent = accountDao.insert(new Account(0, "Rent", Account.AccountType.EXPENSE));
        ids.groceries = accountDao.insert(new Account(0, "Groceries", Account.AccountType.EXPENSE));
        ids.utilities = accountDao.insert(new Account(0, "Utilities", Account.AccountType.EXPENSE));
        ids.transport = accountDao.insert(new Account(0, "Transportation", Account.AccountType.EXPENSE));
        ids.entertainment = accountDao.insert(new Account(0, "Entertainment", Account.AccountType.EXPENSE));
        ids.insurance = accountDao.insert(new Account(0, "Insurance", Account.AccountType.EXPENSE));
        ids.dining = accountDao.insert(new Account(0, "Dining Out", Account.AccountType.EXPENSE));
        ids.shopping = accountDao.insert(new Account(0, "Shopping", Account.AccountType.EXPENSE));

        return ids;
    }
}
