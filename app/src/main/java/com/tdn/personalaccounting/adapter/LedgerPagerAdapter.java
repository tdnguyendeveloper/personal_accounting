package com.tdn.personalaccounting.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.ui.journal.LedgerFragment;

public class LedgerPagerAdapter extends FragmentStateAdapter {

    public LedgerPagerAdapter(@NonNull Fragment fragment) {
        super(fragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 1:
                return LedgerFragment.newInstance(Account.AccountType.REVENUE);
            case 2:
                return LedgerFragment.newInstance(Account.AccountType.EXPENSE);
            default:
                return LedgerFragment.newInstance(null);
        }
    }

    @Override
    public int getItemCount() {
        return 3;
    }
}
