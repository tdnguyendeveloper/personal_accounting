package com.tdn.personalaccounting;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.tdn.personalaccounting.ui.AddEditTransactionDialogFragment;
import com.tdn.personalaccounting.ui.analysis.AnalysisFragment;
import com.tdn.personalaccounting.ui.dashboard.OverviewFragment;
import com.tdn.personalaccounting.ui.ledger.LedgerContainerFragment;
import com.tdn.personalaccounting.ui.settings.SettingsFragment;
import com.tdn.personalaccounting.util.Constants;
import com.tdn.personalaccounting.util.data.DataHelper;
import com.tdn.personalaccounting.viewmodel.BalanceSheetViewModel;
import com.tdn.personalaccounting.viewmodel.GeneralLedgerSummaryViewModel;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;
import com.tdn.personalaccounting.viewmodel.MainViewModel;
import com.tdn.personalaccounting.viewmodel.ProfitLossViewModel;

import java.util.concurrent.Executor;

public class MainActivity extends BaseActivity {

    private FloatingActionButton mFab;
    private View lockScreen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        setContentView(R.layout.activity_main);
        
        lockScreen = findViewById(R.id.lock_screen);
        
        android.content.SharedPreferences prefs = getSharedPreferences(Constants.GLOBAL_PREFS, android.content.Context.MODE_PRIVATE);
        boolean requireLogin = prefs.getBoolean(Constants.REQUIRE_LOGIN_KEY, false);
        
        if (requireLogin) {
            showLockScreen();
        } else {
            initApp(savedInstanceState);
        }
    }

    private void showLockScreen() {
        lockScreen.setVisibility(View.VISIBLE);
        findViewById(R.id.btn_unlock).setOnClickListener(v -> authenticate());
        authenticate();
    }

    private void authenticate() {
        Executor executor = ContextCompat.getMainExecutor(this);
        BiometricPrompt biometricPrompt = new BiometricPrompt(MainActivity.this,
                executor, new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
                // Don't show toast for cancel
                if (errorCode != BiometricPrompt.ERROR_USER_CANCELED && errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON) {
                    Toast.makeText(getApplicationContext(), errString, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
                lockScreen.setVisibility(View.GONE);
                initApp(null);
            }

            @Override
            public void onAuthenticationFailed() {
                super.onAuthenticationFailed();
            }
        });

        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle(getString(R.string.app_name))
                .setSubtitle(getString(R.string.unlock_subtitle))
                .setNegativeButtonText(getString(R.string.cancel))
                .build();

        biometricPrompt.authenticate(promptInfo);
    }

    private void initApp(Bundle savedInstanceState) {
        new ViewModelProvider(this).get(MainViewModel.class);

        refreshViewModelsLocale();

        mFab = findViewById(R.id.add_transaction_fab);
        mFab.setOnClickListener(view -> showAddTransactionDialog());

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation_view);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            Fragment selectedFragment = null;
            if (itemId == R.id.navigation_overview) {
                selectedFragment = new OverviewFragment();
                setFabVisibility(false);
            } else if (itemId == R.id.navigation_ledger) {
                selectedFragment = new LedgerContainerFragment();
                // Internal sub-tabs will manage FAB visibility
            } else if (itemId == R.id.navigation_analysis) {
                selectedFragment = new AnalysisFragment();
                setFabVisibility(false);
            } else if (itemId == R.id.navigation_settings) {
                selectedFragment = new SettingsFragment();
                setFabVisibility(false);
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new OverviewFragment())
                    .commit();
            setFabVisibility(false);
        }

        DataHelper.initData(this);
    }

    /**
     * Controls the visibility of the primary transaction FAB.
     */
    public void setFabVisibility(boolean visible) {
        if (mFab == null) return;
        if (visible) {
            mFab.show();
        } else {
            mFab.hide();
        }
    }

    /**
     * Resets the app to the lock screen.
     */
    public void logout() {
        if (lockScreen != null) {
            showLockScreen();
        }
    }

    private void showAddTransactionDialog() {
        AddEditTransactionDialogFragment.newInstance(-1)
                .show(getSupportFragmentManager(), "add_transaction");
    }

    private void refreshViewModelsLocale() {
        ViewModelProvider provider = new ViewModelProvider(this);
        try {
            provider.get(JournalViewModel.class).refreshLocale();
            provider.get(ProfitLossViewModel.class).refreshLocale();
            provider.get(BalanceSheetViewModel.class).refreshLocale();
            provider.get(GeneralLedgerSummaryViewModel.class).refreshLocale();
        } catch (Exception ignored) {
        }
    }

    @Override
    public void onConfigurationChanged(@NonNull android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        refreshViewModelsLocale();
    }
}
