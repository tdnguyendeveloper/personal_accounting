package com.tdn.personalaccounting.ui.analysis;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class AnalysisPagerAdapter extends FragmentStateAdapter {

    public AnalysisPagerAdapter(@NonNull Fragment fragment) {
        super(fragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return position == 0 ? new BalanceSheetAnalysisFragment() : new ProfitLossAnalysisFragment();
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}
