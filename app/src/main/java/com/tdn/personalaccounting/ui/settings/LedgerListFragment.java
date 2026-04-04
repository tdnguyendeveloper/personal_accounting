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
import com.tdn.personalaccounting.adapter.LedgerAdapter;
import com.tdn.personalaccounting.adapter.pager.LedgerPagerAdapter;
import com.tdn.personalaccounting.model.LedgerWithTranslation;
import com.tdn.personalaccounting.repository.entity.Ledger;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.ui.AddEditLedgerDialogFragment;
import com.tdn.personalaccounting.viewmodel.MainViewModel;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class LedgerListFragment extends Fragment implements LedgerAdapter.OnLedgerActionListener {

    private static final String ARG_LEDGER_GROUP = "ledger_group";
    private LedgerPagerAdapter.LedgerGroup ledgerGroup;
    private LedgerAdapter adapter;
    private MainViewModel viewModel;

    public static LedgerListFragment newInstance(String groupName) {
        LedgerListFragment fragment = new LedgerListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_LEDGER_GROUP, groupName);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            String groupName = getArguments().getString(ARG_LEDGER_GROUP);
            if (groupName != null) {
                ledgerGroup = LedgerPagerAdapter.LedgerGroup.valueOf(groupName);
            }
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_ledger_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView = view.findViewById(R.id.ledgers_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new LedgerAdapter(this);
        recyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        viewModel.getAllLedgers().observe(getViewLifecycleOwner(), ledgers -> {
            if (ledgers != null) {
                List<LedgerWithTranslation> filteredLedgers = ledgers.stream()
                        .filter(this::isLedgerInGroup)
                        .collect(Collectors.toList());
                adapter.setLedgers(filteredLedgers);
            }
        });

        setupSwipeToDelete(recyclerView);
    }

    private boolean isLedgerInGroup(LedgerWithTranslation awt) {
        Ledger.LedgerType type = awt.ledger.getType();
        switch (ledgerGroup) {
            case ASSETS:
                return type == Ledger.LedgerType.CURRENT_ASSET || type == Ledger.LedgerType.FIX_ASSET;
            case LIABILITIES:
                return type == Ledger.LedgerType.CURRENT_LIABILITY || type == Ledger.LedgerType.LONG_TERM_LIABILITY;
            case INCOMES:
                return type == Ledger.LedgerType.INCOME;
            case EXPENSES:
                return type == Ledger.LedgerType.EXPENSE;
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
                if (viewHolder instanceof LedgerAdapter.HeaderViewHolder) return 0;
                return super.getSwipeDirs(recyclerView, viewHolder);
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getBindingAdapterPosition();
                Object item = adapter.getItemAt(position);
                if (item instanceof LedgerWithTranslation) {
                    LedgerWithTranslation awt = (LedgerWithTranslation) item;
                    new AlertDialog.Builder(requireContext())
                            .setTitle(R.string.delete_ledger)
                            .setMessage(R.string.delete_ledger_message)
                            .setPositiveButton(R.string.yes, (dialog, which) -> {
                                CompletableFuture.runAsync(() -> DatabaseClient.getInstance(requireContext()).getAppDatabase().ledgerDao().delete(awt.ledger));
                            })
                            .setNegativeButton(R.string.no, (dialog, which) -> adapter.notifyItemChanged(position))
                            .show();
                }
            }
        });
        itemTouchHelper.attachToRecyclerView(recyclerView);
    }

    @Override
    public void onLedgerClick(LedgerWithTranslation awt) {
        AddEditLedgerDialogFragment.newInstance(awt.ledger.getId(), awt.ledger.getType().name())
                .show(getParentFragmentManager(), "edit_ledger");
    }
}
