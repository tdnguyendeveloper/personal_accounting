package com.tdn.personalaccounting.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.persistance.DatabaseClient;
import com.tdn.personalaccounting.persistance.TransactionWithJournalEntries;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class LedgerViewModel extends AndroidViewModel {

    private final MutableLiveData<List<TransactionWithJournalEntries>> transactions = new MutableLiveData<>();

    public LedgerViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<List<TransactionWithJournalEntries>> getTransactions() {
        return transactions;
    }

    public void loadTransactionsForAccountType(Account.AccountType accountType) {
        CompletableFuture.runAsync(() -> {
            List<TransactionWithJournalEntries> transactionList = DatabaseClient.getInstance(getApplication()).getAppDatabase().transactionDao().getTransactionsForAccountType(accountType.name());
            transactions.postValue(transactionList);
        });
    }

    public void loadTransactionsForAccount(long accountId) {
        CompletableFuture.runAsync(() -> {
            List<TransactionWithJournalEntries> transactionList = DatabaseClient.getInstance(getApplication()).getAppDatabase().transactionDao().getTransactionsForAccount(accountId);
            transactions.postValue(transactionList);
        });
    }
}
