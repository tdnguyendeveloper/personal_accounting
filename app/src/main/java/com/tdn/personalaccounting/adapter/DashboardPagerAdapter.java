package com.tdn.personalaccounting.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.tdn.personalaccounting.ui.dashboard.BalanceSheetFragment;
import com.tdn.personalaccounting.ui.dashboard.LedgerFragment;
import com.tdn.personalaccounting.ui.dashboard.ProfitLossFragment;
import com.tdn.personalaccounting.ui.journal.TransactionListFragment;

public class DashboardPagerAdapter extends FragmentStateAdapter {

    public DashboardPagerAdapter(@NonNull Fragment fragment) {
        super(fragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0: return new BalanceSheetFragment();
            case 1: return new ProfitLossFragment();
            case 2: return new TransactionListFragment();
            case 3: return new LedgerFragment();
            default: return new BalanceSheetFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 4;
    }
}
