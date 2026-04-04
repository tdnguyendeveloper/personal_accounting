package com.tdn.personalaccounting.util.data;

import android.content.Context;

import com.tdn.personalaccounting.DefaultLedgerIds;
import com.tdn.personalaccounting.repository.AppDatabase;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.GeneralLedger;

import java.util.concurrent.CompletableFuture;

public class DataHelper {

    public static void initData(Context context) {
        CompletableFuture.runAsync(() -> {
            AppDatabase db = DatabaseClient.getInstance(context).getAppDatabase();

            int legerCount = db.ledgerDao().count();
            int categoryCount = db.categoryDao().count();

            if (legerCount == 0) {
                GeneralLedger generalLedger = new GeneralLedger(db);
                DefaultLedgerIds ids = LedgerDataHelper.createLedgers(db);
                TransactionDataHelper.createTransactions(generalLedger, ids);
            } else if (categoryCount == 0) {
                // Seed categories if missing but ledgers exist
                LedgerDataHelper.seedDefaultCategories(db, null);
            }
        });
    }
}
