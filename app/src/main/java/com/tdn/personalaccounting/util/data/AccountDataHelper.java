package com.tdn.personalaccounting.util.data;

import com.tdn.personalaccounting.DefaultAccountIds;
import com.tdn.personalaccounting.repository.AppDatabase;
import com.tdn.personalaccounting.repository.dao.AccountDao;
import com.tdn.personalaccounting.repository.dao.AccountIconDao;
import com.tdn.personalaccounting.repository.dao.AccountTranslationDao;
import com.tdn.personalaccounting.repository.dao.CategoryDao;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.repository.entity.AccountIcon;
import com.tdn.personalaccounting.repository.entity.AccountTranslation;
import com.tdn.personalaccounting.repository.entity.Category;
import com.tdn.personalaccounting.util.AccountIconLibrary;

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

        // 1. Seed Icons first from central library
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

        // Seed Default Categories
        seedDefaultCategories(db, ids);

        return ids;
    }

    public static void seedDefaultCategories(AppDatabase db, DefaultAccountIds ids) {
        CategoryDao categoryDao = db.categoryDao();
        if (categoryDao.count() > 0) return;

        String[] names = {"Household", "Food & Drinks", "Transport", "Personal", "Income", "Transfer"};
        String[] icons = {"ic_home", "ic_restaurant", "ic_directions_car", "ic_account_circle", "ic_trending_up", "ic_compare_arrows"};
        String[] colors = {"#006b47", "#D97706", "#334155", "#ba5855", "#006b47", "#334155"};
        
        for (int i = 0; i < names.length; i++) {
            long id = categoryDao.insert(new Category(names[i], icons[i], colors[i]));
            if (ids != null) {
                ids.categoryIds.put(names[i], id);
            }
        }
    }

    private static Map<String, Long> seedIcons(AccountIconDao iconDao) {
        Map<String, Long> map = new HashMap<>();
        List<AccountIcon> icons = AccountIconLibrary.getAllIconsAsEntities();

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
