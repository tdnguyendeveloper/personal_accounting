package com.tdn.personalaccounting.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.persistance.DatabaseClient;
import com.tdn.personalaccounting.persistance.JournalEntry;
import com.tdn.personalaccounting.repository.GeneralLedger;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class AddTransactionViewModel extends AndroidViewModel {

    private final MutableLiveData<List<Account>> accountList = new MutableLiveData<>();
    private final MutableLiveData<Boolean> transactionSaved = new MutableLiveData<>();

    public AddTransactionViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<List<Account>> getAccountList() {
        return accountList;
    }

    public LiveData<Boolean> getTransactionSaved() {
        return transactionSaved;
    }

    public void loadAccounts() {
        CompletableFuture.supplyAsync(() -> {
            return DatabaseClient.getInstance(getApplication()).getAppDatabase().accountDao().getAll();
        }).thenAccept(accountList::postValue);
    }

    public void saveTransaction(String description, Account debitAccount, Account creditAccount, String amount, Date date) {
        CompletableFuture.runAsync(() -> {
            GeneralLedger generalLedger = new GeneralLedger(DatabaseClient.getInstance(getApplication()).getAppDatabase());
            ArrayList<JournalEntry> entries = new ArrayList<>();
            entries.add(new JournalEntry(debitAccount.getId(), 0, JournalEntry.EntryType.DEBIT, new BigDecimal(amount)));
            entries.add(new JournalEntry(creditAccount.getId(), 0, JournalEntry.EntryType.CREDIT, new BigDecimal(amount)));
            generalLedger.addTransaction(description, entries, date);
            transactionSaved.postValue(true);
        });
    }
}
