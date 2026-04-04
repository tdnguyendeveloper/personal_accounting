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

        if (localUriStr != null) {
            Uri uri = Uri.parse(localUriStr);
            if ("content".equals(uri.getScheme())) {
                DocumentFile doc = DocumentFile.fromTreeUri(context, uri);
                if (doc != null && doc.exists()) {
                    currentRoot[0] = doc;
                    currentPos[0] = doc;
                }
            } else if ("file".equals(uri.getScheme())) {
                File f = new File(uri.getPath());
                if (f.exists() && f.getAbsolutePath().startsWith(internalDir.getAbsolutePath())) {
                    currentRoot[0] = internalDir;
                    currentPos[0] = f;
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
            if (currentPos[0] instanceof File) {
                File f = (File) currentPos[0];
                String path = f.getAbsolutePath();
                String internalPath = internalDir.getAbsolutePath();
                String displayPath = path.equals(internalPath) ? "/" : path.substring(internalPath.length());
                pathText.setText(context.getString(R.string.path_internal_prefix, displayPath));
                
                File[] files = f.listFiles();
                if (files != null) {
                    for (File child : files) items.add(new FileItem(child));
                }
                backBtn.setEnabled(!f.equals(currentRoot[0]));
            } else {
                DocumentFile doc = (DocumentFile) currentPos[0];
                String rootUri = ((DocumentFile) currentRoot[0]).getUri().toString();
                String currentUri = doc.getUri().toString();
                String displayPath = "/";
                if (currentUri.startsWith(rootUri) && currentUri.length() > rootUri.length()) {
                    displayPath = Uri.decode(currentUri.substring(rootUri.length()));
                }
                pathText.setText(context.getString(R.string.path_external_prefix, displayPath));
                
                for (DocumentFile child : doc.listFiles()) {
                    items.add(new FileItem(child));
                }
                backBtn.setEnabled(!doc.getUri().equals(((DocumentFile) currentRoot[0]).getUri()));
            }
            items.sort((a, b) -> {
                if (a.isDirectory() != b.isDirectory()) return a.isDirectory() ? -1 : 1;
                return a.getName().compareToIgnoreCase(b.getName());
            });
            adapter.setItems(items);
            backBtn.setAlpha(backBtn.isEnabled() ? 1.0f : 0.5f);

            boolean isInternal = false;
            if (currentRoot[0] instanceof File) {
                isInternal = ((File) currentRoot[0]).equals(internalDir);
            }
            internalBtn.setStrokeWidth(isInternal ? 4 : 1);
            externalBtn.setStrokeWidth(!isInternal ? 4 : 1);
        };

        adapter.setOnItemClickListener(item -> {
            if (item.isDirectory()) {
                currentPos[0] = item.isDocument ? item.documentFile : item.file;
                refreshList.run();
            }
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
            refreshList.run();
        });

        externalBtn.setOnClickListener(v -> {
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
            showExternalStoragePicker(context, currentRoot, currentPos, refreshList, externalFolderLauncher);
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

    private static void showExternalStoragePicker(Context context, Object[] currentRoot, Object[] currentPos, Runnable refreshList, ActivityResultLauncher<Intent> externalFolderLauncher) {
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
            Toast.makeText(context, "No external storage found", Toast.LENGTH_SHORT).show();
            return;
        }

        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.title_select_storage)
                .setItems(names.toArray(new String[0]), (d, which) -> {
                    File selectedDir = validDirs.get(which);
                    currentRoot[0] = selectedDir;
                    currentPos[0] = selectedDir;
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
                        if (item.isDocument) {
                            if (item.documentFile.renameTo(newName)) onDone.run();
                        } else {
                            if (item.file.renameTo(new File(item.file.getParentFile(), newName))) onDone.run();
                        }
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
                    boolean success;
                    if (item.isDocument) {
                        success = item.documentFile.delete();
                    } else {
                        success = deleteRecursive(item.file);
                    }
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
