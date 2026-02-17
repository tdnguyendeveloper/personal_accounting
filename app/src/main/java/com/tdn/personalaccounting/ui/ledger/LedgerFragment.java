package com.tdn.personalaccounting.ui.ledger;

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
import com.tdn.personalaccounting.model.AccountWithTranslation;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.ui.AddEditTransactionDialogFragment;
import com.tdn.personalaccounting.util.IconUtils;
import com.tdn.personalaccounting.viewmodel.GeneralLedgerSummaryViewModel;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;
import com.tdn.personalaccounting.viewmodel.LedgerViewModel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LedgerFragment extends Fragment {

    private JournalViewModel journalViewModel;
    private LedgerViewModel ledgerViewModel;
    private GeneralLedgerSummaryViewModel glSummaryViewModel;
    private LedgerEntryAdapter adapter;
    private List<AccountWithTranslation> accounts;
    private boolean isInternalUpdate = false;

    private TextView summaryOpeningBalance, summaryTotalDebits, summaryTotalCredits, summaryClosingBalance;
    private MaterialButtonToggleGroup reportTypeToggleGroup, accountToggleGroup;
    private View accountFilterContainer, generalLedgerView, detailedLedgerContent;
    private LinearLayout assetContainer, liabilityContainer, incomeContainer, expenseContainer;
    private TextView assetsTotal, liabilitiesTotal, incomeTotal, expensesTotal;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_ledger, container, false);
        generalLedgerView = inflater.inflate(R.layout.fragment_general_ledger, (ViewGroup) root, false);
        ((ViewGroup) root).addView(generalLedgerView, 1);
        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViewModels();
        setupFilters(view);
        setupDetailedView(view);
        setupGeneralLedgerView(generalLedgerView);
        setupObservers();

        reportTypeToggleGroup.check(reportTypeToggleGroup.getChildAt(0).getId());
    }

    private void initViewModels() {
        ViewModelProvider activityProvider = new ViewModelProvider(requireActivity());
        journalViewModel = activityProvider.get(JournalViewModel.class);
        glSummaryViewModel = activityProvider.get(GeneralLedgerSummaryViewModel.class);
        ledgerViewModel = new ViewModelProvider(this).get(LedgerViewModel.class);
    }

    private void setupFilters(View view) {
        reportTypeToggleGroup = view.findViewById(R.id.report_type_toggle_group);
        accountToggleGroup = view.findViewById(R.id.account_toggle_group);
        accountFilterContainer = view.findViewById(R.id.account_filter_container);

        String[] types = {"General", "Assets", "Liabilities", "Incomes", "Expenses"};
        int[] labels = {R.string.ledger_report_general, R.string.ledger_report_assets, R.string.ledger_report_liabilities, R.string.ledger_report_incomes, R.string.ledger_report_expenses};
        for (int i = 0; i < types.length; i++) addToggleButton(reportTypeToggleGroup, getString(labels[i]), types[i]);

        reportTypeToggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked && !isInternalUpdate) {
                handleReportTypeSelection((String) group.findViewById(checkedId).getTag());
            }
        });

        accountToggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked && !isInternalUpdate) {
                Long accountId = (Long) group.findViewById(checkedId).getTag();
                journalViewModel.selectAccount(accountId);
                loadDetailedData(accountId);
            }
        });
    }

    private void handleReportTypeSelection(String type) {
        boolean isGeneral = "General".equals(type);
        accountFilterContainer.setVisibility(isGeneral ? View.GONE : View.VISIBLE);
        generalLedgerView.setVisibility(isGeneral ? View.VISIBLE : View.GONE);
        detailedLedgerContent.setVisibility(isGeneral ? View.GONE : View.VISIBLE);
        if (isGeneral) journalViewModel.selectAccount(-1L);
        else updateAccountFilter();
    }

    private void updateAccountFilter() {
        isInternalUpdate = true;
        accountToggleGroup.removeAllViews();
        String selectedType = (String) reportTypeToggleGroup.findViewById(reportTypeToggleGroup.getCheckedButtonId()).getTag();
        
        List<AccountWithTranslation> filtered = new ArrayList<>();
        if (accounts != null) {
            for (AccountWithTranslation awt : accounts) if (matchesType(awt.account, selectedType)) filtered.add(awt);
        }
        
        filtered.sort((a1, a2) -> a1.translatedName.compareToIgnoreCase(a2.translatedName));
        for (AccountWithTranslation a : filtered) addToggleButton(accountToggleGroup, a.translatedName, a.account.getId());

        if (accountToggleGroup.getChildCount() > 0) {
            View first = accountToggleGroup.getChildAt(0);
            accountToggleGroup.check(first.getId());
            journalViewModel.selectAccount((Long) first.getTag());
            loadDetailedData((Long) first.getTag());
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

        adapter.setOnItemClickListener(id -> AddEditTransactionDialogFragment.newInstance(id).show(getParentFragmentManager(), "edit_transaction"));
    }

    private void setupGeneralLedgerView(View view) {
        assetContainer = view.findViewById(R.id.asset_accounts_container);
        liabilityContainer = view.findViewById(R.id.liability_accounts_container);
        incomeContainer = view.findViewById(R.id.income_accounts_container);
        expenseContainer = view.findViewById(R.id.expense_accounts_container);

        assetsTotal = view.findViewById(R.id.assets_total_balance);
        liabilitiesTotal = view.findViewById(R.id.liabilities_total_balance);
        incomeTotal = view.findViewById(R.id.income_total_balance);
        expensesTotal = view.findViewById(R.id.expenses_total_balance);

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
            boolean visible = content.getVisibility() == View.VISIBLE;
            content.setVisibility(visible ? View.GONE : View.VISIBLE);
            icon.animate().rotation(visible ? -90 : 0).setDuration(200).start();
        });
    }

    private void setupObservers() {
        journalViewModel.getAccounts().observe(getViewLifecycleOwner(), list -> {
            this.accounts = list;
            if (reportTypeToggleGroup.getCheckedButtonId() != View.NO_ID) updateAccountFilter();
        });

        glSummaryViewModel.getAssetSummaries().observe(getViewLifecycleOwner(), list -> populateSummaryList(assetContainer, list));
        glSummaryViewModel.getLiabilitySummaries().observe(getViewLifecycleOwner(), list -> populateSummaryList(liabilityContainer, list));
        glSummaryViewModel.getIncomeSummaries().observe(getViewLifecycleOwner(), list -> populateSummaryList(incomeContainer, list));
        glSummaryViewModel.getExpenseSummaries().observe(getViewLifecycleOwner(), list -> populateSummaryList(expenseContainer, list));

        glSummaryViewModel.getTotalAssetsInPeriod().observe(getViewLifecycleOwner(), val -> assetsTotal.setText(formatCurrency(val)));
        glSummaryViewModel.getTotalLiabilitiesInPeriod().observe(getViewLifecycleOwner(), val -> liabilitiesTotal.setText(formatCurrency(val)));
        glSummaryViewModel.getTotalIncomeInPeriod().observe(getViewLifecycleOwner(), val -> incomeTotal.setText(formatCurrency(val)));
        glSummaryViewModel.getTotalExpensesInPeriod().observe(getViewLifecycleOwner(), val -> expensesTotal.setText(formatCurrency(val)));

        ledgerViewModel.getLedgerEntries().observe(getViewLifecycleOwner(), entries -> adapter.setLedgerEntries(entries));
        ledgerViewModel.getLedgerSummary().observe(getViewLifecycleOwner(), this::updateSummaryUI);
    }

    private void populateSummaryList(LinearLayout container, List<AccountSummary> list) {
        container.removeAllViews();
        if (list == null) return;
        for (AccountSummary summary : list) {
            View view = getLayoutInflater().inflate(R.layout.item_general_ledger_account, container, false);
            ((TextView) view.findViewById(R.id.account_name)).setText(summary.translatedName);
            ((TextView) view.findViewById(R.id.opening_balance)).setText(formatCurrency(summary.openingBalance));
            ((TextView) view.findViewById(R.id.debit_total)).setText(formatCurrency(summary.debitTotal));
            ((TextView) view.findViewById(R.id.credit_total)).setText(formatCurrency(summary.creditTotal));
            ((TextView) view.findViewById(R.id.closing_balance)).setText(formatCurrency(summary.closingBalance));

            ImageView iconView = view.findViewById(R.id.account_icon);
            if (iconView != null && summary.account != null) {
                String svgPath = (summary.icon != null) ? summary.icon.getSvgPath() : null;
                int resId = (summary.icon != null) ? summary.icon.getResId() : R.drawable.ic_account_circle;

                iconView.setImageDrawable(IconUtils.getAccountIcon(requireContext(), 
                        svgPath, 
                        resId,
                        summary.account.getType()));
            }

            view.setOnClickListener(v -> {
                reportTypeToggleGroup.check(getToggleIdForType(summary.account.getType()));
                selectAccountInToggleGroup(summary.account.getId());
            });
            container.addView(view);
        }
    }

    private int getToggleIdForType(Account.AccountType type) {
        int idx = 0;
        switch (type) {
            case CURRENT_ASSET: case FIX_ASSET: idx = 1; break;
            case CURRENT_LIABILITY: case LONG_TERM_LIABILITY: idx = 2; break;
            case INCOME: idx = 3; break;
            case EXPENSE: idx = 4; break;
        }
        return reportTypeToggleGroup.getChildAt(idx).getId();
    }

    private void selectAccountInToggleGroup(long id) {
        for (int i = 0; i < accountToggleGroup.getChildCount(); i++) {
            View v = accountToggleGroup.getChildAt(i);
            if (v.getTag() != null && (Long) v.getTag() == id) {
                accountToggleGroup.check(v.getId());
                break;
            }
        }
    }

    private void loadDetailedData(long accountId) {
        String period = journalViewModel.getSelectedPeriod().getValue();
        if (accountId != -1) {
            AccountWithTranslation awt = getAccountById(accountId);
            if (awt != null) ledgerViewModel.loadTransactions(awt.account.getType(), period, accountId);
        }
    }

    private AccountWithTranslation getAccountById(long id) {
        if (accounts == null) return null;
        for (AccountWithTranslation a : accounts) if (a.account.getId() == id) return a;
        return null;
    }

    private void updateSummaryUI(LedgerViewModel.LedgerSummary summary) {
        summaryOpeningBalance.setText(formatCurrency(summary.openingBalance));
        summaryTotalDebits.setText(formatCurrency(summary.totalDebits));
        summaryTotalCredits.setText(formatCurrency(summary.totalCredits));
        summaryClosingBalance.setText(formatCurrency(summary.closingBalance));
    }

    private void addToggleButton(MaterialButtonToggleGroup group, String text, Object tag) {
        MaterialButton button = (MaterialButton) getLayoutInflater().inflate(R.layout.layout_ledger_toggle_button, group, false);
        button.setText(text);
        button.setTag(tag);
        group.addView(button);
    }

    private String formatCurrency(BigDecimal val) {
        return String.format(Locale.getDefault(), getString(R.string.currency_format), val != null ? val : BigDecimal.ZERO);
    }
}
