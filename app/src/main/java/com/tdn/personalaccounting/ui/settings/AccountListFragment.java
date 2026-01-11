package com.tdn.personalaccounting.ui.settings;

import android.content.Intent;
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

import com.tdn.personalaccounting.AddEditAccountActivity;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.AccountAdapter;
import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.persistance.DatabaseClient;
import com.tdn.personalaccounting.viewmodel.MainViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class AccountListFragment extends Fragment implements AccountAdapter.OnAccountActionListener {

    private static final String ARG_ACCOUNT_TYPE = "account_type";
    private Account.AccountType accountType;
    private AccountAdapter adapter;
    private MainViewModel viewModel;

    public static AccountListFragment newInstance(Account.AccountType type) {
        AccountListFragment fragment = new AccountListFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_ACCOUNT_TYPE, type);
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
        return inflater.inflate(R.layout.fragment_account_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView = view.findViewById(R.id.accounts_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new AccountAdapter(this);
        recyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        viewModel.getAllAccounts().observe(getViewLifecycleOwner(), accounts -> {
            if (accounts != null) {
                List<Account> filteredAccounts = accounts.stream()
                        .filter(a -> a.getType() == accountType)
                        .collect(Collectors.toList());
                // We pass the filtered list to the adapter. 
                // Since we are filtering by type, we don't need headers inside the fragment.
                // But the current AccountAdapter is built for grouped items.
                // Let's use a simpler version or update setAccounts.
                adapter.setAccounts(filteredAccounts);
            }
        });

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
                if (viewHolder instanceof AccountAdapter.HeaderViewHolder) return 0;
                return super.getSwipeDirs(recyclerView, viewHolder);
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getBindingAdapterPosition();
                Object item = adapter.getItemAt(position);
                if (item instanceof Account) {
                    Account account = (Account) item;
                    new AlertDialog.Builder(requireContext())
                            .setTitle(R.string.delete_account)
                            .setMessage(R.string.delete_account_message)
                            .setPositiveButton(R.string.yes, (dialog, which) -> {
                                CompletableFuture.runAsync(() -> DatabaseClient.getInstance(requireContext()).getAppDatabase().accountDao().delete(account));
                            })
                            .setNegativeButton(R.string.no, (dialog, which) -> adapter.notifyItemChanged(position))
                            .show();
                }
            }
        });
        itemTouchHelper.attachToRecyclerView(recyclerView);
    }

    @Override
    public void onAccountClick(Account account) {
        Intent intent = new Intent(requireContext(), AddEditAccountActivity.class);
        intent.putExtra("account_id", account.getId());
        startActivity(intent);
    }
}
