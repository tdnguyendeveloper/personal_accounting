package com.tdn.personalaccounting.ui.settings;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.storage.StorageManager;
import android.os.storage.StorageVolume;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AlertDialog;
import androidx.documentfile.provider.DocumentFile;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.util.Constants;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Helper class to manage directory picking using an app-overlay modal.
 * Adheres to "Editorial Ledger" design system.
 */
public class DirectoryPickerHelper {

    public interface OnDirectorySelectedListener {
        void onDirectorySelected(Uri uri);
    }

    public static void showDirectoryPicker(Context context, OnDirectorySelectedListener listener, ActivityResultLauncher<Intent> externalFolderLauncher) {
        File internalDir = context.getFilesDir();
        SharedPreferences prefs = context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        String localUriStr = prefs.getString(Constants.LOCAL_STORAGE_URI, null);

        final Object[] currentRoot = {internalDir};
        final Object[] currentPos = {internalDir};
        final String[] rootLabel = {context.getString(R.string.label_internal)};

        // Attempt to restore last used position
        if (localUriStr != null) {
            Uri uri = Uri.parse(localUriStr);
            if ("content".equals(uri.getScheme())) {
                DocumentFile doc = DocumentFile.fromTreeUri(context, uri);
                if (doc != null && doc.exists()) {
                    currentRoot[0] = doc;
                    currentPos[0] = doc;
                    rootLabel[0] = context.getString(R.string.label_external);
                }
            } else if ("file".equals(uri.getScheme())) {
                File f = new File(uri.getPath());
                if (f.exists()) {
                    StorageManager sm = (StorageManager) context.getSystemService(Context.STORAGE_SERVICE);
                    StorageVolume vol = sm.getStorageVolume(f);
                    if (vol != null) {
                        File[] externalDirs = context.getExternalFilesDirs(null);
                        for (File ed : externalDirs) {
                            if (ed != null && f.getAbsolutePath().startsWith(ed.getAbsolutePath())) {
                                currentRoot[0] = ed;
                                currentPos[0] = f;
                                rootLabel[0] = vol.getDescription(context);
                                break;
                            }
                        }
                    }
                }
            }
        }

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
        final DirectoryPickerAdapter adapter = new DirectoryPickerAdapter(new ArrayList<>(), null);
        recyclerView.setAdapter(adapter);

        final AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setView(pickerLayout)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        Runnable refreshList = () -> {
            List<FileItem> items = new ArrayList<>();
            String displayPath;
            boolean isInternal = (currentRoot[0] instanceof File) && ((File) currentRoot[0]).equals(internalDir);

            if (currentPos[0] instanceof File) {
                File f = (File) currentPos[0];
                String path = f.getAbsolutePath();
                File root = (File) currentRoot[0];
                String rootPath = root.getAbsolutePath();
                displayPath = path.equals(rootPath) ? "/" : path.substring(rootPath.length());
                
                File[] files = f.listFiles(File::isDirectory);
                if (files != null) {
                    for (File child : files) items.add(new FileItem(child));
                }
                backBtn.setEnabled(!f.equals(currentRoot[0]));
            } else {
                DocumentFile doc = (DocumentFile) currentPos[0];
                String rootUri = ((DocumentFile) currentRoot[0]).getUri().toString();
                String currentUri = doc.getUri().toString();
                displayPath = "/";
                if (currentUri.startsWith(rootUri) && currentUri.length() > rootUri.length()) {
                    displayPath = Uri.decode(currentUri.substring(rootUri.length()));
                }
                
                for (DocumentFile child : doc.listFiles()) {
                    if (child.isDirectory()) items.add(new FileItem(child));
                }
                backBtn.setEnabled(!doc.getUri().equals(((DocumentFile) currentRoot[0]).getUri()));
            }

            pathText.setText(String.format("%s: %s", rootLabel[0], displayPath));
            items.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
            adapter.setItems(items);
            backBtn.setAlpha(backBtn.isEnabled() ? 1.0f : 0.5f);

            internalBtn.setStrokeWidth(isInternal ? 4 : 1);
            externalBtn.setStrokeWidth(!isInternal ? 4 : 1);
        };

        adapter.setOnItemClickListener(item -> {
            currentPos[0] = item.isDocument ? item.documentFile : item.file;
            refreshList.run();
        });

        adapter.setOnItemLongClickListener(item -> {
            String[] options = {context.getString(R.string.action_rename), context.getString(R.string.action_delete)};
            new MaterialAlertDialogBuilder(context)
                    .setItems(options, (d, which) -> {
                        if (which == 0) showRenameDialog(context, item, refreshList);
                        else showDeleteConfirmDialog(context, item, refreshList);
                    }).show();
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
            rootLabel[0] = context.getString(R.string.label_internal);
            refreshList.run();
        });

        externalBtn.setOnClickListener(v -> {
            showExternalStoragePicker(context, currentRoot, currentPos, rootLabel, refreshList);
        });

        externalBtn.setOnLongClickListener(v -> {
            if (externalFolderLauncher != null) {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
                externalFolderLauncher.launch(intent);
            }
            return true;
        });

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
            if (listener != null) {
                listener.onDirectorySelected(uri);
            }
            dialog.dismiss();
        });

        refreshList.run();
        dialog.show();
    }

    private static void showExternalStoragePicker(Context context, Object[] currentRoot, Object[] currentPos, String[] rootLabel, Runnable refreshList) {
        StorageManager sm = (StorageManager) context.getSystemService(Context.STORAGE_SERVICE);
        File[] externalDirs = context.getExternalFilesDirs(null);
        List<File> validDirs = new ArrayList<>();
        List<String> names = new ArrayList<>();

        for (File dir : externalDirs) {
            if (dir == null) continue;
            StorageVolume volume = sm.getStorageVolume(dir);
            if (volume != null) {
                validDirs.add(dir);
                names.add(volume.getDescription(context));
            }
        }

        if (validDirs.isEmpty()) {
            Toast.makeText(context, "No app-specific external storage found", Toast.LENGTH_SHORT).show();
            return;
        }

        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.title_select_storage)
                .setItems(names.toArray(new String[0]), (d, which) -> {
                    File selectedDir = validDirs.get(which);
                    currentRoot[0] = selectedDir;
                    currentPos[0] = selectedDir;
                    rootLabel[0] = names.get(which);
                    refreshList.run();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private static void showRenameDialog(Context context, FileItem item, Runnable onDone) {
        EditText input = new EditText(context);
        input.setText(item.getName());
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.action_rename)
                .setView(input)
                .setPositiveButton(R.string.ok, (d, w) -> {
                    String newName = input.getText().toString().trim();
                    if (!newName.isEmpty() && !newName.equals(item.getName())) {
                        boolean success = item.isDocument ? item.documentFile.renameTo(newName) : item.file.renameTo(new File(item.file.getParentFile(), newName));
                        if (success) onDone.run();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private static void showDeleteConfirmDialog(Context context, FileItem item, Runnable onDone) {
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.action_delete)
                .setMessage(context.getString(R.string.msg_confirm_delete, item.getName()))
                .setPositiveButton(R.string.yes, (d, w) -> {
                    boolean success = item.isDocument ? item.documentFile.delete() : deleteRecursive(item.file);
                    if (success) onDone.run();
                    else Toast.makeText(context, R.string.msg_failed_delete, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }

    private static boolean deleteRecursive(File fileOrDirectory) {
        if (fileOrDirectory.isDirectory()) {
            File[] children = fileOrDirectory.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursive(child);
                }
            }
        }
        return fileOrDirectory.delete();
    }
}
