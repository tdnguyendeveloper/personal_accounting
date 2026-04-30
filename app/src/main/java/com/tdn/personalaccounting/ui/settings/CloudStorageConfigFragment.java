package com.tdn.personalaccounting.ui.settings;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.util.Constants;
import com.tdn.personalaccounting.util.backuprestore.cloud.CloudConfigManager;
import com.tdn.personalaccounting.viewmodel.SettingsViewModel;

public class CloudStorageConfigFragment extends Fragment {

    private ActivityResultLauncher<Intent> mGoogleAccountPickerLauncher;
    private TextView mAccountEmailText;
    private View mAccountInfoContainer;
    private MaterialButton mBtnConnect;
    private MaterialButton mBtnDisconnect;
    private SettingsViewModel mViewModel;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mViewModel = new ViewModelProvider(requireActivity()).get(SettingsViewModel.class);
        setupActivityLaunchers();
    }

    private void setupActivityLaunchers() {
        mGoogleAccountPickerLauncher = registerForActivityResult(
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
        return inflater.inflate(R.layout.fragment_cloud_storage_config, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mAccountEmailText = view.findViewById(R.id.account_email_text);
        mAccountInfoContainer = view.findViewById(R.id.account_info_container);
        mBtnConnect = view.findViewById(R.id.btn_connect_drive);
        mBtnDisconnect = view.findViewById(R.id.btn_disconnect_drive);

        view.findViewById(R.id.btn_back).setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());

        mBtnConnect.setOnClickListener(v -> mGoogleAccountPickerLauncher.launch(CloudConfigManager.getAccountPickerIntent(CloudConfigManager.getLastUsedEmail(requireContext()))));

        mBtnDisconnect.setOnClickListener(v -> showDisconnectPrompt());

        updateUI();
    }

    private void updateUI() {
        String email = mViewModel.getCloudAccount().getValue();
        if (email != null) {
            mAccountEmailText.setText(email);
            mAccountInfoContainer.setVisibility(View.VISIBLE);
            mBtnConnect.setText(R.string.configure_google_drive);
            mBtnDisconnect.setVisibility(View.VISIBLE);
        } else {
            mAccountInfoContainer.setVisibility(View.GONE);
            mBtnConnect.setText(R.string.configure_google_drive);
            mBtnDisconnect.setVisibility(View.GONE);
        }
    }

    private void handleAccountSelected(String email) {
        mViewModel.saveCloudAccount(email);
        updateUI();
        Toast.makeText(requireContext(), getString(R.string.msg_drive_connected, email), Toast.LENGTH_SHORT).show();
    }

    private void showDisconnectPrompt() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.title_disconnect_drive)
                .setMessage(R.string.msg_disconnect_drive_confirm)
                .setPositiveButton(R.string.action_disconnect, (dialog, which) -> {
                    mViewModel.disconnectCloudAccount();
                    updateUI();
                    Toast.makeText(requireContext(), R.string.msg_drive_disconnected, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
