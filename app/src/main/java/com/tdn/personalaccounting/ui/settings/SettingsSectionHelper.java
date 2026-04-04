package com.tdn.personalaccounting.ui.settings;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.lifecycle.LifecycleOwner;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.util.Constants;
import com.tdn.personalaccounting.viewmodel.SettingsViewModel;

public class SettingsSectionHelper {

    public static void setupAccountPreferences(View root, SettingsViewModel viewModel, LifecycleOwner lifecycleOwner, Runnable onLanguageToggled) {
        setupSettingItem(root.findViewById(R.id.setting_currency), R.drawable.ic_currency, R.string.currency, R.string.currency_usd);
        setupSettingItem(root.findViewById(R.id.setting_timezone), R.drawable.ic_calendar_today, R.string.timezone, R.string.timezone_est);

        View languageView = root.findViewById(R.id.setting_language);
        viewModel.getLanguage().observe(lifecycleOwner, lang -> 
            setupSettingItem(languageView, R.drawable.ic_home, R.string.language, "vi".equals(lang) ? R.string.vietnamese : R.string.language_en)
        );
        languageView.setOnClickListener(v -> onLanguageToggled.run());
    }

    public static void setupAppearanceSection(View root, SettingsViewModel viewModel, LifecycleOwner lifecycleOwner) {
        SwitchMaterial darkModeSwitch = root.findViewById(R.id.dark_mode_switch);
        TextView darkModeStatus = root.findViewById(R.id.dark_mode_status);
        viewModel.getDarkMode().observe(lifecycleOwner, isDarkMode -> {
            darkModeSwitch.setChecked(isDarkMode);
            if (darkModeStatus != null) darkModeStatus.setText(isDarkMode ? R.string.current_mode_dark : R.string.current_mode_light);
        });
        darkModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> viewModel.setDarkMode(isChecked));
    }

    public static void setupPrivacySection(View root, SettingsViewModel viewModel, LifecycleOwner lifecycleOwner, View.OnClickListener onDataProtectionClicked, TextView dataProtectionStatus) {
        root.findViewById(R.id.card_data_protection).setOnClickListener(onDataProtectionClicked);
        viewModel.getStorageStrategy().observe(lifecycleOwner, s -> updateDataProtectionStatus(viewModel, dataProtectionStatus, root.getContext()));
        viewModel.getCloudAccount().observe(lifecycleOwner, a -> updateDataProtectionStatus(viewModel, dataProtectionStatus, root.getContext()));
        viewModel.getLocalUri().observe(lifecycleOwner, u -> updateDataProtectionStatus(viewModel, dataProtectionStatus, root.getContext()));
    }

    private static void updateDataProtectionStatus(SettingsViewModel viewModel, TextView dataProtectionStatus, Context context) {
        if (dataProtectionStatus == null) return;
        String preferred = viewModel.getStorageStrategy().getValue();
        if (Constants.STRATEGY_CLOUD.equals(preferred)) {
            String accountEmail = viewModel.getCloudAccount().getValue();
            dataProtectionStatus.setText(accountEmail != null ? accountEmail.toUpperCase() : context.getString(R.string.label_signin_required));
        } else {
            String localUri = viewModel.getLocalUri().getValue();
            dataProtectionStatus.setText(localUri != null ? context.getString(R.string.label_custom_folder) : context.getString(R.string.label_default_folder));
        }
        dataProtectionStatus.setTextColor(ContextCompat.getColor(context, R.color.primary));
    }

    private static void setupSettingItem(View itemView, int iconRes, int titleRes, int valueRes) {
        ((ImageView) itemView.findViewById(R.id.item_icon)).setImageResource(iconRes);
        ((TextView) itemView.findViewById(R.id.item_title)).setText(titleRes);
        ((TextView) itemView.findViewById(R.id.item_value)).setText(valueRes);
    }
}
