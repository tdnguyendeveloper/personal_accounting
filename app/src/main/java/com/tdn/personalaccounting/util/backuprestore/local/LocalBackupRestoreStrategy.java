package com.tdn.personalaccounting.util.backuprestore.local;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.activity.result.ActivityResultLauncher;
import androidx.documentfile.provider.DocumentFile;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.util.backuprestore.BackupRestoreManager;
import com.tdn.personalaccounting.util.Constants;
import com.tdn.personalaccounting.util.backuprestore.BackupRestoreStrategy;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LocalBackupRestoreStrategy implements BackupRestoreStrategy {
    private final ActivityResultLauncher<Intent> backupLauncher;
    private final ActivityResultLauncher<Intent> restoreLauncher;
    private final BackupRestoreManager manager;
    private final Context context;

    public LocalBackupRestoreStrategy(BackupRestoreManager manager,
                                      ActivityResultLauncher<Intent> backupLauncher,
                                      ActivityResultLauncher<Intent> restoreLauncher,
                                      BackupRestoreManager.OnBackupRestoreListener listener) {
        this.manager = manager;
        this.context = manager.getContext();
        this.backupLauncher = backupLauncher;
        this.restoreLauncher = restoreLauncher;
    }

    @Override
    public void backup() {
        SharedPreferences prefs = context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        String uriString = prefs.getString(Constants.LOCAL_STORAGE_URI, null);

        if (uriString != null) {
            Uri uri = Uri.parse(uriString);
            if ("file".equals(uri.getScheme())) {
                String path = uri.getPath();
                if (path != null) {
                    File pickedDir = new File(path);
                    if (pickedDir.exists() && pickedDir.canWrite()) {
                        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
                        String fileName = String.format(context.getString(R.string.backup_filename), timeStamp);
                        File backupFile = new File(pickedDir, fileName);
                        manager.handleLocalBackup(Uri.fromFile(backupFile));
                        return;
                    }
                }
            } else {
                try {
                    DocumentFile pickedDir = DocumentFile.fromTreeUri(context, uri);
                    if (pickedDir != null && pickedDir.canWrite()) {
                        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
                        String fileName = String.format(context.getString(R.string.backup_filename), timeStamp);
                        DocumentFile newFile = pickedDir.createFile("application/x-sqlite3", fileName);
                        if (newFile != null) {
                            manager.handleLocalBackup(newFile.getUri());
                            return;
                        }
                    }
                } catch (Exception ignored) {}
            }
        }

        File defaultDir = new File(context.getExternalFilesDir(null), "backups");
        if (!defaultDir.exists()) {
            boolean ignored = defaultDir.mkdirs();
        }
        
        if (defaultDir.exists() && defaultDir.canWrite()) {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String fileName = String.format(context.getString(R.string.backup_filename), timeStamp);
            File backupFile = new File(defaultDir, fileName);
            manager.handleLocalBackup(Uri.fromFile(backupFile));
        } else {
            manager.launchSystemFilePicker(true, backupLauncher, restoreLauncher);
        }
    }

    @Override
    public void restore() {
        SharedPreferences prefs = context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        String uriString = prefs.getString(Constants.LOCAL_STORAGE_URI, null);

        List<BackupInfo> allBackups = new ArrayList<>();

        if (uriString != null) {
            Uri uri = Uri.parse(uriString);
            if ("file".equals(uri.getScheme())) {
                String path = uri.getPath();
                if (path != null) {
                    File pickedDir = new File(path);
                    if (pickedDir.exists()) {
                        File[] files = pickedDir.listFiles();
                        if (files != null) {
                            for (File f : files) {
                                if (f.getName().contains("PersonalAccounting_Backup_")) {
                                    allBackups.add(new BackupInfo(Uri.fromFile(f), f.getName(), f.lastModified()));
                                }
                            }
                        }
                    }
                }
            } else {
                try {
                    DocumentFile pickedDir = DocumentFile.fromTreeUri(context, uri);
                    if (pickedDir != null && pickedDir.exists()) {
                        for (DocumentFile file : pickedDir.listFiles()) {
                            if (file.getName() != null && file.getName().contains("PersonalAccounting_Backup_")) {
                                allBackups.add(new BackupInfo(file.getUri(), file.getName(), 0));
                            }
                        }
                    }
                } catch (Exception ignored) {}
            }
        }

        File defaultDir = new File(context.getExternalFilesDir(null), "backups");
        if (defaultDir.exists()) {
            File[] files = defaultDir.listFiles();
            if (files != null) {
                for (File f : files) {
                    if (f.getName().contains("PersonalAccounting_Backup_")) {
                        allBackups.add(new BackupInfo(Uri.fromFile(f), f.getName(), f.lastModified()));
                    }
                }
            }
        }

        if (!allBackups.isEmpty()) {
            allBackups.sort((b1, b2) -> Long.compare(b2.timestamp, b1.timestamp));
            showBackupList(allBackups);
        } else {
            manager.launchSystemFilePicker(false, backupLauncher, restoreLauncher);
        }
    }

    private static class BackupInfo {
        final Uri uri;
        final String name;
        final long timestamp;
        BackupInfo(Uri uri, String name, long lastModified) { 
            this.uri = uri; 
            this.name = name; 
            this.timestamp = lastModified;
        }
    }

    private void showBackupList(List<BackupInfo> backups) {
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_restore_list, null);
        RecyclerView recyclerView = dialogView.findViewById(R.id.restore_recycler);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btn_restore_cancel);
        TextView titleText = dialogView.findViewById(R.id.restore_title);
        if (titleText != null) titleText.setText(R.string.restore_from);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(context));

        final androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        BackupAdapter adapter = new BackupAdapter(backups, backup -> {
            dialog.dismiss();
            manager.handleLocalRestore(backup.uri);
        });
        recyclerView.setAdapter(adapter);

        dialog.show();
    }

    private static class BackupAdapter extends RecyclerView.Adapter<BackupAdapter.ViewHolder> {
        private final List<BackupInfo> backups;
        private final OnItemClickListener listener;

        interface OnItemClickListener {
            void onItemClick(BackupInfo backup);
        }

        BackupAdapter(List<BackupInfo> backups, OnItemClickListener listener) {
            this.backups = backups;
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
            BackupInfo backup = backups.get(position);
            holder.nameText.setText(backup.name);
            if (backup.timestamp > 0) {
                SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
                holder.dateText.setText(sdf.format(new Date(backup.timestamp)));
                holder.dateText.setVisibility(View.VISIBLE);
            } else {
                holder.dateText.setVisibility(View.GONE);
            }
            holder.itemView.setOnClickListener(v -> listener.onItemClick(backup));
        }

        @Override
        public int getItemCount() {
            return backups.size();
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
