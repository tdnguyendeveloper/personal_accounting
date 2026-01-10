package com.tdn.personalaccounting.ui.journal;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.TransactionWithJournalEntriesAdapter;
import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.persistance.DatabaseClient;
import com.tdn.personalaccounting.persistance.TransactionWithJournalEntries;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;
import com.tdn.personalaccounting.viewmodel.LedgerViewModel;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public class TransactionListFragment extends Fragment {

    private ChipGroup periodTypeChipGroup;
    private ChipGroup periodChipGroup;
    private ChipGroup accountChipGroup;
    private JournalViewModel journalViewModel;
    private LedgerViewModel ledgerViewModel;
    private TransactionWithJournalEntriesAdapter adapter;
    private List<Account> accounts;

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

        periodTypeChipGroup = view.findViewById(R.id.period_type_chip_group);
        periodChipGroup = view.findViewById(R.id.period_chip_group);
        ImageButton customDateButton = view.findViewById(R.id.custom_date_button);
        accountChipGroup = view.findViewById(R.id.account_chip_group);

        RecyclerView recyclerView = view.findViewById(R.id.ledger_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new TransactionWithJournalEntriesAdapter(requireContext());
        recyclerView.setAdapter(adapter);

        setupPeriodTypeChips();
        
        periodChipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            Chip chip = group.findViewById(checkedId);
            if (chip != null) {
                String tag = (String) chip.getTag();
                if (tag != null) {
                    journalViewModel.selectPeriod(tag);
                }
            }
        });

        accountChipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            Chip chip = group.findViewById(checkedId);
            if (chip != null) {
                Long accountId = (Long) chip.getTag();
                if (accountId != null) {
                    journalViewModel.selectAccount(accountId);
                }
            }
        });

        customDateButton.setOnClickListener(v -> showDateRangePicker());

        journalViewModel.getAccounts().observe(getViewLifecycleOwner(), accountList -> {
            this.accounts = accountList;
            adapter.setAccounts(accountList);
            populateAccountChips();
        });

        ledgerViewModel.getTransactions().observe(getViewLifecycleOwner(), transactions -> adapter.setTransactions(transactions));

        journalViewModel.getSelectedPeriod().observe(getViewLifecycleOwner(), period -> loadData());
        journalViewModel.getSelectedAccountId().observe(getViewLifecycleOwner(), accountId -> loadData());

        setupSwipeToDelete(recyclerView);

        // Initialize with Monthly
        periodTypeChipGroup.check(R.id.chip_monthly);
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
        ledgerViewModel.loadTransactions(null, period, accountId);
    }

    private void setupPeriodTypeChips() {
        periodTypeChipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chip_weekly) {
                populateWeeklyChips();
            } else if (checkedId == R.id.chip_monthly) {
                populateMonthlyChips();
            } else if (checkedId == R.id.chip_yearly) {
                populateYearlyChips();
            } else if (checkedId == R.id.chip_all_time) {
                journalViewModel.selectPeriod("ALL_TIME");
                periodChipGroup.removeAllViews();
            }
        });
    }

    private void populateWeeklyChips() {
        periodChipGroup.removeAllViews();
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("MMM d", Locale.getDefault());

        for (int i = 0; i < 8; i++) {
            Calendar startOfWeek = (Calendar) cal.clone();
            startOfWeek.set(Calendar.DAY_OF_WEEK, startOfWeek.getFirstDayOfWeek());
            Calendar endOfWeek = (Calendar) startOfWeek.clone();
            endOfWeek.add(Calendar.DAY_OF_YEAR, 6);

            String label = i == 0 ? getString(R.string.this_week) : sdf.format(startOfWeek.getTime()) + " - " + sdf.format(endOfWeek.getTime());
            String tag = startOfWeek.getTimeInMillis() + "-" + endOfWeek.getTimeInMillis();
            
            addPeriodChip(label, tag, i == 0);
            cal.add(Calendar.WEEK_OF_YEAR, -1);
        }
    }

    private void populateMonthlyChips() {
        periodChipGroup.removeAllViews();
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());

        for (int i = 0; i < 12; i++) {
            String label = i == 0 ? getString(R.string.this_month) : sdf.format(cal.getTime());
            
            Calendar startOfMonth = (Calendar) cal.clone();
            startOfMonth.set(Calendar.DAY_OF_MONTH, 1);
            Calendar endOfMonth = (Calendar) cal.clone();
            endOfMonth.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
            
            String tag = startOfMonth.getTimeInMillis() + "-" + endOfMonth.getTimeInMillis();
            addPeriodChip(label, tag, i == 0);
            cal.add(Calendar.MONTH, -1);
        }
    }

    private void populateYearlyChips() {
        periodChipGroup.removeAllViews();
        Calendar cal = Calendar.getInstance();
        for (int i = 0; i < 5; i++) {
            int year = cal.get(Calendar.YEAR);
            String label = i == 0 ? getString(R.string.this_year) : String.valueOf(year);
            
            Calendar startOfYear = (Calendar) cal.clone();
            startOfYear.set(Calendar.MONTH, Calendar.JANUARY);
            startOfYear.set(Calendar.DAY_OF_MONTH, 1);
            Calendar endOfYear = (Calendar) cal.clone();
            endOfYear.set(Calendar.MONTH, Calendar.DECEMBER);
            endOfYear.set(Calendar.DAY_OF_MONTH, 31);

            String tag = startOfYear.getTimeInMillis() + "-" + endOfYear.getTimeInMillis();
            addPeriodChip(label, tag, i == 0);
            cal.add(Calendar.YEAR, -1);
        }
    }

    private void addPeriodChip(String label, String tag, boolean checked) {
        Chip chip = (Chip) getLayoutInflater().inflate(R.layout.layout_chip_choice, periodChipGroup, false);
        chip.setId(View.generateViewId());
        chip.setText(label);
        chip.setTag(tag);
        periodChipGroup.addView(chip);
        if (checked) {
            periodChipGroup.check(chip.getId());
        }
    }

    private void populateAccountChips() {
        accountChipGroup.removeAllViews();
        Chip allChip = (Chip) getLayoutInflater().inflate(R.layout.layout_chip_choice, accountChipGroup, false);
        allChip.setId(View.generateViewId());
        allChip.setText(R.string.all_accounts);
        allChip.setTag(-1L);
        accountChipGroup.addView(allChip);

        if (accounts != null) {
            for (Account account : accounts) {
                Chip chip = (Chip) getLayoutInflater().inflate(R.layout.layout_chip_choice, accountChipGroup, false);
                chip.setId(View.generateViewId());
                chip.setText(account.getName());
                chip.setTag(account.getId());
                accountChipGroup.addView(chip);
            }
        }
        accountChipGroup.check(allChip.getId());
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
                    journalViewModel.selectPeriod(start.getTimeInMillis() + "-" + end.getTimeInMillis());
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
