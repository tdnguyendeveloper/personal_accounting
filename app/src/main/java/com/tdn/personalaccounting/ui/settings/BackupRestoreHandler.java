package com.tdn.personalaccounting.ui.settings;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import com.tdn.personalaccounting.util.backuprestore.BackupRestoreManager;

public class BackupRestoreHandler implements BackupRestoreManager.OnBackupRestoreListener {

    private final Context mContext;
    private final BackupRestoreCallback mCallback;

    public interface BackupRestoreCallback {
        void onConfigCloudRequested();

        void onRecoverableAuthRequested(android.content.Intent intent);
    }

    public BackupRestoreHandler(Context context, BackupRestoreCallback callback) {
        mContext = context;
        mCallback = callback;
    }

    @Override
    public void onProgress(String message) {
        showToast(message, Toast.LENGTH_SHORT);
    }

    @Override
    public void onComplete(boolean success, String message) {
        showToast(message, Toast.LENGTH_LONG);
    }

    @Override
    public void onNeedsRestart() {
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (mContext instanceof Activity) {
                ((Activity) mContext).finishAffinity();
                System.exit(0);
            }
        }, 2000);
    }

    @Override
    public void onConfigCloudRequested() {
        if (mCallback != null) mCallback.onConfigCloudRequested();
    }

    @Override
    public void onRecoverableAuthException(android.content.Intent intent) {
        if (mCallback != null) mCallback.onRecoverableAuthRequested(intent);
    }

    private void showToast(String message, int length) {
        if (mContext instanceof Activity) {
            ((Activity) mContext).runOnUiThread(() -> Toast.makeText(mContext, message, length).show());
        }
    }
}
