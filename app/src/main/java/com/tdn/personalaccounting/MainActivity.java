package com.tdn.personalaccounting;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.core.view.WindowCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.tdn.personalaccounting.ui.AddEditTransactionDialogFragment;
import com.tdn.personalaccounting.ui.ledger.LedgerContainerFragment;
import com.tdn.personalaccounting.ui.analysis.AnalysisFragment;
import com.tdn.personalaccounting.ui.dashboard.OverviewFragment;
import com.tdn.personalaccounting.ui.settings.SettingsFragment;
import com.tdn.personalaccounting.util.data.DataHelper;
import com.tdn.personalaccounting.viewmodel.BalanceSheetViewModel;
import com.tdn.personalaccounting.viewmodel.GeneralLedgerSummaryViewModel;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;
import com.tdn.personalaccounting.viewmodel.MainViewModel;
import com.tdn.personalaccounting.viewmodel.ProfitLossViewModel;

public class MainActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        setContentView(R.layout.activity_main);

        new ViewModelProvider(this).get(MainViewModel.class);

        refreshViewModelsLocale();

        FloatingActionButton fab = findViewById(R.id.add_transaction_fab);
        fab.setOnClickListener(view -> {
            AddEditTransactionDialogFragment.newInstance(-1).show(getSupportFragmentManager(), "add_transaction");
        });

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation_view);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_overview) {
                selectedFragment = new OverviewFragment();
                fab.show();
            } else if (itemId == R.id.navigation_ledger) {
                selectedFragment = new LedgerContainerFragment();
                fab.show();
            } else if (itemId == R.id.navigation_reports) {
                selectedFragment = new AnalysisFragment();
                fab.hide();
            } else if (itemId == R.id.navigation_settings) {
                selectedFragment = new SettingsFragment();
                fab.hide();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, selectedFragment).commit();
            }
            return true;
        });

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new OverviewFragment()).commit();
            fab.show();
        }

        DataHelper.initData(this);
    }

    private void refreshViewModelsLocale() {
        ViewModelProvider provider = new ViewModelProvider(this);
        provider.get(JournalViewModel.class).refreshLocale();
        provider.get(ProfitLossViewModel.class).refreshLocale();
        provider.get(BalanceSheetViewModel.class).refreshLocale();
        provider.get(GeneralLedgerSummaryViewModel.class).refreshLocale();
    }

    @Override
    public void onConfigurationChanged(@NonNull android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        refreshViewModelsLocale();
    }
}
