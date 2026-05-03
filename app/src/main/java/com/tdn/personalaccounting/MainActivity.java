package com.tdn.personalaccounting;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.tdn.personalaccounting.ui.AddEditTransactionDialogFragment;
import com.tdn.personalaccounting.ui.analysis.AnalysisFragment;
import com.tdn.personalaccounting.ui.dashboard.OverviewFragment;
import com.tdn.personalaccounting.ui.ledger.LedgerContainerFragment;
import com.tdn.personalaccounting.ui.settings.SettingsFragment;
import com.tdn.personalaccounting.viewmodel.SettingsViewModel;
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
    private ExtendedFloatingActionButton mHelpFab;
    private View lockScreen;
    private SettingsViewModel settingsViewModel;
    private boolean isSettingsActive = false;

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
        BiometricPrompt biometricPrompt = new BiometricPrompt(MainActivity.this, executor, new BiometricPrompt.AuthenticationCallback() {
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

        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder().setTitle(getString(R.string.app_name)).setSubtitle(getString(R.string.unlock_subtitle)).setNegativeButtonText(getString(R.string.cancel)).build();

        biometricPrompt.authenticate(promptInfo);
    }

    private void initApp(Bundle savedInstanceState) {
        new ViewModelProvider(this).get(MainViewModel.class);
        settingsViewModel = new ViewModelProvider(this).get(SettingsViewModel.class);

        refreshViewModelsLocale();

        mFab = findViewById(R.id.add_transaction_fab);
        mFab.setOnClickListener(view -> showAddTransactionDialog());

        mHelpFab = findViewById(R.id.help_fab);
        mHelpFab.setOnClickListener(v -> showHelpGuide());
        setupDraggableFab(mHelpFab);
        
        settingsViewModel.getShowHelpButton().observe(this, enabled -> updateHelpFabVisibility());

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation_view);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            isSettingsActive = (itemId == R.id.navigation_settings);
            updateHelpFabVisibility();

            if (itemId == R.id.navigation_overview) {
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new OverviewFragment()).commit();
                setFabVisibility(false);
                return true;
            } else if (itemId == R.id.navigation_ledger) {
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new LedgerContainerFragment()).commit();
                // Internal sub-tabs will manage FAB visibility
                return true;
            } else if (itemId == R.id.navigation_analysis) {
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new AnalysisFragment()).commit();
                setFabVisibility(false);
                return true;
            } else if (itemId == R.id.navigation_settings) {
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new SettingsFragment()).commit();
                setFabVisibility(false);
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new OverviewFragment()).commit();
            setFabVisibility(false);
            isSettingsActive = false;
            updateHelpFabVisibility();
        }

        DataHelper.initData(this);
    }

    private void updateHelpFabVisibility() {
        if (mHelpFab == null) return;
        boolean enabled = Boolean.TRUE.equals(settingsViewModel.getShowHelpButton().getValue());
        if (enabled && !isSettingsActive) {
            mHelpFab.show();
        } else {
            mHelpFab.hide();
        }
    }

    private void showHelpGuide() {
        android.content.Intent intent = new android.content.Intent(this, UserGuideActivity.class);
        startActivity(intent);
    }

    private void setupDraggableFab(View view) {
        view.setOnTouchListener(new View.OnTouchListener() {
            private float dX, dY;
            private float startX, startY;
            private static final int CLICK_ACTION_THRESHOLD = 200;

            @Override
            public boolean onTouch(View v, android.view.MotionEvent event) {
                switch (event.getAction()) {
                    case android.view.MotionEvent.ACTION_DOWN:
                        dX = v.getX() - event.getRawX();
                        dY = v.getY() - event.getRawY();
                        startX = event.getRawX();
                        startY = event.getRawY();
                        return true;

                    case android.view.MotionEvent.ACTION_MOVE:
                        View parent = (View) v.getParent();
                        float newX = Math.max(0, Math.min(event.getRawX() + dX, parent.getWidth() - v.getWidth()));
                        float newY = Math.max(0, Math.min(event.getRawY() + dY, parent.getHeight() - v.getHeight()));

                        v.animate()
                                .x(newX)
                                .y(newY)
                                .setDuration(0)
                                .start();
                        return true;

                    case android.view.MotionEvent.ACTION_UP:
                        float endX = event.getRawX();
                        float endY = event.getRawY();
                        if (isClick(startX, endX, startY, endY)) {
                            v.performClick();
                        }
                        return true;

                    default:
                        return false;
                }
            }

            private boolean isClick(float startX, float endX, float startY, float endY) {
                float differenceX = Math.abs(startX - endX);
                float differenceY = Math.abs(startY - endY);
                return !(differenceX > CLICK_ACTION_THRESHOLD || differenceY > CLICK_ACTION_THRESHOLD);
            }
        });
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
        AddEditTransactionDialogFragment.newInstance(-1).show(getSupportFragmentManager(), "add_transaction");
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
