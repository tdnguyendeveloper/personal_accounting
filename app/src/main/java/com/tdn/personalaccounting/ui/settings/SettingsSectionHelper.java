package com.tdn.personalaccounting.ui.settings;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.lifecycle.LifecycleOwner;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.util.Constants;
import com.tdn.personalaccounting.viewmodel.SettingsViewModel;

public class SettingsSectionHelper {

    public static void setupAccountPreferences(View root, SettingsViewModel viewModel, LifecycleOwner lifecycleOwner, Runnable onManageLedgersClicked, Runnable onManageCategoriesClicked) {
        setupSettingItem(root.findViewById(R.id.setting_currency), R.drawable.ic_currency, R.string.currency, R.string.currency_usd);
        setupSettingItem(root.findViewById(R.id.setting_timezone), R.drawable.ic_calendar_today, R.string.timezone, R.string.timezone_est);

        View manageLedgersView = root.findViewById(R.id.setting_manage_ledgers);
        setupSettingItem(manageLedgersView, R.drawable.ic_book_black_24dp, R.string.manage_ledgers, R.string.all_accounts);
        manageLedgersView.setOnClickListener(v -> onManageLedgersClicked.run());

        View manageCategoriesView = root.findViewById(R.id.setting_manage_categories);
        setupSettingItem(manageCategoriesView, R.drawable.ic_assessment_black_24dp, R.string.manage_categories, "");
        manageCategoriesView.setOnClickListener(v -> onManageCategoriesClicked.run());
    }

    public static void setupSystemSettings(View root, SettingsViewModel viewModel, LifecycleOwner lifecycleOwner, Runnable onLanguageToggled) {
        // Dark Mode Switch
        View darkModeView = root.findViewById(R.id.setting_dark_mode);
        setupSwitchItem(darkModeView, R.drawable.ic_calendar_today, R.string.dark_mode);
        SwitchMaterial darkModeSwitch = darkModeView.findViewById(R.id.item_switch);
        TextView darkModeStatus = darkModeView.findViewById(R.id.item_status);

        viewModel.getDarkMode().observe(lifecycleOwner, isDarkMode -> {
            darkModeSwitch.setChecked(isDarkMode);
            darkModeStatus.setText(isDarkMode ? R.string.current_mode_dark : R.string.current_mode_light);
        });
        darkModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (buttonView.isPressed()) {
                viewModel.setDarkMode(isChecked);
            }
        });

        // Language Switch
        View languageView = root.findViewById(R.id.setting_language);
        setupSwitchItem(languageView, R.drawable.ic_home, R.string.language);
        SwitchMaterial languageSwitch = languageView.findViewById(R.id.item_switch);
        TextView languageStatus = languageView.findViewById(R.id.item_status);

        viewModel.getLanguage().observe(lifecycleOwner, lang -> {
            boolean isVietnamese = "vi".equals(lang);
            languageSwitch.setChecked(isVietnamese);
            languageStatus.setText(isVietnamese ? R.string.vietnamese : R.string.language_en);
        });
        languageSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (buttonView.isPressed()) {
                onLanguageToggled.run();
            }
        });
    }

    public static void setupPrivacySection(View root, SettingsViewModel viewModel, LifecycleOwner lifecycleOwner, View.OnClickListener onDataProtectionClicked, TextView dataProtectionStatus) {
        root.findViewById(R.id.card_data_protection).setOnClickListener(onDataProtectionClicked);
        viewModel.getStorageStrategy().observe(lifecycleOwner, s -> updateDataProtectionStatus(viewModel, dataProtectionStatus, root.getContext()));
        viewModel.getCloudAccount().observe(lifecycleOwner, a -> updateDataProtectionStatus(viewModel, dataProtectionStatus, root.getContext()));
        viewModel.getLocalUri().observe(lifecycleOwner, u -> updateDataProtectionStatus(viewModel, dataProtectionStatus, root.getContext()));
    }

    private static void updateDataProtectionStatus(SettingsViewModel viewModel, TextView dataProtectionStatus, android.content.Context context) {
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
        if (itemView == null) return;
        ((ImageView) itemView.findViewById(R.id.item_icon)).setImageResource(iconRes);
        ((TextView) itemView.findViewById(R.id.item_title)).setText(titleRes);
        if (valueRes != 0) {
            ((TextView) itemView.findViewById(R.id.item_value)).setText(valueRes);
        } else {
            ((TextView) itemView.findViewById(R.id.item_value)).setText("");
        }
    }

    private static void setupSettingItem(View itemView, int iconRes, int titleRes, String value) {
        if (itemView == null) return;
        ((ImageView) itemView.findViewById(R.id.item_icon)).setImageResource(iconRes);
        ((TextView) itemView.findViewById(R.id.item_title)).setText(titleRes);
        ((TextView) itemView.findViewById(R.id.item_value)).setText(value);
    }

    private static void setupSwitchItem(View itemView, int iconRes, int titleRes) {
        if (itemView == null) return;
        ((ImageView) itemView.findViewById(R.id.item_icon)).setImageResource(iconRes);
        ((TextView) itemView.findViewById(R.id.item_title)).setText(titleRes);
    }
}
