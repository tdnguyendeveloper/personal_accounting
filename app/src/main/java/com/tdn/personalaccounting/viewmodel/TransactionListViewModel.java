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

public class TransactionListViewModel extends AndroidViewModel {

    private final MutableLiveData<List<TransactionWithJournalEntries>> transactionList = new MutableLiveData<>();

    public TransactionListViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<List<TransactionWithJournalEntries>> getTransactionList() {
        return transactionList;
    }

    public void loadTransactions() {
        CompletableFuture.supplyAsync(() -> {
            return DatabaseClient.getInstance(getApplication()).getAppDatabase().transactionDao().getAll();
        }).thenAccept(transactionList::postValue);
    }
}
