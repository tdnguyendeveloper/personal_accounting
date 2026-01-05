package com.tdn.personalaccounting.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.tdn.personalaccounting.persistance.DatabaseClient;
import com.tdn.personalaccounting.persistance.TransactionWithJournalEntries;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class AccountLedgerViewModel extends AndroidViewModel {

    private final MutableLiveData<List<TransactionWithJournalEntries>> transactions = new MutableLiveData<>();

    public AccountLedgerViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<List<TransactionWithJournalEntries>> getTransactions() {
        return transactions;
    }

    public void loadTransactionsForAccount(long accountId) {
        CompletableFuture.runAsync(() -> {
            List<TransactionWithJournalEntries> transactionList = DatabaseClient.getInstance(getApplication()).getAppDatabase().transactionDao().getTransactionsForAccount(accountId);
            transactions.postValue(transactionList);
        });
    }
}
