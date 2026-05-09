package com.tdn.personalaccounting.util;

import android.content.Context;

import androidx.core.content.ContextCompat;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.repository.entity.Ledger;

/**
 * Centralized theme and selector utilities to ensure consistency.
 */
public class ThemeUtils {

    /**
     * Returns the semantic brand color associated with a ledger type.
     */
    public static int getThemeColorForLedger(Context context, Ledger.LedgerType type) {
        int colorRes = switch (type) {
            case CURRENT_ASSET, FIX_ASSET, EQUITY -> R.color.color_assets;
            case CURRENT_LIABILITY, LONG_TERM_LIABILITY -> R.color.color_liabilities;
            case INCOME -> R.color.color_income;
            case EXPENSE -> R.color.color_expenses;
        };
        return ContextCompat.getColor(context, colorRes);
    }

    /**
     * Returns the semantic brand color associated with a category type.
     */
    public static int getThemeColorForCategory(Context context, com.tdn.personalaccounting.repository.entity.Category.CategoryType type) {
        if (type == null) return ContextCompat.getColor(context, R.color.primary);
        int colorRes = switch (type) {
            case INCOME -> R.color.color_income;
            case EXPENSE -> R.color.color_expenses;
            case FINANCIAL -> R.color.color_assets;
        };
        return ContextCompat.getColor(context, colorRes);
    }
}
