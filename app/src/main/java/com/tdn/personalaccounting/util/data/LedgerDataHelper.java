package com.tdn.personalaccounting.util.data;

import android.content.Context;

import androidx.core.content.ContextCompat;

import com.tdn.personalaccounting.DefaultLedgerIds;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.repository.AppDatabase;
import com.tdn.personalaccounting.repository.dao.LedgerDao;
import com.tdn.personalaccounting.repository.dao.LedgerIconDao;
import com.tdn.personalaccounting.repository.dao.LedgerTranslationDao;
import com.tdn.personalaccounting.repository.dao.CategoryDao;
import com.tdn.personalaccounting.repository.entity.Ledger;
import com.tdn.personalaccounting.repository.entity.LedgerIcon;
import com.tdn.personalaccounting.repository.entity.LedgerTranslation;
import com.tdn.personalaccounting.repository.entity.Category;
import com.tdn.personalaccounting.util.LedgerIconLibrary;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LedgerDataHelper {

    public static DefaultLedgerIds createLedgers(Context context, AppDatabase db) {
        LedgerDao ledgerDao = db.ledgerDao();
        LedgerTranslationDao translationDao = db.ledgerTranslationDao();
        LedgerIconDao iconDao = db.ledgerIconDao();

        DefaultLedgerIds ids = new DefaultLedgerIds();
        List<LedgerTranslation> translations = new ArrayList<>();

        // 1. Seed Icons first from central library
        Map<String, Long> iconIdMap = seedIcons(iconDao);

        // 2. Assets
        ids.cashWallet = ledgerDao.insert(new Ledger(0, "Cash - Wallet", "cash_wallet", Ledger.LedgerType.CURRENT_ASSET, iconIdMap.get("ic_ledger_balance_wallet")));
        addTranslations(translations, ids.cashWallet, "Cash - Wallet", "Tiền mặt - Ví");

        ids.checking = ledgerDao.insert(new Ledger(0, "Checking Account", "checking_acc", Ledger.LedgerType.CURRENT_ASSET, iconIdMap.get("ic_ledger_balance")));
        addTranslations(translations, ids.checking, "Checking Account", "Tài khoản Thanh toán");

        ids.savings = ledgerDao.insert(new Ledger(0, "Savings Account", "savings_acc", Ledger.LedgerType.CURRENT_ASSET, iconIdMap.get("ic_savings")));
        addTranslations(translations, ids.savings, "Savings Account", "Tài khoản Tiết kiệm");

        ids.investment = ledgerDao.insert(new Ledger(0, "Investment Account", "investment_acc", Ledger.LedgerType.FIX_ASSET, iconIdMap.get("ic_assessment")));
        addTranslations(translations, ids.investment, "Investment Account", "Tài khoản Đầu tư");

        // 3. Liabilities
        ids.creditCard = ledgerDao.insert(new Ledger(0, "Credit Card", "credit_card", Ledger.LedgerType.CURRENT_LIABILITY, iconIdMap.get("ic_credit_card")));
        addTranslations(translations, ids.creditCard, "Credit Card", "Thẻ Tín dụng");

        ids.studentLoan = ledgerDao.insert(new Ledger(0, "Student Loan", "student_loan", Ledger.LedgerType.LONG_TERM_LIABILITY, iconIdMap.get("ic_ledger_balance")));
        addTranslations(translations, ids.studentLoan, "Student Loan", "Khoản vay Sinh viên");

        // 4. Incomes
        ids.salary = ledgerDao.insert(new Ledger(0, "Salary", "salary", Ledger.LedgerType.INCOME, iconIdMap.get("ic_salary")));
        addTranslations(translations, ids.salary, "Salary", "Lương");

        ids.freelance = ledgerDao.insert(new Ledger(0, "Freelance Income", "freelance", Ledger.LedgerType.INCOME, iconIdMap.get("ic_account_circle")));
        addTranslations(translations, ids.freelance, "Freelance Income", "Thu nhập Tự do");

        ids.ownerFund = ledgerDao.insert(new Ledger(0, "Owner Fund", "owner_fund", Ledger.LedgerType.INCOME, iconIdMap.get("ic_ledger_balance")));
        addTranslations(translations, ids.ownerFund, "Owner Fund", "Vốn Chủ sở hữu");

        ids.dividends = ledgerDao.insert(new Ledger(0, "Investment Dividends", "dividends", Ledger.LedgerType.INCOME, iconIdMap.get("ic_assessment")));
        addTranslations(translations, ids.dividends, "Investment Dividends", "Cổ tức Đầu tư");

        // 5. Expenses
        ids.rent = ledgerDao.insert(new Ledger(0, "Rent", "rent", Ledger.LedgerType.EXPENSE, iconIdMap.get("ic_home")));
        addTranslations(translations, ids.rent, "Rent", "Tiền thuê nhà");

        ids.groceries = ledgerDao.insert(new Ledger(0, "Groceries", "groceries", Ledger.LedgerType.EXPENSE, iconIdMap.get("ic_shopping_cart")));
        addTranslations(translations, ids.groceries, "Groceries", "Thực phẩm");

        ids.utilities = ledgerDao.insert(new Ledger(0, "Utilities", "utilities", Ledger.LedgerType.EXPENSE, iconIdMap.get("ic_flash_on")));
        addTranslations(translations, ids.utilities, "Utilities", "Tiện ích (Điện nước)");

        ids.transport = ledgerDao.insert(new Ledger(0, "Transportation", "transport", Ledger.LedgerType.EXPENSE, iconIdMap.get("ic_directions_car")));
        addTranslations(translations, ids.transport, "Transportation", "Di chuyển");

        ids.entertainment = ledgerDao.insert(new Ledger(0, "Entertainment", "entertainment", Ledger.LedgerType.EXPENSE, iconIdMap.get("ic_videogame_asset")));
        addTranslations(translations, ids.entertainment, "Entertainment", "Giải trí");

        ids.insurance = ledgerDao.insert(new Ledger(0, "Insurance", "insurance", Ledger.LedgerType.EXPENSE, iconIdMap.get("ic_security")));
        addTranslations(translations, ids.insurance, "Insurance", "Bảo hiểm");

        ids.dining = ledgerDao.insert(new Ledger(0, "Dining Out", "dining", Ledger.LedgerType.EXPENSE, iconIdMap.get("ic_restaurant")));
        addTranslations(translations, ids.dining, "Dining Out", "Ăn uống ngoài");

        ids.shopping = ledgerDao.insert(new Ledger(0, "Shopping", "shopping", Ledger.LedgerType.EXPENSE, iconIdMap.get("ic_shopping_bag")));
        addTranslations(translations, ids.shopping, "Shopping", "Mua sắm");

        translationDao.insertAll(translations);

        // Seed Default Categories
        seedDefaultCategories(context, db, ids);

        return ids;
    }

    public static void seedDefaultCategories(Context context, AppDatabase db, DefaultLedgerIds ids) {
        CategoryDao categoryDao = db.categoryDao();
        if (categoryDao.count() > 0) return;

        String[] names = {"Household", "Food & Drinks", "Transport", "Personal", "Income", "Transfer"};
        String[] icons = {"ic_home", "ic_restaurant", "ic_directions_car", "ic_account_circle", "ic_trending_up", "ic_compare_arrows"};
        
        String[] colors = {
            colorToHex(context, R.color.color_income),
            colorToHex(context, R.color.color_assets),
            colorToHex(context, R.color.color_liabilities),
            colorToHex(context, R.color.color_expenses),
            colorToHex(context, R.color.color_income),
            colorToHex(context, R.color.color_liabilities)
        };

        Category.CategoryType[] types = {
            Category.CategoryType.EXPENSE, 
            Category.CategoryType.EXPENSE, 
            Category.CategoryType.EXPENSE, 
            Category.CategoryType.EXPENSE, 
            Category.CategoryType.INCOME, 
            Category.CategoryType.TRANSFER
        };

        for (int i = 0; i < names.length; i++) {
            long id = categoryDao.insert(new Category(names[i], icons[i], colors[i], types[i]));
            if (ids != null) {
                ids.categoryIds.put(names[i], id);
            }
        }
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
}
