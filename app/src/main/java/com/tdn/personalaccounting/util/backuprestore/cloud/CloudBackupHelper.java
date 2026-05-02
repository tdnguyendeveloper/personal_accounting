package com.tdn.personalaccounting.util.backuprestore.cloud;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.repository.DatabaseClient;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class CloudBackupHelper {

    private static final String TAG = "CloudBackupHelper";

    public interface BackupCallback {
        void onComplete(boolean success, String message);
    }

    public static void backupDatabaseToUri(Context context, Uri uri, BackupCallback callback) {
        File dbFile = context.getDatabasePath(com.tdn.personalaccounting.util.Constants.getDatabaseName(context));
        if (!dbFile.exists()) {
            callback.onComplete(false, context.getString(R.string.msg_db_not_found));
            return;
        }
        try {
            checkpoint(context);

            try (FileInputStream fis = new FileInputStream(dbFile); OutputStream os = getOutputStream(context, uri)) {

                if (os == null) {
                    callback.onComplete(false, context.getString(R.string.msg_backup_failed, "Could not open output stream"));
                    return;
                }

                copyStream(fis, os);
                callback.onComplete(true, context.getString(R.string.msg_backup_completed));
            }
        } catch (IOException e) {
            Log.e(TAG, "Backup to URI failed", e);
            callback.onComplete(false, context.getString(R.string.msg_backup_failed, e.getMessage()));
        }
    }

    public static void restoreDatabaseFromUri(Context context, Uri uri, BackupCallback callback) {
        File dbFile = context.getDatabasePath(com.tdn.personalaccounting.util.Constants.getDatabaseName(context));

        try (InputStream is = getInputStream(context, uri)) {
            if (is == null) {
                callback.onComplete(false, context.getString(R.string.msg_restore_file_not_open));
                return;
            }

            DatabaseClient.getInstance(context).getAppDatabase().close();

            deleteAncillaryFiles(context);

            try (FileOutputStream fos = new FileOutputStream(dbFile)) {
                copyStream(is, fos);
            }

            callback.onComplete(true, context.getString(R.string.msg_restore_success));
        } catch (IOException e) {
            Log.e(TAG, "Restore from URI failed", e);
            callback.onComplete(false, context.getString(R.string.msg_restore_failed, e.getMessage()));
        }
    }

    private static OutputStream getOutputStream(Context context, Uri uri) throws IOException {
        if ("file".equals(uri.getScheme())) {
            File file = new File(uri.getPath());
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            return new FileOutputStream(file);
        } else {
            return context.getContentResolver().openOutputStream(uri);
        }
    }

    private static InputStream getInputStream(Context context, Uri uri) throws IOException {
        if ("file".equals(uri.getScheme())) {
            return new FileInputStream(new File(uri.getPath()));
        } else {
            return context.getContentResolver().openInputStream(uri);
        }
    }

    public static void restoreDatabase(Context context, File sourceFile, BackupCallback callback) {
        if (sourceFile == null || !sourceFile.exists()) {
            callback.onComplete(false, context.getString(R.string.msg_restore_file_not_found));
            return;
        }

        File dbFile = context.getDatabasePath(com.tdn.personalaccounting.util.Constants.getDatabaseName(context));

        try {
            DatabaseClient.getInstance(context).getAppDatabase().close();

            deleteAncillaryFiles(context);

            try (FileInputStream fis = new FileInputStream(sourceFile); FileOutputStream fos = new FileOutputStream(dbFile)) {
                copyStream(fis, fos);
            }

            callback.onComplete(true, context.getString(R.string.msg_restore_success));
        } catch (IOException e) {
            Log.e(TAG, "Restore failed", e);
            callback.onComplete(false, context.getString(R.string.msg_restore_failed, e.getMessage()));
        }
    }

    public static void checkpoint(Context context) {
        try {
            DatabaseClient.getInstance(context).getAppDatabase().getOpenHelper().getWritableDatabase().query("PRAGMA wal_checkpoint(FULL)").close();
        } catch (Exception e) {
            Log.e(TAG, "WAL Checkpoint failed", e);
        }
    }

    private static void deleteAncillaryFiles(Context context) {
        File shm = new File(context.getDatabasePath(com.tdn.personalaccounting.util.Constants.getDatabaseName(context)).getPath() + "-shm");
        File wal = new File(context.getDatabasePath(com.tdn.personalaccounting.util.Constants.getDatabaseName(context)).getPath() + "-wal");
        if (shm.exists()) shm.delete();
        if (wal.exists()) wal.delete();
    }

    private static void copyStream(InputStream is, OutputStream os) throws IOException {
        byte[] buffer = new byte[1024];
        int length;
        while ((length = is.read(buffer)) > 0) {
            os.write(buffer, 0, length);
        }
    }
}
