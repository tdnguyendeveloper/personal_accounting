package com.tdn.personalaccounting.ui.settings;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.util.Constants;
import com.tdn.personalaccounting.util.backuprestore.BackupRestoreManager;
import com.tdn.personalaccounting.util.backuprestore.cloud.CloudConfigManager;
import com.tdn.personalaccounting.viewmodel.SettingsViewModel;

import java.util.ArrayList;
import java.util.List;

public class SettingsDialogHelper {

    public interface StorageActionHandler {
        void onSwitchToCloud();
        void onBackupRequested();
        void onRestoreRequested();
        void onExternalFolderPickerRequested();
    }

    public static void showConfigureStorageDialog(Context context, SettingsViewModel viewModel, StorageActionHandler handler, BackupRestoreManager backupManager) {
        String preferred = viewModel.getStorageStrategy().getValue();
        String accountEmail = viewModel.getCloudAccount().getValue();
        String lastAccountEmail = viewModel.getLastCloudAccount().getValue();
        String localUri = viewModel.getLocalUri().getValue();

        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_configure_storage, null);
        LinearLayout optionsContainer = dialogView.findViewById(R.id.options_container);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btn_cancel);

        List<String> labels = new ArrayList<>();
        final List<Integer> actions = new ArrayList<>();
        final List<Integer> icons = new ArrayList<>();

        labels.add(context.getString(R.string.backup_data));
        actions.add(10);
        icons.add(R.drawable.ic_cloud_upload);

        labels.add(context.getString(R.string.restore_data));
        actions.add(11);
        icons.add(R.drawable.ic_cloud_download);

        if (Constants.STRATEGY_LOCAL.equals(preferred)) {
            // Direct switch option if we have a saved account
            String emailToUse = accountEmail != null ? accountEmail : lastAccountEmail;
            if (emailToUse != null) {
                labels.add(context.getString(R.string.action_use_current_google_drive, emailToUse));
                actions.add(5);
                icons.add(R.drawable.ic_cloud_upload);
            }

            labels.add(context.getString(R.string.action_switch_drive));
            actions.add(1);
            icons.add(R.drawable.ic_cloud_upload);

            labels.add(context.getString(localUri != null ? R.string.action_change_local_folder : R.string.action_set_custom_folder));
            actions.add(2);
            icons.add(R.drawable.ic_settings_black_24dp);
        } else {
            labels.add(context.getString(R.string.action_switch_local));
            actions.add(0);
            icons.add(R.drawable.ic_ledger_balance);

            if (accountEmail == null) {
                labels.add(context.getString(R.string.configure_google_drive));
                actions.add(3);
                icons.add(R.drawable.ic_cloud_upload);
            } else {
                labels.add(context.getString(R.string.action_change_drive_account));
                actions.add(3);
                icons.add(R.drawable.ic_account_circle);
                labels.add(context.getString(R.string.action_disconnect_drive));
                actions.add(4);
                icons.add(R.drawable.ic_delete);
            }
        }

        final AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        for (int i = 0; i < labels.size(); i++) {
            int action = actions.get(i);
            boolean isPrimary = action == 10 || action == 11; // Backup or Restore

            MaterialButton button = (MaterialButton) LayoutInflater.from(context)
                    .inflate(isPrimary ? R.layout.layout_settings_dialog_button_primary : R.layout.layout_settings_dialog_button, 
                            optionsContainer, false);

            button.setText(labels.get(i));
            button.setIconResource(icons.get(i));
            button.setOnClickListener(v -> {
                dialog.dismiss();
                handleDialogAction(context, action, viewModel, handler);
            });
            optionsContainer.addView(button);
        }

        dialog.show();
    }

    private static void handleDialogAction(Context context, int action, SettingsViewModel viewModel, StorageActionHandler handler) {
        switch (action) {
            case 0: // Switch to Local
                viewModel.setStorageStrategy(Constants.STRATEGY_LOCAL);
                Toast.makeText(context, R.string.msg_switched_local, Toast.LENGTH_SHORT).show();
                break;
            case 1: // Switch to Cloud (Configure)
            case 3: // Change account / sign in
                handler.onSwitchToCloud();
                break;
            case 5: // Switch to Cloud (Direct)
                String lastAccount = viewModel.getLastCloudAccount().getValue();
                if (lastAccount != null) {
                    viewModel.saveCloudAccount(lastAccount);
                    Toast.makeText(context, context.getString(R.string.msg_drive_connected, lastAccount), Toast.LENGTH_SHORT).show();
                }
                break;
            case 2: // Configure Local Folder
                handler.onExternalFolderPickerRequested();
                break;
            case 4: // Disconnect
                showDisconnectPrompt(context, viewModel);
                break;
            case 10: // Backup
                handler.onBackupRequested();
                break;
            case 11: // Restore
                handler.onRestoreRequested();
                break;
        }
    }

    public static void showDisconnectPrompt(Context context, SettingsViewModel viewModel) {
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.title_disconnect_drive)
                .setMessage(R.string.msg_disconnect_drive_confirm)
                .setPositiveButton(R.string.action_disconnect, (dialog, which) -> {
                    CloudConfigManager.disconnect(context);
                    if (Constants.STRATEGY_CLOUD.equals(viewModel.getStorageStrategy().getValue())) {
                        viewModel.setStorageStrategy(Constants.STRATEGY_LOCAL);
                    }
                    viewModel.refresh();
                    Toast.makeText(context, R.string.msg_drive_disconnected, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
