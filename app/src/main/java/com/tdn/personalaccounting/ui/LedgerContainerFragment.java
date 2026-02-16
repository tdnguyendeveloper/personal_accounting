package com.tdn.personalaccounting.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.ui.dashboard.DashboardFilterController;
import com.tdn.personalaccounting.ui.dashboard.LedgerFragment;
import com.tdn.personalaccounting.ui.journal.TransactionListFragment;
import com.tdn.personalaccounting.viewmodel.BalanceSheetViewModel;
import com.tdn.personalaccounting.viewmodel.GeneralLedgerSummaryViewModel;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;
import com.tdn.personalaccounting.viewmodel.ProfitLossViewModel;

public class LedgerContainerFragment extends Fragment {

    private DashboardFilterController filterController;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_ledger_container, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ViewModelProvider provider = new ViewModelProvider(requireActivity());
        JournalViewModel journalViewModel = provider.get(JournalViewModel.class);
        ProfitLossViewModel profitLossViewModel = provider.get(ProfitLossViewModel.class);
        BalanceSheetViewModel balanceSheetViewModel = provider.get(BalanceSheetViewModel.class);
        GeneralLedgerSummaryViewModel glSummaryViewModel = provider.get(GeneralLedgerSummaryViewModel.class);

        filterController = new DashboardFilterController(this, journalViewModel, profitLossViewModel, balanceSheetViewModel, glSummaryViewModel);
        filterController.setup(view, getViewLifecycleOwner());

        setupViewPager(view);
    }

    private void setupViewPager(View view) {
        ViewPager2 viewPager = view.findViewById(R.id.ledger_view_pager);
        viewPager.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                return position == 0 ? new TransactionListFragment() : new LedgerFragment();
            }

            @Override
            public int getItemCount() {
                return 2;
            }
        });

        TabLayout tabLayout = view.findViewById(R.id.ledger_tab_layout);
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            tab.setText(position == 0 ? R.string.tab_journal : R.string.tab_ledger);
        }).attach();

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                filterController.toggleFilterVisibility(false);
            }
        });
    }
}
