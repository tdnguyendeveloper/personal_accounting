package com.tdn.personalaccounting.util.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.tdn.personalaccounting.DefaultLedgerIds;
import com.tdn.personalaccounting.repository.AppDatabase;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.GeneralLedger;
import com.tdn.personalaccounting.util.Constants;

import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

public class DataHelper {

    private static final AtomicBoolean isInitializing = new AtomicBoolean(false);

    public static void initData(Context context) {
        if (isInitializing.get()) return;

        CompletableFuture.runAsync(() -> {
            if (!isInitializing.compareAndSet(false, true)) return;

            try {
                AppDatabase db = DatabaseClient.getInstance(context).getAppDatabase();
                SharedPreferences globalPrefs = context.getSharedPreferences(Constants.GLOBAL_PREFS, Context.MODE_PRIVATE);
                String currentProfile = globalPrefs.getString(Constants.CURRENT_PROFILE_KEY, Constants.DEFAULT_PROFILE_NAME);

                SharedPreferences profilePrefs = context.getSharedPreferences(Constants.getProfilePrefsName(currentProfile), Context.MODE_PRIVATE);

                int ledgerCount = db.ledgerDao().count();
                int categoryCount = db.categoryDao().count();

                // If everything is empty, we follow the creation strategy
                if (ledgerCount == 0 && categoryCount == 0) {
                    String strategy = profilePrefs.getString(Constants.PROFILE_CREATION_STRATEGY, Constants.STRATEGY_DEFAULT);
                    String sourceProfile = profilePrefs.getString(Constants.SOURCE_PROFILE_FOR_COPY, null);
                    Set<String> flags = profilePrefs.getStringSet(Constants.SELECTION_FLAGS, null);

                    // For the "Example" profile, we always want default data + transactions if it's fresh
                    if (Constants.DEFAULT_PROFILE_NAME.equalsIgnoreCase(currentProfile)) {
                        DefaultLedgerIds ids = LedgerDataHelper.createLedgers(context, db);
                        if (ids != null) {
                            LedgerDataHelper.seedDefaultCategories(context, db, ids);
                            GeneralLedger generalLedger = new GeneralLedger(db);
                            TransactionDataHelper.createTransactions(generalLedger, ids);
                        }
                    } else {
                        ProfileDataSeeder.seed(context, db, strategy, sourceProfile, flags);
                    }
                }
            } finally {
                isInitializing.set(false);
            }
        });
    }
}
