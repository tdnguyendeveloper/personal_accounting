package com.tdn.personalaccounting.ui.ledger;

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

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.LedgerEntryAdapter;
import com.tdn.personalaccounting.model.AccountSummary;
import com.tdn.personalaccounting.model.AccountWithTranslation;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.ui.AddEditTransactionDialogFragment;
import com.tdn.personalaccounting.ui.DateRangePickerDialog;
import com.tdn.personalaccounting.util.IconUtils;
import com.tdn.personalaccounting.viewmodel.GeneralLedgerSummaryViewModel;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;
import com.tdn.personalaccounting.viewmodel.LedgerViewModel;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LedgerFragment extends Fragment {

    private JournalViewModel journalViewModel;
    private LedgerViewModel ledgerViewModel;
    private GeneralLedgerSummaryViewModel glSummaryViewModel;
    private LedgerEntryAdapter adapter;

    private View generalLedgerView, detailedLedgerContent, glContainer;
    
    private LinearLayout assetContainer, liabilityContainer, incomeContainer, expenseContainer;
    private View assetHeader, liabilityHeader, incomeHeader, expenseHeader;
    private TextView selectedPeriodText, detailSelectedPeriodText, detailHeaderTitle;
    private ImageView detailHeaderEndIcon;
    private View periodSelectorCard, detailPeriodSelectorCard, btnBackToGl;
    private View detailHeaderBar;
    private EditText searchLedgerInput;
    
    private TextView detailOpeningBalance, detailClosingBalance, detailTotalDebits, detailTotalCredits;
    private View emptyStateCard;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_ledger, container, false);
        glContainer = root.findViewById(R.id.general_ledger_container);
        generalLedgerView = inflater.inflate(R.layout.fragment_general_ledger, (ViewGroup) glContainer, false);
        ((ViewGroup) glContainer).addView(generalLedgerView);
        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViewModels();
        setupDetailedView(view);
        setupGeneralLedgerView(generalLedgerView);
        setupObservers();
        
        initDefaultPeriod();
    }

    private void initViewModels() {
        ViewModelProvider activityProvider = new ViewModelProvider(requireActivity());
        journalViewModel = activityProvider.get(JournalViewModel.class);
        glSummaryViewModel = activityProvider.get(GeneralLedgerSummaryViewModel.class);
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
        btnBackToGl = view.findViewById(R.id.btn_back_to_gl);
        
        detailSelectedPeriodText = view.findViewById(R.id.detail_selected_period_text);
        detailPeriodSelectorCard = view.findViewById(R.id.detail_period_selector_card);
        
        detailOpeningBalance = view.findViewById(R.id.detail_opening_balance);
        detailClosingBalance = view.findViewById(R.id.detail_closing_balance);
        detailTotalDebits = view.findViewById(R.id.detail_total_debits);
        detailTotalCredits = view.findViewById(R.id.detail_total_credits);
        
        emptyStateCard = view.findViewById(R.id.empty_state_card);
        detailHeaderBar = view.findViewById(R.id.detail_header_bar);

        RecyclerView recyclerView = view.findViewById(R.id.ledger_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new LedgerEntryAdapter(requireContext());
        recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener(id -> AddEditTransactionDialogFragment.newInstance(id).show(getParentFragmentManager(), "edit_transaction"));
        
        btnBackToGl.setOnClickListener(v -> {
            detailedLedgerContent.setVisibility(View.GONE);
            glContainer.setVisibility(View.VISIBLE);
            setTabLayoutVisibility(View.VISIBLE);
        });
        
        detailPeriodSelectorCard.setOnClickListener(v -> journalViewModel.getShowDateRangePicker().call());
        detailHeaderBar.setOnClickListener(v -> showLedgerSelectionDialog());
    }

    private void setTabLayoutVisibility(int visibility) {
        Fragment parent = getParentFragment();
        if (parent != null && parent.getView() != null) {
            View tabLayout = parent.getView().findViewById(R.id.ledger_tab_layout);
            if (tabLayout != null) tabLayout.setVisibility(visibility);
        }
    }

    private void setupGeneralLedgerView(View view) {
        assetContainer = view.findViewById(R.id.asset_accounts_container);
        liabilityContainer = view.findViewById(R.id.liability_accounts_container);
        incomeContainer = view.findViewById(R.id.income_accounts_container);
        expenseContainer = view.findViewById(R.id.expense_accounts_container);

        assetHeader = view.findViewById(R.id.section_assets);
        liabilityHeader = view.findViewById(R.id.section_liabilities);
        incomeHeader = view.findViewById(R.id.section_income);
        expenseHeader = view.findViewById(R.id.section_expenses);

        selectedPeriodText = view.findViewById(R.id.selected_period_text);
        periodSelectorCard = view.findViewById(R.id.period_selector_card);
        searchLedgerInput = view.findViewById(R.id.search_ledger_input);
        
        periodSelectorCard.setOnClickListener(v -> journalViewModel.getShowDateRangePicker().call());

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
        headerView.setOnClickListener(v -> {
            boolean visible = content.getVisibility() == View.VISIBLE;
            content.setVisibility(visible ? View.GONE : View.VISIBLE);
            icon.animate().rotation(visible ? -90 : 0).setDuration(200).start();
        });
    }

    private void setupObservers() {
        journalViewModel.getSelectedPeriod().observe(getViewLifecycleOwner(), period -> {
             String formatted = formatPeriod(period);
             if (selectedPeriodText != null) selectedPeriodText.setText(formatted);
             if (detailSelectedPeriodText != null) detailSelectedPeriodText.setText(formatted);
             glSummaryViewModel.selectPeriod(period);
             
             if (detailedLedgerContent.getVisibility() == View.VISIBLE) {
                 long currentAccountId = ledgerViewModel.getCurrentAccountId();
                 if (currentAccountId != -1) {
                     ledgerViewModel.loadTransactions(period, currentAccountId);
                 }
             }
        });

        journalViewModel.getShowDateRangePicker().observe(getViewLifecycleOwner(), unused -> {
            DateRangePickerDialog.show(requireContext(), (start, end) -> {
                journalViewModel.setCustomDateRange(start, end);
            });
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
    }

    private void showLedgerSelectionDialog() {
        List<AccountWithTranslation> accounts = glSummaryViewModel.getAllAccounts().getValue();
        if (accounts == null || accounts.isEmpty()) return;

        long currentId = ledgerViewModel.getCurrentAccountId();
        SelectAccountBottomSheet bottomSheet = SelectAccountBottomSheet.newInstance(accounts, currentId);
        bottomSheet.setListener(awt -> {
            int themeColor = getThemeColorForAccount(awt.account.getType());
            showDetailedLedgerFromAccount(awt, themeColor);
        });
        bottomSheet.show(getChildFragmentManager(), "SELECT_ACCOUNT");
    }

    private int getThemeColorForAccount(Account.AccountType type) {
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
                return ContextCompat.getColor(requireContext(), R.color.color_expenses);
            default:
                return ContextCompat.getColor(requireContext(), R.color.color_income);
        }
    }

    private void showDetailedLedgerFromAccount(AccountWithTranslation awt, int themeColor) {
        detailHeaderTitle.setText(awt.translatedName);
        detailHeaderTitle.setTextColor(themeColor);
        
        String svgPath = (awt.icon != null) ? awt.icon.getSvgPath() : null;
        int resId = (awt.icon != null) ? awt.icon.getResId() : R.drawable.ic_account_circle;
        detailHeaderEndIcon.setImageDrawable(IconUtils.getAccountIcon(requireContext(), svgPath, resId, themeColor));
        detailHeaderEndIcon.setImageTintList(ColorStateList.valueOf(themeColor));

        String period = journalViewModel.getSelectedPeriod().getValue();
        ledgerViewModel.loadTransactions(period, awt.account.getId());
        
        glContainer.setVisibility(View.GONE);
        setTabLayoutVisibility(View.GONE);
        detailedLedgerContent.setVisibility(View.VISIBLE);
    }

    private String formatPeriod(String period) {
        if (period == null || !period.contains("-")) return period;
        try {
            String[] dates = period.split("-");
            long start = Long.parseLong(dates[0]);
            long end = Long.parseLong(dates[1]);
            SimpleDateFormat sdf = new SimpleDateFormat("MMM d", Locale.getDefault());
            SimpleDateFormat yearSdf = new SimpleDateFormat("yyyy", Locale.getDefault());
            return sdf.format(new Date(start)) + " - " + sdf.format(new Date(end)) + ", " + yearSdf.format(new Date(end));
        } catch (Exception e) { return period; }
    }

    private void updateSectionBalance(View header, BigDecimal balance) {
        ((TextView) header.findViewById(R.id.section_total_amount)).setText(formatCurrency(balance));
    }

    private void populateSummaryList(LinearLayout container, List<AccountSummary> list, int themeColor) {
        container.removeAllViews();
        if (list == null) return;
        for (AccountSummary summary : list) {
            View view = getLayoutInflater().inflate(R.layout.item_general_ledger_account, container, false);
            ((TextView) view.findViewById(R.id.account_name)).setText(summary.translatedName);
            ((TextView) view.findViewById(R.id.opening_balance)).setText(formatCurrencyNoDecimal(summary.openingBalance));
            ((TextView) view.findViewById(R.id.debit_total)).setText(getString(R.string.format_positive_amount, formatCurrencyNoDecimal(summary.debitTotal)));
            ((TextView) view.findViewById(R.id.credit_total)).setText(getString(R.string.format_negative_amount, formatCurrencyNoDecimal(summary.creditTotal)));
            ((TextView) view.findViewById(R.id.closing_balance)).setText(formatCurrencyNoDecimal(summary.closingBalance));

            // Apply semantic colors
            view.findViewById(R.id.account_type_accent).setBackgroundColor(themeColor);
            ((TextView) view.findViewById(R.id.closing_balance)).setTextColor(themeColor);

            ImageView iconView = view.findViewById(R.id.account_icon);
            if (iconView != null && summary.account != null) {
                String svgPath = (summary.icon != null) ? summary.icon.getSvgPath() : null;
                int resId = (summary.icon != null) ? summary.icon.getResId() : R.drawable.ic_account_circle;
                iconView.setImageDrawable(IconUtils.getAccountIcon(requireContext(), svgPath, resId, themeColor));
            }

            view.setOnClickListener(v -> showDetailedLedger(summary, themeColor));
            container.addView(view);
        }
    }

    private void showDetailedLedger(AccountSummary summary, int themeColor) {
        detailHeaderTitle.setText(summary.translatedName);
        detailHeaderTitle.setTextColor(themeColor);
        
        String svgPath = (summary.icon != null) ? summary.icon.getSvgPath() : null;
        int resId = (summary.icon != null) ? summary.icon.getResId() : R.drawable.ic_account_circle;
        detailHeaderEndIcon.setImageDrawable(IconUtils.getAccountIcon(requireContext(), svgPath, resId, themeColor));
        detailHeaderEndIcon.setImageTintList(ColorStateList.valueOf(themeColor));

        String period = journalViewModel.getSelectedPeriod().getValue();
        ledgerViewModel.loadTransactions(period, summary.account.getId());
        
        glContainer.setVisibility(View.GONE);
        setTabLayoutVisibility(View.GONE);
        detailedLedgerContent.setVisibility(View.VISIBLE);
    }

    private void updateDetailedSummaryUI(LedgerViewModel.LedgerSummary summary) {
        detailOpeningBalance.setText(formatCurrencyNoDecimal(summary.openingBalance));
        detailClosingBalance.setText(formatCurrencyNoDecimal(summary.closingBalance));
        detailTotalDebits.setText(getString(R.string.format_positive_amount, formatCurrencyNoDecimal(summary.totalDebits)));
        detailTotalCredits.setText(getString(R.string.format_negative_amount, formatCurrencyNoDecimal(summary.totalCredits)));
    }

    private String formatCurrency(BigDecimal balance) {
        if (balance == null) return "$0";
        return String.format(Locale.getDefault(), "$%,.0f", balance.abs());
    }
    
    private String formatCurrencyNoDecimal(BigDecimal val) {
        return String.format(Locale.getDefault(), "$%,d", val != null ? val.intValue() : 0);
    }
}
