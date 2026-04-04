package com.tdn.personalaccounting.ui.analysis;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.pager.AnalysisPagerAdapter;
import com.tdn.personalaccounting.util.DateRangeUtil;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;

import java.util.Calendar;

public class AnalysisFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_analysis, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Initialize default periods if not set
        JournalViewModel journalViewModel = new ViewModelProvider(requireActivity()).get(JournalViewModel.class);
        if (journalViewModel.getNetWorthPeriod().getValue() == null) {
            Calendar cal = Calendar.getInstance();
            long now = cal.getTimeInMillis();
            journalViewModel.setNetWorthDateRange(0, now);
        }
        if (journalViewModel.getSelectedPeriod().getValue() == null) {
            journalViewModel.selectPeriod(DateRangeUtil.PERIOD_THIS_MONTH);
        }

        setupViewPager(view);
    }

    private void setupViewPager(View view) {
        ViewPager2 viewPager = view.findViewById(R.id.analysis_view_pager);
        viewPager.setAdapter(new AnalysisPagerAdapter(this));

        TabLayout tabLayout = view.findViewById(R.id.analysis_tab_layout);
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            tab.setText(position == 0 ? R.string.tab_net_worth : R.string.tab_net_income);
        }).attach();
    }
}
