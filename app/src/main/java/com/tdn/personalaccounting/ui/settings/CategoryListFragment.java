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
import com.tdn.personalaccounting.adapter.CategoryAdapter;
import com.tdn.personalaccounting.adapter.pager.CategoryPagerAdapter;
import com.tdn.personalaccounting.model.CategoryWithTranslation;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.entity.Category;
import com.tdn.personalaccounting.ui.AddEditCategoryDialogFragment;
import com.tdn.personalaccounting.viewmodel.MainViewModel;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public class CategoryListFragment extends Fragment implements CategoryAdapter.OnCategoryActionListener {

    private static final String ARG_CATEGORY_GROUP = "category_group";
    private CategoryPagerAdapter.CategoryGroup categoryGroup;
    private CategoryAdapter adapter;
    private MainViewModel viewModel;

    public static CategoryListFragment newInstance(String groupName) {
        CategoryListFragment fragment = new CategoryListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CATEGORY_GROUP, groupName);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            String groupName = getArguments().getString(ARG_CATEGORY_GROUP);
            if (groupName != null) {
                categoryGroup = CategoryPagerAdapter.CategoryGroup.valueOf(groupName);
            }
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_ledger_list, container, false); // Reuse fragment_ledger_list.xml
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView = view.findViewById(R.id.ledgers_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new CategoryAdapter(this);
        recyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        
        Category.CategoryType type;
        switch (categoryGroup) {
            case INCOME: type = Category.CategoryType.INCOME; break;
            case TRANSFER: type = Category.CategoryType.TRANSFER; break;
            case EXPENSE:
            default: type = Category.CategoryType.EXPENSE; break;
        }

        DatabaseClient.getInstance(requireContext()).getAppDatabase().categoryDao()
                .getByTypeWithTranslation(Locale.getDefault().getLanguage(), type)
                .observe(getViewLifecycleOwner(), categories -> {
                    if (categories != null) {
                        adapter.submitList(categories);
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
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getBindingAdapterPosition();
                CategoryWithTranslation cwt = adapter.getCurrentList().get(position);
                new AlertDialog.Builder(requireContext())
                        .setTitle(R.string.action_delete)
                        .setMessage("Are you sure you want to delete this category?")
                        .setPositiveButton(R.string.yes, (dialog, which) -> {
                            CompletableFuture.runAsync(() -> DatabaseClient.getInstance(requireContext()).getAppDatabase().categoryDao().delete(cwt.category));
                        })
                        .setNegativeButton(R.string.no, (dialog, which) -> adapter.notifyItemChanged(position))
                        .show();
            }
        });
        itemTouchHelper.attachToRecyclerView(recyclerView);
    }

    @Override
    public void onCategoryClick(CategoryWithTranslation category) {
        AddEditCategoryDialogFragment.newInstance(category.category.getId(), category.category.getType().name())
                .show(getParentFragmentManager(), "edit_category");
    }
}
