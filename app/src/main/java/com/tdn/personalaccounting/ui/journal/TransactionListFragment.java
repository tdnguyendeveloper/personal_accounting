package com.tdn.personalaccounting.ui.journal;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.TransactionWithJournalEntriesAdapter;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.entity.TransactionWithJournalEntries;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;
import com.tdn.personalaccounting.viewmodel.LedgerViewModel;

import java.util.concurrent.CompletableFuture;

public class TransactionListFragment extends Fragment {

    private JournalViewModel journalViewModel;
    private LedgerViewModel ledgerViewModel;
    private TransactionWithJournalEntriesAdapter adapter;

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

        RecyclerView recyclerView = view.findViewById(R.id.ledger_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new TransactionWithJournalEntriesAdapter(requireContext());
        recyclerView.setAdapter(adapter);

        journalViewModel.getAccounts().observe(getViewLifecycleOwner(), accountList -> {
            adapter.setAccounts(accountList);
        });

        ledgerViewModel.getTransactions().observe(getViewLifecycleOwner(), transactions -> adapter.setTransactions(transactions));

        journalViewModel.getSelectedPeriod().observe(getViewLifecycleOwner(), period -> loadData());

        setupSwipeToDelete(recyclerView);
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
        // Journal always shows all accounts
        ledgerViewModel.loadTransactions(null, period, -1L);
    }
}
