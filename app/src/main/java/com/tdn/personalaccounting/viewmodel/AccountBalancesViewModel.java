package com.tdn.personalaccounting.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.tdn.personalaccounting.model.AccountWithBalance;
import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.persistance.DatabaseClient;
import com.tdn.personalaccounting.repository.GeneralLedger;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class AccountBalancesViewModel extends AndroidViewModel {

    private final MutableLiveData<List<AccountWithBalance>> accountWithBalanceList = new MutableLiveData<>();

    public AccountBalancesViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<List<AccountWithBalance>> getAccountWithBalanceList() {
        return accountWithBalanceList;
    }

    public void loadAccountBalances() {
        CompletableFuture.supplyAsync(() -> {
            List<Account> accounts = DatabaseClient.getInstance(getApplication()).getAppDatabase().accountDao().getAll();
            GeneralLedger generalLedger = new GeneralLedger(DatabaseClient.getInstance(getApplication()).getAppDatabase());
            List<AccountWithBalance> resultList = new ArrayList<>();
            for (Account account : accounts) {
                resultList.add(new AccountWithBalance(account, generalLedger.getBalanceForAccount(account.getId())));
            }
            return resultList;
        }).thenAccept(accountWithBalanceList::postValue);
    }
}
