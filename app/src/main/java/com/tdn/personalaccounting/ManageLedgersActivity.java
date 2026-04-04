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
            switch (group) {
                case ASSETS:
                    tab.setText(R.string.assets);
                    break;
                case LIABILITIES:
                    tab.setText(R.string.liabilities);
                    break;
                case INCOMES:
                    tab.setText(R.string.incomes);
                    break;
                case EXPENSES:
                    tab.setText(R.string.expenses_label);
                    break;
            }
        }).attach();

        FloatingActionButton fab = findViewById(R.id.add_ledger_fab);
        fab.setOnClickListener(v -> {
            int currentItem = viewPager.getCurrentItem();
            LedgerPagerAdapter.LedgerGroup currentGroup = LedgerPagerAdapter.LedgerGroup.values()[currentItem];

            Ledger.LedgerType defaultType;
            switch (currentGroup) {
                case ASSETS:
                    defaultType = Ledger.LedgerType.CURRENT_ASSET;
                    break;
                case LIABILITIES:
                    defaultType = Ledger.LedgerType.CURRENT_LIABILITY;
                    break;
                case INCOMES:
                    defaultType = Ledger.LedgerType.INCOME;
                    break;
                case EXPENSES:
                default:
                    defaultType = Ledger.LedgerType.EXPENSE;
                    break;
            }

            AddEditLedgerDialogFragment.newInstance(-1, defaultType.name())
                    .show(getSupportFragmentManager(), "add_ledger");
        });
    }
}
