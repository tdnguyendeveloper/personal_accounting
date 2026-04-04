package com.tdn.personalaccounting.ui.ledger;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.ui.DateRangePickerDialog;
import com.tdn.personalaccounting.util.DateRangeUtil;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;

public class LedgerContainerFragment extends Fragment {

    private JournalViewModel journalViewModel;
    private TextView selectedPeriodText;
    private View periodSelectorCard;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_ledger_container, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        journalViewModel = new ViewModelProvider(requireActivity()).get(JournalViewModel.class);
        
        initViews(view);
        setupViewPager(view);
        setupObservers();
    }

    private void initViews(View view) {
        selectedPeriodText = view.findViewById(R.id.selected_period_text);
        periodSelectorCard = view.findViewById(R.id.period_selector_card);

        periodSelectorCard.setOnClickListener(v -> {
            DateRangePickerDialog.show(requireContext(), (start, end) -> {
                journalViewModel.setCustomDateRange(start, end);
            });
        });
    }

    private void setupObservers() {
        journalViewModel.getSelectedPeriod().observe(getViewLifecycleOwner(), period -> {
            if (selectedPeriodText != null) {
                selectedPeriodText.setText(DateRangeUtil.getFormattedPeriod(requireContext(), period));
            }
        });
    }

    private void setupViewPager(View view) {
        ViewPager2 viewPager = view.findViewById(R.id.ledger_view_pager);
        viewPager.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                // Switched: 0 is now Journal (TransactionList), 1 is Ledger
                return position == 0 ? new TransactionListFragment() : new LedgerFragment();
            }

            @Override
            public int getItemCount() {
                return 2;
            }
        });

        TabLayout tabLayout = view.findViewById(R.id.ledger_tab_layout);
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            // Switched titles accordingly
            tab.setText(position == 0 ? R.string.tab_journal : R.string.tab_ledger);
        }).attach();
    }
}
