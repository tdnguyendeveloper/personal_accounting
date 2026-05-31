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
    public static final String SHOW_HELP_BUTTON_KEY = "showHelpButton";

    // Profile-specific keys
    public static final String CLOUD_ACCOUNT_EMAIL = "cloudAccountEmail";
    public static final String LAST_CLOUD_ACCOUNT_EMAIL = "lastCloudAccountEmail";
    public static final String LOCAL_STORAGE_URI = "localStorageUri";
    public static final String PREFERRED_STORAGE_STRATEGY = "preferredStorageStrategy";
    public static final String PROFILE_ICON_KEY = "profile_icon";
    public static final String PROFILE_DESC_KEY = "profile_description";

    // Profile Creation Strategy
    public static final String PROFILE_CREATION_STRATEGY = "profileCreationStrategy";
    public static final String SOURCE_PROFILE_FOR_COPY = "sourceProfileForCopy";
    public static final String SELECTION_FLAGS = "selectionFlags";

    public static final String STRATEGY_EMPTY = "empty";
    public static final String STRATEGY_DEFAULT = "default";
    public static final String STRATEGY_COPY_ALL = "copy_all";
    public static final String STRATEGY_SELECTIVE_COPY = "selective_copy";
    public static final String STRATEGY_SELECTIVE_DEFAULT = "selective_default";

    public static final String FLAG_LEDGERS = "ledgers";
    public static final String FLAG_CATEGORIES = "categories";
    public static final String FLAG_CURRENCY_RATES = "currency_rates";

    public static final String STRATEGY_LOCAL = "local";
    public static final String STRATEGY_CLOUD = "cloud";

    public static final String DEFAULT_CATEGORY_COLOR = "#006b47";
    public static final String DEFAULT_PROFILE_NAME = "Example";

    public static String getProfilePrefsName(String profileName) {
        return PREFS_NAME_PREFIX + profileName;
    }

    public static android.content.SharedPreferences getProfilePrefs(android.content.Context context, String profileName) {
        return context.getSharedPreferences(getProfilePrefsName(profileName), android.content.Context.MODE_PRIVATE);
    }

    public static String getCurrentProfileName(android.content.Context context) {
        android.content.SharedPreferences globalPrefs = context.getSharedPreferences(GLOBAL_PREFS, android.content.Context.MODE_PRIVATE);
        return globalPrefs.getString(CURRENT_PROFILE_KEY, DEFAULT_PROFILE_NAME);
    }

    public static String getDatabaseName(android.content.Context context) {
        return "PersonalAccounting_" + getCurrentProfileName(context);
    }
}
