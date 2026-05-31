package com.tdn.personalaccounting.util.data;

import android.content.Context;

import androidx.core.content.ContextCompat;

import com.tdn.personalaccounting.DefaultLedgerIds;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.repository.AppDatabase;
import com.tdn.personalaccounting.repository.dao.CategoryDao;
import com.tdn.personalaccounting.repository.dao.LedgerDao;
import com.tdn.personalaccounting.repository.dao.LedgerIconDao;
import com.tdn.personalaccounting.repository.dao.LedgerTranslationDao;
import com.tdn.personalaccounting.repository.entity.Category;
import com.tdn.personalaccounting.repository.entity.Ledger;
import com.tdn.personalaccounting.repository.entity.LedgerIcon;
import com.tdn.personalaccounting.repository.entity.LedgerTranslation;
import com.tdn.personalaccounting.util.LedgerIconLibrary;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class LedgerDataHelper {

    public static DefaultLedgerIds createLedgers(Context context, AppDatabase db) {
        return createLedgers(context, db, null);
    }

    public static DefaultLedgerIds createLedgers(Context context, AppDatabase db, Set<String> filterNames) {
        LedgerDao ledgerDao = db.ledgerDao();
        if (ledgerDao.count() > 0) return null; // Guard against doubling

        LedgerTranslationDao translationDao = db.ledgerTranslationDao();
        LedgerIconDao iconDao = db.ledgerIconDao();

        DefaultLedgerIds ids = new DefaultLedgerIds();
        List<LedgerTranslation> translations = new ArrayList<>();

        Map<String, Long> iconIdMap = seedIcons(iconDao);

        // Assets
        if (shouldInclude("Cash - Wallet", filterNames)) {
            ids.cashWallet = ledgerDao.insert(new Ledger(0, "Cash - Wallet", "cash_wallet", Ledger.LedgerType.CURRENT_ASSET, getIconId(iconIdMap, "ic_wallet")));
            addTranslations(translations, ids.cashWallet, "Cash - Wallet", "Tiền mặt - Ví");
        }

        if (shouldInclude("Checking Account", filterNames)) {
            ids.checking = ledgerDao.insert(new Ledger(0, "Checking Account", "checking_acc", Ledger.LedgerType.CURRENT_ASSET, getIconId(iconIdMap, "ic_account_balance")));
            addTranslations(translations, ids.checking, "Checking Account", "Tài khoản Thanh toán");
        }

        if (shouldInclude("Savings Account", filterNames)) {
            ids.savings = ledgerDao.insert(new Ledger(0, "Savings Account", "savings_acc", Ledger.LedgerType.CURRENT_ASSET, getIconId(iconIdMap, "ic_account_balance")));
            addTranslations(translations, ids.savings, "Savings Account", "Tài khoản Tiết kiệm");
        }

        if (shouldInclude("Investment Account", filterNames)) {
            ids.investment = ledgerDao.insert(new Ledger(0, "Investment Account", "investment_acc", Ledger.LedgerType.FIX_ASSET, getIconId(iconIdMap, "ic_assessment")));
            addTranslations(translations, ids.investment, "Investment Account", "Tài khoản Đầu tư");
        }

        // Liabilities
        if (shouldInclude("Credit Card", filterNames)) {
            ids.creditCard = ledgerDao.insert(new Ledger(0, "Credit Card", "credit_card", Ledger.LedgerType.CURRENT_LIABILITY, getIconId(iconIdMap, "ic_payments")));
            addTranslations(translations, ids.creditCard, "Credit Card", "Thẻ Tín dụng");
        }

        if (shouldInclude("Student Loan", filterNames)) {
            ids.studentLoan = ledgerDao.insert(new Ledger(0, "Student Loan", "student_loan", Ledger.LedgerType.LONG_TERM_LIABILITY, getIconId(iconIdMap, "ic_account_balance")));
            addTranslations(translations, ids.studentLoan, "Student Loan", "Khoản vay Sinh viên");
        }

        // Incomes
        if (shouldInclude("Salary", filterNames)) {
            ids.salary = ledgerDao.insert(new Ledger(0, "Salary", "salary", Ledger.LedgerType.INCOME, getIconId(iconIdMap, "ic_work")));
            addTranslations(translations, ids.salary, "Salary", "Lương");
        }

        if (shouldInclude("Freelance Income", filterNames)) {
            ids.freelance = ledgerDao.insert(new Ledger(0, "Freelance Income", "freelance", Ledger.LedgerType.INCOME, getIconId(iconIdMap, "ic_business")));
            addTranslations(translations, ids.freelance, "Freelance Income", "Thu nhập Tự do");
        }

        if (shouldInclude("Owner Fund", filterNames)) {
            ids.ownerFund = ledgerDao.insert(new Ledger(0, "Owner Fund", "owner_fund", Ledger.LedgerType.INCOME, getIconId(iconIdMap, "ic_account_balance")));
            addTranslations(translations, ids.ownerFund, "Owner Fund", "Vốn Chủ sở hữu");
        }

        if (shouldInclude("Investment Dividends", filterNames)) {
            ids.dividends = ledgerDao.insert(new Ledger(0, "Investment Dividends", "dividends", Ledger.LedgerType.INCOME, getIconId(iconIdMap, "ic_assessment")));
            addTranslations(translations, ids.dividends, "Investment Dividends", "Cổ tức Đầu tư");
        }

        // Expenses
        if (shouldInclude("Rent", filterNames)) {
            ids.rent = ledgerDao.insert(new Ledger(0, "Rent", "rent", Ledger.LedgerType.EXPENSE, getIconId(iconIdMap, "ic_home")));
            addTranslations(translations, ids.rent, "Rent", "Tiền thuê nhà");
        }

        if (shouldInclude("Groceries", filterNames)) {
            ids.groceries = ledgerDao.insert(new Ledger(0, "Groceries", "groceries", Ledger.LedgerType.EXPENSE, getIconId(iconIdMap, "ic_store")));
            addTranslations(translations, ids.groceries, "Groceries", "Thực phẩm");
        }

        if (shouldInclude("Utilities", filterNames)) {
            ids.utilities = ledgerDao.insert(new Ledger(0, "Utilities", "utilities", Ledger.LedgerType.EXPENSE, getIconId(iconIdMap, "ic_lightbulb")));
            addTranslations(translations, ids.utilities, "Utilities", "Tiện ích (Điện nước)");
        }

        if (shouldInclude("Transportation", filterNames)) {
            ids.transport = ledgerDao.insert(new Ledger(0, "Transportation", "transport", Ledger.LedgerType.EXPENSE, getIconId(iconIdMap, "ic_directions_car")));
            addTranslations(translations, ids.transport, "Transportation", "Di chuyển");
        }

        if (shouldInclude("Entertainment", filterNames)) {
            ids.entertainment = ledgerDao.insert(new Ledger(0, "Entertainment", "entertainment", Ledger.LedgerType.EXPENSE, getIconId(iconIdMap, "ic_videogame_asset")));
            addTranslations(translations, ids.entertainment, "Entertainment", "Giải trí");
        }

        if (shouldInclude("Insurance", filterNames)) {
            ids.insurance = ledgerDao.insert(new Ledger(0, "Insurance", "insurance", Ledger.LedgerType.EXPENSE, getIconId(iconIdMap, "ic_business")));
            addTranslations(translations, ids.insurance, "Insurance", "Bảo hiểm");
        }

        if (shouldInclude("Dining Out", filterNames)) {
            ids.dining = ledgerDao.insert(new Ledger(0, "Dining Out", "dining", Ledger.LedgerType.EXPENSE, getIconId(iconIdMap, "ic_restaurant")));
            addTranslations(translations, ids.dining, "Dining Out", "Ăn uống ngoài");
        }

        if (shouldInclude("Shopping", filterNames)) {
            ids.shopping = ledgerDao.insert(new Ledger(0, "Shopping", "shopping", Ledger.LedgerType.EXPENSE, getIconId(iconIdMap, "ic_sell")));
            addTranslations(translations, ids.shopping, "Shopping", "Mua sắm");
        }

        translationDao.insertAll(translations);

        return ids;
    }

    public static void seedDefaultCategories(Context context, AppDatabase db, DefaultLedgerIds ids) {
        seedDefaultCategories(context, db, ids, null);
    }

    public static void seedDefaultCategories(Context context, AppDatabase db, DefaultLedgerIds ids, Set<String> filterNames) {
        CategoryDao categoryDao = db.categoryDao();
        if (categoryDao.count() > 0) return;

        String[] names = {"Household", "Food & Drinks", "Transport", "Personal", "Income", "Financial"};
        String[] icons = {"ic_home", "ic_restaurant", "ic_directions_car", "ic_palette", "ic_analytics", "ic_currency_exchange"};

        String[] colors = {
                colorToHex(context, R.color.color_expenses),
                colorToHex(context, R.color.color_expenses),
                colorToHex(context, R.color.color_expenses),
                colorToHex(context, R.color.color_expenses),
                colorToHex(context, R.color.color_income),
                colorToHex(context, R.color.color_assets)
        };

        Category.CategoryType[] types = {
                Category.CategoryType.EXPENSE,
                Category.CategoryType.EXPENSE,
                Category.CategoryType.EXPENSE,
                Category.CategoryType.EXPENSE,
                Category.CategoryType.INCOME,
                Category.CategoryType.FINANCIAL
        };

        for (int cIdx = 0; cIdx < names.length; cIdx++) {
            if (shouldInclude(names[cIdx], filterNames)) {
                long id = categoryDao.insert(new Category(names[cIdx], icons[cIdx], colors[cIdx], types[cIdx]));
                if (ids != null) {
                    ids.categoryIds.put(names[cIdx], id);
                }
            }
        }
    }

    public static String[] getDefaultLedgerNames() {
        return new String[]{"Cash - Wallet", "Checking Account", "Savings Account", "Investment Account", "Credit Card", "Student Loan", "Salary", "Freelance Income", "Owner Fund", "Investment Dividends", "Rent", "Groceries", "Utilities", "Transportation", "Entertainment", "Insurance", "Dining Out", "Shopping"};
    }

    public static String[] getDefaultCategoryNames() {
        return new String[]{"Household", "Food & Drinks", "Transport", "Personal", "Income", "Financial"};
    }

    private static long getIconId(Map<String, Long> map, String name) {
        Long id = map.get(name);
        return id != null ? id : 1L; // Fallback to first icon if missing
    }

    private static String colorToHex(Context context, int colorRes) {
        int color = ContextCompat.getColor(context, colorRes);
        return String.format("#%06X", (0xFFFFFF & color));
    }

    private static Map<String, Long> seedIcons(LedgerIconDao iconDao) {
        Map<String, Long> map = new HashMap<>();
        List<LedgerIcon> icons = LedgerIconLibrary.getAllIconsAsEntities();

        for (LedgerIcon icon : icons) {
            long id = iconDao.insert(icon);
            map.put(icon.getName(), id);
        }
        return map;
    }

    private static void addTranslations(List<LedgerTranslation> list, long ledgerId, String enName, String viName) {
        list.add(new LedgerTranslation(ledgerId, "en", enName));
        list.add(new LedgerTranslation(ledgerId, "vi", viName));
    }

    private static boolean shouldInclude(String name, Set<String> filter) {
        return filter == null || filter.contains(name);
    }
}
