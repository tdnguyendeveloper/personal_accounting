package com.tdn.personalaccounting.util;

public class Constants {
    public static final String GLOBAL_PREFS = "PersonalAccountingGlobalPrefs";
    public static final String PREFS_NAME_PREFIX = "PersonalAccountingPrefs_";
    
    // Global keys
    public static final String CURRENT_PROFILE_KEY = "current_profile";
    public static final String PROFILES_LIST_KEY = "profiles_list";
    public static final String DARK_MODE_KEY = "darkMode";
    public static final String LANGUAGE_KEY = "language";
    public static final String CURRENCY_KEY = "defaultCurrency";
    public static final String FUNCTIONAL_CURRENCY_KEY = "functionalCurrency";
    public static final String REQUIRE_LOGIN_KEY = "requireLogin";
    public static final String DB_PASSPHRASE_KEY = "dbPassphrase";

    // Profile-specific keys
    public static final String CLOUD_ACCOUNT_EMAIL = "cloudAccountEmail";
    public static final String LAST_CLOUD_ACCOUNT_EMAIL = "lastCloudAccountEmail";
    public static final String LOCAL_STORAGE_URI = "localStorageUri";
    public static final String PREFERRED_STORAGE_STRATEGY = "preferredStorageStrategy";
    public static final String PROFILE_ICON_KEY = "profile_icon";
    public static final String PROFILE_DESC_KEY = "profile_description";

    public static final String STRATEGY_LOCAL = "local";
    public static final String STRATEGY_CLOUD = "cloud";

    /**
     * @deprecated Use GLOBAL_PREFS or getProfilePrefsName instead.
     */
    @Deprecated
    public static final String PREFS_NAME = GLOBAL_PREFS;

    public static String getProfilePrefsName(String profileName) {
        return PREFS_NAME_PREFIX + profileName;
    }
}
