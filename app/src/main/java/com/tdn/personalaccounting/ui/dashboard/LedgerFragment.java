package com.tdn.personalaccounting.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.LedgerEntryAdapter;
import com.tdn.personalaccounting.model.AccountSummary;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.ui.AddEditTransactionDialogFragment;
import com.tdn.personalaccounting.ui.DateRangePickerDialog;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;
import com.tdn.personalaccounting.viewmodel.LedgerViewModel;
import com.tdn.personalaccounting.viewmodel.MainViewModel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LedgerFragment extends Fragment {

    private JournalViewModel journalViewModel;
    private LedgerViewModel ledgerViewModel;
    private MainViewModel mainViewModel;
    private LedgerEntryAdapter adapter;
    private List<Account> accounts;
    private boolean isInternalUpdate = false;

    private TextView summaryOpeningBalance, summaryTotalDebits, summaryTotalCredits, summaryClosingBalance;
    private MaterialButtonToggleGroup reportTypeToggleGroup;
    private MaterialButtonToggleGroup accountToggleGroup;
    private View accountFilterContainer;

    private View generalLedgerView;
    private View detailedLedgerContent;
    private LinearLayout assetAccountsContainer, liabilityAccountsContainer, incomeAccountsContainer, expenseAccountsContainer;
    private TextView assetsTotalBalance, liabilitiesTotalBalance, incomeTotalBalance, expensesTotalBalance;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_ledger, container, false);
        
        ViewGroup containerGroup = (ViewGroup) root;
        generalLedgerView = inflater.inflate(R.layout.fragment_general_ledger, containerGroup, false);
        containerGroup.addView(generalLedgerView, 1); 

        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        journalViewModel = new ViewModelProvider(requireActivity()).get(JournalViewModel.class);
        ledgerViewModel = new ViewModelProvider(this).get(LedgerViewModel.class);
        mainViewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        setupFilters(view);
        setupDetailedView(view);
        setupGeneralLedgerView(generalLedgerView);

        journalViewModel.getAccounts().observe(getViewLifecycleOwner(), accountList -> {
            this.accounts = accountList;
            if (reportTypeToggleGroup.getCheckedButtonId() != View.NO_ID) {
                updateAccountFilter();
            }
        });

        journalViewModel.getShowDateRangePicker().observe(getViewLifecycleOwner(), unused -> {
            DateRangePickerDialog.show(getChildFragmentManager(), (startMillis, endMillis) -> {
                journalViewModel.setCustomDateRange(startMillis, endMillis);
                loadDetailedDataForCurrentSelection();
            });
        });

        mainViewModel.getAssetSummaries().observe(getViewLifecycleOwner(), list -> populateSummaryList(assetAccountsContainer, list));
        mainViewModel.getLiabilitySummaries().observe(getViewLifecycleOwner(), list -> populateSummaryList(liabilityAccountsContainer, list));
        mainViewModel.getIncomeSummaries().observe(getViewLifecycleOwner(), list -> populateSummaryList(incomeAccountsContainer, list));
        mainViewModel.getExpenseSummaries().observe(getViewLifecycleOwner(), list -> populateSummaryList(expenseAccountsContainer, list));

        mainViewModel.getTotalAssetsInPeriod().observe(getViewLifecycleOwner(), val -> assetsTotalBalance.setText(formatCurrency(val)));
        mainViewModel.getTotalLiabilitiesInPeriod().observe(getViewLifecycleOwner(), val -> liabilitiesTotalBalance.setText(formatCurrency(val)));
        mainViewModel.getTotalIncomeInPeriod().observe(getViewLifecycleOwner(), val -> incomeTotalBalance.setText(formatCurrency(val)));
        mainViewModel.getTotalExpensesInPeriod().observe(getViewLifecycleOwner(), val -> expensesTotalBalance.setText(formatCurrency(val)));

        reportTypeToggleGroup.check(reportTypeToggleGroup.getChildAt(0).getId());
    }

    private void loadDetailedDataForCurrentSelection() {
        if (detailedLedgerContent.getVisibility() == View.VISIBLE) {
            int checkedId = accountToggleGroup.getCheckedButtonId();
            if (checkedId != View.NO_ID) {
                Long accountId = (Long) accountToggleGroup.findViewById(checkedId).getTag();
                loadDetailedData(accountId);
            }
        }
    }

    private void setupFilters(View view) {
        reportTypeToggleGroup = view.findViewById(R.id.report_type_toggle_group);
        accountToggleGroup = view.findViewById(R.id.account_toggle_group);
        accountFilterContainer = view.findViewById(R.id.account_filter_container);

        addToggleButton(reportTypeToggleGroup, getString(R.string.ledger_report_general), "General", false);
        addToggleButton(reportTypeToggleGroup, getString(R.string.ledger_report_assets), "Assets", false);
        addToggleButton(reportTypeToggleGroup, getString(R.string.ledger_report_liabilities), "Liabilities", false);
        addToggleButton(reportTypeToggleGroup, getString(R.string.ledger_report_incomes), "Incomes", false);
        addToggleButton(reportTypeToggleGroup, getString(R.string.ledger_report_expenses), "Expenses", false);

        reportTypeToggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked || isInternalUpdate) return;
            MaterialButton button = group.findViewById(checkedId);
            String type = (String) button.getTag();
            handleReportTypeSelection(type);
        });

        accountToggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked || isInternalUpdate) return;
            MaterialButton button = group.findViewById(checkedId);
            Long accountId = (Long) button.getTag();
            journalViewModel.selectAccount(accountId);
            loadDetailedData(accountId);
        });
    }

    private void handleReportTypeSelection(String type) {
        if (type.equals("General")) {
            accountFilterContainer.setVisibility(View.GONE);
            generalLedgerView.setVisibility(View.VISIBLE);
            detailedLedgerContent.setVisibility(View.GONE);
            journalViewModel.selectAccount(-1L);
        } else {
            accountFilterContainer.setVisibility(View.VISIBLE);
            generalLedgerView.setVisibility(View.GONE);
            detailedLedgerContent.setVisibility(View.VISIBLE);
            updateAccountFilter();
        }
    }

    private void updateAccountFilter() {
        isInternalUpdate = true;
        accountToggleGroup.removeAllViews();
        String selectedType = (String) reportTypeToggleGroup.findViewById(reportTypeToggleGroup.getCheckedButtonId()).getTag();
        
        List<Account> filtered = new ArrayList<>();
        if (accounts != null) {
            for (Account a : accounts) {
                if (matchesType(a, selectedType)) filtered.add(a);
            }
        }
        
        filtered.sort((a1, a2) -> a1.getName().compareToIgnoreCase(a2.getName()));
        for (Account a : filtered) {
            addToggleButton(accountToggleGroup, a.getName(), a.getId(), false);
        }

        if (accountToggleGroup.getChildCount() > 0) {
            accountToggleGroup.check(accountToggleGroup.getChildAt(0).getId());
            Long firstId = (Long) accountToggleGroup.getChildAt(0).getTag();
            journalViewModel.selectAccount(firstId);
            loadDetailedData(firstId);
        }
        isInternalUpdate = false;
    }

    private boolean matchesType(Account a, String type) {
        switch (type) {
            case "Assets": return a.getType() == Account.AccountType.CURRENT_ASSET || a.getType() == Account.AccountType.FIX_ASSET;
            case "Liabilities": return a.getType() == Account.AccountType.CURRENT_LIABILITY || a.getType() == Account.AccountType.LONG_TERM_LIABILITY;
            case "Incomes": return a.getType() == Account.AccountType.INCOME;
            case "Expenses": return a.getType() == Account.AccountType.EXPENSE;
            default: return false;
        }
    }

    private void setupDetailedView(View view) {
        detailedLedgerContent = view.findViewById(R.id.detailed_ledger_content);
        summaryOpeningBalance = view.findViewById(R.id.summary_opening_balance);
        summaryTotalDebits = view.findViewById(R.id.summary_total_debits);
        summaryTotalCredits = view.findViewById(R.id.summary_total_credits);
        summaryClosingBalance = view.findViewById(R.id.summary_closing_balance);

        RecyclerView recyclerView = view.findViewById(R.id.ledger_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new LedgerEntryAdapter(requireContext());
        recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener(transactionId -> {
            AddEditTransactionDialogFragment dialog = AddEditTransactionDialogFragment.newInstance(transactionId);
            dialog.show(getParentFragmentManager(), "edit_transaction");
        });

        ledgerViewModel.getLedgerEntries().observe(getViewLifecycleOwner(), entries -> adapter.setLedgerEntries(entries));
        ledgerViewModel.getLedgerSummary().observe(getViewLifecycleOwner(), this::updateSummaryUI);
    }

    private void setupGeneralLedgerView(View view) {
        assetAccountsContainer = view.findViewById(R.id.asset_accounts_container);
        liabilityAccountsContainer = view.findViewById(R.id.liability_accounts_container);
        incomeAccountsContainer = view.findViewById(R.id.income_accounts_container);
        expenseAccountsContainer = view.findViewById(R.id.expense_accounts_container);

        assetsTotalBalance = view.findViewById(R.id.assets_total_balance);
        liabilitiesTotalBalance = view.findViewById(R.id.liabilities_total_balance);
        incomeTotalBalance = view.findViewById(R.id.income_total_balance);
        expensesTotalBalance = view.findViewById(R.id.expenses_total_balance);

        setupAccordion(view, R.id.assets_header, R.id.assets_card, R.id.assets_expand_icon);
        setupAccordion(view, R.id.liabilities_header, R.id.liabilities_card, R.id.liabilities_expand_icon);
        setupAccordion(view, R.id.income_header, R.id.income_card, R.id.income_expand_icon);
        setupAccordion(view, R.id.expenses_header, R.id.expenses_card, R.id.expenses_expand_icon);
    }

    private void setupAccordion(View root, int headerId, int contentId, int iconId) {
        View header = root.findViewById(headerId);
        View content = root.findViewById(contentId);
        ImageView icon = root.findViewById(iconId);
        header.setOnClickListener(v -> {
            boolean isVisible = content.getVisibility() == View.VISIBLE;
            content.setVisibility(isVisible ? View.GONE : View.VISIBLE);
            icon.animate().rotation(isVisible ? -90 : 0).setDuration(200).start();
        });
    }

    private void populateSummaryList(LinearLayout container, List<AccountSummary> list) {
        if (container == null || list == null) return;
        container.removeAllViews();
        for (AccountSummary item : list) {
            if (item == null) continue;
            View itemView = getLayoutInflater().inflate(R.layout.item_general_ledger_account, container, false);
            ((TextView) itemView.findViewById(R.id.account_name)).setText(item.account.getName());
            ((TextView) itemView.findViewById(R.id.opening_balance)).setText(formatCurrency(item.openingBalance));
            ((TextView) itemView.findViewById(R.id.debit_total)).setText(formatCurrency(item.debitTotal));
            ((TextView) itemView.findViewById(R.id.credit_total)).setText(formatCurrency(item.creditTotal));
            ((TextView) itemView.findViewById(R.id.closing_balance)).setText(formatCurrency(item.closingBalance));

            itemView.setOnClickListener(v -> navigateToDetailedAccount(item.account));
            container.addView(itemView);
        }
    }

    private void navigateToDetailedAccount(Account account) {
        String typeLabel = getReportTypeForAccount(account);
        isInternalUpdate = true;
        
        for (int i = 0; i < reportTypeToggleGroup.getChildCount(); i++) {
            MaterialButton btn = (MaterialButton) reportTypeToggleGroup.getChildAt(i);
            if (typeLabel.equals(btn.getTag())) {
                reportTypeToggleGroup.check(btn.getId());
                break;
            }
        }
        
        accountFilterContainer.setVisibility(View.VISIBLE);
        generalLedgerView.setVisibility(View.GONE);
        detailedLedgerContent.setVisibility(View.VISIBLE);
        
        updateAccountFilterInternal(account.getId());
        isInternalUpdate = false;
    }

    private void updateAccountFilterInternal(long targetAccountId) {
        accountToggleGroup.removeAllViews();
        String selectedType = (String) reportTypeToggleGroup.findViewById(reportTypeToggleGroup.getCheckedButtonId()).getTag();
        List<Account> filtered = new ArrayList<>();
        if (accounts != null) {
            for (Account a : accounts) {
                if (matchesType(a, selectedType)) filtered.add(a);
            }
        }
        filtered.sort((a1, a2) -> a1.getName().compareToIgnoreCase(a2.getName()));
        
        for (Account a : filtered) {
            addToggleButton(accountToggleGroup, a.getName(), a.getId(), a.getId() == targetAccountId);
        }
        
        journalViewModel.selectAccount(targetAccountId);
        loadDetailedData(targetAccountId);
    }

    private String getReportTypeForAccount(Account a) {
        if (a.getType() == Account.AccountType.CURRENT_ASSET || a.getType() == Account.AccountType.FIX_ASSET) return "Assets";
        if (a.getType() == Account.AccountType.CURRENT_LIABILITY || a.getType() == Account.AccountType.LONG_TERM_LIABILITY) return "Liabilities";
        if (a.getType() == Account.AccountType.INCOME) return "Incomes";
        return "Expenses";
    }

    private void updateSummaryUI(LedgerViewModel.LedgerSummary summary) {
        if (summary == null) return;
        summaryOpeningBalance.setText(formatCurrency(summary.openingBalance));
        summaryTotalDebits.setText(formatCurrency(summary.totalDebits));
        summaryTotalCredits.setText(formatCurrency(summary.totalCredits));
        summaryClosingBalance.setText(formatCurrency(summary.closingBalance));
    }

    private String formatCurrency(BigDecimal amount) {
        return String.format(Locale.getDefault(), getString(R.string.currency_format), amount != null ? amount : BigDecimal.ZERO);
    }

    private void loadDetailedData(long accountId) {
        String period = journalViewModel.getSelectedPeriod().getValue();
        ledgerViewModel.loadTransactions(null, period, accountId);
    }

    private void addToggleButton(MaterialButtonToggleGroup group, String label, Object tag, boolean checked) {
        MaterialButton button = new MaterialButton(requireContext(), null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        button.setId(View.generateViewId());
        button.setText(label);
        button.setTag(tag);
        button.setCheckable(true);
        button.setPadding(24, 0, 24, 0);
        button.setTextSize(11);
        group.addView(button);
        if (checked) group.check(button.getId());
    }
}
