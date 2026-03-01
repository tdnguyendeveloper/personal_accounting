package com.tdn.personalaccounting.util.backuprestore;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;

import androidx.activity.result.ActivityResultLauncher;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.util.backuprestore.cloud.CloudBackupHelper;
import com.tdn.personalaccounting.util.backuprestore.cloud.CloudConfigManager;
import com.tdn.personalaccounting.util.Constants;
import com.tdn.personalaccounting.util.backuprestore.cloud.GoogleDriveBackupRestoreStrategy;
import com.tdn.personalaccounting.util.backuprestore.local.LocalBackupRestoreStrategy;

public class BackupRestoreManager {
    private static final String TAG = "BackupRestoreManager";

    public interface OnBackupRestoreListener {
        void onProgress(String message);
        void onComplete(boolean success, String message);
        void onNeedsRestart();
        void onConfigCloudRequested();
        void onRecoverableAuthException(Intent intent);
    }

    private final Context context;
    private final OnBackupRestoreListener listener;

    public BackupRestoreManager(Context context, OnBackupRestoreListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void processDataAction(boolean isBackup, ActivityResultLauncher<Intent> backupLauncher, ActivityResultLauncher<Intent> restoreLauncher) {
        SharedPreferences prefs = context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        String preferred = prefs.getString(Constants.PREFERRED_STORAGE_STRATEGY, null);
        
        if (preferred != null) {
            BackupRestoreStrategy strategy = getStrategy(preferred, backupLauncher, restoreLauncher);
            if (strategy != null) {
                if (isBackup) strategy.backup();
                else strategy.restore();
                return;
            }
        }

        // If no preference or strategy not available, show selection dialog once
        showStorageSelectionDialog(isBackup, backupLauncher, restoreLauncher);
    }

    private void showStorageSelectionDialog(boolean isBackup, ActivityResultLauncher<Intent> backupLauncher, ActivityResultLauncher<Intent> restoreLauncher) {
        String accountEmail = CloudConfigManager.getAccountEmail(context);
        SharedPreferences prefs = context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        
        String cloudLabel = context.getString(R.string.google_drive) + " " + 
                (accountEmail != null ? "(" + accountEmail + ")" : "(" + context.getString(R.string.cloud_not_configured) + ")");
        
        String[] options = {
                context.getString(R.string.local_storage),
                cloudLabel
        };

        new MaterialAlertDialogBuilder(context)
                .setTitle(isBackup ? R.string.backup_to : R.string.restore_from)
                .setItems(options, (dialog, which) -> {
                    String strategyKey = (which == 0) ? Constants.STRATEGY_LOCAL : Constants.STRATEGY_CLOUD;
                    
                    if (which == 1 && accountEmail == null) {
                        if (listener != null) listener.onConfigCloudRequested();
                        return;
                    }

                    // Save as preferred once selected
                    prefs.edit().putString(Constants.PREFERRED_STORAGE_STRATEGY, strategyKey).apply();
                    
                    BackupRestoreStrategy strategy = getStrategy(strategyKey, backupLauncher, restoreLauncher);
                    if (strategy != null) {
                        if (isBackup) strategy.backup();
                        else strategy.restore();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private BackupRestoreStrategy getStrategy(String key, ActivityResultLauncher<Intent> backupLauncher, ActivityResultLauncher<Intent> restoreLauncher) {
        if (Constants.STRATEGY_LOCAL.equals(key)) {
            return new LocalBackupRestoreStrategy(this, backupLauncher, restoreLauncher, listener);
        } else if (Constants.STRATEGY_CLOUD.equals(key)) {
            String email = CloudConfigManager.getAccountEmail(context);
            if (email != null) {
                return new GoogleDriveBackupRestoreStrategy(context, email, listener);
            }
        }
        return null;
    }

    public void launchSystemFilePicker(boolean isBackup, ActivityResultLauncher<Intent> backupLauncher, ActivityResultLauncher<Intent> restoreLauncher) {
        if (isBackup) {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.getDefault());
            String timeStamp = sdf.format(new java.util.Date());
            String fileName = String.format(context.getString(R.string.backup_filename), timeStamp);
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/x-sqlite3");
            intent.putExtra(Intent.EXTRA_TITLE, fileName);
            backupLauncher.launch(intent);
        } else {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            restoreLauncher.launch(intent);
        }
    }

    public void handleLocalBackup(Uri uri) {
        CloudBackupHelper.backupDatabaseToUri(context, uri, (success, message) -> {
            if (listener != null) listener.onComplete(success, message);
        });
    }

    public void handleLocalRestore(Uri uri) {
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.confirm_restore_title)
                .setMessage(R.string.confirm_restore_message)
                .setPositiveButton(R.string.yes, (dialog, which) -> {
                    CloudBackupHelper.restoreDatabaseFromUri(context, uri, (success, message) -> {
                        if (success) {
                            if (listener != null) {
                                listener.onComplete(true, message);
                                listener.onNeedsRestart();
                            }
                        } else {
                            if (listener != null) listener.onComplete(false, message);
                        }
                    });
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }

    public Context getContext() {
        return context;
    }
}
