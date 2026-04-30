package com.tdn.personalaccounting.repository;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.room.Room;

import com.tdn.personalaccounting.util.Constants;

public class DatabaseClient {

    private static DatabaseClient mInstance;
    private AppDatabase appDatabase;
    private final Context context;
    private final MutableLiveData<AppDatabase> dbObservable = new MutableLiveData<>();

    private DatabaseClient(Context context) {
        this.context = context.getApplicationContext();
        initializeDatabase();
    }

    private void initializeDatabase() {
        SharedPreferences prefs = context.getSharedPreferences(Constants.GLOBAL_PREFS, Context.MODE_PRIVATE);
        String profile = prefs.getString(Constants.CURRENT_PROFILE_KEY, "Default");
        String dbName = "PersonalAccounting_" + profile;
        
        if (appDatabase != null) {
            appDatabase.close();
        }

        appDatabase = Room.databaseBuilder(context, AppDatabase.class, dbName)
                .fallbackToDestructiveMigration()
                .build();
        dbObservable.postValue(appDatabase);
    }

    public static synchronized DatabaseClient getInstance(Context context) {
        if (mInstance == null) {
            mInstance = new DatabaseClient(context);
        }
        return mInstance;
    }

    public AppDatabase getAppDatabase() {
        return appDatabase;
    }

    public LiveData<AppDatabase> getDbObservable() {
        return dbObservable;
    }

    public void switchProfile(String profileName) {
        SharedPreferences prefs = context.getSharedPreferences(Constants.GLOBAL_PREFS, Context.MODE_PRIVATE);
        prefs.edit().putString(Constants.CURRENT_PROFILE_KEY, profileName).apply();
        initializeDatabase();
    }
}
