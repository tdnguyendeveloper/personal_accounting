package com.tdn.personalaccounting.ui.settings;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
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

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.util.Constants;

public class LocalStorageConfigFragment extends Fragment {

    private TextView mCurrentFolderText;
    private ActivityResultLauncher<Intent> mExternalFolderLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mExternalFolderLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        if (uri != null) {
                            requireContext().getContentResolver().takePersistableUriPermission(uri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                            SharedPreferences prefs = requireContext().getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
                            prefs.edit().putString(Constants.LOCAL_STORAGE_URI, uri.toString()).apply();
                            updateUI();
                            Toast.makeText(requireContext(), R.string.msg_local_location_updated, Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_local_storage_config, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mCurrentFolderText = view.findViewById(R.id.current_folder_text);
        
        view.findViewById(R.id.btn_back).setOnClickListener(v -> requireActivity().getSupportFragmentManager().popBackStack());

        view.findViewById(R.id.btn_change_folder).setOnClickListener(v -> 
            DirectoryPickerHelper.showDirectoryPicker(requireContext(), uri -> {
                SharedPreferences prefs = requireContext().getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
                prefs.edit().putString(Constants.LOCAL_STORAGE_URI, uri.toString()).apply();
                updateUI();
                Toast.makeText(requireContext(), R.string.msg_backup_folder_set, Toast.LENGTH_SHORT).show();
            }, mExternalFolderLauncher)
        );

        view.findViewById(R.id.btn_reset_default).setOnClickListener(v -> {
            SharedPreferences prefs = requireContext().getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
            prefs.edit().remove(Constants.LOCAL_STORAGE_URI).apply();
            updateUI();
            Toast.makeText(requireContext(), R.string.msg_reset_default_folder, Toast.LENGTH_SHORT).show();
        });

        updateUI();
    }

    private void updateUI() {
        SharedPreferences prefs = requireContext().getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        String localUri = prefs.getString(Constants.LOCAL_STORAGE_URI, null);
        if (localUri != null) {
            mCurrentFolderText.setText(Uri.parse(localUri).getPath());
        } else {
            mCurrentFolderText.setText(getString(R.string.label_default_folder));
        }
    }
}
