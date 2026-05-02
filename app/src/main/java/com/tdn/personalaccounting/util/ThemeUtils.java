package com.tdn.personalaccounting.util;

import android.content.Context;

import androidx.core.content.ContextCompat;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.repository.entity.Ledger;

/**
 * Centralized theme and color utilities to ensure consistency.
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
}
