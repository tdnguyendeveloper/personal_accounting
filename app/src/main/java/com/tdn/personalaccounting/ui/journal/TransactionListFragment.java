package com.tdn.personalaccounting.ui.journal;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.TransactionWithJournalEntriesAdapter;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.entity.TransactionWithJournalEntries;
import com.tdn.personalaccounting.util.PeriodFilterHelper;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;
import com.tdn.personalaccounting.viewmodel.LedgerViewModel;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;

public class TransactionListFragment extends Fragment {

    private PeriodFilterHelper periodFilterHelper;
    private MaterialButtonToggleGroup accountToggleGroup;
    private JournalViewModel journalViewModel;
    private LedgerViewModel ledgerViewModel;
    private TransactionWithJournalEntriesAdapter adapter;
    private List<Account> accounts;
    private Account.AccountType currentTypeFilter = null;
    private boolean isPopulating = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_transaction_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        journalViewModel = new ViewModelProvider(requireActivity()).get(JournalViewModel.class);
        ledgerViewModel = new ViewModelProvider(this).get(LedgerViewModel.class);

        MaterialButtonToggleGroup periodTypeToggleGroup = view.findViewById(R.id.period_type_toggle_group);
        MaterialButtonToggleGroup periodToggleGroup = view.findViewById(R.id.period_toggle_group);
        MaterialButton customDateButton = view.findViewById(R.id.custom_date_button);
        accountToggleGroup = view.findViewById(R.id.account_toggle_group);

        View quarterlyBtn = view.findViewById(R.id.btn_quarterly);
        if (quarterlyBtn != null) {
            quarterlyBtn.setVisibility(View.GONE);
        }

        periodFilterHelper = new PeriodFilterHelper(requireContext(), 
                periodTypeToggleGroup, periodToggleGroup,
                R.id.btn_weekly, R.id.btn_monthly, View.NO_ID, R.id.btn_yearly, R.id.btn_all_time, R.id.custom_date_button,
                journalViewModel::selectPeriod);

        RecyclerView recyclerView = view.findViewById(R.id.ledger_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new TransactionWithJournalEntriesAdapter(requireContext());
        recyclerView.setAdapter(adapter);

        accountToggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isPopulating || !isChecked) return;
            
