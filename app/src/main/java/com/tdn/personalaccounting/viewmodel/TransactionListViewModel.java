package com.tdn.personalaccounting.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.tdn.personalaccounting.persistance.DatabaseClient;
import com.tdn.personalaccounting.persistance.TransactionWithJournalEntries;

import java.util.List;

public class TransactionListViewModel extends AndroidViewModel {

    private final LiveData<List<TransactionWithJournalEntries>> transactionList;

    public TransactionListViewModel(@NonNull Application application) {
        super(application);
        transactionList = DatabaseClient.getInstance(getApplication()).getAppDatabase().transactionDao().getAll();
    }

    public LiveData<List<TransactionWithJournalEntries>> getTransactionList() {
        return transactionList;
    }
}
