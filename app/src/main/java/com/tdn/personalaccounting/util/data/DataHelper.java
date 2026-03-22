package com.tdn.personalaccounting.util.data;

import android.content.Context;

import com.tdn.personalaccounting.DefaultAccountIds;
import com.tdn.personalaccounting.repository.AppDatabase;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.GeneralLedger;

import java.util.concurrent.CompletableFuture;

public class DataHelper {

    public static void initData(Context context) {
        CompletableFuture.runAsync(() -> {
            AppDatabase db = DatabaseClient.getInstance(context).getAppDatabase();
            
            int accountCount = db.accountDao().count();
            int categoryCount = db.categoryDao().count();

            if (accountCount == 0) {
                GeneralLedger generalLedger = new GeneralLedger(db);
                DefaultAccountIds ids = AccountDataHelper.createAccounts(db);
                TransactionDataHelper.createTransactions(generalLedger, ids);
            } else if (categoryCount == 0) {
                // Seed categories if missing but accounts exist
                AccountDataHelper.seedDefaultCategories(db, null);
            }
        });
    }
}
