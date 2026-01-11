package com.tdn.personalaccounting.ui.settings;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RadioGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.tdn.personalaccounting.ManageAccountsActivity;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.util.Constants;

public class SettingsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_settings, container, false);

        SwitchMaterial darkModeSwitch = root.findViewById(R.id.dark_mode_switch);
        RadioGroup languageRadioGroup = root.findViewById(R.id.language_radio_group);
        Button manageAccountsButton = root.findViewById(R.id.manage_accounts_button);

        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
        
        // Dark Mode
        boolean isDarkMode = sharedPreferences.getBoolean(Constants.DARK_MODE_KEY, false);
        darkModeSwitch.setChecked(isDarkMode);

        darkModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean(Constants.DARK_MODE_KEY, isChecked);
            editor.apply();

            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        // Language
        String currentLanguage = sharedPreferences.getString(Constants.LANGUAGE_KEY, "en");
        if ("vi".equals(currentLanguage)) {
            languageRadioGroup.check(R.id.radio_vietnamese);
        } else {
            languageRadioGroup.check(R.id.radio_english);
        }

        languageRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            String newLanguage = (checkedId == R.id.radio_vietnamese) ? "vi" : "en";

            if (!newLanguage.equals(sharedPreferences.getString(Constants.LANGUAGE_KEY, "en"))) {
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString(Constants.LANGUAGE_KEY, newLanguage);
                editor.apply();
                
                requireActivity().recreate();
            }
        });

        manageAccountsButton.setOnClickListener(v -> {
            Intent intent = new Intent(requireActivity(), ManageAccountsActivity.class);
            startActivity(intent);
        });

        return root;
    }
}
