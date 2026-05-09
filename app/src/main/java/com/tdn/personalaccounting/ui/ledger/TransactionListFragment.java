package com.tdn.personalaccounting.ui.ledger;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.TransactionWithJournalEntriesAdapter;
import com.tdn.personalaccounting.model.ReportingContext;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.entity.TransactionWithJournalEntries;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;
import com.tdn.personalaccounting.viewmodel.LedgerViewModel;
import com.tdn.personalaccounting.viewmodel.SettingsViewModel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.concurrent.CompletableFuture;

public class TransactionListFragment extends Fragment {

    private JournalViewModel journalViewModel;
    private LedgerViewModel ledgerViewModel;
    private SettingsViewModel settingsViewModel;
    private TransactionWithJournalEntriesAdapter adapter;

    private TextView totalInflowValue, totalOutflowValue;
    private TextView inflowTrendPercent, outflowTrendPercent;
    private ImageView inflowTrendIcon, outflowTrendIcon;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_transaction_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        journalViewModel = new ViewModelProvider(requireActivity()).get(JournalViewModel.class);
        settingsViewModel = new ViewModelProvider(requireActivity()).get(SettingsViewModel.class);
        ledgerViewModel = new ViewModelProvider(this).get(LedgerViewModel.class);

        initViews(view);
        setupRecyclerView(view);
        setupObservers();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (journalViewModel != null) {
            journalViewModel.refresh();
        }
        loadData();
    }

    private void initViews(View view) {
        totalInflowValue = view.findViewById(R.id.total_inflow_value);
        totalOutflowValue = view.findViewById(R.id.total_outflow_value);

        inflowTrendPercent = view.findViewById(R.id.inflow_trend_percent);
        outflowTrendPercent = view.findViewById(R.id.outflow_trend_percent);
        inflowTrendIcon = view.findViewById(R.id.inflow_trend_icon);
        outflowTrendIcon = view.findViewById(R.id.outflow_trend_icon);
    }

    private void setupRecyclerView(View view) {
        RecyclerView recyclerView = view.findViewById(R.id.ledger_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new TransactionWithJournalEntriesAdapter(requireContext());
        recyclerView.setAdapter(adapter);
        setupSwipeToDelete(recyclerView);
    }

    private void setupObservers() {
        journalViewModel.getLedgers().observe(getViewLifecycleOwner(), ledgerList -> {
            adapter.setLedgers(ledgerList);
        });

        ledgerViewModel.getTransactions().observe(getViewLifecycleOwner(), transactions -> {
            adapter.setTransactions(transactions);
        });

        journalViewModel.getSelectedPeriod().observe(getViewLifecycleOwner(), period -> {
            loadData();
        });

        journalViewModel.getIncome().observe(getViewLifecycleOwner(), income -> {
            if (income != null && totalInflowValue != null) {
                totalInflowValue.setText(formatCurrency(income));
                updateInflowTrend();
            }
        });

        journalViewModel.getExpenses().observe(getViewLifecycleOwner(), expenses -> {
            if (expenses != null && totalOutflowValue != null) {
                totalOutflowValue.setText(formatCurrency(expenses));
                updateOutflowTrend();
            }
        });

        journalViewModel.getPrevIncome().observe(getViewLifecycleOwner(), prev -> updateInflowTrend());
        journalViewModel.getPrevExpenses().observe(getViewLifecycleOwner(), prev -> updateOutflowTrend());

        settingsViewModel.getReportingContext().observe(getViewLifecycleOwner(), context -> {
            if (adapter != null) {
                adapter.setReportingContext(context.rate, context.currencyCode);
            }
            if (journalViewModel.getIncome().getValue() != null) {
                totalInflowValue.setText(formatCurrency(journalViewModel.getIncome().getValue()));
            }
            if (journalViewModel.getExpenses().getValue() != null) {
                totalOutflowValue.setText(formatCurrency(journalViewModel.getExpenses().getValue()));
            }
        });
    }

    private void updateInflowTrend() {
        BigDecimal current = journalViewModel.getIncome().getValue();
        BigDecimal previous = journalViewModel.getPrevIncome().getValue();
        applyTrend(inflowTrendPercent, inflowTrendIcon, current, previous, true);
    }

    private void updateOutflowTrend() {
        BigDecimal current = journalViewModel.getExpenses().getValue();
        BigDecimal previous = journalViewModel.getPrevExpenses().getValue();
        applyTrend(outflowTrendPercent, outflowTrendIcon, current, previous, false);
    }

    private void applyTrend(TextView text, ImageView icon, BigDecimal current, BigDecimal previous, boolean isIncome) {
        if (text == null || icon == null || current == null || previous == null) return;

        if (previous.compareTo(BigDecimal.ZERO) == 0) {
            text.setText("0.0%");
            icon.setVisibility(View.GONE);
            return;
        }

        BigDecimal diff = current.subtract(previous);
        BigDecimal percent = diff.multiply(new BigDecimal(100)).divide(previous.abs(), 1, RoundingMode.HALF_UP);

        String sign = percent.compareTo(BigDecimal.ZERO) > 0 ? "+" : "";
        text.setText(sign + percent.toString() + "%");

        boolean isIncrease = percent.compareTo(BigDecimal.ZERO) > 0;
        boolean isDecrease = percent.compareTo(BigDecimal.ZERO) < 0;

        icon.setVisibility(View.VISIBLE);
        if (isIncrease) {
            icon.setImageResource(R.drawable.ic_trending_up);
        } else if (isDecrease) {
            icon.setImageResource(R.drawable.ic_trending_down);
        } else {
            icon.setVisibility(View.GONE);
        }

        int color;
        if (isIncome) {
            color = isIncrease ? ContextCompat.getColor(requireContext(), R.color.color_income) : (isDecrease ? ContextCompat.getColor(requireContext(), R.color.color_expenses) : ContextCompat.getColor(requireContext(), R.color.text_gray));
        } else {
            color = isIncrease ? ContextCompat.getColor(requireContext(), R.color.color_expenses) : (isDecrease ? ContextCompat.getColor(requireContext(), R.color.color_income) : ContextCompat.getColor(requireContext(), R.color.text_gray));
        }

        text.setTextColor(color);
        icon.setColorFilter(color);
    }

    private String formatCurrency(BigDecimal amount) {
        BigDecimal val = amount != null ? amount : BigDecimal.ZERO;
        ReportingContext context = settingsViewModel.getReportingContext().getValue();
        String code = context != null ? context.currencyCode : "USD";
        BigDecimal repRate = context != null ? context.rate : BigDecimal.ONE;
        return com.tdn.personalaccounting.util.CurrencyUtils.formatAmount(val.multiply(repRate), code);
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
                            .setPositiveButton(R.string.yes, (dialog, which) -> CompletableFuture.runAsync(() -> {
                                DatabaseClient.getInstance(requireContext()).getAppDatabase().transactionDao().delete(transaction.transaction);
                                new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                                    if (journalViewModel != null) journalViewModel.refresh();
                                });
                            }))
                            .setNegativeButton(R.string.no, (dialog, which) -> adapter.notifyItemChanged(position))
                            .show();
                }
            }
        });
        itemTouchHelper.attachToRecyclerView(recyclerView);
    }

    private void loadData() {
        String period = journalViewModel.getSelectedPeriod().getValue();
        // Journal always shows all ledgers
        ledgerViewModel.loadTransactions(period, -1L);
    }
}
