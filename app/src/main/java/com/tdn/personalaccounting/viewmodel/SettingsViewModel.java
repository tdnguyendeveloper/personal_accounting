package com.tdn.personalaccounting.viewmodel;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.tdn.personalaccounting.model.ReportingContext;
import com.tdn.personalaccounting.repository.AppDatabase;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.util.Constants;
import com.tdn.personalaccounting.util.data.DataHelper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class SettingsViewModel extends AndroidViewModel {

    private final SharedPreferences mGlobalPrefs;
    private SharedPreferences mProfilePrefs;

    private final MutableLiveData<Boolean> mDarkMode = new MutableLiveData<>();
    private final MutableLiveData<String> mLanguage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> mRequireLogin = new MutableLiveData<>();
    private final MutableLiveData<String> mDefaultCurrency = new MutableLiveData<>();
    private final MutableLiveData<String> mFunctionalCurrency = new MutableLiveData<>();
    private final MutableLiveData<BigDecimal> mReportingRate = new MutableLiveData<>(BigDecimal.ONE);
    private final MutableLiveData<Boolean> mShowHelpButton = new MutableLiveData<>(true);

    private final MutableLiveData<ReportingContext> mReportingContext = new MutableLiveData<>(new ReportingContext("USD", BigDecimal.ONE));

    private final MutableLiveData<String> mStorageStrategy = new MutableLiveData<>();
    private final MutableLiveData<String> mCloudAccount = new MutableLiveData<>();
    private final MutableLiveData<String> mLastCloudAccount = new MutableLiveData<>();
    private final MutableLiveData<String> mLocalUri = new MutableLiveData<>();
    private final MutableLiveData<String> mCurrentProfile = new MutableLiveData<>();
    private final MutableLiveData<List<String>> mProfiles = new MutableLiveData<>();

    private final MutableLiveData<String> mProfileIcon = new MutableLiveData<>();
    private final MutableLiveData<String> mProfileDescription = new MutableLiveData<>();
    private final MutableLiveData<List<com.tdn.personalaccounting.repository.entity.ExchangeRate>> mExchangeRates = new MutableLiveData<>();

    public SettingsViewModel(@NonNull Application application) {
        super(application);
        mGlobalPrefs = application.getSharedPreferences(Constants.GLOBAL_PREFS, Context.MODE_PRIVATE);
        loadSettings();
    }

    private void loadSettings() {
        mDarkMode.setValue(mGlobalPrefs.getBoolean(Constants.DARK_MODE_KEY, false));
        mLanguage.setValue(mGlobalPrefs.getString(Constants.LANGUAGE_KEY, "en"));
        mRequireLogin.setValue(mGlobalPrefs.getBoolean(Constants.REQUIRE_LOGIN_KEY, false));
        mShowHelpButton.setValue(mGlobalPrefs.getBoolean(Constants.SHOW_HELP_BUTTON_KEY, true));

        String defaultCurrency = mGlobalPrefs.getString(Constants.CURRENCY_KEY, "USD");
        mDefaultCurrency.setValue(defaultCurrency);

        // Functional currency is the internal base currency for all DB records
        String functionalCurrency = mGlobalPrefs.getString(Constants.FUNCTIONAL_CURRENCY_KEY, defaultCurrency);
        if (!mGlobalPrefs.contains(Constants.FUNCTIONAL_CURRENCY_KEY)) {
            mGlobalPrefs.edit().putString(Constants.FUNCTIONAL_CURRENCY_KEY, functionalCurrency).apply();
        }
        mFunctionalCurrency.setValue(functionalCurrency);

        String currentProfile = mGlobalPrefs.getString(Constants.CURRENT_PROFILE_KEY, Constants.DEFAULT_PROFILE_NAME);
        mCurrentProfile.setValue(currentProfile);

        mProfilePrefs = getApplication().getSharedPreferences(Constants.getProfilePrefsName(currentProfile), Context.MODE_PRIVATE);

        mStorageStrategy.setValue(mProfilePrefs.getString(Constants.PREFERRED_STORAGE_STRATEGY, Constants.STRATEGY_LOCAL));
        mCloudAccount.setValue(mProfilePrefs.getString(Constants.CLOUD_ACCOUNT_EMAIL, null));
        mLastCloudAccount.setValue(mProfilePrefs.getString(Constants.LAST_CLOUD_ACCOUNT_EMAIL, null));
        mLocalUri.setValue(mProfilePrefs.getString(Constants.LOCAL_STORAGE_URI, null));

        mProfileIcon.setValue(mProfilePrefs.getString(Constants.PROFILE_ICON_KEY, "ic_account_circle"));
        mProfileDescription.setValue(mProfilePrefs.getString(Constants.PROFILE_DESC_KEY,
                Constants.DEFAULT_PROFILE_NAME.equals(currentProfile) ? "Example Accounting Profile" : "New Accounting Profile"));

        loadExchangeRates();

        // Initialize Reporting Context
        mReportingContext.setValue(new ReportingContext(defaultCurrency, BigDecimal.ONE));
        updateReportingRate(defaultCurrency);

        Set<String> profilesSet = mGlobalPrefs.getStringSet(Constants.PROFILES_LIST_KEY, null);
        if (profilesSet == null) {
            profilesSet = new HashSet<>(Arrays.asList(Constants.DEFAULT_PROFILE_NAME));
            mGlobalPrefs.edit().putStringSet(Constants.PROFILES_LIST_KEY, profilesSet).apply();
        } else if (profilesSet.size() == 1 && profilesSet.contains("Default")) {
            // One-time migration from legacy "Default" to "Example"
            profilesSet = new HashSet<>(Arrays.asList(Constants.DEFAULT_PROFILE_NAME));
            mGlobalPrefs.edit().putStringSet(Constants.PROFILES_LIST_KEY, profilesSet)
                    .putString(Constants.CURRENT_PROFILE_KEY, Constants.DEFAULT_PROFILE_NAME)
                    .apply();
        }
        mProfiles.setValue(new ArrayList<>(profilesSet));
    }

    public LiveData<Boolean> getDarkMode() {
        return mDarkMode;
    }

    public void setDarkMode(boolean enabled) {
        mGlobalPrefs.edit().putBoolean(Constants.DARK_MODE_KEY, enabled).apply();
        mDarkMode.setValue(enabled);
        AppCompatDelegate.setDefaultNightMode(enabled ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }

    public LiveData<String> getLanguage() {
        return mLanguage;
    }

    public void toggleLanguage() {
        String current = mLanguage.getValue();
        String next = "en".equals(current) ? "vi" : "en";
        mGlobalPrefs.edit().putString(Constants.LANGUAGE_KEY, next).apply();
        mLanguage.setValue(next);
    }

    public LiveData<Boolean> getRequireLogin() {
        return mRequireLogin;
    }

    public void setRequireLogin(boolean required) {
        mGlobalPrefs.edit().putBoolean(Constants.REQUIRE_LOGIN_KEY, required).apply();
        mRequireLogin.setValue(required);
    }

    public LiveData<Boolean> getShowHelpButton() {
        return mShowHelpButton;
    }

    public void setShowHelpButton(boolean enabled) {
        mGlobalPrefs.edit().putBoolean(Constants.SHOW_HELP_BUTTON_KEY, enabled).apply();
        mShowHelpButton.setValue(enabled);
    }

    public LiveData<String> getDefaultCurrency() {
        return mDefaultCurrency;
    }

    public LiveData<String> getFunctionalCurrency() {
        return mFunctionalCurrency;
    }

    public LiveData<BigDecimal> getReportingRate() {
        return mReportingRate;
    }

    public LiveData<ReportingContext> getReportingContext() {
        return mReportingContext;
    }

    private void updateReportingRate() {
        updateReportingRate(mDefaultCurrency.getValue());
    }

    private void updateReportingRate(String displayOverride) {
        String display = displayOverride != null ? displayOverride : mDefaultCurrency.getValue();
        String functional = mFunctionalCurrency.getValue();

        if (display == null) display = "USD";
        if (functional == null) functional = "USD";

        if (display.equals(functional)) {
            mReportingRate.postValue(BigDecimal.ONE);
            mReportingContext.postValue(new ReportingContext(display, BigDecimal.ONE));
            return;
        }

        final String finalDisplay = display;
        CompletableFuture.runAsync(() -> {
            AppDatabase db = DatabaseClient.getInstance(getApplication()).getAppDatabase();
            com.tdn.personalaccounting.repository.entity.ExchangeRate rateEntity = db.exchangeRateDao().getByCurrency(finalDisplay);
            BigDecimal rate = (rateEntity != null) ? rateEntity.getRate() : BigDecimal.ONE;

            mReportingRate.postValue(rate);
            mReportingContext.postValue(new ReportingContext(finalDisplay, rate));
        });
    }

    public interface OnCurrencyChangeCallback {
        void onResult(boolean success);
    }

    public void changeDefaultCurrencyWithConversion(String newCurrency, OnCurrencyChangeCallback callback) {
        // PER USER REQUEST: Data in database should not be changed.
        // We only change the Display Currency preference.
        // ViewModels will handle dynamic conversion using stored Functional Currency.

        CompletableFuture.runAsync(() -> {
            AppDatabase db = DatabaseClient.getInstance(getApplication()).getAppDatabase();
            String functional = mFunctionalCurrency.getValue();
            if (functional == null) functional = "USD";

            BigDecimal rate = BigDecimal.ONE;
            if (!newCurrency.equals(functional)) {
                com.tdn.personalaccounting.repository.entity.ExchangeRate rateEntity = db.exchangeRateDao().getByCurrency(newCurrency);
                if (rateEntity == null && !newCurrency.equals("USD")) {
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> callback.onResult(false));
                    return;
                }
                if (rateEntity != null) {
                    rate = rateEntity.getRate();
                }
            }

            final BigDecimal finalRate = rate;

            // Just update display preference
            mGlobalPrefs.edit().putString(Constants.CURRENCY_KEY, newCurrency).apply();

            // Post everything together to ensure consistency on the main thread
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                mDefaultCurrency.setValue(newCurrency);
                mReportingRate.setValue(finalRate);
                mReportingContext.setValue(new ReportingContext(newCurrency, finalRate));
                callback.onResult(true);
            });

            // Sync rates relative to Functional Currency
            syncExchangeRates();
        });
    }

    public LiveData<String> getStorageStrategy() {
        return mStorageStrategy;
    }

    public void setStorageStrategy(String strategy) {
        mProfilePrefs.edit().putString(Constants.PREFERRED_STORAGE_STRATEGY, strategy).apply();
        mStorageStrategy.setValue(strategy);
    }

    public LiveData<String> getCloudAccount() {
        return mCloudAccount;
    }

    public LiveData<String> getLastCloudAccount() {
        return mLastCloudAccount;
    }

    public LiveData<String> getLocalUri() {
        return mLocalUri;
    }

    public void setLocalUri(String uri) {
        mProfilePrefs.edit().putString(Constants.LOCAL_STORAGE_URI, uri).apply();
        mLocalUri.setValue(uri);
        // Automatically switch to local strategy if URI is set
        setStorageStrategy(Constants.STRATEGY_LOCAL);
    }

    public void saveCloudAccount(String email) {
        mProfilePrefs.edit().putString(Constants.CLOUD_ACCOUNT_EMAIL, email).putString(Constants.LAST_CLOUD_ACCOUNT_EMAIL, email).apply();
        mCloudAccount.setValue(email);
        mLastCloudAccount.setValue(email);
        // Automatically switch to cloud strategy
        setStorageStrategy(Constants.STRATEGY_CLOUD);
    }

    public void disconnectCloudAccount() {
        mProfilePrefs.edit().remove(Constants.CLOUD_ACCOUNT_EMAIL).apply();
        mCloudAccount.setValue(null);
        // If we were on cloud, switch back to local
        if (Constants.STRATEGY_CLOUD.equals(mStorageStrategy.getValue())) {
            setStorageStrategy(Constants.STRATEGY_LOCAL);
        }
    }

    public LiveData<String> getCurrentProfile() {
        return mCurrentProfile;
    }

    public LiveData<List<String>> getProfiles() {
        return mProfiles;
    }

    public LiveData<String> getProfileIcon() {
        return mProfileIcon;
    }

    public LiveData<String> getProfileDescription() {
        return mProfileDescription;
    }

    public String getProfileIcon(String profileName) {
        SharedPreferences prefs = getApplication().getSharedPreferences(Constants.getProfilePrefsName(profileName), Context.MODE_PRIVATE);
        return prefs.getString(Constants.PROFILE_ICON_KEY, "ic_account_circle");
    }

    public String getProfileDescription(String profileName) {
        SharedPreferences prefs = getApplication().getSharedPreferences(Constants.getProfilePrefsName(profileName), Context.MODE_PRIVATE);
        return prefs.getString(Constants.PROFILE_DESC_KEY, "New Accounting Profile");
    }

    public void updateProfileInfo(String oldName, String name, String icon, String description) {
        if (!oldName.equals(name)) {
            Set<String> currentProfiles = mGlobalPrefs.getStringSet(Constants.PROFILES_LIST_KEY, new HashSet<>(Arrays.asList(Constants.DEFAULT_PROFILE_NAME)));
            Set<String> newProfilesSet = new HashSet<>(currentProfiles);
            newProfilesSet.remove(oldName);
            newProfilesSet.add(name);
            mGlobalPrefs.edit().putStringSet(Constants.PROFILES_LIST_KEY, newProfilesSet).apply();

            SharedPreferences oldPrefs = getApplication().getSharedPreferences(Constants.getProfilePrefsName(oldName), Context.MODE_PRIVATE);
            SharedPreferences newPrefs = getApplication().getSharedPreferences(Constants.getProfilePrefsName(name), Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = newPrefs.edit();
            Map<String, ?> allEntries = oldPrefs.getAll();
            for (Map.Entry<String, ?> entry : allEntries.entrySet()) {
                Object value = entry.getValue();
                if (value instanceof String) editor.putString(entry.getKey(), (String) value);
                else if (value instanceof Boolean)
                    editor.putBoolean(entry.getKey(), (Boolean) value);
                else if (value instanceof Integer) editor.putInt(entry.getKey(), (Integer) value);
                else if (value instanceof Long) editor.putLong(entry.getKey(), (Long) value);
                else if (value instanceof Float) editor.putFloat(entry.getKey(), (Float) value);
            }
            editor.apply();

            if (oldName.equals(mCurrentProfile.getValue())) {
                mGlobalPrefs.edit().putString(Constants.CURRENT_PROFILE_KEY, name).apply();
                mCurrentProfile.setValue(name);
                mProfilePrefs = newPrefs;
            }
            mProfiles.setValue(new ArrayList<>(newProfilesSet));
        }

        SharedPreferences currentPrefs = getApplication().getSharedPreferences(Constants.getProfilePrefsName(name), Context.MODE_PRIVATE);
        currentPrefs.edit().putString(Constants.PROFILE_ICON_KEY, icon).putString(Constants.PROFILE_DESC_KEY, description).apply();

        if (name.equals(mCurrentProfile.getValue())) {
            mProfileIcon.setValue(icon);
            mProfileDescription.setValue(description);
        }
    }

    public void deleteProfile(String profileName) {
        if (profileName.equals(mCurrentProfile.getValue())) return;

        Set<String> currentProfiles = mGlobalPrefs.getStringSet(Constants.PROFILES_LIST_KEY, new HashSet<>(Arrays.asList(Constants.DEFAULT_PROFILE_NAME)));
        if (currentProfiles.size() <= 1) return;

        Set<String> newProfilesSet = new HashSet<>(currentProfiles);
        newProfilesSet.remove(profileName);

        mGlobalPrefs.edit().putStringSet(Constants.PROFILES_LIST_KEY, newProfilesSet).apply();

        getApplication().getSharedPreferences(Constants.getProfilePrefsName(profileName), Context.MODE_PRIVATE).edit().clear().apply();

        String dbName = "PersonalAccounting_" + profileName;
        getApplication().deleteDatabase(dbName);

        mProfiles.setValue(new ArrayList<>(newProfilesSet));
    }

    public void switchProfile(String profileName) {
        DatabaseClient.getInstance(getApplication()).switchProfile(profileName);
        mGlobalPrefs.edit().putString(Constants.CURRENT_PROFILE_KEY, profileName).apply();
        loadSettings();
        DataHelper.initData(getApplication());
    }

    public boolean addProfile(String profileName, String description, String icon) {
        return addProfile(profileName, description, icon, Constants.STRATEGY_DEFAULT, null, null);
    }

    public boolean addProfile(String profileName, String description, String icon, String strategy, String sourceProfile, Set<String> flags) {
        if (profileName == null || profileName.trim().isEmpty()) return false;

        Set<String> currentProfiles = mGlobalPrefs.getStringSet(Constants.PROFILES_LIST_KEY, new HashSet<>(Arrays.asList(Constants.DEFAULT_PROFILE_NAME)));
        Set<String> newProfilesSet = new HashSet<>(currentProfiles);

        if (newProfilesSet.contains(profileName)) return false;

        newProfilesSet.add(profileName);
        mGlobalPrefs.edit().putStringSet(Constants.PROFILES_LIST_KEY, newProfilesSet).apply();

        SharedPreferences newProfilePrefs = getApplication().getSharedPreferences(Constants.getProfilePrefsName(profileName), Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = newProfilePrefs.edit();
        editor.putString(Constants.PROFILE_DESC_KEY, description != null && !description.isEmpty() ? description : "New Accounting Profile");
        editor.putString(Constants.PROFILE_ICON_KEY, icon != null ? icon : "ic_account_circle");

        editor.putString(Constants.PROFILE_CREATION_STRATEGY, strategy);
        if (sourceProfile != null) {
            editor.putString(Constants.SOURCE_PROFILE_FOR_COPY, sourceProfile);
        }
        if (flags != null) {
            editor.putStringSet(Constants.SELECTION_FLAGS, flags);
        }
        editor.apply();

        mProfiles.setValue(new ArrayList<>(newProfilesSet));
        return true;
    }

    public LiveData<List<com.tdn.personalaccounting.repository.entity.ExchangeRate>> getExchangeRates() {
        return mExchangeRates;
    }

    private void loadExchangeRates() {
        AppDatabase db = DatabaseClient.getInstance(getApplication()).getAppDatabase();
        if (db != null) {
            db.exchangeRateDao().getAll().observeForever(mExchangeRates::postValue);
        }
    }

    public void syncExchangeRates() {
        String baseCurrency = mFunctionalCurrency.getValue();
        if (baseCurrency == null) baseCurrency = "USD";

        final String finalBase = baseCurrency;
        CompletableFuture.runAsync(() -> {
            try {
                java.net.URL url = new java.net.URL("https://open.er-api.com/v6/latest/" + finalBase);
                java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                if (conn.getResponseCode() == 200) {
                    java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) response.append(line);
                    reader.close();

                    org.json.JSONObject json = new org.json.JSONObject(response.toString());
                    org.json.JSONObject rates = json.getJSONObject("rates");

                    List<com.tdn.personalaccounting.repository.entity.ExchangeRate> rateList = new ArrayList<>();
                    java.util.Iterator<String> keys = rates.keys();
                    long now = System.currentTimeMillis();

                    List<String> supported = Arrays.asList("USD", "VND", "EUR", "JPY", "GBP", "CAD", "AUD", "SGD", "CHF", "CNY");

                    while (keys.hasNext()) {
                        String currencyCode = keys.next();
                        if (supported.contains(currencyCode)) {
                            BigDecimal rate = new BigDecimal(rates.getString(currencyCode));
                            rateList.add(new com.tdn.personalaccounting.repository.entity.ExchangeRate(currencyCode, rate, now));
                        }
                    }

                    AppDatabase db = DatabaseClient.getInstance(getApplication()).getAppDatabase();
                    List<com.tdn.personalaccounting.repository.entity.ExchangeRate> existing = db.exchangeRateDao().getAllSync();
                    Set<String> manualCurrencies = new HashSet<>();
                    for (com.tdn.personalaccounting.repository.entity.ExchangeRate r : existing) {
                        if (r.isManual()) manualCurrencies.add(r.getCurrencyCode());
                    }

                    List<com.tdn.personalaccounting.repository.entity.ExchangeRate> toInsert = new ArrayList<>();
                    for (com.tdn.personalaccounting.repository.entity.ExchangeRate r : rateList) {
                        if (!manualCurrencies.contains(r.getCurrencyCode())) {
                            toInsert.add(r);
                        }
                    }

                    db.exchangeRateDao().insertAll(toInsert);
                    updateReportingRate();
                }
            } catch (Exception e) {
                // In production, use more robust logging
            }
        });
    }

    public void syncIndividualExchangeRate(String currencyCode) {
        syncIndividualExchangeRate(currencyCode, false);
    }

    private void syncIndividualExchangeRate(String currencyCode, boolean isManual) {
        String baseCurrency = mFunctionalCurrency.getValue();
        if (baseCurrency == null) baseCurrency = "USD";

        final String finalBase = baseCurrency;
        CompletableFuture.runAsync(() -> {
            try {
                java.net.URL url = new java.net.URL("https://open.er-api.com/v6/latest/" + finalBase);
                java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                if (conn.getResponseCode() == 200) {
                    java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) response.append(line);
                    reader.close();

                    org.json.JSONObject json = new org.json.JSONObject(response.toString());
                    org.json.JSONObject rates = json.getJSONObject("rates");

                    if (rates.has(currencyCode)) {
                        BigDecimal rate = new BigDecimal(rates.getString(currencyCode));
                        AppDatabase db = DatabaseClient.getInstance(getApplication()).getAppDatabase();
                        db.exchangeRateDao().insert(new com.tdn.personalaccounting.repository.entity.ExchangeRate(currencyCode, rate, System.currentTimeMillis(), isManual));
                        updateReportingRate();
                    }
                }
            } catch (Exception e) {
                // Handle error
            }
        });
    }

    public void updateManualExchangeRate(String currencyCode, BigDecimal rate) {
        CompletableFuture.runAsync(() -> {
            AppDatabase db = DatabaseClient.getInstance(getApplication()).getAppDatabase();
            db.exchangeRateDao().insert(new com.tdn.personalaccounting.repository.entity.ExchangeRate(currencyCode, rate, System.currentTimeMillis(), true));
            updateReportingRate();
        });
    }

    public void refresh() {
        loadSettings();
    }
}
