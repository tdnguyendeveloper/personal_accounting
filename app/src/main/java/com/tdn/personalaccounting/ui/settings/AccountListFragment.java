package com.tdn.personalaccounting.ui.settings;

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
import com.tdn.personalaccounting.adapter.AccountAdapter;
import com.tdn.personalaccounting.adapter.pager.AccountPagerAdapter;
import com.tdn.personalaccounting.model.AccountWithTranslation;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.ui.AddEditAccountDialogFragment;
import com.tdn.personalaccounting.viewmodel.MainViewModel;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class AccountListFragment extends Fragment implements AccountAdapter.OnAccountActionListener {

    private static final String ARG_ACCOUNT_GROUP = "account_group";
    private AccountPagerAdapter.AccountGroup accountGroup;
    private AccountAdapter adapter;
    private MainViewModel viewModel;

    public static AccountListFragment newInstance(String groupName) {
        AccountListFragment fragment = new AccountListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_ACCOUNT_GROUP, groupName);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            String groupName = getArguments().getString(ARG_ACCOUNT_GROUP);
            if (groupName != null) {
                accountGroup = AccountPagerAdapter.AccountGroup.valueOf(groupName);
            }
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
                List<AccountWithTranslation> filteredAccounts = accounts.stream()
                        .filter(this::isAccountInGroup)
                        .collect(Collectors.toList());
                adapter.setAccounts(filteredAccounts);
            }
        });

        setupSwipeToDelete(recyclerView);
    }

    private boolean isAccountInGroup(AccountWithTranslation awt) {
        Account.AccountType type = awt.account.getType();
        switch (accountGroup) {
            case ASSETS:
                return type == Account.AccountType.CURRENT_ASSET || type == Account.AccountType.FIX_ASSET;
            case LIABILITIES:
                return type == Account.AccountType.CURRENT_LIABILITY || type == Account.AccountType.LONG_TERM_LIABILITY;
            case INCOMES:
                return type == Account.AccountType.INCOME;
            case EXPENSES:
                return type == Account.AccountType.EXPENSE;
            default:
                return false;
        }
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
                if (item instanceof AccountWithTranslation) {
                    AccountWithTranslation awt = (AccountWithTranslation) item;
                    new AlertDialog.Builder(requireContext())
                            .setTitle(R.string.delete_account)
                            .setMessage(R.string.delete_account_message)
                            .setPositiveButton(R.string.yes, (dialog, which) -> {
                                CompletableFuture.runAsync(() -> DatabaseClient.getInstance(requireContext()).getAppDatabase().accountDao().delete(awt.account));
                            })
                            .setNegativeButton(R.string.no, (dialog, which) -> adapter.notifyItemChanged(position))
                            .show();
                }
            }
        });
        itemTouchHelper.attachToRecyclerView(recyclerView);
    }

    @Override
    public void onAccountClick(AccountWithTranslation awt) {
        AddEditAccountDialogFragment.newInstance(awt.account.getId(), awt.account.getType().name())
                .show(getParentFragmentManager(), "edit_account");
    }
}
