package com.tdn.personalaccounting.ui;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.RecyclerView;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.IconAdapter;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.entity.Ledger;
import com.tdn.personalaccounting.repository.entity.LedgerIcon;
import com.tdn.personalaccounting.repository.entity.LedgerTranslation;
import com.tdn.personalaccounting.util.IconUtils;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class AddEditLedgerDialogFragment extends DialogFragment {

    private EditText nameEditText, nameEnEditText, nameViEditText;
    private AutoCompleteTextView typeAutocomplete;
    private ImageView selectedIconView;
    private Button selectIconButton;
    private LedgerIcon selectedIcon;

    private Button saveButton;
    private Button cancelButton;
    private long ledgerId = -1;
    private String defaultTypeStr = null;

    private List<LedgerIcon> iconList;

    public static AddEditLedgerDialogFragment newInstance(long ledgerId, String defaultType) {
        AddEditLedgerDialogFragment fragment = new AddEditLedgerDialogFragment();
        Bundle args = new Bundle();
        args.putLong("ledger_id", ledgerId);
        args.putString("default_ledger_type", defaultType);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dialog_add_edit_ledger, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        nameEditText = view.findViewById(R.id.ledger_name_edit_text);
        nameEnEditText = view.findViewById(R.id.ledger_name_en_edit_text);
        nameViEditText = view.findViewById(R.id.ledger_name_vi_edit_text);
        typeAutocomplete = view.findViewById(R.id.ledger_type_autocomplete);
        selectedIconView = view.findViewById(R.id.selected_icon_view);
        selectIconButton = view.findViewById(R.id.select_icon_button);
        saveButton = view.findViewById(R.id.save_button);
        cancelButton = view.findViewById(R.id.cancel_button);

        ArrayAdapter<Ledger.LedgerType> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, Ledger.LedgerType.values());
        typeAutocomplete.setAdapter(adapter);

        selectIconButton.setOnClickListener(v -> showIconPickerDialog());

        CompletableFuture.runAsync(() -> {
            iconList = DatabaseClient.getInstance(getContext()).getAppDatabase().ledgerIconDao().getAll();
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (getArguments() != null) {
                        ledgerId = getArguments().getLong("ledger_id", -1);
                        defaultTypeStr = getArguments().getString("default_ledger_type");
                    }

                    if (ledgerId != -1) {
                        loadLedgerData();
                    } else {
                        if (iconList != null && !iconList.isEmpty()) {
                            updateSelectedIcon(iconList.get(0));
                        }
                        if (defaultTypeStr != null) {
                            try {
                                Ledger.LedgerType defaultType = Ledger.LedgerType.valueOf(defaultTypeStr);
                                typeAutocomplete.setText(defaultType.name(), false);
                            } catch (IllegalArgumentException ignored) {
                            }
                        }
                    }
                });
            }
        });

        saveButton.setOnClickListener(v -> saveLedger());
        cancelButton.setOnClickListener(v -> dismiss());
    }

    private void showIconPickerDialog() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_icon_picker, null);
        RecyclerView recyclerView = dialogView.findViewById(R.id.icons_grid);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .create();

        IconAdapter iconAdapter = new IconAdapter(requireContext(), iconList, icon -> {
            if (icon instanceof LedgerIcon) {
                updateSelectedIcon((LedgerIcon) icon);
            }
            dialog.dismiss();
        });
        if (selectedIcon != null) iconAdapter.setSelectedIcon(selectedIcon.getName());

        recyclerView.setAdapter(iconAdapter);
        dialogView.findViewById(R.id.close_button).setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void updateSelectedIcon(LedgerIcon icon) {
        selectedIcon = icon;
        selectedIconView.setImageDrawable(IconUtils.getLedgerIcon(requireContext(), icon.getSvgPath(), icon.getResId()));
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

    private void loadLedgerData() {
        CompletableFuture.runAsync(() -> {
            Ledger ledger = DatabaseClient.getInstance(requireContext()).getAppDatabase().ledgerDao().getById(ledgerId);
            LedgerIcon icon = DatabaseClient.getInstance(requireContext()).getAppDatabase().ledgerIconDao().getById(ledger.getIconId());
            String enName = DatabaseClient.getInstance(requireContext()).getAppDatabase().ledgerTranslationDao().getTranslation(ledgerId, "en");
            String viName = DatabaseClient.getInstance(requireContext()).getAppDatabase().ledgerTranslationDao().getTranslation(ledgerId, "vi");

            if (ledger != null && isAdded()) {
                requireActivity().runOnUiThread(() -> {
                    nameEditText.setText(ledger.getName());
                    if (enName != null) nameEnEditText.setText(enName);
                    if (viName != null) nameViEditText.setText(viName);
                    typeAutocomplete.setText(ledger.getType().name(), false);

                    if (icon != null) {
                        updateSelectedIcon(icon);
                    } else if (iconList != null && !iconList.isEmpty()) {
                        updateSelectedIcon(iconList.get(0));
                    }
                });
            }
        });
    }

    private void saveLedger() {
        String name = nameEditText.getText().toString().trim();
        String enName = nameEnEditText.getText().toString().trim();
        String viName = nameViEditText.getText().toString().trim();
        String typeStr = typeAutocomplete.getText().toString();

        Ledger.LedgerType type;
        try {
            type = Ledger.LedgerType.valueOf(typeStr);
        } catch (IllegalArgumentException e) {
            Toast.makeText(requireContext(), "Invalid ledger type", Toast.LENGTH_SHORT).show();
            return;
        }

        long iconId = selectedIcon != null ? selectedIcon.getId() : 0;

        if (name.isEmpty()) {
            Toast.makeText(requireContext(), R.string.please_fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        CompletableFuture.runAsync(() -> {
            long id = ledgerId;
            if (id == -1) {
                Ledger newLedger = new Ledger(0, name, null, type, iconId);
                id = DatabaseClient.getInstance(requireContext()).getAppDatabase().ledgerDao().insert(newLedger);
            } else {
                Ledger ledger = DatabaseClient.getInstance(requireContext()).getAppDatabase().ledgerDao().getById(id);
                if (ledger != null) {
                    ledger.setName(name);
                    ledger.setType(type);
                    ledger.setIconId(iconId);
                    DatabaseClient.getInstance(requireContext()).getAppDatabase().ledgerDao().update(ledger);
                }
            }

            DatabaseClient.getInstance(requireContext()).getAppDatabase().ledgerTranslationDao().insert(new LedgerTranslation(id, "en", enName.isEmpty() ? name : enName));
            DatabaseClient.getInstance(requireContext()).getAppDatabase().ledgerTranslationDao().insert(new LedgerTranslation(id, "vi", viName.isEmpty() ? name : viName));

            if (isAdded()) {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), R.string.transaction_saved, Toast.LENGTH_SHORT).show();
                    dismiss();
                });
            }
        });
    }
}
