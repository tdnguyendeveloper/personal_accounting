package com.tdn.personalaccounting;

import android.os.Bundle;

import androidx.appcompat.widget.Toolbar;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.tdn.personalaccounting.adapter.pager.AccountPagerAdapter;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.ui.AddEditAccountDialogFragment;

public class ManageAccountsActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_accounts);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.manage_accounts);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        TabLayout tabLayout = findViewById(R.id.tab_layout);
        ViewPager2 viewPager = findViewById(R.id.view_pager);

        viewPager.setAdapter(new AccountPagerAdapter(this));

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            AccountPagerAdapter.AccountGroup group = AccountPagerAdapter.AccountGroup.values()[position];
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

        FloatingActionButton fab = findViewById(R.id.add_account_fab);
        fab.setOnClickListener(v -> {
            int currentItem = viewPager.getCurrentItem();
            AccountPagerAdapter.AccountGroup currentGroup = AccountPagerAdapter.AccountGroup.values()[currentItem];
            
            Account.AccountType defaultType;
            switch (currentGroup) {
                case ASSETS:
                    defaultType = Account.AccountType.CURRENT_ASSET;
                    break;
                case LIABILITIES:
                    defaultType = Account.AccountType.CURRENT_LIABILITY;
                    break;
                case INCOMES:
                    defaultType = Account.AccountType.INCOME;
                    break;
                case EXPENSES:
                default:
                    defaultType = Account.AccountType.EXPENSE;
                    break;
            }
            
            AddEditAccountDialogFragment.newInstance(-1, defaultType.name())
                    .show(getSupportFragmentManager(), "add_account");
        });
    }
}
