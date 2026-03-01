package com.tdn.personalaccounting.util;

import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.api.client.googleapis.extensions.android.gms.auth.UserRecoverableAuthIOException;
import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.File;
import com.tdn.personalaccounting.R;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public class GoogleDriveStorageStrategy implements StorageStrategy {
    private static final String TAG = "GoogleDriveStorage";
    private final Context context;
    private final String accountEmail;
    private final BackupRestoreManager.OnBackupRestoreListener listener;

    public GoogleDriveStorageStrategy(Context context, String accountEmail, BackupRestoreManager.OnBackupRestoreListener listener) {
        this.context = context;
        this.accountEmail = accountEmail;
        this.listener = listener;
    }

    @Override
    public void backup() {
        if (listener != null) listener.onProgress("Uploading to Google Drive...");
        
        CompletableFuture.runAsync(() -> {
            try {
                CloudBackupHelper.checkpoint(context);
                Drive driveService = GoogleDriveHelper.getDriveService(context, accountEmail);
                java.io.File dbFile = context.getDatabasePath("PersonalAccounting");
                
                String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
                String remoteName = String.format(context.getString(R.string.backup_filename), timeStamp);
                
                // We use 'root' instead of 'appDataFolder' so users can see their backups in Drive.
                GoogleDriveHelper.uploadFile(driveService, dbFile, remoteName, "root");
                
                if (context instanceof Activity) {
                    ((Activity) context).runOnUiThread(() -> {
                        if (listener != null) listener.onComplete(true, "Backup successful!");
                    });
                }
            } catch (IOException e) {
                handleDriveException(e);
            }
        });
    }

    @Override
    public void restore() {
        if (listener != null) listener.onProgress("Searching for backups...");

        CompletableFuture.runAsync(() -> {
            try {
                Drive driveService = GoogleDriveHelper.getDriveService(context, accountEmail);
                
                List<File> allFiles = new ArrayList<>();
                
                // Search 'root'
                List<File> rootFiles = GoogleDriveHelper.listBackups(driveService, "root");
                if (rootFiles != null) {
                    allFiles.addAll(rootFiles);
                }
                
                // Search 'appDataFolder' for backwards compatibility
                List<File> appDataFiles = GoogleDriveHelper.listBackups(driveService, "appDataFolder");
                if (appDataFiles != null) {
                    allFiles.addAll(appDataFiles);
                }
                
                // Sort by created time descending (newest first)
                allFiles.sort((f1, f2) -> {
                    if (f1.getCreatedTime() == null || f2.getCreatedTime() == null) return 0;
                    return f2.getCreatedTime().toString().compareTo(f1.getCreatedTime().toString());
                });

                if (context instanceof Activity) {
                    ((Activity) context).runOnUiThread(() -> {
                        if (allFiles.isEmpty()) {
                            if (listener != null) listener.onComplete(false, "No backups found in Google Drive.");
                        } else {
                            showCloudBackupList(allFiles);
                        }
                    });
                }
            } catch (IOException e) {
                handleDriveException(e);
            }
        });
    }

    private void handleDriveException(IOException e) {
        Log.e(TAG, "Drive access failed", e);
        if (context instanceof Activity) {
            ((Activity) context).runOnUiThread(() -> {
                if (e instanceof UserRecoverableAuthIOException) {
                    if (listener != null) listener.onRecoverableAuthException(((UserRecoverableAuthIOException) e).getIntent());
                } else if (e instanceof GoogleJsonResponseException) {
                    GoogleJsonResponseException gjre = (GoogleJsonResponseException) e;
                    String message = "Drive Error: " + (gjre.getDetails() != null ? gjre.getDetails().getMessage() : gjre.getMessage());
                    if (gjre.getStatusCode() == 403) {
                        showDeveloperFixDialog();
                    } else {
                        if (listener != null) listener.onComplete(false, message);
                    }
                } else {
                    if (listener != null) listener.onComplete(false, "Access failed: " + e.getMessage());
                }
            });
        }
    }

    private void showDeveloperFixDialog() {
        new MaterialAlertDialogBuilder(context)
                .setTitle("Google Drive Access Error")
                .setMessage("Access was denied (403). This usually means:\n\n" +
                        "1. The Google Drive API is not enabled for this project.\n" +
                        "2. The SHA-1 fingerprint of your app doesn't match the one in Google Cloud Console.\n" +
                        "3. You haven't added yourself as a test user in the OAuth consent screen.")
                .setPositiveButton("OK", null)
                .show();
    }

    private void showCloudBackupList(List<File> files) {
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_restore_list, null);
        RecyclerView recyclerView = dialogView.findViewById(R.id.restore_recycler);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btn_restore_cancel);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(context));

        final androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setView(dialogView)
                .setBackground(ContextCompat.getDrawable(context, android.R.color.transparent))
                .create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        BackupAdapter adapter = new BackupAdapter(files, cloudFile -> {
            dialog.dismiss();
            new MaterialAlertDialogBuilder(context)
                    .setTitle(R.string.confirm_restore_title)
                    .setMessage(R.string.confirm_restore_message)
                    .setPositiveButton(R.string.yes, (d, w) -> downloadAndRestoreFromCloud(cloudFile))
                    .setNegativeButton(R.string.no, null)
                    .show();
        });
        recyclerView.setAdapter(adapter);

        dialog.show();
    }

    private void downloadAndRestoreFromCloud(File cloudFile) {
        if (listener != null) listener.onProgress("Downloading...");
        CompletableFuture.runAsync(() -> {
            try {
                Drive driveService = GoogleDriveHelper.getDriveService(context, accountEmail);
                java.io.File tempFile = new java.io.File(context.getCacheDir(), "temp_restore.db");
                GoogleDriveHelper.downloadFile(driveService, cloudFile.getId(), tempFile);
                if (context instanceof Activity) {
                    ((Activity) context).runOnUiThread(() -> {
                        CloudBackupHelper.restoreDatabase(context, tempFile, (success, message) -> {
                            if (success) {
                                if (listener != null) {
                                    listener.onComplete(true, message);
                                    listener.onNeedsRestart();
                                }
                            } else {
                                if (listener != null) listener.onComplete(false, message);
                            }
                        });
                    });
                }
            } catch (IOException e) {
                handleDriveException(e);
            }
        });
    }

    private static class BackupAdapter extends RecyclerView.Adapter<BackupAdapter.ViewHolder> {
        private final List<File> files;
        private final OnItemClickListener listener;

        interface OnItemClickListener {
            void onItemClick(File file);
        }

        BackupAdapter(List<File> files, OnItemClickListener listener) {
            this.files = files;
            this.listener = listener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_backup, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            File file = files.get(position);
            holder.nameText.setText(file.getName());
            if (file.getCreatedTime() != null) {
                holder.dateText.setText(file.getCreatedTime().toString());
            } else {
                holder.dateText.setVisibility(View.GONE);
            }
            holder.itemView.setOnClickListener(v -> listener.onItemClick(file));
        }

        @Override
        public int getItemCount() {
            return files.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView nameText, dateText;
            ViewHolder(View itemView) {
                super(itemView);
                nameText = itemView.findViewById(R.id.backup_name);
                dateText = itemView.findViewById(R.id.backup_date);
            }
        }
    }
}
