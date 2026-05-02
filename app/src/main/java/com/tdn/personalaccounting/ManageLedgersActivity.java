package com.tdn.personalaccounting;

import android.os.Bundle;

import androidx.appcompat.widget.Toolbar;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.tdn.personalaccounting.adapter.pager.LedgerPagerAdapter;
import com.tdn.personalaccounting.repository.entity.Ledger;
import com.tdn.personalaccounting.ui.AddEditLedgerDialogFragment;

public class ManageLedgersActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_ledgers);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.manage_ledgers);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        TabLayout tabLayout = findViewById(R.id.tab_layout);
        ViewPager2 viewPager = findViewById(R.id.view_pager);

        viewPager.setAdapter(new LedgerPagerAdapter(this));

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            LedgerPagerAdapter.LedgerGroup group = LedgerPagerAdapter.LedgerGroup.values()[position];
            tab.setText(switch (group) {
                case ASSETS -> R.string.assets;
                case LIABILITIES -> R.string.liabilities;
                case INCOMES -> R.string.incomes;
                case EXPENSES -> R.string.expenses_label;
            });
        }).attach();

        FloatingActionButton fab = findViewById(R.id.add_ledger_fab);
        fab.setOnClickListener(v -> {
            int currentItem = viewPager.getCurrentItem();
            LedgerPagerAdapter.LedgerGroup currentGroup = LedgerPagerAdapter.LedgerGroup.values()[currentItem];

            Ledger.LedgerType defaultType = switch (currentGroup) {
                case ASSETS -> Ledger.LedgerType.CURRENT_ASSET;
                case LIABILITIES -> Ledger.LedgerType.CURRENT_LIABILITY;
                case INCOMES -> Ledger.LedgerType.INCOME;
                case EXPENSES -> Ledger.LedgerType.EXPENSE;
            };

            AddEditLedgerDialogFragment.newInstance(-1, defaultType.name()).show(getSupportFragmentManager(), "add_ledger");
        });
    }
}
