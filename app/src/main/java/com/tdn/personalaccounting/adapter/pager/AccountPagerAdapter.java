package com.tdn.personalaccounting.adapter.pager;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.ui.settings.AccountListFragment;

public class AccountPagerAdapter extends FragmentStateAdapter {
    public AccountPagerAdapter(@NonNull FragmentActivity activity) {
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
