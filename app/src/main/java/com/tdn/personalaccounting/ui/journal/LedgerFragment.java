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
import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.persistance.DatabaseClient;
import com.tdn.personalaccounting.persistance.TransactionWithJournalEntries;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;
import com.tdn.personalaccounting.viewmodel.LedgerViewModel;
import com.tdn.personalaccounting.viewmodel.MainViewModel;

import java.util.concurrent.CompletableFuture;

public class LedgerFragment extends Fragment {

    private static final String ARG_ACCOUNT_TYPE = "accountType";

    private LedgerViewModel viewModel;
    private JournalViewModel journalViewModel;
    private TransactionWithJournalEntriesAdapter adapter;
    private Account.AccountType accountType;

    public static LedgerFragment newInstance(Account.AccountType accountType) {
        LedgerFragment fragment = new LedgerFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_ACCOUNT_TYPE, accountType);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            accountType = (Account.AccountType) getArguments().getSerializable(ARG_ACCOUNT_TYPE);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_ledger, container, false);
        RecyclerView recyclerView = root.findViewById(R.id.ledger_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new TransactionWithJournalEntriesAdapter(getContext());
        recyclerView.setAdapter(adapter);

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
                if (position == RecyclerView.NO_POSITION) {
                    return;
                }
                TransactionWithJournalEntries transaction = (TransactionWithJournalEntries) adapter.getItemAt(position);
                new AlertDialog.Builder(getContext())
                        .setTitle(R.string.delete_transaction_title)
                        .setMessage(R.string.delete_transaction_message)
                        .setPositiveButton(R.string.yes, (dialog, which) -> {
                            CompletableFuture.runAsync(() -> {
                                DatabaseClient.getInstance(getContext()).getAppDatabase().transactionDao().delete(transaction.transaction);
                            });
                        })
                        .setNegativeButton(R.string.no, (dialog, which) -> adapter.notifyItemChanged(position))
                        .show();
            }
        });

        itemTouchHelper.attachToRecyclerView(recyclerView);

        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(LedgerViewModel.class);
        journalViewModel = new ViewModelProvider(requireActivity()).get(JournalViewModel.class);

        viewModel.getTransactions().observe(getViewLifecycleOwner(), transactions -> {
            adapter.setTransactions(transactions);
        });

        journalViewModel.getSelectedPeriod().observe(getViewLifecycleOwner(), period -> loadData());
        journalViewModel.getSelectedAccountId().observe(getViewLifecycleOwner(), accountId -> loadData());

        MainViewModel mainViewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
//        mainViewModel.getAllAccounts().observe(getViewLifecycleOwner(), accounts -> {
//            adapter.setAccounts(accounts);
//        });
    }

    private void loadData() {
        String period = journalViewModel.getSelectedPeriod().getValue();
        Long accountId = journalViewModel.getSelectedAccountId().getValue();
        if (accountId == null) {
            accountId = -1L;
        }
        viewModel.loadTransactions(accountType, period, accountId);
    }
}
