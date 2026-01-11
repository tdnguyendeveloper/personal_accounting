package com.tdn.personalaccounting.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.DashboardPagerAdapter;

public class DashboardFragment extends Fragment {

    private DashboardPagerAdapter dashboardPagerAdapter;
    private ViewPager2 viewPager;
    private TabLayout tabLayout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dashboardPagerAdapter = new DashboardPagerAdapter(this);
        viewPager = view.findViewById(R.id.dashboard_view_pager);
        viewPager.setAdapter(dashboardPagerAdapter);

        tabLayout = view.findViewById(R.id.dashboard_tab_layout);
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> {
                    switch (position) {
                        case 0:
                            tab.setText(R.string.tab_net_worth);
                            break;
                        case 1:
                            tab.setText(R.string.tab_net_income);
                            break;
                        case 2:
                            tab.setText(R.string.tab_journal);
                            break;
                    }
                }
        ).attach();
    }
}
