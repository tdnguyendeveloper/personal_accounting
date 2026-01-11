package com.tdn.personalaccounting;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.ui.AddEditAccountDialogFragment;
import com.tdn.personalaccounting.ui.settings.AccountListFragment;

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
            tab.setText(Account.AccountType.values()[position].getDisplayName(this));
        }).attach();

        FloatingActionButton fab = findViewById(R.id.add_account_fab);
        fab.setOnClickListener(v -> {
            int currentItem = viewPager.getCurrentItem();
            Account.AccountType currentType = Account.AccountType.values()[currentItem];
            
            AddEditAccountDialogFragment.newInstance(-1, currentType.name())
                    .show(getSupportFragmentManager(), "add_account");
        });
    }

    private static class AccountPagerAdapter extends FragmentStateAdapter {
        public AccountPagerAdapter(@NonNull ManageAccountsActivity activity) {
            super(activity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            return AccountListFragment.newInstance(Account.AccountType.values()[position]);
        }

        @Override
        public int getItemCount() {
            return Account.AccountType.values().length;
        }
    }
}
