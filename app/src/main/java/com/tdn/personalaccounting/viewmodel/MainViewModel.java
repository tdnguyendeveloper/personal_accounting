package com.tdn.personalaccounting.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.entity.Account;

import java.util.List;

/**
 * Simplified MainViewModel to handle global application data
 * like the master list of accounts.
 */
public class MainViewModel extends AndroidViewModel {

    private final LiveData<List<Account>> allAccounts;

    public MainViewModel(@NonNull Application application) {
        super(application);
        allAccounts = DatabaseClient.getInstance(application).getAppDatabase().accountDao().getAll();
    }

    public LiveData<List<Account>> getAllAccounts() {
        return allAccounts;
    }
}
