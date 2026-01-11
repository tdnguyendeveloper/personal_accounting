package com.tdn.personalaccounting.util.data;

import android.content.Context;

import com.tdn.personalaccounting.DefaultAccountIds;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.GeneralLedger;
import com.tdn.personalaccounting.repository.dao.AccountDao;

import java.util.concurrent.CompletableFuture;

public class DataHelper {

    public static void initData(Context context) {
        CompletableFuture.runAsync(() -> {
            if (DatabaseClient.getInstance(context).getAppDatabase().accountDao().count() == 0) {
                AccountDao accountDao = DatabaseClient.getInstance(context).getAppDatabase().accountDao();
                GeneralLedger generalLedger = new GeneralLedger(DatabaseClient.getInstance(context).getAppDatabase());
                DefaultAccountIds ids = AccountDataHelper.createAccounts(accountDao);
                TransactionDataHelper.createTransactions(generalLedger, ids);
            }
        });
    }
}
