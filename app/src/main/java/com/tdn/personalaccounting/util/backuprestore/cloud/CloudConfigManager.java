package com.tdn.personalaccounting.util.backuprestore.cloud;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import com.google.android.gms.common.AccountPicker;
import com.tdn.personalaccounting.util.Constants;

import java.util.Collections;

public class CloudConfigManager {

    private static SharedPreferences getPrefs(Context context) {
        String currentProfile = Constants.getCurrentProfileName(context);
        return Constants.getProfilePrefs(context, currentProfile);
    }

    public static String getAccountEmail(Context context) {
        return getPrefs(context).getString(Constants.CLOUD_ACCOUNT_EMAIL, null);
    }

    public static String getLastUsedEmail(Context context) {
        return getPrefs(context).getString(Constants.LAST_CLOUD_ACCOUNT_EMAIL, null);
    }

    public static void saveAccountEmail(Context context, String email) {
        getPrefs(context).edit().putString(Constants.CLOUD_ACCOUNT_EMAIL, email).putString(Constants.LAST_CLOUD_ACCOUNT_EMAIL, email).apply();
    }

    public static void disconnect(Context context) {
        getPrefs(context).edit().remove(Constants.CLOUD_ACCOUNT_EMAIL).apply();
    }

    /**
     * Returns an intent to launch the system account picker.
     * This is the current standard for choosing an account for specific API access.
     *
     * @param email Optional email to pre-select.
     */
    public static Intent getAccountPickerIntent(@Nullable String email) {
        AccountPicker.AccountChooserOptions.Builder builder = new AccountPicker.AccountChooserOptions.Builder().setAllowableAccountsTypes(Collections.singletonList("com.google")).setAlwaysShowAccountPicker(true);

        return AccountPicker.newChooseAccountIntent(builder.build());
    }
}