            MaterialButton button = group.findViewById(checkedId);
            if (button != null) {
                Object tag = button.getTag();
                if (tag instanceof Long) {
                    journalViewModel.selectAccount((Long) tag);
                } else if (tag instanceof Account.AccountType) {
                    currentTypeFilter = (Account.AccountType) tag;
                    journalViewModel.selectAccount(-1L);
                    loadData(); // Force load for the new type
                    accountToggleGroup.post(this::populateAccountToggles);
                } else if ("BACK".equals(tag)) {
                    currentTypeFilter = null;
                    journalViewModel.selectAccount(-1L);
                    loadData(); // Force load for "All"
                    accountToggleGroup.post(this::populateAccountToggles);
                }
            }
        });

        customDateButton.setOnClickListener(v -> showDateRangePicker());

        journalViewModel.getAccounts().observe(getViewLifecycleOwner(), accountList -> {
            this.accounts = accountList;
            adapter.setAccounts(accountList);
            populateAccountToggles();
        });

        ledgerViewModel.getTransactions().observe(getViewLifecycleOwner(), transactions -> adapter.setTransactions(transactions));

        journalViewModel.getSelectedPeriod().observe(getViewLifecycleOwner(), period -> loadData());
        journalViewModel.getSelectedAccountId().observe(getViewLifecycleOwner(), accountId -> {
            loadData();
            // Refresh checked state if selection changes elsewhere
            populateAccountToggles();
        });

        setupSwipeToDelete(recyclerView);

        // Initialize with Monthly
        periodTypeToggleGroup.check(R.id.btn_monthly);
    }

    private void setupSwipeToDelete(RecyclerView recyclerView) {
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public int getSwipeDirs(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
                if (viewHolder instanceof TransactionWithJournalEntriesAdapter.HeaderViewHolder) {
                    return 0;
                }
                return super.getSwipeDirs(recyclerView, viewHolder);
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getBindingAdapterPosition();
                if (position == RecyclerView.NO_POSITION) return;

                Object item = adapter.getItemAt(position);
                if (item instanceof TransactionWithJournalEntries) {
                    TransactionWithJournalEntries transaction = (TransactionWithJournalEntries) item;
                    new AlertDialog.Builder(requireContext())
                            .setTitle(R.string.delete_transaction_title)
                            .setMessage(R.string.delete_transaction_message)
                            .setPositiveButton(R.string.yes, (dialog, which) -> CompletableFuture.runAsync(() -> DatabaseClient.getInstance(requireContext()).getAppDatabase().transactionDao().delete(transaction.transaction)))
                            .setNegativeButton(R.string.no, (dialog, which) -> adapter.notifyItemChanged(position))
                            .show();
                }
            }
        });
        itemTouchHelper.attachToRecyclerView(recyclerView);
    }

    private void loadData() {
        String period = journalViewModel.getSelectedPeriod().getValue();
        Long accountId = journalViewModel.getSelectedAccountId().getValue();
        if (accountId == null) {
            accountId = -1L;
        }
        ledgerViewModel.loadTransactions(currentTypeFilter, period, accountId);
    }

    private void addToggleButton(MaterialButtonToggleGroup group, String label, Object tag, boolean checked) {
        MaterialButton button = new MaterialButton(requireContext(), null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        button.setId(View.generateViewId());
        button.setText(label);
        button.setTag(tag);
        button.setCheckable(true);
        button.setPadding(24, 0, 24, 0);
        button.setTextSize(12);
        group.addView(button);
        if (checked) {
            group.check(button.getId());
        }
    }

    private void populateAccountToggles() {
        if (accountToggleGroup == null || isPopulating) return;
        isPopulating = true;
        accountToggleGroup.removeAllViews();
        
        Long selectedId = journalViewModel.getSelectedAccountId().getValue();
        if (selectedId == null) selectedId = -1L;

        if (currentTypeFilter == null) {
            // Level 1: "All" and Account Types
            addToggleButton(accountToggleGroup, getString(R.string.all_accounts), -1L, selectedId == -1L);
            
            if (accounts != null && !accounts.isEmpty()) {
                Map<Account.AccountType, Boolean> types = new TreeMap<>();
                for (Account a : accounts) {
                    boolean isTypeActive = types.getOrDefault(a.getType(), false);
                    if (a.getId() == selectedId) {
                        isTypeActive = true;
                    }
                    types.put(a.getType(), isTypeActive);
                }

                for (Map.Entry<Account.AccountType, Boolean> entry : types.entrySet()) {
                    addToggleButton(accountToggleGroup, entry.getKey().toString(), entry.getKey(), entry.getValue());
                }
            }
        } else {
            // Level 2: Back button and accounts of currentTypeFilter
            addToggleButton(accountToggleGroup, "← " + currentTypeFilter.toString(), "BACK", false);
            
            if (accounts != null) {
                List<Account> filtered = new ArrayList<>();
                for (Account a : accounts) {
                    if (a.getType() == currentTypeFilter) {
                        filtered.add(a);
                    }
                }
                Collections.sort(filtered, (a1, a2) -> a1.getName().compareToIgnoreCase(a2.getName()));
                
                for (Account account : filtered) {
                    addToggleButton(accountToggleGroup, account.getName(), account.getId(), selectedId == account.getId());
                }
            }
        }
        isPopulating = false;
    }

    private void showDateRangePicker() {
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_date_range_picker, null);
        DatePicker startDatePicker = dialogView.findViewById(R.id.start_date_picker);
        DatePicker endDatePicker = dialogView.findViewById(R.id.end_date_picker);

        new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setTitle(R.string.select_date_range)
                .setPositiveButton(R.string.ok, (dialog, which) -> {
                    Calendar start = Calendar.getInstance();
                    start.set(startDatePicker.getYear(), startDatePicker.getMonth(), startDatePicker.getDayOfMonth(), 0, 0, 0);
                    Calendar end = Calendar.getInstance();
                    end.set(endDatePicker.getYear(), endDatePicker.getMonth(), endDatePicker.getDayOfMonth(), 23, 59, 59);
                    
                    periodFilterHelper.setCustomRange(start.getTimeInMillis(), end.getTimeInMillis());
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
