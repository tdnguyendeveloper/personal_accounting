package com.tdn.personalaccounting.ui.settings;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.tdn.personalaccounting.ManageAccountsActivity;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.util.BackupRestoreManager;
import com.tdn.personalaccounting.util.CloudConfigManager;
import com.tdn.personalaccounting.util.Constants;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class SettingsFragment extends Fragment implements BackupRestoreManager.OnBackupRestoreListener {

    private ActivityResultLauncher<Intent> backupLauncher;
    private ActivityResultLauncher<Intent> restoreLauncher;
    private ActivityResultLauncher<Intent> authLauncher;
    private ActivityResultLauncher<Intent> localDirLauncher;
    private ActivityResultLauncher<Intent> googleAccountPickerLauncher;
    
    private TextView cloudStatusText;
    private MaterialButton configureStorageButton;
    private BackupRestoreManager backupRestoreManager;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        backupRestoreManager = new BackupRestoreManager(requireContext(), this);
        setupActivityLaunchers();
        
        // Ensure a strategy is set
        SharedPreferences prefs = requireContext().getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        if (prefs.getString(Constants.PREFERRED_STORAGE_STRATEGY, null) == null) {
            prefs.edit().putString(Constants.PREFERRED_STORAGE_STRATEGY, Constants.STRATEGY_LOCAL).apply();
        }
    }

    private void setupActivityLaunchers() {
        backupLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        backupRestoreManager.handleLocalBackup(result.getData().getData());
                    }
                });

        restoreLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        backupRestoreManager.handleLocalRestore(result.getData().getData());
                    }
                });

        authLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Toast.makeText(requireContext(), "Authorization granted. Please try again.", Toast.LENGTH_SHORT).show();
                    }
                });

        localDirLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        if (uri != null) {
                            requireContext().getContentResolver().takePersistableUriPermission(uri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                            SharedPreferences prefs = requireContext().getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
                            prefs.edit().putString(Constants.LOCAL_STORAGE_URI, uri.toString()).apply();
                            updateStorageStatus();
                            Toast.makeText(requireContext(), "Local storage location updated!", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

        googleAccountPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        String email = result.getData().getStringExtra(android.accounts.AccountManager.KEY_ACCOUNT_NAME);
                        if (email != null) {
                            handleAccountSelected(email);
                        }
                    }
                });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_settings, container, false);

        SwitchMaterial darkModeSwitch = root.findViewById(R.id.dark_mode_switch);
        RadioGroup languageRadioGroup = root.findViewById(R.id.language_radio_group);
        MaterialButton backupButton = root.findViewById(R.id.backup_button);
        MaterialButton restoreButton = root.findViewById(R.id.restore_button);
        configureStorageButton = root.findViewById(R.id.configure_storage_button);
        cloudStatusText = root.findViewById(R.id.cloud_status_text);
        MaterialButton manageAccountsButton = root.findViewById(R.id.manage_accounts_button);

        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        
        // Dark Mode Logic
        boolean isDarkMode = sharedPreferences.getBoolean(Constants.DARK_MODE_KEY, false);
        darkModeSwitch.setChecked(isDarkMode);
        darkModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sharedPreferences.edit().putBoolean(Constants.DARK_MODE_KEY, isChecked).apply();
            AppCompatDelegate.setDefaultNightMode(isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });

        // Language Logic
        String currentLanguage = sharedPreferences.getString(Constants.LANGUAGE_KEY, "en");
        languageRadioGroup.check("vi".equals(currentLanguage) ? R.id.radio_vietnamese : R.id.radio_english);
        languageRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            String newLanguage = (checkedId == R.id.radio_vietnamese) ? "vi" : "en";
            if (!newLanguage.equals(sharedPreferences.getString(Constants.LANGUAGE_KEY, "en"))) {
                sharedPreferences.edit().putString(Constants.LANGUAGE_KEY, newLanguage).apply();
                requireActivity().recreate();
            }
        });

        // Data Management
        updateStorageStatus();
        configureStorageButton.setOnClickListener(v -> showConfigureStorageDialog());
        
        backupButton.setOnClickListener(v -> backupRestoreManager.processDataAction(true, backupLauncher, restoreLauncher));
        restoreButton.setOnClickListener(v -> backupRestoreManager.processDataAction(false, backupLauncher, restoreLauncher));

        manageAccountsButton.setOnClickListener(v -> startActivity(new Intent(requireActivity(), ManageAccountsActivity.class)));

        return root;
    }

    private void updateStorageStatus() {
        if (cloudStatusText == null || configureStorageButton == null) return;
        
        SharedPreferences prefs = requireContext().getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        String preferred = prefs.getString(Constants.PREFERRED_STORAGE_STRATEGY, Constants.STRATEGY_LOCAL);
        
        StringBuilder status = new StringBuilder();
        if (Constants.STRATEGY_CLOUD.equals(preferred)) {
            status.append("Backup: Google Drive");
            String accountEmail = CloudConfigManager.getAccountEmail(requireContext());
            if (accountEmail != null) {
                status.append("\n(").append(accountEmail).append(")");
            } else {
                status.append("\n(Sign-in required)");
            }
        } else {
            status.append("Backup: Local Storage");
            String localUri = prefs.getString(Constants.LOCAL_STORAGE_URI, null);
            if (localUri != null) {
                status.append(" (Custom Folder)");
            } else {
                status.append(" (Default Folder)");
            }
        }
        
        cloudStatusText.setText(status.toString());
        cloudStatusText.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_income));
    }

    private void showConfigureStorageDialog() {
        SharedPreferences prefs = requireContext().getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        String preferred = prefs.getString(Constants.PREFERRED_STORAGE_STRATEGY, Constants.STRATEGY_LOCAL);
        String accountEmail = CloudConfigManager.getAccountEmail(requireContext());
        String lastEmail = CloudConfigManager.getLastUsedEmail(requireContext());
        String localUri = prefs.getString(Constants.LOCAL_STORAGE_URI, null);

        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_configure_storage, null);
        LinearLayout optionsContainer = dialogView.findViewById(R.id.options_container);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btn_cancel);

        List<String> labels = new ArrayList<>();
        final List<Integer> actions = new ArrayList<>();
        final List<Integer> icons = new ArrayList<>();

        if (Constants.STRATEGY_LOCAL.equals(preferred)) {
            labels.add("Switch to Google Drive");
            actions.add(1);
            icons.add(R.drawable.ic_cloud_upload);
            
            labels.add(localUri != null ? "Change Local Folder" : "Set Custom Local Folder");
            actions.add(2);
            icons.add(R.drawable.ic_settings_black_24dp);
            
            if (localUri != null) {
                labels.add("Reset to Default Folder");
                actions.add(5);
                icons.add(R.drawable.ic_book_black_24dp);
            }
            
            if (accountEmail != null) {
                labels.add("Change Google Drive Account");
                actions.add(3);
                icons.add(R.drawable.ic_account_circle);
                labels.add("Disconnect Google Drive");
                actions.add(4);
                icons.add(R.drawable.ic_delete);
            } else if (lastEmail != null) {
                labels.add("Reconnect Google Drive");
                actions.add(3);
                icons.add(R.drawable.ic_cloud_upload);
            }
        } else {
            labels.add("Switch to Local Storage");
            actions.add(0);
            icons.add(R.drawable.ic_account_balance);
            
            if (accountEmail == null) {
                labels.add("Configure Google Drive");
                actions.add(3);
                icons.add(R.drawable.ic_cloud_upload);
            } else {
                labels.add("Change Google Drive Account");
                actions.add(3);
                icons.add(R.drawable.ic_account_circle);
                labels.add("Disconnect Google Drive");
                actions.add(4);
                icons.add(R.drawable.ic_delete);
            }
        }

        final androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        for (int i = 0; i < labels.size(); i++) {
            final int index = i;
            MaterialButton button = (MaterialButton) LayoutInflater.from(requireContext())
                    .inflate(R.layout.layout_settings_dialog_button, optionsContainer, false);
            
            button.setText(labels.get(i));
            button.setIconResource(icons.get(index));
            button.setOnClickListener(v -> {
                dialog.dismiss();
                handleDialogAction(actions.get(index), prefs, accountEmail, lastEmail);
            });
            optionsContainer.addView(button);
        }

        dialog.show();
    }

    private void handleDialogAction(int action, SharedPreferences prefs, String accountEmail, String lastEmail) {
        switch (action) {
            case 0: // Switch to Local
                prefs.edit().putString(Constants.PREFERRED_STORAGE_STRATEGY, Constants.STRATEGY_LOCAL).apply();
                updateStorageStatus();
                Toast.makeText(requireContext(), "Switched to Local Storage", Toast.LENGTH_SHORT).show();
                break;
            case 1: // Switch to Cloud
                if (accountEmail == null) {
                    wrapLaunchGoogleSignIn(lastEmail);
                } else {
                    prefs.edit().putString(Constants.PREFERRED_STORAGE_STRATEGY, Constants.STRATEGY_CLOUD).apply();
                    updateStorageStatus();
                    Toast.makeText(requireContext(), "Switched to Google Drive", Toast.LENGTH_SHORT).show();
                }
                break;
            case 2: // Configure Local Folder
                showDirectoryPicker();
                break;
            case 3: // Change account / sign in
                wrapLaunchGoogleSignIn(accountEmail != null ? accountEmail : lastEmail);
                break;
            case 4: // Disconnect
                showDisconnectPrompt();
                break;
            case 5: // Reset folder
                prefs.edit().remove(Constants.LOCAL_STORAGE_URI).apply();
                updateStorageStatus();
                Toast.makeText(requireContext(), "Reset to default app folder", Toast.LENGTH_SHORT).show();
                break;
        }
    }

    private void wrapLaunchGoogleSignIn(@Nullable String existingEmail) {
        googleAccountPickerLauncher.launch(CloudConfigManager.getAccountPickerIntent(existingEmail));
    }

    private void handleAccountSelected(String email) {
        CloudConfigManager.saveAccountEmail(requireContext(), email);
        SharedPreferences prefs = requireContext().getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(Constants.PREFERRED_STORAGE_STRATEGY, Constants.STRATEGY_CLOUD).apply();
        updateStorageStatus();
        Toast.makeText(requireContext(), "Google Drive connected: " + email, Toast.LENGTH_SHORT).show();
    }

    private void showDirectoryPicker() {
        File internalDir = requireContext().getFilesDir();
        File externalDir = requireContext().getExternalFilesDir(null);
        
        final File[] currentDir = {externalDir != null ? externalDir : internalDir};
        
        View pickerLayout = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_directory_picker, null);
        RecyclerView recyclerView = pickerLayout.findViewById(R.id.directory_recycler);
        TextView pathText = pickerLayout.findViewById(R.id.current_path_text);
        ImageButton backBtn = pickerLayout.findViewById(R.id.btn_back);
        MaterialButton newFolderBtn = pickerLayout.findViewById(R.id.btn_new_folder);
        MaterialButton internalBtn = pickerLayout.findViewById(R.id.btn_root_internal);
        MaterialButton externalBtn = pickerLayout.findViewById(R.id.btn_root_external);
        MaterialButton btnCancel = pickerLayout.findViewById(R.id.btn_picker_cancel);
        MaterialButton btnSelect = pickerLayout.findViewById(R.id.btn_picker_select);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        final DirectoryAdapter adapter = new DirectoryAdapter(new ArrayList<>(), null);
        recyclerView.setAdapter(adapter);

        final androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setView(pickerLayout)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        Runnable refreshList = () -> {
            pathText.setText(currentDir[0].getAbsolutePath());
            File[] files = currentDir[0].listFiles(File::isDirectory);
            List<File> dirList = new ArrayList<>();
            if (files != null) {
                dirList.addAll(Arrays.asList(files));
                Collections.sort(dirList, (a, b) -> a.getName().compareToIgnoreCase(b.getName()));
            }
            adapter.setDirectories(dirList);
            
            // UI Highlights for root selection
            boolean isInternal = currentDir[0].getAbsolutePath().startsWith(internalDir.getAbsolutePath());
            internalBtn.setStrokeWidth(isInternal ? 4 : 1);
            if (externalDir != null) {
                boolean isExternal = currentDir[0].getAbsolutePath().startsWith(externalDir.getAbsolutePath());
                externalBtn.setStrokeWidth(isExternal ? 4 : 1);
            }
        };

        adapter.setOnItemClickListener(dir -> {
            currentDir[0] = dir;
            refreshList.run();
        });

        backBtn.setOnClickListener(v -> {
            File parent = currentDir[0].getParentFile();
            if (parent != null && parent.getAbsolutePath().contains(requireContext().getPackageName())) {
                currentDir[0] = parent;
                refreshList.run();
            }
        });

        internalBtn.setOnClickListener(v -> {
            currentDir[0] = internalDir;
            refreshList.run();
        });

        if (externalDir != null) {
            externalBtn.setOnClickListener(v -> {
                currentDir[0] = externalDir;
                refreshList.run();
            });
        } else {
            externalBtn.setVisibility(View.GONE);
        }

        newFolderBtn.setOnClickListener(v -> {
            EditText input = new EditText(requireContext());
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("New Folder")
                    .setView(input)
                    .setPositiveButton("Create", (d, w) -> {
                        String name = input.getText().toString().trim();
                        if (!name.isEmpty()) {
                            File newDir = new File(currentDir[0], name);
                            if (newDir.mkdir()) {
                                refreshList.run();
                            } else {
                                Toast.makeText(requireContext(), "Failed to create folder", Toast.LENGTH_SHORT).show();
                            }
                        }
                    })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnSelect.setOnClickListener(v -> {
            SharedPreferences prefs = requireContext().getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
            prefs.edit().putString(Constants.LOCAL_STORAGE_URI, Uri.fromFile(currentDir[0]).toString()).apply();
            updateStorageStatus();
            Toast.makeText(requireContext(), "Backup folder set!", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        refreshList.run();
        dialog.show();
    }

    private static class DirectoryAdapter extends RecyclerView.Adapter<DirectoryAdapter.ViewHolder> {
        private List<File> directories;
        private OnItemClickListener listener;

        interface OnItemClickListener {
            void onItemClick(File dir);
        }

        DirectoryAdapter(List<File> directories, OnItemClickListener listener) {
            this.directories = directories;
            this.listener = listener;
        }

        void setDirectories(List<File> directories) {
            this.directories = directories;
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
            File dir = directories.get(position);
            holder.nameText.setText(dir.getName());
            holder.itemView.setOnClickListener(v -> {
                if (listener != null) listener.onItemClick(dir);
            });
        }

        @Override
        public int getItemCount() {
            return directories.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView nameText;
            ViewHolder(View itemView) {
                super(itemView);
                nameText = itemView.findViewById(R.id.directory_name);
            }
        }
    }

    private void showDisconnectPrompt() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Disconnect Google Drive")
                .setMessage("Are you sure you want to delete current account connection? You will be asked to select an account and authorize again to perform cloud backups.")
                .setPositiveButton("Disconnect", (dialog, which) -> {
                    CloudConfigManager.disconnect(requireContext());
                    SharedPreferences prefs = requireContext().getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
                    if (Constants.STRATEGY_CLOUD.equals(prefs.getString(Constants.PREFERRED_STORAGE_STRATEGY, null))) {
                        prefs.edit().putString(Constants.PREFERRED_STORAGE_STRATEGY, Constants.STRATEGY_LOCAL).apply();
                    }
                    updateStorageStatus();
                    Toast.makeText(requireContext(), "Google Drive disconnected.", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    public void onProgress(String message) {
        if (isAdded()) {
            requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show());
        }
    }

    @Override
    public void onComplete(boolean success, String message) {
        if (isAdded()) {
            requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show());
        }
    }

    @Override
    public void onNeedsRestart() {
        if (isAdded()) {
            requireActivity().runOnUiThread(() -> {
                new android.os.Handler().postDelayed(() -> {
                    if (getActivity() != null) {
                        getActivity().finishAffinity();
                        System.exit(0);
                    }
                }, 2000);
            });
        }
    }

    @Override
    public void onConfigCloudRequested() {
        if (isAdded()) {
            wrapLaunchGoogleSignIn(CloudConfigManager.getLastUsedEmail(requireContext()));
        }
    }

    @Override
    public void onRecoverableAuthException(Intent intent) {
        if (isAdded()) {
            authLauncher.launch(intent);
        }
    }
}
