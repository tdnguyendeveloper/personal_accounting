package com.tdn.personalaccounting.ui.journal;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.TransactionWithJournalEntriesAdapter;
import com.tdn.personalaccounting.viewmodel.MainViewModel;

public class TransactionListFragment extends Fragment {

    private MainViewModel viewModel;
    private RecyclerView recyclerView;
    private TransactionWithJournalEntriesAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_transaction_list, container, false);
        recyclerView = root.findViewById(R.id.transaction_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        viewModel.getRecentTransactions().observe(getViewLifecycleOwner(), transactions -> {
            if (transactions != null && viewModel.getAllAccounts().getValue() != null) {
                adapter = new TransactionWithJournalEntriesAdapter(transactions, viewModel.getAllAccounts().getValue(), requireContext());
                recyclerView.setAdapter(adapter);
            }
        });

        viewModel.getAllAccounts().observe(getViewLifecycleOwner(), accounts -> {
            if (accounts != null && viewModel.getRecentTransactions().getValue() != null) {
                adapter = new TransactionWithJournalEntriesAdapter(viewModel.getRecentTransactions().getValue(), accounts, requireContext());
                recyclerView.setAdapter(adapter);
            }
        });
    }
}
