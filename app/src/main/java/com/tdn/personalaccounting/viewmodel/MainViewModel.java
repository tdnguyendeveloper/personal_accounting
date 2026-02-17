package com.tdn.personalaccounting.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.tdn.personalaccounting.model.AccountWithTranslation;
import com.tdn.personalaccounting.repository.DatabaseClient;

import java.util.List;
import java.util.Locale;

/**
 * Simplified MainViewModel to handle global application data
 * like the master list of accounts.
 */
public class MainViewModel extends AndroidViewModel {

    private final LiveData<List<AccountWithTranslation>> allAccounts;

    public MainViewModel(@NonNull Application application) {
        super(application);
        allAccounts = DatabaseClient.getInstance(application).getAppDatabase().accountDao().getAllWithTranslation(getCurrentLocale());
    }

    private String getCurrentLocale() {
        return Locale.getDefault().getLanguage();
    }

    public LiveData<List<AccountWithTranslation>> getAllAccounts() {
        return allAccounts;
    }
}
