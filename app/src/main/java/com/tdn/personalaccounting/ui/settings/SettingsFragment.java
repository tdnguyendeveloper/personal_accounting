package com.tdn.personalaccounting.ui.settings;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.util.Constants;
import com.tdn.personalaccounting.util.backuprestore.BackupRestoreManager;
import com.tdn.personalaccounting.viewmodel.SettingsViewModel;

public class SettingsFragment extends Fragment implements SettingsDialogHelper.StorageActionHandler, BackupRestoreHandler.BackupRestoreCallback {

    private ActivityResultLauncher<Intent> mBackupLauncher;
    private ActivityResultLauncher<Intent> mRestoreLauncher;
    private ActivityResultLauncher<Intent> mAuthLauncher;
    private ActivityResultLauncher<Intent> mExternalFolderLauncher;

    private TextView mDarkModeStatus;
    private TextView mDataProtectionStatus;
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
                Toast.makeText(requireContext(), R.string.msg_auth_granted, Toast.LENGTH_SHORT).show();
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
        View root = inflater.inflate(R.layout.fragment_settings, container, false);
        setupUI(root);
        return root;
    }

    private void setupUI(View root) {
        root.findViewById(R.id.btn_edit_profile).setOnClickListener(v -> Toast.makeText(requireContext(), "Edit Profile clicked", Toast.LENGTH_SHORT).show());
        root.findViewById(R.id.btn_sign_out).setOnClickListener(v -> Toast.makeText(requireContext(), R.string.sign_out, Toast.LENGTH_SHORT).show());

        setupAccountPreferences(root);
        setupAppearanceSection(root);
        setupPrivacySection(root);
    }

    private void setupAccountPreferences(View root) {
        setupSettingItem(root.findViewById(R.id.setting_currency), R.drawable.ic_currency, R.string.currency, R.string.currency_usd);
        setupSettingItem(root.findViewById(R.id.setting_timezone), R.drawable.ic_calendar_today, R.string.timezone, R.string.timezone_est);

        View languageView = root.findViewById(R.id.setting_language);
        mViewModel.getLanguage().observe(getViewLifecycleOwner(), lang -> 
            setupSettingItem(languageView, R.drawable.ic_home, R.string.language, "vi".equals(lang) ? R.string.vietnamese : R.string.language_en)
        );
        languageView.setOnClickListener(v -> {
            mViewModel.toggleLanguage();
            requireActivity().recreate();
        });
    }

    private void setupSettingItem(View itemView, int iconRes, int titleRes, int valueRes) {
        ((ImageView) itemView.findViewById(R.id.item_icon)).setImageResource(iconRes);
        ((TextView) itemView.findViewById(R.id.item_title)).setText(titleRes);
        ((TextView) itemView.findViewById(R.id.item_value)).setText(valueRes);
    }

    private void setupAppearanceSection(View root) {
        SwitchMaterial darkModeSwitch = root.findViewById(R.id.dark_mode_switch);
        mDarkModeStatus = root.findViewById(R.id.dark_mode_status);
        mViewModel.getDarkMode().observe(getViewLifecycleOwner(), isDarkMode -> {
            darkModeSwitch.setChecked(isDarkMode);
            if (mDarkModeStatus != null) mDarkModeStatus.setText(isDarkMode ? R.string.current_mode_dark : R.string.current_mode_light);
        });
        darkModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> mViewModel.setDarkMode(isChecked));
    }

    private void setupPrivacySection(View root) {
        mDataProtectionStatus = root.findViewById(R.id.data_protection_status);
        root.findViewById(R.id.card_data_protection).setOnClickListener(v -> SettingsDialogHelper.showConfigureStorageDialog(requireContext(), mViewModel, this, mBackupRestoreManager));
        mViewModel.getStorageStrategy().observe(getViewLifecycleOwner(), s -> updateDataProtectionStatus());
        mViewModel.getCloudAccount().observe(getViewLifecycleOwner(), a -> updateDataProtectionStatus());
        mViewModel.getLocalUri().observe(getViewLifecycleOwner(), u -> updateDataProtectionStatus());
    }

    private void updateDataProtectionStatus() {
        if (mDataProtectionStatus == null) return;
        String preferred = mViewModel.getStorageStrategy().getValue();
        if (Constants.STRATEGY_CLOUD.equals(preferred)) {
            String accountEmail = mViewModel.getCloudAccount().getValue();
            mDataProtectionStatus.setText(accountEmail != null ? accountEmail.toUpperCase() : getString(R.string.label_signin_required));
        } else {
            String localUri = mViewModel.getLocalUri().getValue();
            mDataProtectionStatus.setText(localUri != null ? R.string.label_custom_folder : R.string.label_default_folder);
        }
        mDataProtectionStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary));
    }

    @Override public void onSwitchToCloud() { navigateToCloudConfig(); }
    @Override public void onBackupRequested() { mBackupRestoreManager.processDataAction(true, mBackupLauncher, mRestoreLauncher); }
    @Override public void onRestoreRequested() { mBackupRestoreManager.processDataAction(false, mBackupLauncher, mRestoreLauncher); }
    @Override public void onExternalFolderPickerRequested() { /* Launcher can be passed if needed */ }

    private void navigateToCloudConfig() {
        FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, new CloudStorageConfigFragment()).addToBackStack(null).commit();
    }

    @Override public void onConfigCloudRequested() { navigateToCloudConfig(); }
    @Override public void onRecoverableAuthRequested(Intent intent) { mAuthLauncher.launch(intent); }
}
