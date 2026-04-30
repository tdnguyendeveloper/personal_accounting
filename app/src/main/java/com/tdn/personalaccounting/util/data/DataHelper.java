package com.tdn.personalaccounting.util.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.tdn.personalaccounting.DefaultLedgerIds;
import com.tdn.personalaccounting.repository.AppDatabase;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.GeneralLedger;
import com.tdn.personalaccounting.util.Constants;

import java.util.concurrent.CompletableFuture;

public class DataHelper {

    public static void initData(Context context) {
        CompletableFuture.runAsync(() -> {
            AppDatabase db = DatabaseClient.getInstance(context).getAppDatabase();
            SharedPreferences globalPrefs = context.getSharedPreferences(Constants.GLOBAL_PREFS, Context.MODE_PRIVATE);
            String currentProfile = globalPrefs.getString(Constants.CURRENT_PROFILE_KEY, "Default");

            int ledgerCount = db.ledgerDao().count();
            int categoryCount = db.categoryDao().count();

            if (ledgerCount == 0) {
                // Seed basic structure
                DefaultLedgerIds ids = LedgerDataHelper.createLedgers(context, db);
                
                // Only seed sample transactions for the very first "Default" profile
                if ("Default".equalsIgnoreCase(currentProfile)) {
                    GeneralLedger generalLedger = new GeneralLedger(db);
                    TransactionDataHelper.createTransactions(generalLedger, ids);
                }
            } else if (categoryCount == 0) {
                LedgerDataHelper.seedDefaultCategories(context, db, null);
            }
        });
    }
}
