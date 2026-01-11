package com.tdn.personalaccounting;

import android.content.Context;

import com.tdn.personalaccounting.persistance.DatabaseClient;
import com.tdn.personalaccounting.persistance.dao.AccountDao;
import com.tdn.personalaccounting.repository.GeneralLedger;

import java.util.concurrent.CompletableFuture;

public class DataHelper {

    public static void init(Context context) {
        CompletableFuture.runAsync(() -> {
            if (DatabaseClient.getInstance(context).getAppDatabase().accountDao().count() == 0) {
                addSampleData(context);
            }
        });
    }

    public static void addSampleData(Context context) {
        AccountDao accountDao = DatabaseClient.getInstance(context).getAppDatabase().accountDao();
        GeneralLedger generalLedger = new GeneralLedger(DatabaseClient.getInstance(context).getAppDatabase());

        AccountIds ids = AccountDataHelper.createAccounts(accountDao);
        TransactionDataHelper.createTransactions(generalLedger, ids);
    }
}
