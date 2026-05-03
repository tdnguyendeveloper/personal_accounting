package com.tdn.personalaccounting.ui;

import android.app.Dialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.IconAdapter;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.entity.Category;
import com.tdn.personalaccounting.repository.entity.CategoryTranslation;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class AddEditCategoryDialogFragment extends DialogFragment {

    private EditText nameInput, nameEnInput, nameViInput;
    private AutoCompleteTextView typeAutocomplete;
    private RecyclerView iconGrid;
    private Button saveButton, cancelButton;
    private TextView dialogTitle;
    private IconAdapter iconAdapter;

    private long categoryId = -1;
    private String defaultTypeStr = null;

    private static final List<String> CATEGORY_ICONS = Arrays.asList("ic_dashboard_black_24dp", "ic_restaurant", "ic_directions_car", "ic_savings", "ic_salary", "ic_payments", "ic_credit_card", "ic_home", "ic_book_black_24dp", "ic_assessment_black_24dp");

    public static AddEditCategoryDialogFragment newInstance(long categoryId, String defaultType) {
        AddEditCategoryDialogFragment fragment = new AddEditCategoryDialogFragment();
        Bundle args = new Bundle();
        args.putLong("category_id", categoryId);
        args.putString("default_category_type", defaultType);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.layout_add_category, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dialogTitle = view.findViewById(R.id.dialog_title);
        nameInput = view.findViewById(R.id.category_name_input);
        nameEnInput = view.findViewById(R.id.category_name_en_input);
        nameViInput = view.findViewById(R.id.category_name_vi_input);
        typeAutocomplete = view.findViewById(R.id.category_type_autocomplete);
        iconGrid = view.findViewById(R.id.icon_grid);
        saveButton = view.findViewById(R.id.save_button);
        cancelButton = view.findViewById(R.id.cancel_button);

        if (getArguments() != null) {
            categoryId = getArguments().getLong("category_id", -1);
            defaultTypeStr = getArguments().getString("default_category_type");
        }

        dialogTitle.setText(categoryId == -1 ? R.string.new_category : R.string.edit_category);

        ArrayAdapter<Category.CategoryType> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, Category.CategoryType.values());
        typeAutocomplete.setAdapter(adapter);

        iconGrid.setLayoutManager(new GridLayoutManager(requireContext(), 5));
        iconAdapter = new IconAdapter(requireContext(), CATEGORY_ICONS, iconResName -> {
            updateSaveButtonState();
        });
        iconGrid.setAdapter(iconAdapter);

        if (categoryId != -1) {
            loadCategoryData();
        } else if (defaultTypeStr != null) {
            typeAutocomplete.setText(defaultTypeStr, false);
        }

        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateSaveButtonState();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        };
        nameInput.addTextChangedListener(watcher);
        typeAutocomplete.addTextChangedListener(watcher);

        saveButton.setOnClickListener(v -> saveCategory());
        cancelButton.setOnClickListener(v -> dismiss());
        updateSaveButtonState();
    }

    private void updateSaveButtonState() {
        if (saveButton == null) return;
        String name = nameInput.getText().toString().trim();
        String typeStr = typeAutocomplete.getText().toString();
        Object selectedIcon = iconAdapter != null ? iconAdapter.getSelectedItem() : null;

        boolean isValid = !name.isEmpty() && !typeStr.isEmpty() && selectedIcon != null;
        saveButton.setEnabled(isValid);
        saveButton.setAlpha(isValid ? 1.0f : 0.5f);
    }

    private void loadCategoryData() {
        CompletableFuture.runAsync(() -> {
            Category category = DatabaseClient.getInstance(requireContext()).getAppDatabase().categoryDao().getByIdSync(categoryId);
            String enName = DatabaseClient.getInstance(requireContext()).getAppDatabase().categoryTranslationDao().getTranslation(categoryId, "en");
            String viName = DatabaseClient.getInstance(requireContext()).getAppDatabase().categoryTranslationDao().getTranslation(categoryId, "vi");

            if (category != null && isAdded()) {
                requireActivity().runOnUiThread(() -> {
                    nameInput.setText(category.getName());
                    if (enName != null) nameEnInput.setText(enName);
                    if (viName != null) nameViInput.setText(viName);
                    typeAutocomplete.setText(category.getType().name(), false);
                    iconAdapter.setSelectedIcon(category.getIconResName());
                    updateSaveButtonState();
                });
            }
        });
    }

    private void saveCategory() {
        String name = nameInput.getText().toString().trim();
        String enName = nameEnInput.getText().toString().trim();
        String viName = nameViInput.getText().toString().trim();
        String typeStr = typeAutocomplete.getText().toString();
        String iconResName = (String) iconAdapter.getSelectedItem();

        if (name.isEmpty()) {
            nameInput.setError(getString(R.string.name_required));
            return;
        }

        Category.CategoryType type;
        try {
            type = Category.CategoryType.valueOf(typeStr);
        } catch (IllegalArgumentException e) {
            Toast.makeText(requireContext(), "Invalid category type", Toast.LENGTH_SHORT).show();
            return;
        }

        CompletableFuture.runAsync(() -> {
            long id = categoryId;
            if (id == -1) {
                Category newCategory = new Category(name, iconResName, com.tdn.personalaccounting.util.Constants.DEFAULT_CATEGORY_COLOR, type);
                id = DatabaseClient.getInstance(requireContext()).getAppDatabase().categoryDao().insert(newCategory);
            } else {
                Category category = DatabaseClient.getInstance(requireContext()).getAppDatabase().categoryDao().getByIdSync(id);
                if (category != null) {
                    category.setName(name);
                    category.setType(type);
                    category.setIconResName(iconResName);
                    DatabaseClient.getInstance(requireContext()).getAppDatabase().categoryDao().update(category);
                }
            }

            DatabaseClient.getInstance(requireContext()).getAppDatabase().categoryTranslationDao().insert(new CategoryTranslation(id, "en", enName.isEmpty() ? name : enName));
            DatabaseClient.getInstance(requireContext()).getAppDatabase().categoryTranslationDao().insert(new CategoryTranslation(id, "vi", viName.isEmpty() ? name : viName));

            if (isAdded()) {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), R.string.transaction_saved, Toast.LENGTH_SHORT).show();
                    dismiss();
                });
            }
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            int width = WindowManager.LayoutParams.MATCH_PARENT;
            int height = WindowManager.LayoutParams.WRAP_CONTENT;
            dialog.getWindow().setLayout(width, height);
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
    }
}
