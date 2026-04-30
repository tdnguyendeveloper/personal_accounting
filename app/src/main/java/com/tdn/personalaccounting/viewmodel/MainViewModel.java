package com.tdn.personalaccounting.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;

import com.tdn.personalaccounting.model.LedgerWithTranslation;
import com.tdn.personalaccounting.repository.AppDatabase;
import com.tdn.personalaccounting.repository.DatabaseClient;

import java.util.List;
import java.util.Locale;

/**
 * Simplified MainViewModel to handle global application data
 * like the master list of ledgers.
 */
public class MainViewModel extends AndroidViewModel {

    private final LiveData<List<LedgerWithTranslation>> allLedgers;

    public MainViewModel(@NonNull Application application) {
        super(application);
        LiveData<AppDatabase> dbObservable = DatabaseClient.getInstance(application).getDbObservable();
        allLedgers = Transformations.switchMap(dbObservable, db -> 
            db.ledgerDao().getAllWithTranslation(getCurrentLocale())
        );
    }

    private String getCurrentLocale() {
        return Locale.getDefault().getLanguage();
    }

    public LiveData<List<LedgerWithTranslation>> getAllLedgers() {
        return allLedgers;
    }
}
