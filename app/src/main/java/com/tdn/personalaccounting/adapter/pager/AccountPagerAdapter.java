package com.tdn.personalaccounting.adapter.pager;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.tdn.personalaccounting.ui.settings.AccountListFragment;

public class AccountPagerAdapter extends FragmentStateAdapter {
    
    public enum AccountGroup {
        ASSETS,
        LIABILITIES,
        INCOMES,
        EXPENSES
    }

    public AccountPagerAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return AccountListFragment.newInstance(AccountGroup.values()[position].name());
    }

    @Override
    public int getItemCount() {
        return AccountGroup.values().length;
    }
}
