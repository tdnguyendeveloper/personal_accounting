package com.tdn.personalaccounting.adapter.pager;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.tdn.personalaccounting.ui.analysis.BalanceSheetFragment;
import com.tdn.personalaccounting.ui.analysis.ProfitLossFragment;

public class AnalysisPagerAdapter extends FragmentStateAdapter {

    public AnalysisPagerAdapter(@NonNull Fragment fragment) {
        super(fragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return position == 0 ? new BalanceSheetFragment() : new ProfitLossFragment();
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}
