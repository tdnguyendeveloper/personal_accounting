package com.tdn.personalaccounting.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import com.tdn.personalaccounting.model.AccountWithBalance;
import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.persistance.DatabaseClient;
import com.tdn.personalaccounting.repository.GeneralLedger;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class AccountBalancesViewModel extends AndroidViewModel {

    private final LiveData<List<AccountWithBalance>> accountWithBalanceList;

    public AccountBalancesViewModel(@NonNull Application application) {
        super(application);
        LiveData<List<Account>> allAccounts = DatabaseClient.getInstance(application).getAppDatabase().accountDao().getAll();

        accountWithBalanceList = Transformations.switchMap(allAccounts, accounts -> {
            MutableLiveData<List<AccountWithBalance>> liveData = new MutableLiveData<>();
            CompletableFuture.supplyAsync(() -> {
                GeneralLedger generalLedger = new GeneralLedger(DatabaseClient.getInstance(getApplication()).getAppDatabase());
                List<AccountWithBalance> resultList = new ArrayList<>();
                if (accounts != null) {
                    for (Account account : accounts) {
                        resultList.add(new AccountWithBalance(account, generalLedger.getBalanceForAccount(account.getId())));
                    }
                }
                return resultList;
            }).thenAccept(liveData::postValue);
            return liveData;
        });
    }

    public LiveData<List<AccountWithBalance>> getAccountWithBalanceList() {
        return accountWithBalanceList;
    }
}
