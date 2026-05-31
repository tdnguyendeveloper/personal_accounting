package com.tdn.personalaccounting.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.SelectCategoryAdapter;
import com.tdn.personalaccounting.model.CategoryWithTranslation;

import java.util.List;

public class SelectCategoryBottomSheet extends BottomSheetDialogFragment {

    public interface OnCategorySelectedListener {
        void onCategorySelected(CategoryWithTranslation category);
    }

    private OnCategorySelectedListener listener;
    private List<CategoryWithTranslation> categories;
    private long selectedCategoryId;
    private SelectCategoryAdapter adapter;

    public static SelectCategoryBottomSheet newInstance(List<CategoryWithTranslation> categories, long selectedId) {
        SelectCategoryBottomSheet fragment = new SelectCategoryBottomSheet();
        fragment.categories = categories;
        fragment.selectedCategoryId = selectedId;
        return fragment;
    }

    public void setListener(OnCategorySelectedListener listener) {
        this.listener = listener;
    }

    @Override
    public int getTheme() {
        return R.style.AppBottomSheetDialogTheme;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_select_category, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.btn_close).setOnClickListener(v -> dismiss());

        RecyclerView recyclerView = view.findViewById(R.id.category_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new SelectCategoryAdapter(requireContext(), category -> {
            if (listener != null) {
                listener.onCategorySelected(category);
            }
            dismiss();
        });
        recyclerView.setAdapter(adapter);

        if (categories != null) {
            adapter.setCategories(categories, selectedCategoryId);
        }

        view.findViewById(R.id.btn_add_category).setOnClickListener(v -> showAddCategoryDialog());
    }

    private void showAddCategoryDialog() {
        AddEditCategoryDialogFragment.newInstance(-1, null)
                .show(getParentFragmentManager(), "add_category");
    }
}
