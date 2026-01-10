package com.tdn.personalaccounting.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.tdn.personalaccounting.ui.dashboard.BalanceSheetFragment;
import com.tdn.personalaccounting.ui.dashboard.ProfitLossFragment;

public class DashboardPagerAdapter extends FragmentStateAdapter {

    public DashboardPagerAdapter(@NonNull Fragment fragment) {
        super(fragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (position == 0) {
            return new BalanceSheetFragment();
        } else {
            return new ProfitLossFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}
