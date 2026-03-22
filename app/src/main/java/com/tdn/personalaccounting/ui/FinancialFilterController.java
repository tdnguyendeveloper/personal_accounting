package com.tdn.personalaccounting.ui;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.LifecycleOwner;

import com.tdn.personalaccounting.util.DateRangeUtil;
import com.tdn.personalaccounting.viewmodel.BalanceSheetViewModel;
import com.tdn.personalaccounting.viewmodel.GeneralLedgerSummaryViewModel;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;
import com.tdn.personalaccounting.viewmodel.ProfitLossViewModel;

public class FinancialFilterController {

    private final Fragment fragment;
    private final JournalViewModel journalViewModel;
    private final ProfitLossViewModel profitLossViewModel;
    private final BalanceSheetViewModel balanceSheetViewModel;
    private final GeneralLedgerSummaryViewModel glSummaryViewModel;

    public FinancialFilterController(Fragment fragment,
                                    JournalViewModel journalViewModel,
                                    ProfitLossViewModel profitLossViewModel,
                                    BalanceSheetViewModel balanceSheetViewModel,
                                    GeneralLedgerSummaryViewModel glSummaryViewModel) {
        this.fragment = fragment;
        this.journalViewModel = journalViewModel;
        this.profitLossViewModel = profitLossViewModel;
        this.balanceSheetViewModel = balanceSheetViewModel;
        this.glSummaryViewModel = glSummaryViewModel;
    }

    public void setup(LifecycleOwner lifecycleOwner) {
        setupObservers(lifecycleOwner);
        initDefaultPeriods();
    }

    private void setupObservers(LifecycleOwner lifecycleOwner) {
        journalViewModel.getSelectedPeriod().observe(lifecycleOwner, period -> {
            if (period == null) return;
            String mode = profitLossViewModel.getSelectedModeLabel().getValue();
            profitLossViewModel.selectPeriod(period, mode);
            glSummaryViewModel.selectPeriod(period);
        });

        journalViewModel.getShowDateRangePicker().observe(lifecycleOwner, unused -> {
            DateRangePickerDialog.show(fragment.requireContext(), (start, end) -> {
                journalViewModel.setCustomDateRange(start, end);
            });
        });
    }

    private void initDefaultPeriods() {
        if (balanceSheetViewModel.getSelectedPeriod().getValue() == null) {
            balanceSheetViewModel.selectPeriod(DateRangeUtil.PERIOD_CURRENT);
        }
        
        String currentPeriod = journalViewModel.getSelectedPeriod().getValue();
        if (currentPeriod == null) {
            // Default to this month
            long now = System.currentTimeMillis();
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.set(java.util.Calendar.DAY_OF_MONTH, 1);
            cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
            cal.set(java.util.Calendar.MINUTE, 0);
            cal.set(java.util.Calendar.SECOND, 0);
            cal.set(java.util.Calendar.MILLISECOND, 0);
            journalViewModel.setCustomDateRange(cal.getTimeInMillis(), now);
        }
    }
}
