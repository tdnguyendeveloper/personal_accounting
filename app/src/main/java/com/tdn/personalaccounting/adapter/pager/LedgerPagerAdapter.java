package com.tdn.personalaccounting.adapter.pager;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.tdn.personalaccounting.ui.settings.LedgerListFragment;

public class LedgerPagerAdapter extends FragmentStateAdapter {
    
    public enum LedgerGroup {
        ASSETS,
        LIABILITIES,
        INCOMES,
        EXPENSES
    }

    public LedgerPagerAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return LedgerListFragment.newInstance(LedgerGroup.values()[position].name());
    }

    @Override
    public int getItemCount() {
        return LedgerGroup.values().length;
    }
}
