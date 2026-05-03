package com.tdn.personalaccounting.ui.settings;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.tdn.personalaccounting.ManageCategoriesActivity;
import com.tdn.personalaccounting.ManageLedgersActivity;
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
        // Use activity scope to share VM state across fragments
        mViewModel = new ViewModelProvider(requireActivity()).get(SettingsViewModel.class);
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

        setupProfileCard(view);

        SettingsSectionHelper.setupSystemSettings(view, mViewModel, getViewLifecycleOwner(), () -> {
            mViewModel.toggleLanguage();
            requireActivity().recreate();
        });

        SettingsSectionHelper.setupHelpResources(view, () -> {
            Intent intent = new Intent(requireContext(), com.tdn.personalaccounting.UserGuideActivity.class);
            startActivity(intent);
        });

        TextView dataProtectionStatus = view.findViewById(R.id.data_protection_status);
        SettingsSectionHelper.setupPrivacySection(view, mViewModel, getViewLifecycleOwner(), this::authenticateForSetting, v -> SettingsDialogHelper.showConfigureStorageDialog(requireContext(), mViewModel, this, mBackupRestoreManager), dataProtectionStatus);

        View btnSignOut = view.findViewById(R.id.btn_sign_out);
        mViewModel.getRequireLogin().observe(getViewLifecycleOwner(), required -> {
            btnSignOut.setVisibility(required ? View.VISIBLE : View.GONE);
        });
        btnSignOut.setOnClickListener(v -> {
            if (getActivity() instanceof com.tdn.personalaccounting.MainActivity) {
                ((com.tdn.personalaccounting.MainActivity) getActivity()).logout();
            }
        });
    }

    private void authenticateForSetting(SettingsSectionHelper.BiometricAuthCallback callback) {
        BiometricPrompt biometricPrompt = new BiometricPrompt(this, ContextCompat.getMainExecutor(requireContext()), new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
                if (errorCode != BiometricPrompt.ERROR_USER_CANCELED && errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON) {
                    callback.onError(errString.toString());
                }
            }

            @Override
            public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
                callback.onAuthenticated();
            }

            @Override
            public void onAuthenticationFailed() {
                super.onAuthenticationFailed();
            }
        });

        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder().setTitle(getString(R.string.require_login)).setSubtitle(getString(R.string.unlock_subtitle)).setNegativeButtonText(getString(R.string.cancel)).build();

        biometricPrompt.authenticate(promptInfo);
    }

    private void setupProfileCard(View view) {
        mViewModel.getCurrentProfile().observe(getViewLifecycleOwner(), name -> {
            TextView nameTv = view.findViewById(R.id.user_name);
            if (nameTv != null) nameTv.setText(name);
        });

        mViewModel.getProfileDescription().observe(getViewLifecycleOwner(), desc -> {
            TextView descTv = view.findViewById(R.id.profile_tier);
            if (descTv != null) descTv.setText(desc);
        });

        mViewModel.getProfileIcon().observe(getViewLifecycleOwner(), iconName -> {
            ImageView iconIv = view.findViewById(R.id.profile_image);
            if (iconIv != null && iconName != null) {
                com.tdn.personalaccounting.util.IconUtils.setProfileIcon(iconIv, iconName);
            }
        });

        // Use the ID assigned in the <include> tag in fragment_settings.xml
        View profileCard = view.findViewById(R.id.profile_card_header);
        if (profileCard == null) {
            // Fallback to internal ID if header ID is not used
            profileCard = view.findViewById(R.id.profile_card);
        }

        if (profileCard != null) {
            profileCard.setOnClickListener(v -> showProfileManagement());
        }
    }

    private void showProfileManagement() {
        ProfileManagementDialog dialog = ProfileManagementDialog.newInstance(true);
        dialog.setViewModel(mViewModel);
        dialog.show(getChildFragmentManager(), "PROFILE_MGMT");
    }

    @Override
    public void onSwitchToCloud() {
        navigateToCloudConfig();
    }

    @Override
    public void onBackupRequested() {
        mBackupRestoreManager.processDataAction(true, mBackupLauncher, mRestoreLauncher);
    }

    @Override
    public void onRestoreRequested() {
        mBackupRestoreManager.processDataAction(false, mBackupLauncher, mRestoreLauncher);
    }

    @Override
    public void onExternalFolderPickerRequested() {
        DirectoryPickerHelper.showDirectoryPicker(requireContext(), uri -> mViewModel.setLocalUri(uri.toString()), mExternalFolderLauncher);
    }

    private void navigateToCloudConfig() {
        FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, new CloudStorageConfigFragment()).addToBackStack(null).commit();
    }

    @Override
    public void onConfigCloudRequested() {
        navigateToCloudConfig();
    }

    @Override
    public void onRecoverableAuthRequested(Intent intent) {
        mAuthLauncher.launch(intent);
    }
}
