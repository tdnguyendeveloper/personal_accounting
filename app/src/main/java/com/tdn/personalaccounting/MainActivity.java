package com.tdn.personalaccounting;

import android.os.Bundle;

import androidx.core.view.WindowCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.tdn.personalaccounting.ui.AddEditTransactionDialogFragment;
import com.tdn.personalaccounting.ui.analysis.AnalysisFragment;
import com.tdn.personalaccounting.ui.dashboard.DashboardFragment;
import com.tdn.personalaccounting.ui.settings.SettingsFragment;
import com.tdn.personalaccounting.util.data.DataHelper;
import com.tdn.personalaccounting.viewmodel.MainViewModel;

public class MainActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        setContentView(R.layout.activity_main);

        new ViewModelProvider(this).get(MainViewModel.class);

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation_view);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_overview) {
                selectedFragment = new DashboardFragment();
            } else if (itemId == R.id.navigation_reports) {
                selectedFragment = new AnalysisFragment();
            } else if (itemId == R.id.navigation_settings) {
                selectedFragment = new SettingsFragment();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, selectedFragment).commit();
            }
            return true;
        });

        // Set default fragment
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new DashboardFragment()).commit();
        }

        FloatingActionButton fab = findViewById(R.id.add_transaction_fab);
        fab.setOnClickListener(view -> {
            AddEditTransactionDialogFragment.newInstance(-1).show(getSupportFragmentManager(), "add_transaction");
        });

        DataHelper.initData(this);
    }
}
