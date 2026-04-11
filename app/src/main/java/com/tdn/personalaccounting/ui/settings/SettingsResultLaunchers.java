package com.tdn.personalaccounting.ui.settings;

import android.app.Activity;
import android.content.Intent;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;

import com.tdn.personalaccounting.util.backuprestore.BackupRestoreManager;
import com.tdn.personalaccounting.viewmodel.SettingsViewModel;

public class SettingsResultLaunchers {
    public final ActivityResultLauncher<Intent> backupLauncher;
    public final ActivityResultLauncher<Intent> restoreLauncher;
    public final ActivityResultLauncher<Intent> authLauncher;
    public final ActivityResultLauncher<Intent> externalFolderLauncher;

    public SettingsResultLaunchers(Fragment fragment, BackupRestoreManager backupManager, SettingsViewModel viewModel) {
        backupLauncher = fragment.registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                backupManager.handleLocalBackup(result.getData().getData());
            }
        });

        restoreLauncher = fragment.registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                backupManager.handleLocalRestore(result.getData().getData());
            }
        });

        authLauncher = fragment.registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK) {
                viewModel.refresh();
            }
        });

        externalFolderLauncher = fragment.registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                viewModel.setLocalUri(result.getData().getData().toString());
            }
        });
    }
}
