package com.tdn.personalaccounting.ui.settings;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.lifecycle.LifecycleOwner;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.util.Constants;
import com.tdn.personalaccounting.viewmodel.SettingsViewModel;

public class SettingsSectionHelper {

    public static void setupAccountPreferences(View root, SettingsViewModel viewModel, LifecycleOwner lifecycleOwner, Runnable onManageLedgersClicked, Runnable onManageCategoriesClicked) {
        View currencyView = root.findViewById(R.id.setting_currency);
        setupSettingItem(currencyView, R.drawable.ic_currency, R.string.currency, "");

        viewModel.getDefaultCurrency().observe(lifecycleOwner, currency -> {
            TextView valueView = currencyView.findViewById(R.id.item_value);
            String functional = viewModel.getFunctionalCurrency().getValue();
            if (functional != null && !functional.equals(currency)) {
                valueView.setText(String.format("%s (Base: %s)", currency, functional));
            } else {
                valueView.setText(currency);
            }
            valueView.setVisibility(View.VISIBLE);
        });

        currencyView.setOnClickListener(v -> showCurrencySelector(root.getContext(), viewModel));

        View manageLedgersView = root.findViewById(R.id.setting_manage_ledgers);
        setupSettingItem(manageLedgersView, R.drawable.ic_book_black_24dp, R.string.manage_ledgers, "");
        manageLedgersView.findViewById(R.id.item_value).setVisibility(View.GONE);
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

        // Help Button Switch
        View helpView = root.findViewById(R.id.setting_show_help);
        setupSwitchItem(helpView, R.drawable.ic_assessment_black_24dp, R.string.label_show_help_button);
        SwitchMaterial helpSwitch = helpView.findViewById(R.id.item_switch);
        TextView helpStatus = helpView.findViewById(R.id.item_status);

        viewModel.getShowHelpButton().observe(lifecycleOwner, show -> {
            helpSwitch.setChecked(show);
            helpStatus.setText(show ? R.string.status_on : R.string.status_off);
        });
        helpSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (buttonView.isPressed()) {
                viewModel.setShowHelpButton(isChecked);
            }
        });
    }

    public static void setupHelpResources(View root, Runnable onUserGuideRequested) {
        View guideView = root.findViewById(R.id.setting_user_guide);
        setupSettingItem(guideView, R.drawable.ic_assessment_black_24dp, R.string.help_guide, "");
        guideView.findViewById(R.id.item_value).setVisibility(View.GONE);
        guideView.setOnClickListener(v -> onUserGuideRequested.run());
    }

    public interface BiometricAuthHandler {
        void authenticate(BiometricAuthCallback callback);
    }

    public interface BiometricAuthCallback {
        void onAuthenticated();

        void onError(String message);
    }

    public static void setupPrivacySection(View root, SettingsViewModel viewModel, LifecycleOwner lifecycleOwner, BiometricAuthHandler authHandler, View.OnClickListener onDataProtectionClicked, TextView dataProtectionStatus) {
        // Require Login Switch
        View loginView = root.findViewById(R.id.setting_require_login);
        setupSwitchItem(loginView, R.drawable.ic_account_circle, R.string.require_login);
        SwitchMaterial loginSwitch = loginView.findViewById(R.id.item_switch);
        TextView loginStatus = loginView.findViewById(R.id.item_status);

        viewModel.getRequireLogin().observe(lifecycleOwner, required -> {
            loginSwitch.setChecked(required);
            loginStatus.setText(required ? R.string.status_on : R.string.status_off);
        });

        loginSwitch.setOnClickListener(v -> {
            boolean isChecked = loginSwitch.isChecked();
            // Temporarily revert to old state to wait for auth
            loginSwitch.setChecked(!isChecked);

            if (isChecked) {
                // User wants to enable -> show warning first
                showEnableLoginWarning(root.getContext(), viewModel, authHandler, loginSwitch);
            } else {
                // User wants to disable -> require auth directly
                authHandler.authenticate(new BiometricAuthCallback() {
                    @Override
                    public void onAuthenticated() {
                        viewModel.setRequireLogin(false);
                    }

                    @Override
                    public void onError(String message) {
                        android.widget.Toast.makeText(root.getContext(), message, android.widget.Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        root.findViewById(R.id.card_data_protection).setOnClickListener(onDataProtectionClicked);
        viewModel.getStorageStrategy().observe(lifecycleOwner, s -> updateDataProtectionStatus(viewModel, dataProtectionStatus, root.getContext()));
        viewModel.getCloudAccount().observe(lifecycleOwner, a -> updateDataProtectionStatus(viewModel, dataProtectionStatus, root.getContext()));
        viewModel.getLocalUri().observe(lifecycleOwner, u -> updateDataProtectionStatus(viewModel, dataProtectionStatus, root.getContext()));
    }

    private static void showEnableLoginWarning(android.content.Context context, SettingsViewModel viewModel, BiometricAuthHandler authHandler, SwitchMaterial loginSwitch) {
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(context).setTitle(R.string.confirm).setMessage(R.string.warning_enable_login).setPositiveButton(R.string.yes, (dialog, which) -> {
            authHandler.authenticate(new BiometricAuthCallback() {
                @Override
                public void onAuthenticated() {
                    viewModel.setRequireLogin(true);
                }

                @Override
                public void onError(String message) {
                    android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show();
                }
            });
        }).setNegativeButton(R.string.no, null).show();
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

        android.util.TypedValue typedValue = new android.util.TypedValue();
        if (context.getTheme().resolveAttribute(androidx.appcompat.R.attr.colorPrimary, typedValue, true)) {
            dataProtectionStatus.setTextColor(typedValue.data);
        }
    }

    private static void setupSettingItem(View itemView, int iconRes, int titleRes, String value) {
        if (itemView == null) return;
        ((ImageView) itemView.findViewById(R.id.item_icon)).setImageResource(iconRes);
        ((TextView) itemView.findViewById(R.id.item_title)).setText(titleRes);
        TextView valueView = itemView.findViewById(R.id.item_value);
        if (value != null && !value.isEmpty()) {
            valueView.setText(value);
            valueView.setVisibility(View.VISIBLE);
        } else {
            valueView.setVisibility(View.GONE);
        }
    }

    private static void setupSwitchItem(View itemView, int iconRes, int titleRes) {
        if (itemView == null) return;
        ((ImageView) itemView.findViewById(R.id.item_icon)).setImageResource(iconRes);
        ((TextView) itemView.findViewById(R.id.item_title)).setText(titleRes);
    }

    private static void showCurrencySelector(android.content.Context context, SettingsViewModel viewModel) {
        String currentCurrency = viewModel.getDefaultCurrency().getValue();
        if (currentCurrency == null) currentCurrency = "USD";

        final String oldCurrency = currentCurrency;
        SelectCurrencyBottomSheet bottomSheet = SelectCurrencyBottomSheet.newInstance(oldCurrency);
        bottomSheet.setListener(newCurrency -> {
            if (!newCurrency.equals(oldCurrency)) {
                confirmCurrencyChange(context, viewModel, oldCurrency, newCurrency);
            }
        });

        if (context instanceof androidx.fragment.app.FragmentActivity) {
            bottomSheet.show(((androidx.fragment.app.FragmentActivity) context).getSupportFragmentManager(), "SELECT_CURRENCY");
        }
    }

    private static void confirmCurrencyChange(android.content.Context context, SettingsViewModel viewModel, String oldCur, String newCur) {
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(context).setTitle(R.string.confirm).setMessage(context.getString(R.string.msg_confirm_currency_switch, newCur)).setPositiveButton(R.string.confirm, (dialog, which) -> {
            viewModel.changeDefaultCurrencyWithConversion(newCur, success -> {
                if (!success) {
                    new com.google.android.material.dialog.MaterialAlertDialogBuilder(context).setTitle(R.string.title_rate_required).setMessage(context.getString(R.string.msg_no_exchange_rate, newCur)).setPositiveButton(R.string.action_sync_retry, (d, w) -> {
                        viewModel.syncExchangeRates();
                        android.widget.Toast.makeText(context, R.string.msg_syncing_wait, android.widget.Toast.LENGTH_LONG).show();
                    }).setNegativeButton(R.string.cancel, null).show();
                } else {
                    android.widget.Toast.makeText(context, R.string.msg_currency_updated, android.widget.Toast.LENGTH_SHORT).show();
                }
            });
        }).setNegativeButton(R.string.cancel, null).show();
    }
}
