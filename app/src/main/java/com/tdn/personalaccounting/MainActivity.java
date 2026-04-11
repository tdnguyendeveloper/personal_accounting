package com.tdn.personalaccounting;

import android.os.Bundle;

import androidx.annotation.NonNull;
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
import com.tdn.personalaccounting.util.data.DataHelper;
import com.tdn.personalaccounting.viewmodel.BalanceSheetViewModel;
import com.tdn.personalaccounting.viewmodel.GeneralLedgerSummaryViewModel;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;
import com.tdn.personalaccounting.viewmodel.MainViewModel;
import com.tdn.personalaccounting.viewmodel.ProfitLossViewModel;

public class MainActivity extends BaseActivity {

    private FloatingActionButton mFab;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        setContentView(R.layout.activity_main);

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
