package com.tdn.personalaccounting.ui.settings;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.tdn.personalaccounting.ManageLedgersActivity;
import com.tdn.personalaccounting.ManageCategoriesActivity;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.util.backuprestore.BackupRestoreManager;
import com.tdn.personalaccounting.viewmodel.SettingsViewModel;

public class SettingsFragment extends Fragment implements SettingsDialogHelper.StorageActionHandler, BackupRestoreHandler.BackupRestoreCallback {

    private ActivityResultLauncher<Intent> mBackupLauncher;
    private ActivityResultLauncher<Intent> mRestoreLauncher;
    private ActivityResultLauncher<Intent> mAuthLauncher;
    private ActivityResultLauncher<Intent> mExternalFolderLauncher;

    private BackupRestoreManager mBackupRestoreManager;
    private SettingsViewModel mViewModel;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mViewModel = new ViewModelProvider(this).get(SettingsViewModel.class);
        mBackupRestoreManager = new BackupRestoreManager(requireContext(), new BackupRestoreHandler(requireContext(), this));
        setupActivityLaunchers();
    }

    private void setupActivityLaunchers() {
        mBackupLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                mBackupRestoreManager.handleLocalBackup(result.getData().getData());
            }
        });

        mRestoreLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                mBackupRestoreManager.handleLocalRestore(result.getData().getData());
            }
        });

        mAuthLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == android.app.Activity.RESULT_OK) {
                mViewModel.refresh();
            }
        });

        mExternalFolderLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                mViewModel.setLocalUri(result.getData().getData().toString());
            }
        });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        SettingsSectionHelper.setupAccountPreferences(view, mViewModel, getViewLifecycleOwner(), () -> {
            Intent intent = new Intent(requireContext(), ManageLedgersActivity.class);
            startActivity(intent);
        }, () -> {
            Intent intent = new Intent(requireContext(), ManageCategoriesActivity.class);
            startActivity(intent);
        });
        
        SettingsSectionHelper.setupSystemSettings(view, mViewModel, getViewLifecycleOwner(), () -> {
            mViewModel.toggleLanguage();
            requireActivity().recreate();
        });
        
        TextView dataProtectionStatus = view.findViewById(R.id.data_protection_status);
        SettingsSectionHelper.setupPrivacySection(view, mViewModel, getViewLifecycleOwner(), 
            v -> SettingsDialogHelper.showConfigureStorageDialog(requireContext(), mViewModel, this, mBackupRestoreManager),
            dataProtectionStatus);

        view.findViewById(R.id.btn_edit_profile).setOnClickListener(v -> android.widget.Toast.makeText(requireContext(), "Edit Profile clicked", android.widget.Toast.LENGTH_SHORT).show());
        view.findViewById(R.id.btn_sign_out).setOnClickListener(v -> android.widget.Toast.makeText(requireContext(), R.string.sign_out, android.widget.Toast.LENGTH_SHORT).show());
    }

    @Override public void onSwitchToCloud() { navigateToCloudConfig(); }
    @Override public void onBackupRequested() { mBackupRestoreManager.processDataAction(true, mBackupLauncher, mRestoreLauncher); }
    @Override public void onRestoreRequested() { mBackupRestoreManager.processDataAction(false, mBackupLauncher, mRestoreLauncher); }
    @Override public void onExternalFolderPickerRequested() {
        DirectoryPickerHelper.showDirectoryPicker(requireContext(), uri -> mViewModel.setLocalUri(uri.toString()), mExternalFolderLauncher);
    }

    private void navigateToCloudConfig() {
        FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, new CloudStorageConfigFragment()).addToBackStack(null).commit();
    }

    @Override public void onConfigCloudRequested() { navigateToCloudConfig(); }
    @Override public void onRecoverableAuthRequested(Intent intent) { mAuthLauncher.launch(intent); }
}
