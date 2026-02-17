package com.tdn.personalaccounting.util.data;

import com.tdn.personalaccounting.DefaultAccountIds;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.repository.AppDatabase;
import com.tdn.personalaccounting.repository.dao.AccountDao;
import com.tdn.personalaccounting.repository.dao.AccountIconDao;
import com.tdn.personalaccounting.repository.dao.AccountTranslationDao;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.repository.entity.AccountIcon;
import com.tdn.personalaccounting.repository.entity.AccountTranslation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AccountDataHelper {

    public static DefaultAccountIds createAccounts(AppDatabase db) {
        AccountDao accountDao = db.accountDao();
        AccountTranslationDao translationDao = db.accountTranslationDao();
        AccountIconDao iconDao = db.accountIconDao();
        
        DefaultAccountIds ids = new DefaultAccountIds();
        List<AccountTranslation> translations = new ArrayList<>();

        // 1. Seed Icons first
        Map<String, Long> iconIdMap = seedIcons(iconDao);

        // 2. Assets
        ids.cashWallet = accountDao.insert(new Account(0, "Cash - Wallet", "cash_wallet", Account.AccountType.CURRENT_ASSET, iconIdMap.get("ic_account_balance_wallet")));
        addTranslations(translations, ids.cashWallet, "Cash - Wallet", "Tiền mặt - Ví");

        ids.checking = accountDao.insert(new Account(0, "Checking Account", "checking_acc", Account.AccountType.CURRENT_ASSET, iconIdMap.get("ic_account_balance")));
        addTranslations(translations, ids.checking, "Checking Account", "Tài khoản Thanh toán");

        ids.savings = accountDao.insert(new Account(0, "Savings Account", "savings_acc", Account.AccountType.CURRENT_ASSET, iconIdMap.get("ic_savings")));
        addTranslations(translations, ids.savings, "Savings Account", "Tài khoản Tiết kiệm");

        ids.investment = accountDao.insert(new Account(0, "Investment Account", "investment_acc", Account.AccountType.FIX_ASSET, iconIdMap.get("ic_assessment")));
        addTranslations(translations, ids.investment, "Investment Account", "Tài khoản Đầu tư");

        // 3. Liabilities
        ids.creditCard = accountDao.insert(new Account(0, "Credit Card", "credit_card", Account.AccountType.CURRENT_LIABILITY, iconIdMap.get("ic_credit_card")));
        addTranslations(translations, ids.creditCard, "Credit Card", "Thẻ Tín dụng");

        ids.studentLoan = accountDao.insert(new Account(0, "Student Loan", "student_loan", Account.AccountType.LONG_TERM_LIABILITY, iconIdMap.get("ic_account_balance")));
        addTranslations(translations, ids.studentLoan, "Student Loan", "Khoản vay Sinh viên");

        // 4. Incomes
        ids.salary = accountDao.insert(new Account(0, "Salary", "salary", Account.AccountType.INCOME, iconIdMap.get("ic_salary")));
        addTranslations(translations, ids.salary, "Salary", "Lương");

        ids.freelance = accountDao.insert(new Account(0, "Freelance Income", "freelance", Account.AccountType.INCOME, iconIdMap.get("ic_account_circle")));
        addTranslations(translations, ids.freelance, "Freelance Income", "Thu nhập Tự do");

        ids.ownerFund = accountDao.insert(new Account(0, "Owner Fund", "owner_fund", Account.AccountType.INCOME, iconIdMap.get("ic_account_balance")));
        addTranslations(translations, ids.ownerFund, "Owner Fund", "Vốn Chủ sở hữu");

        ids.dividends = accountDao.insert(new Account(0, "Investment Dividends", "dividends", Account.AccountType.INCOME, iconIdMap.get("ic_assessment")));
        addTranslations(translations, ids.dividends, "Investment Dividends", "Cổ tức Đầu tư");

        // 5. Expenses
        ids.rent = accountDao.insert(new Account(0, "Rent", "rent", Account.AccountType.EXPENSE, iconIdMap.get("ic_home")));
        addTranslations(translations, ids.rent, "Rent", "Tiền thuê nhà");

        ids.groceries = accountDao.insert(new Account(0, "Groceries", "groceries", Account.AccountType.EXPENSE, iconIdMap.get("ic_shopping_cart")));
        addTranslations(translations, ids.groceries, "Groceries", "Thực phẩm");

        ids.utilities = accountDao.insert(new Account(0, "Utilities", "utilities", Account.AccountType.EXPENSE, iconIdMap.get("ic_flash_on")));
        addTranslations(translations, ids.utilities, "Utilities", "Tiện ích (Điện nước)");

        ids.transport = accountDao.insert(new Account(0, "Transportation", "transport", Account.AccountType.EXPENSE, iconIdMap.get("ic_directions_car")));
        addTranslations(translations, ids.transport, "Transportation", "Di chuyển");

        ids.entertainment = accountDao.insert(new Account(0, "Entertainment", "entertainment", Account.AccountType.EXPENSE, iconIdMap.get("ic_videogame_asset")));
        addTranslations(translations, ids.entertainment, "Entertainment", "Giải trí");

        ids.insurance = accountDao.insert(new Account(0, "Insurance", "insurance", Account.AccountType.EXPENSE, iconIdMap.get("ic_security")));
        addTranslations(translations, ids.insurance, "Insurance", "Bảo hiểm");

        ids.dining = accountDao.insert(new Account(0, "Dining Out", "dining", Account.AccountType.EXPENSE, iconIdMap.get("ic_restaurant")));
        addTranslations(translations, ids.dining, "Dining Out", "Ăn uống ngoài");

        ids.shopping = accountDao.insert(new Account(0, "Shopping", "shopping", Account.AccountType.EXPENSE, iconIdMap.get("ic_shopping_bag")));
        addTranslations(translations, ids.shopping, "Shopping", "Mua sắm");

        translationDao.insertAll(translations);
        return ids;
    }

    private static Map<String, Long> seedIcons(AccountIconDao iconDao) {
        Map<String, Long> map = new HashMap<>();
        
        // This should match AccountIconLibrary but persisted to DB
        List<AccountIcon> icons = new ArrayList<>();
        icons.add(new AccountIcon("ic_account_circle", R.drawable.ic_account_circle, null));
        icons.add(new AccountIcon("ic_account_balance", R.drawable.ic_account_balance, "M11.5 1L2 6v2h19V6l-9.5-5zM11.5 10v7h3v-7h-3zm-6 0v7h3v-7h-3zm12 0v7h3v-7h-3zM2 22h19v-3H2v3z"));
        icons.add(new AccountIcon("ic_account_balance_wallet", R.drawable.ic_account_circle, "M21 18c0 1.1-.9 2-2 2H5c-1.11 0-2-.9-2-2V6c0-1.1.89-2 2-2h14c1.1 0 2 .9 2 2v1h-9c-1.11 0-2 .9-2 2v8c0 1.1.89 2 2 2h9v1zm-9-10v8h10V8H12zm4 5.5c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5z"));
        icons.add(new AccountIcon("ic_savings", R.drawable.ic_savings, "M21 12c0 4.97-4.03 9-9 9s-9-4.03-9-9 4.03-9 9-9 9 4.03 9 9zM12 16c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zM13 11h-2v2h2v-2zM12 7c-2.76 0-5 2.24-5 5s2.24 5 5 5 5-2.24 5-5-2.24-5-5-5z"));
        icons.add(new AccountIcon("ic_credit_card", R.drawable.ic_credit_card, "M20 4H4c-1.11 0-1.99.89-1.99 2L2 18c0 1.11.89 2 2 2h16c1.11 0 2-.89 2-2V6c0-1.11-.89-2-2-2zm0 14H4v-6h16v6zm0-10H4V6h16v2z"));
        icons.add(new AccountIcon("ic_salary", R.drawable.ic_salary, "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 14h-2v-2h2v2zm0-4h-2V7h2v5z"));
        icons.add(new AccountIcon("ic_assessment", R.drawable.ic_assessment_black_24dp, "M3.5 18.49l6-6.01 4 4L22 6.92l-1.41-1.41-7.09 7.09-4-4L3 15.09l.5 3.4z"));
        icons.add(new AccountIcon("ic_shopping_cart", R.drawable.ic_account_circle, "M7 18c-1.1 0-1.99.9-1.99 2S5.9 22 7 22s2-.9 2-2-.9-2-2-2zM1 2v2h2l3.6 7.59-1.35 2.45c-.16.28-.25.61-.25.96 0 1.1.9 2 2 2h12v-2H7.42c-.14 0-.25-.11-.25-.25l.03-.12.9-1.63h7.45c.75 0 1.41-.41 1.75-1.03l3.58-6.49c.08-.14.12-.31.12-.48 0-.55-.45-1-1-1H5.21l-.94-2H1zM17 18c-1.1 0-1.99.9-1.99 2s.89 2 1.99 2 2-.9 2-2-.9-2-2-2z"));
        icons.add(new AccountIcon("ic_home", R.drawable.ic_account_balance, "M10 20v-6h4v6h5v-8h3L12 3 2 12h3v8z"));
        icons.add(new AccountIcon("ic_flash_on", R.drawable.ic_account_circle, "M7 2v11h3v9l7-12h-4l4-8z"));
        icons.add(new AccountIcon("ic_directions_car", R.drawable.ic_account_circle, "M18.92 6.01C18.72 5.42 18.16 5 17.5 5h-11c-.66 0-1.21.42-1.42 1.01L3 12v8c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-1h12v1c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-8L18.92 6.01zM6.5 16c-.83 0-1.5-.67-1.5-1.5S5.67 13 6.5 13s1.5.67 1.5 1.5S7.33 16 6.5 16zm11 0c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5zM5 11l1.5-4.5h11L19 11H5z"));
        icons.add(new AccountIcon("ic_videogame_asset", R.drawable.ic_assessment_black_24dp, "M21 6H3c-1.1 0-2 .9-2 2v8c0 1.1.9 2 2 2h18c1.1 0 2-.9 2-2V8c0-1.1-.9-2-2-2zm-10 7H8v3H6v-3H3v-2h3V8h2v3h3v2zm4.5 2c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5zm4-3c-.83 0-1.5-.67-1.5-1.5S18.67 9 19.5 9s1.5.67 1.5 1.5-.67 1.5-1.5 1.5z"));
        icons.add(new AccountIcon("ic_security", R.drawable.ic_account_circle, "M12 1L3 5v6c0 5.55 3.84 10.74 8.8 12 4.96-1.26 8.8-6.45 8.8-12V5l-8.6-4z"));
        icons.add(new AccountIcon("ic_restaurant", R.drawable.ic_account_circle, "M11 9H9V2H7v7H5V2H3v7c0 2.12 1.66 3.84 3.75 3.97V22h2.5v-9.03C11.34 12.84 13 11.12 13 9V2h-2v7z M16 6v8h2.5v8h2V2c-2.81 0-5 2.19-5 4z"));
        icons.add(new AccountIcon("ic_shopping_bag", R.drawable.ic_account_circle, "M20 6h-4V4c0-1.11-.89-2-2-2h-4c-1.11 0-2 .89-2 2v2H4c-1.11 0-1.99.89-1.99 2L2 19c0 1.11.89 2 2 2h16c1.11 0 2-.89 2-2V8c0-1.11-.89-2-2-2zm-8-2h4v2h-4V4zm8 15H4V8h16v11z"));

        for (AccountIcon icon : icons) {
            long id = iconDao.insert(icon);
            map.put(icon.getName(), id);
        }
        return map;
    }

    private static void addTranslations(List<AccountTranslation> list, long accountId, String enName, String viName) {
        list.add(new AccountTranslation(accountId, "en", enName));
        list.add(new AccountTranslation(accountId, "vi", viName));
    }
}
