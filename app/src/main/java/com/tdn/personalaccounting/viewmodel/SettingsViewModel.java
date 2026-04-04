package com.tdn.personalaccounting.viewmodel;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.tdn.personalaccounting.util.Constants;
import com.tdn.personalaccounting.util.backuprestore.cloud.CloudConfigManager;

public class SettingsViewModel extends AndroidViewModel {

    private final SharedPreferences mPrefs;
    private final MutableLiveData<Boolean> mDarkMode = new MutableLiveData<>();
    private final MutableLiveData<String> mLanguage = new MutableLiveData<>();
    private final MutableLiveData<String> mStorageStrategy = new MutableLiveData<>();
    private final MutableLiveData<String> mCloudAccount = new MutableLiveData<>();
    private final MutableLiveData<String> mLocalUri = new MutableLiveData<>();

    public SettingsViewModel(@NonNull Application application) {
        super(application);
        mPrefs = application.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        loadSettings();
    }

    private void loadSettings() {
        mDarkMode.setValue(mPrefs.getBoolean(Constants.DARK_MODE_KEY, false));
        mLanguage.setValue(mPrefs.getString(Constants.LANGUAGE_KEY, "en"));
        mStorageStrategy.setValue(mPrefs.getString(Constants.PREFERRED_STORAGE_STRATEGY, Constants.STRATEGY_LOCAL));
        mCloudAccount.setValue(CloudConfigManager.getAccountEmail(getApplication()));
        mLocalUri.setValue(mPrefs.getString(Constants.LOCAL_STORAGE_URI, null));
    }

    public LiveData<Boolean> getDarkMode() {
        return mDarkMode;
    }

    public void setDarkMode(boolean enabled) {
        mPrefs.edit().putBoolean(Constants.DARK_MODE_KEY, enabled).apply();
        mDarkMode.setValue(enabled);
        AppCompatDelegate.setDefaultNightMode(enabled ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }

    public LiveData<String> getLanguage() {
        return mLanguage;
    }

    public void toggleLanguage() {
        String current = mLanguage.getValue();
        String next = "en".equals(current) ? "vi" : "en";
        mPrefs.edit().putString(Constants.LANGUAGE_KEY, next).apply();
        mLanguage.setValue(next);
    }

    public LiveData<String> getStorageStrategy() {
        return mStorageStrategy;
    }

    public void setStorageStrategy(String strategy) {
        mPrefs.edit().putString(Constants.PREFERRED_STORAGE_STRATEGY, strategy).apply();
        mStorageStrategy.setValue(strategy);
    }

    public LiveData<String> getCloudAccount() {
        return mCloudAccount;
    }

    public LiveData<String> getLocalUri() {
        return mLocalUri;
    }

    public void setLocalUri(String uri) {
        mPrefs.edit().putString(Constants.LOCAL_STORAGE_URI, uri).apply();
        mLocalUri.setValue(uri);
    }

    public void refresh() {
        loadSettings();
    }
}
