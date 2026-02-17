package com.tdn.personalaccounting.util.data;

import com.tdn.personalaccounting.DefaultAccountIds;
import com.tdn.personalaccounting.repository.AppDatabase;
import com.tdn.personalaccounting.repository.dao.AccountDao;
import com.tdn.personalaccounting.repository.dao.AccountTranslationDao;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.repository.entity.AccountTranslation;

import java.util.ArrayList;
import java.util.List;

public class AccountDataHelper {

    public static DefaultAccountIds createAccounts(AppDatabase db) {
        AccountDao accountDao = db.accountDao();
        AccountTranslationDao translationDao = db.accountTranslationDao();
        DefaultAccountIds ids = new DefaultAccountIds();
        List<AccountTranslation> translations = new ArrayList<>();

        // Assets
        ids.checking = accountDao.insert(new Account(0, "Checking Account", Account.AccountType.CURRENT_ASSET));
        addTranslations(translations, ids.checking, "Checking Account", "Tài khoản Thanh toán");

        ids.savings = accountDao.insert(new Account(0, "Savings Account", Account.AccountType.CURRENT_ASSET));
        addTranslations(translations, ids.savings, "Savings Account", "Tài khoản Tiết kiệm");

        ids.investment = accountDao.insert(new Account(0, "Investment Account", Account.AccountType.FIX_ASSET));
        addTranslations(translations, ids.investment, "Investment Account", "Tài khoản Đầu tư");

        // Liabilities
        ids.creditCard = accountDao.insert(new Account(0, "Credit Card", Account.AccountType.CURRENT_LIABILITY));
        addTranslations(translations, ids.creditCard, "Credit Card", "Thẻ Tín dụng");

        ids.studentLoan = accountDao.insert(new Account(0, "Student Loan", Account.AccountType.LONG_TERM_LIABILITY));
        addTranslations(translations, ids.studentLoan, "Student Loan", "Khoản vay Sinh viên");

        // Incomes
        ids.salary = accountDao.insert(new Account(0, "Salary", Account.AccountType.INCOME));
        addTranslations(translations, ids.salary, "Salary", "Lương");

        ids.freelance = accountDao.insert(new Account(0, "Freelance Income", Account.AccountType.INCOME));
        addTranslations(translations, ids.freelance, "Freelance Income", "Thu nhập Tự do");

        ids.ownerFund = accountDao.insert(new Account(0, "Owner Fund", Account.AccountType.INCOME));
        addTranslations(translations, ids.ownerFund, "Owner Fund", "Vốn Chủ sở hữu");

        ids.dividends = accountDao.insert(new Account(0, "Investment Dividends", Account.AccountType.INCOME));
        addTranslations(translations, ids.dividends, "Investment Dividends", "Cổ tức Đầu tư");

        // Expenses
        ids.rent = accountDao.insert(new Account(0, "Rent", Account.AccountType.EXPENSE));
        addTranslations(translations, ids.rent, "Rent", "Tiền thuê nhà");

        ids.groceries = accountDao.insert(new Account(0, "Groceries", Account.AccountType.EXPENSE));
        addTranslations(translations, ids.groceries, "Groceries", "Thực phẩm");

        ids.utilities = accountDao.insert(new Account(0, "Utilities", Account.AccountType.EXPENSE));
        addTranslations(translations, ids.utilities, "Utilities", "Tiện ích (Điện nước)");

        ids.transport = accountDao.insert(new Account(0, "Transportation", Account.AccountType.EXPENSE));
        addTranslations(translations, ids.transport, "Transportation", "Di chuyển");

        ids.entertainment = accountDao.insert(new Account(0, "Entertainment", Account.AccountType.EXPENSE));
        addTranslations(translations, ids.entertainment, "Entertainment", "Giải trí");

        ids.insurance = accountDao.insert(new Account(0, "Insurance", Account.AccountType.EXPENSE));
        addTranslations(translations, ids.insurance, "Insurance", "Bảo hiểm");

        ids.dining = accountDao.insert(new Account(0, "Dining Out", Account.AccountType.EXPENSE));
        addTranslations(translations, ids.dining, "Dining Out", "Ăn uống ngoài");

        ids.shopping = accountDao.insert(new Account(0, "Shopping", Account.AccountType.EXPENSE));
        addTranslations(translations, ids.shopping, "Shopping", "Mua sắm");

        translationDao.insertAll(translations);
        return ids;
    }

    private static void addTranslations(List<AccountTranslation> list, long accountId, String enName, String viName) {
        list.add(new AccountTranslation(accountId, "en", enName));
        list.add(new AccountTranslation(accountId, "vi", viName));
    }
}
