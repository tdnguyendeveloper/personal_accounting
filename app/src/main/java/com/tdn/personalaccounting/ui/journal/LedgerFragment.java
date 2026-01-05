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
import com.tdn.personalaccounting.viewmodel.LedgerViewModel;
import com.tdn.personalaccounting.viewmodel.MainViewModel;

import java.util.ArrayList;
import java.util.List;

public class LedgerFragment extends Fragment {

    private static final String ARG_ACCOUNT_TYPE = "accountType";

    private LedgerViewModel viewModel;
    private MainViewModel mainViewModel;
    private RecyclerView recyclerView;
    private TransactionWithJournalEntriesAdapter adapter;
    private List<Account> accountList = new ArrayList<>();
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
        recyclerView = root.findViewById(R.id.ledger_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(LedgerViewModel.class);
        mainViewModel = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        mainViewModel.getAllAccounts().observe(getViewLifecycleOwner(), accounts -> {
            accountList.clear();
            accountList.addAll(accounts);
            if (adapter != null) {
                adapter.notifyDataSetChanged();
            }
        });

        viewModel.getTransactions().observe(getViewLifecycleOwner(), transactions -> {
            adapter = new TransactionWithJournalEntriesAdapter(transactions, accountList, getContext());
            recyclerView.setAdapter(adapter);
        });

        if (accountType != null) {
            viewModel.loadTransactionsForAccountType(accountType);
        } else {
            mainViewModel.getRecentTransactions().observe(getViewLifecycleOwner(), transactions -> {
                adapter = new TransactionWithJournalEntriesAdapter(transactions, accountList, getContext());
                recyclerView.setAdapter(adapter);
            });
        }
        mainViewModel.loadDashboardData();
    }
}
