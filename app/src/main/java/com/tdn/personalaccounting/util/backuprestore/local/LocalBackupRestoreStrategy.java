package com.tdn.personalaccounting.util.backuprestore.local;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.documentfile.provider.DocumentFile;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.util.Constants;
import com.tdn.personalaccounting.util.backuprestore.BackupRestoreManager;
import com.tdn.personalaccounting.util.backuprestore.BackupRestoreStrategy;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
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
                } catch (Exception ignored) {
                }
            }
        }

        File defaultDir = new File(context.getFilesDir(), "backups");
        if (!defaultDir.exists()) {
            boolean ignored = defaultDir.mkdirs();
        }

        if (defaultDir.exists() && defaultDir.canWrite()) {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String fileName = String.format(context.getString(R.string.backup_filename), timeStamp);
            File backupFile = new File(defaultDir, fileName);
            manager.handleLocalBackup(Uri.fromFile(backupFile));
        } else {
            showDirectoryPicker(true);
        }
    }

    @Override
    public void restore() {
        SharedPreferences prefs = context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        String uriString = prefs.getString(Constants.LOCAL_STORAGE_URI, null);

        if (uriString == null) {
            showDirectoryPicker(false);
            return;
        }

        List<BackupInfo> allBackups = new ArrayList<>();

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
                            allBackups.add(new BackupInfo(file.getUri(), file.getName(), file.lastModified()));
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }

        File defaultDir = new File(context.getFilesDir(), "backups");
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
            showNoBackupsFoundDialog();
        }
    }

    private void showNoBackupsFoundDialog() {
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.no_backups_found_title)
                .setMessage(R.string.no_backups_found_message)
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    private void showDirectoryPicker(boolean isBackup) {
        File internalDir = context.getFilesDir();
        File externalDir = context.getExternalFilesDir(null);
        
        final Object[] currentRoot = {internalDir};
        final Object[] currentPos = {internalDir};
        
        View pickerLayout = LayoutInflater.from(context).inflate(R.layout.dialog_directory_picker, null);
        RecyclerView recyclerView = pickerLayout.findViewById(R.id.directory_recycler);
        TextView pathText = pickerLayout.findViewById(R.id.current_path_text);
        ImageButton backBtn = pickerLayout.findViewById(R.id.btn_back);
        MaterialButton newFolderBtn = pickerLayout.findViewById(R.id.btn_new_folder);
        MaterialButton internalBtn = pickerLayout.findViewById(R.id.btn_root_internal);
        MaterialButton externalBtn = pickerLayout.findViewById(R.id.btn_root_external);
        MaterialButton btnCancel = pickerLayout.findViewById(R.id.btn_picker_cancel);
        MaterialButton btnSelect = pickerLayout.findViewById(R.id.btn_picker_select);

        recyclerView.setLayoutManager(new LinearLayoutManager(context));
        final DirectoryAdapter adapter = new DirectoryAdapter(new ArrayList<>(), null);
        recyclerView.setAdapter(adapter);

        final androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setView(pickerLayout)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        Runnable refreshList = () -> {
            List<FileItem> items = new ArrayList<>();
            if (currentPos[0] instanceof File) {
                File f = (File) currentPos[0];
                pathText.setText(context.getString(R.string.path_internal_prefix, f.getAbsolutePath()));
                File[] files = f.listFiles(File::isDirectory);
                if (files != null) {
                    for (File child : files) items.add(new FileItem(child));
                }
                backBtn.setEnabled(!f.equals(currentRoot[0]));
            } else {
                DocumentFile doc = (DocumentFile) currentPos[0];
                pathText.setText(context.getString(R.string.path_external_prefix, doc.getUri().getPath()));
                for (DocumentFile child : doc.listFiles()) {
                    if (child.isDirectory()) items.add(new FileItem(child));
                }
                backBtn.setEnabled(!doc.getUri().equals(((DocumentFile) currentRoot[0]).getUri()));
            }
            items.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
            adapter.setItems(items);
            
            internalBtn.setStrokeWidth(currentRoot[0] instanceof File ? 4 : 1);
            externalBtn.setStrokeWidth(currentRoot[0] instanceof DocumentFile ? 4 : 1);
        };

        adapter.setOnItemClickListener(item -> {
            currentPos[0] = item.isDocument ? item.documentFile : item.file;
            refreshList.run();
        });

        backBtn.setOnClickListener(v -> {
            if (currentPos[0] instanceof File) {
                File parent = ((File) currentPos[0]).getParentFile();
                if (parent != null) {
                    currentPos[0] = parent;
                    refreshList.run();
                }
            } else {
                DocumentFile parent = ((DocumentFile) currentPos[0]).getParentFile();
                if (parent != null) {
                    currentPos[0] = parent;
                    refreshList.run();
                }
            }
        });

        internalBtn.setOnClickListener(v -> {
            currentRoot[0] = internalDir;
            currentPos[0] = internalDir;
            refreshList.run();
        });

        if (externalDir != null) {
            externalBtn.setOnClickListener(v -> {
                SharedPreferences prefs = context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
                String savedUri = prefs.getString(Constants.LOCAL_STORAGE_URI, null);
                if (savedUri != null && savedUri.startsWith("content://")) {
                    DocumentFile doc = DocumentFile.fromTreeUri(context, Uri.parse(savedUri));
                    if (doc != null && doc.exists()) {
                        currentRoot[0] = doc;
                        currentPos[0] = doc;
                        refreshList.run();
                        return;
                    }
                }
                Toast.makeText(context, "Please configure External Storage in Settings", Toast.LENGTH_SHORT).show();
            });
        } else {
            externalBtn.setVisibility(View.GONE);
        }

        newFolderBtn.setOnClickListener(v -> {
            EditText input = new EditText(context);
            new MaterialAlertDialogBuilder(context)
                    .setTitle(R.string.title_new_folder)
                    .setView(input)
                    .setPositiveButton(R.string.action_create, (d, w) -> {
                        String name = input.getText().toString().trim();
                        if (!name.isEmpty()) {
                            boolean success;
                            if (currentPos[0] instanceof File) {
                                success = new File((File) currentPos[0], name).mkdir();
                            } else {
                                success = ((DocumentFile) currentPos[0]).createDirectory(name) != null;
                            }
                            if (success) refreshList.run();
                            else Toast.makeText(context, R.string.msg_failed_create_folder, Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnSelect.setOnClickListener(v -> {
            Uri uri = (currentPos[0] instanceof File) ? Uri.fromFile((File) currentPos[0]) : ((DocumentFile) currentPos[0]).getUri();
            SharedPreferences prefs = context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
            prefs.edit().putString(Constants.LOCAL_STORAGE_URI, uri.toString()).apply();
            dialog.dismiss();
            if (isBackup) backup();
            else restore();
        });

        refreshList.run();
        dialog.show();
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

    private static class FileItem {
        File file;
        DocumentFile documentFile;
        boolean isDocument;

        FileItem(File file) {
            this.file = file;
            this.isDocument = false;
        }

        FileItem(DocumentFile documentFile) {
            this.documentFile = documentFile;
            this.isDocument = true;
        }

        String getName() {
            return isDocument ? documentFile.getName() : file.getName();
        }

        boolean isDirectory() {
            return isDocument ? documentFile.isDirectory() : file.isDirectory();
        }
    }

    private static class DirectoryAdapter extends RecyclerView.Adapter<DirectoryAdapter.ViewHolder> {
        private List<FileItem> items;
        private OnItemClickListener listener;

        interface OnItemClickListener {
            void onItemClick(FileItem item);
        }

        DirectoryAdapter(List<FileItem> items, OnItemClickListener listener) {
            this.items = items;
            this.listener = listener;
        }

        void setItems(List<FileItem> items) {
            this.items = items;
            notifyDataSetChanged();
        }

        void setOnItemClickListener(OnItemClickListener listener) {
            this.listener = listener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_directory, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            FileItem item = items.get(position);
            holder.nameText.setText(item.getName());
            holder.itemView.setOnClickListener(v -> {
                if (listener != null) listener.onItemClick(item);
            });
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView nameText;
            ViewHolder(View itemView) {
                super(itemView);
                nameText = itemView.findViewById(R.id.directory_name);
            }
        }
    }
}
