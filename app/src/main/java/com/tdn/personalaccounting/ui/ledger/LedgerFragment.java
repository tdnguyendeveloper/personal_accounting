package com.tdn.personalaccounting.ui.ledger;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tdn.personalaccounting.ManageLedgersActivity;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.LedgerEntryAdapter;
import com.tdn.personalaccounting.model.LedgerSummary;
import com.tdn.personalaccounting.model.LedgerWithTranslation;
import com.tdn.personalaccounting.repository.entity.Ledger;
import com.tdn.personalaccounting.ui.AddEditTransactionDialogFragment;
import com.tdn.personalaccounting.ui.DateRangePickerDialog;
import com.tdn.personalaccounting.util.DateRangeUtil;
import com.tdn.personalaccounting.util.IconUtils;
import com.tdn.personalaccounting.util.CurrencyUtils;
import com.tdn.personalaccounting.viewmodel.GeneralLedgerSummaryViewModel;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;
import com.tdn.personalaccounting.viewmodel.LedgerViewModel;
import com.tdn.personalaccounting.viewmodel.SettingsViewModel;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class LedgerFragment extends Fragment {

    private JournalViewModel journalViewModel;
    private LedgerViewModel ledgerViewModel;
    private GeneralLedgerSummaryViewModel glSummaryViewModel;
    private SettingsViewModel settingsViewModel;
    private LedgerEntryAdapter adapter;

    private View detailedLedgerContent, glContainer;
    
    private LinearLayout assetContainer, liabilityContainer, incomeContainer, expenseContainer;
    private View assetHeader, liabilityHeader, incomeHeader, expenseHeader;
    private TextView detailHeaderTitle;
    private ImageView detailHeaderEndIcon;
    
    private TextView detailOpeningBalance, detailClosingBalance, detailTotalDebits, detailTotalCredits;
    private View emptyStateCard;
    private TextView detailPeriodRangeDisplay;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_ledger, container, false);
        glContainer = root.findViewById(R.id.general_ledger_container);
        View generalLedgerView = inflater.inflate(R.layout.fragment_general_ledger, (ViewGroup) glContainer, false);
        ((ViewGroup) glContainer).addView(generalLedgerView);
        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViewModels();
        setupDetailedView(view);
        setupGeneralLedgerView(glContainer.findViewById(R.id.general_ledger_root));
        setupObservers();
        
        initDefaultPeriod();
    }

    private void initViewModels() {
        ViewModelProvider activityProvider = new ViewModelProvider(requireActivity());
        journalViewModel = activityProvider.get(JournalViewModel.class);
        glSummaryViewModel = activityProvider.get(GeneralLedgerSummaryViewModel.class);
        settingsViewModel = activityProvider.get(SettingsViewModel.class);
        ledgerViewModel = new ViewModelProvider(this).get(LedgerViewModel.class);
    }

    private void initDefaultPeriod() {
        if (journalViewModel.getSelectedPeriod().getValue() == null) {
            long now = System.currentTimeMillis();
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.DAY_OF_MONTH, 1);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            journalViewModel.setCustomDateRange(cal.getTimeInMillis(), now);
        }
    }

    private void setupDetailedView(View view) {
        detailedLedgerContent = view.findViewById(R.id.detailed_ledger_content);
        detailHeaderTitle = view.findViewById(R.id.detail_header_title);
        detailHeaderEndIcon = view.findViewById(R.id.detail_header_end_icon);
        View btnBackToGl = view.findViewById(R.id.btn_back_to_gl);
        
        detailOpeningBalance = view.findViewById(R.id.detail_opening_balance);
        detailClosingBalance = view.findViewById(R.id.detail_closing_balance);
        detailTotalDebits = view.findViewById(R.id.detail_total_debits);
        detailTotalCredits = view.findViewById(R.id.detail_total_credits);
        
        emptyStateCard = view.findViewById(R.id.empty_state_card);
        View detailHeaderBar = view.findViewById(R.id.detail_header_bar);

        detailPeriodRangeDisplay = view.findViewById(R.id.detail_period_range_display);
        View detailPeriodSelectorCard = view.findViewById(R.id.detail_period_selector_card);

        RecyclerView recyclerView = view.findViewById(R.id.ledger_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new LedgerEntryAdapter(requireContext());
        recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener(id -> AddEditTransactionDialogFragment.newInstance(id).show(getParentFragmentManager(), "edit_transaction"));
        
        btnBackToGl.setOnClickListener(v -> {
            detailedLedgerContent.setVisibility(View.GONE);
            glContainer.setVisibility(View.VISIBLE);
            setTabLayoutVisibility(View.VISIBLE);
            setPeriodSelectorVisibility(View.VISIBLE);
        });
        
        detailHeaderBar.setOnClickListener(v -> showLedgerSelectionDialog());

        detailPeriodSelectorCard.setOnClickListener(v -> {
            DateRangePickerDialog picker = new DateRangePickerDialog(requireContext(), new DateRangePickerDialog.OnDateRangeSelectedListener() {
                @Override
                public void onDateRangeSelected(long start, long end) {
                    journalViewModel.setCustomDateRange(start, end);
                }

                @Override
                public void onPresetSelected(String presetKey) {
                    journalViewModel.selectPeriod(presetKey);
                }
            });
            picker.setShowSmartComparison(false);
            picker.show();
        });
    }

    private void setTabLayoutVisibility(int visibility) {
        Fragment parent = getParentFragment();
        if (parent != null && parent.getView() != null) {
            View tabLayout = parent.getView().findViewById(R.id.ledger_tab_layout);
            if (tabLayout != null) tabLayout.setVisibility(visibility);
        }
    }

    private void setPeriodSelectorVisibility(int visibility) {
        Fragment parent = getParentFragment();
        if (parent != null && parent.getView() != null) {
            View card = parent.getView().findViewById(R.id.period_selector_card);
            if (card != null) card.setVisibility(visibility);
        }
    }

    private void setupGeneralLedgerView(View view) {
        assetContainer = view.findViewById(R.id.asset_ledgers_container);
        liabilityContainer = view.findViewById(R.id.liability_ledgers_container);
        incomeContainer = view.findViewById(R.id.income_ledgers_container);
        expenseContainer = view.findViewById(R.id.expense_ledgers_container);

        assetHeader = view.findViewById(R.id.section_assets);
        liabilityHeader = view.findViewById(R.id.section_liabilities);
        incomeHeader = view.findViewById(R.id.section_income);
        expenseHeader = view.findViewById(R.id.section_expenses);

        EditText searchLedgerInput = view.findViewById(R.id.search_ledger_input);
        
        searchLedgerInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                glSummaryViewModel.setSearchQuery(s.toString());
            }
        });

        setupSection(assetHeader, getString(R.string.ledger_report_assets).toUpperCase(), getString(R.string.balance_label).toUpperCase(), ContextCompat.getColor(requireContext(), R.color.color_assets), assetContainer);
        setupSection(liabilityHeader, getString(R.string.ledger_report_liabilities).toUpperCase(), getString(R.string.balance_label).toUpperCase(), ContextCompat.getColor(requireContext(), R.color.color_liabilities), liabilityContainer);
        setupSection(incomeHeader, getString(R.string.ledger_report_incomes).toUpperCase(), "MONTHLY REVENUE", ContextCompat.getColor(requireContext(), R.color.color_income), incomeContainer);
        setupSection(expenseHeader, getString(R.string.ledger_report_expenses).toUpperCase(), "MONTHLY SPEND", ContextCompat.getColor(requireContext(), R.color.color_expenses), expenseContainer);
    }

    private void setupSection(View headerView, String title, String balanceLabel, int color, View content) {
        ((TextView) headerView.findViewById(R.id.section_title)).setText(title);
        ((TextView) headerView.findViewById(R.id.section_balance_label)).setText(balanceLabel);
        headerView.findViewById(R.id.section_indicator_bar).setBackgroundColor(color);
        ((TextView) headerView.findViewById(R.id.section_total_amount)).setTextColor(color);
        
        ImageView icon = headerView.findViewById(R.id.section_expand_icon);
        if (icon != null) {
            icon.setImageTintList(ColorStateList.valueOf(color));
            icon.setRotation(-90); // Start closed
        }

        headerView.setOnClickListener(v -> {
            boolean visible = content.getVisibility() == View.VISIBLE;
            content.setVisibility(visible ? View.GONE : View.VISIBLE);
            if (icon != null) {
                icon.animate().rotation(visible ? -90 : 0).setDuration(200).start();
            }
        });
    }

    private void setupObservers() {
        journalViewModel.getSelectedPeriod().observe(getViewLifecycleOwner(), period -> {
             glSummaryViewModel.selectPeriod(period);
             if (detailPeriodRangeDisplay != null) {
                 detailPeriodRangeDisplay.setText(DateRangeUtil.getFormattedPeriod(requireContext(), period, true));
             }
             
             if (detailedLedgerContent.getVisibility() == View.VISIBLE) {
                 long currentLedgerId = ledgerViewModel.getCurrentLedgerId();
                 if (currentLedgerId != -1) {
                     ledgerViewModel.loadTransactions(period, currentLedgerId);
                 }
             }
        });

        glSummaryViewModel.getAssetSummaries().observe(getViewLifecycleOwner(), list -> populateSummaryList(assetContainer, list, ContextCompat.getColor(requireContext(), R.color.color_assets)));
        glSummaryViewModel.getLiabilitySummaries().observe(getViewLifecycleOwner(), list -> populateSummaryList(liabilityContainer, list, ContextCompat.getColor(requireContext(), R.color.color_liabilities)));
        glSummaryViewModel.getIncomeSummaries().observe(getViewLifecycleOwner(), list -> populateSummaryList(incomeContainer, list, ContextCompat.getColor(requireContext(), R.color.color_income)));
        glSummaryViewModel.getExpenseSummaries().observe(getViewLifecycleOwner(), list -> populateSummaryList(expenseContainer, list, ContextCompat.getColor(requireContext(), R.color.color_expenses)));

        glSummaryViewModel.getTotalAssetsInPeriod().observe(getViewLifecycleOwner(), val -> updateSectionBalance(assetHeader, val));
        glSummaryViewModel.getTotalLiabilitiesInPeriod().observe(getViewLifecycleOwner(), val -> updateSectionBalance(liabilityHeader, val));
        glSummaryViewModel.getTotalIncomeInPeriod().observe(getViewLifecycleOwner(), val -> updateSectionBalance(incomeHeader, val));
        glSummaryViewModel.getTotalExpensesInPeriod().observe(getViewLifecycleOwner(), val -> updateSectionBalance(expenseHeader, val));

        ledgerViewModel.getLedgerEntries().observe(getViewLifecycleOwner(), entries -> {
            adapter.setLedgerEntries(entries);
            if (emptyStateCard != null) {
                emptyStateCard.setVisibility(entries == null || entries.isEmpty() ? View.VISIBLE : View.GONE);
            }
        });
        ledgerViewModel.getLedgerSummary().observe(getViewLifecycleOwner(), this::updateDetailedSummaryUI);

        settingsViewModel.getReportingContext().observe(getViewLifecycleOwner(), context -> {
            LedgerViewModel.LedgerSummary summary = ledgerViewModel.getLedgerSummary().getValue();
            if (summary != null) {
                updateDetailedSummaryUI(summary);
            }
            if (getView() != null) {
                // Refresh the general ledger view (headers and list items)
                updateGeneralLedgerUI();
            }
            if (adapter != null) {
                adapter.setReportingContext(context.rate, context.currencyCode);
            }
        });
    }

    private void updateGeneralLedgerUI() {
        // Headers
        updateSectionBalance(assetHeader, glSummaryViewModel.getTotalAssetsInPeriod().getValue());
        updateSectionBalance(liabilityHeader, glSummaryViewModel.getTotalLiabilitiesInPeriod().getValue());
        updateSectionBalance(incomeHeader, glSummaryViewModel.getTotalIncomeInPeriod().getValue());
        updateSectionBalance(expenseHeader, glSummaryViewModel.getTotalExpensesInPeriod().getValue());

        // Lists
        populateSummaryList(assetContainer, glSummaryViewModel.getAssetSummaries().getValue(), ContextCompat.getColor(requireContext(), R.color.color_assets));
        populateSummaryList(liabilityContainer, glSummaryViewModel.getLiabilitySummaries().getValue(), ContextCompat.getColor(requireContext(), R.color.color_liabilities));
        populateSummaryList(incomeContainer, glSummaryViewModel.getIncomeSummaries().getValue(), ContextCompat.getColor(requireContext(), R.color.color_income));
        populateSummaryList(expenseContainer, glSummaryViewModel.getExpenseSummaries().getValue(), ContextCompat.getColor(requireContext(), R.color.color_expenses));
    }

    private void showLedgerSelectionDialog() {
        List<LedgerWithTranslation> ledgers = glSummaryViewModel.getAllLedgers().getValue();
        if (ledgers == null || ledgers.isEmpty()) return;

        long currentId = ledgerViewModel.getCurrentLedgerId();
        SelectLedgerBottomSheet bottomSheet = SelectLedgerBottomSheet.newInstance(ledgers, currentId);
        bottomSheet.setListener(awt -> {
            int themeColor = getThemeColorForLedger(awt.ledger.getType());
            showDetailedLedgerFromLedger(awt, themeColor);
        });
        bottomSheet.show(getChildFragmentManager(), "SELECT_LEDGER");
    }

    private int getThemeColorForLedger(Ledger.LedgerType type) {
        switch (type) {
            case CURRENT_ASSET:
            case FIX_ASSET:
            case EQUITY:
                return ContextCompat.getColor(requireContext(), R.color.color_assets);
            case CURRENT_LIABILITY:
            case LONG_TERM_LIABILITY:
                return ContextCompat.getColor(requireContext(), R.color.color_liabilities);
            case INCOME:
                return ContextCompat.getColor(requireContext(), R.color.color_income);
            case EXPENSE:
            default:
                return ContextCompat.getColor(requireContext(), R.color.color_expenses);
        }
    }

    private void showDetailedLedgerFromLedger(LedgerWithTranslation awt, int themeColor) {
        detailHeaderTitle.setText(awt.translatedName);
        detailHeaderTitle.setTextColor(themeColor);
        
        String svgPath = (awt.icon != null) ? awt.icon.getSvgPath() : null;
        int resId = (awt.icon != null) ? awt.icon.getResId() : R.drawable.ic_account_circle;
        detailHeaderEndIcon.setImageDrawable(IconUtils.getLedgerIcon(requireContext(), svgPath, resId, themeColor));
        detailHeaderEndIcon.setImageTintList(ColorStateList.valueOf(themeColor));

        String period = journalViewModel.getSelectedPeriod().getValue();
        ledgerViewModel.loadTransactions(period, awt.ledger.getId());
        
        glContainer.setVisibility(View.GONE);
        setTabLayoutVisibility(View.GONE);
        setPeriodSelectorVisibility(View.GONE);
        detailedLedgerContent.setVisibility(View.VISIBLE);
    }

    private void updateSectionBalance(View header, BigDecimal balance) {
        ((TextView) header.findViewById(R.id.section_total_amount)).setText(formatCurrency(balance));
    }

    private void populateSummaryList(LinearLayout container, List<LedgerSummary> list, int themeColor) {
        container.removeAllViews();
        if (list == null) return;
        for (LedgerSummary summary : list) {
            View view = getLayoutInflater().inflate(R.layout.item_general_ledger_ledger, container, false);
            ((TextView) view.findViewById(R.id.ledger_name)).setText(summary.translatedName);
            ((TextView) view.findViewById(R.id.opening_balance)).setText(formatCurrencyNoDecimal(summary.openingBalance));
            ((TextView) view.findViewById(R.id.debit_total)).setText(getString(R.string.format_positive_amount, formatCurrencyNoDecimal(summary.debitTotal)));
            ((TextView) view.findViewById(R.id.credit_total)).setText(getString(R.string.format_negative_amount, formatCurrencyNoDecimal(summary.creditTotal)));
            ((TextView) view.findViewById(R.id.closing_balance)).setText(formatCurrencyNoDecimal(summary.closingBalance));

            // Apply semantic colors
            view.findViewById(R.id.ledger_type_accent).setBackgroundColor(themeColor);
            ((TextView) view.findViewById(R.id.closing_balance)).setTextColor(themeColor);

            ImageView iconView = view.findViewById(R.id.ledger_icon);
            if (iconView != null && summary.ledger != null) {
                String svgPath = (summary.icon != null) ? summary.icon.getSvgPath() : null;
                int resId = (summary.icon != null) ? summary.icon.getResId() : R.drawable.ic_account_circle;
                iconView.setImageDrawable(IconUtils.getLedgerIcon(requireContext(), svgPath, resId, themeColor));
            }

            view.setOnClickListener(v -> showDetailedLedger(summary, themeColor));
            container.addView(view);
        }
    }

    private void showDetailedLedger(LedgerSummary summary, int themeColor) {
        detailHeaderTitle.setText(summary.translatedName);
        detailHeaderTitle.setTextColor(themeColor);
        
        String svgPath = (summary.icon != null) ? summary.icon.getSvgPath() : null;
        int resId = (summary.icon != null) ? summary.icon.getResId() : R.drawable.ic_account_circle;
        detailHeaderEndIcon.setImageDrawable(IconUtils.getLedgerIcon(requireContext(), svgPath, resId, themeColor));
        detailHeaderEndIcon.setImageTintList(ColorStateList.valueOf(themeColor));

        String period = journalViewModel.getSelectedPeriod().getValue();
        ledgerViewModel.loadTransactions(period, summary.ledger.getId());
        
        glContainer.setVisibility(View.GONE);
        setTabLayoutVisibility(View.GONE);
        setPeriodSelectorVisibility(View.GONE);
        detailedLedgerContent.setVisibility(View.VISIBLE);
    }

    private void updateDetailedSummaryUI(LedgerViewModel.LedgerSummary summary) {
        detailOpeningBalance.setText(formatCurrencyNoDecimal(summary.openingBalance));
        detailClosingBalance.setText(formatCurrencyNoDecimal(summary.closingBalance));
        detailTotalDebits.setText(getString(R.string.format_positive_amount, formatCurrencyNoDecimal(summary.totalDebits)));
        detailTotalCredits.setText(getString(R.string.format_negative_amount, formatCurrencyNoDecimal(summary.totalCredits)));
    }

    private String formatCurrency(BigDecimal balance) {
        BigDecimal val = balance != null ? balance : BigDecimal.ZERO;
        SettingsViewModel.ReportingContext context = settingsViewModel.getReportingContext().getValue();
        String currencyCode = context != null ? context.currencyCode : "USD";
        BigDecimal rate = context != null ? context.rate : BigDecimal.ONE;
        
        return CurrencyUtils.formatAmount(val.multiply(rate), currencyCode);
    }
    
    private String formatCurrencyNoDecimal(BigDecimal val) {
        BigDecimal amount = val != null ? val : BigDecimal.ZERO;
        SettingsViewModel.ReportingContext context = settingsViewModel.getReportingContext().getValue();
        String currencyCode = context != null ? context.currencyCode : "USD";
        BigDecimal rate = context != null ? context.rate : BigDecimal.ONE;

        return CurrencyUtils.formatAmount(amount.multiply(rate), currencyCode);
    }
}
