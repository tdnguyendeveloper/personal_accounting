package com.tdn.personalaccounting.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.IconAdapter;
import com.tdn.personalaccounting.adapter.SelectCategoryAdapter;
import com.tdn.personalaccounting.model.CategoryWithTranslation;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SelectCategoryBottomSheet extends BottomSheetDialogFragment {

    public interface OnCategorySelectedListener {
        void onCategorySelected(CategoryWithTranslation category);

        void onAddCategoryRequested(String name, String iconResName, Map<String, String> translations);
    }

    private OnCategorySelectedListener listener;
    private List<CategoryWithTranslation> categories;
    private long selectedCategoryId;
    private SelectCategoryAdapter adapter;

    private static final List<String> CATEGORY_ICONS = Arrays.asList(
            "ic_dashboard_black_24dp", "ic_restaurant", "ic_directions_car",
            "ic_savings", "ic_salary", "ic_payments", "ic_credit_card",
            "ic_home", "ic_book_black_24dp", "ic_assessment_black_24dp"
    );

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
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.layout_add_category, null);
        EditText nameInput = dialogView.findViewById(R.id.category_name_input);
        EditText nameViInput = dialogView.findViewById(R.id.category_name_vi_input);
        RecyclerView iconGrid = dialogView.findViewById(R.id.icon_grid);

        iconGrid.setLayoutManager(new GridLayoutManager(requireContext(), 5));
        IconAdapter iconAdapter = new IconAdapter(requireContext(), CATEGORY_ICONS, iconResName -> {
        });
        iconGrid.setAdapter(iconAdapter);

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext(), R.style.AppMaterialAlertDialogTheme)
                .setView(dialogView)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, (d, w) -> d.dismiss())
                .create();

        dialog.setOnShowListener(d -> {
            MaterialButton saveBtn = (MaterialButton) dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            saveBtn.setOnClickListener(v -> {
                String name = nameInput.getText().toString().trim();
                String nameVi = nameViInput.getText().toString().trim();
                if (name.isEmpty()) {
                    nameInput.setError(getString(R.string.name_required));
                    return;
                }

                if (listener != null) {
                    Map<String, String> translations = new HashMap<>();
                    translations.put("en", name);
                    if (!nameVi.isEmpty()) {
                        translations.put("vi", nameVi);
                    }
                    listener.onAddCategoryRequested(name, (String) iconAdapter.getSelectedItem(), translations);
                }
                dialog.dismiss();
                dismiss();
            });
        });

        dialog.show();
    }
}
