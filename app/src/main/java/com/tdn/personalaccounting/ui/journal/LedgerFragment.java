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
import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.viewmodel.JournalViewModel;
import com.tdn.personalaccounting.viewmodel.LedgerViewModel;
import com.tdn.personalaccounting.viewmodel.MainViewModel;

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

        journalViewModel.getSelectedPeriod().observe(getViewLifecycleOwner(), period -> {
            viewModel.loadTransactions(accountType, period);
        });

        MainViewModel mainViewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        mainViewModel.getAllAccounts().observe(getViewLifecycleOwner(), accounts -> {
            adapter.setAccounts(accounts);
        });

        mainViewModel.loadDashboardData();
    }
}
