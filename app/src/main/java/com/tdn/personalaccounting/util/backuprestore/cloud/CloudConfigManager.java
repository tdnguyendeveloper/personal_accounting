package com.tdn.personalaccounting.util.backuprestore.cloud;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import com.google.android.gms.common.AccountPicker;
import com.tdn.personalaccounting.util.Constants;

import java.util.Collections;

public class CloudConfigManager {
    
    public static String getAccountEmail(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(Constants.CLOUD_ACCOUNT_EMAIL, null);
    }

    public static String getLastUsedEmail(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(Constants.LAST_CLOUD_ACCOUNT_EMAIL, null);
    }

    public static void saveAccountEmail(Context context, String email) {
        SharedPreferences prefs = context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
             .putString(Constants.CLOUD_ACCOUNT_EMAIL, email)
             .putString(Constants.LAST_CLOUD_ACCOUNT_EMAIL, email)
             .apply();
    }

    public static void disconnect(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().remove(Constants.CLOUD_ACCOUNT_EMAIL).apply();
    }

    /**
     * Returns an intent to launch the system account picker.
     * This is the current standard for choosing an account for specific API access.
     * @param email Optional email to pre-select.
     */
    public static Intent getAccountPickerIntent(@Nullable String email) {
        AccountPicker.AccountChooserOptions.Builder builder = new AccountPicker.AccountChooserOptions.Builder()
                .setAllowableAccountsTypes(Collections.singletonList("com.google"))
                .setAlwaysShowAccountPicker(true);
        
        // AccountPicker doesn't have a direct setTitleOverride in all versions, 
        // so we stick to the standard builder.
        
        return AccountPicker.newChooseAccountIntent(builder.build());
    }
}
