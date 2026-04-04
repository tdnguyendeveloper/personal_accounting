package com.tdn.personalaccounting.ui.ledger;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.SelectLedgerAdapter;
import com.tdn.personalaccounting.model.LedgerWithTranslation;
import com.tdn.personalaccounting.repository.entity.Ledger;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class SelectLedgerBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_SELECTED_ID = "selected_id";
    private static final String ARG_FILTER_TYPES = "filter_types";

    public interface OnLedgerSelectedListener {
        void onLedgerSelected(LedgerWithTranslation ledger);
    }

    private OnLedgerSelectedListener listener;
    private List<LedgerWithTranslation> ledgers;
    private long selectedId;
    private List<Ledger.LedgerType> filterTypes;
    private SelectLedgerAdapter adapter;

    public static SelectLedgerBottomSheet newInstance(List<LedgerWithTranslation> ledgers, long selectedId) {
        return newInstance(ledgers, selectedId, null);
    }

    public static SelectLedgerBottomSheet newInstance(List<LedgerWithTranslation> ledgers, long selectedId, @Nullable Ledger.LedgerType[] filterTypes) {
        SelectLedgerBottomSheet fragment = new SelectLedgerBottomSheet();
        Bundle args = new Bundle();
        args.putLong(ARG_SELECTED_ID, selectedId);
        if (filterTypes != null) {
            String[] typeNames = new String[filterTypes.length];
            for (int i = 0; i < filterTypes.length; i++) {
                typeNames[i] = filterTypes[i].name();
            }
            args.putStringArray(ARG_FILTER_TYPES, typeNames);
        }
        fragment.setArguments(args);
        fragment.ledgers = ledgers;
        return fragment;
    }

    public void setListener(OnLedgerSelectedListener listener) {
        this.listener = listener;
    }

    @Override
    public int getTheme() {
        return R.style.AppBottomSheetDialogTheme;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_select_ledger, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            selectedId = getArguments().getLong(ARG_SELECTED_ID, -1);
            String[] typeNames = getArguments().getStringArray(ARG_FILTER_TYPES);
            if (typeNames != null) {
                filterTypes = Arrays.stream(typeNames)
                        .map(Ledger.LedgerType::valueOf)
                        .collect(Collectors.toList());
            }
        }

        view.findViewById(R.id.btn_close).setOnClickListener(v -> dismiss());

        EditText searchInput = view.findViewById(R.id.search_input);
        RecyclerView recyclerView = view.findViewById(R.id.ledger_recycler_view);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new SelectLedgerAdapter(requireContext(), ledger -> {
            if (listener != null) {
                listener.onLedgerSelected(ledger);
            }
            dismiss();
        });
        recyclerView.setAdapter(adapter);

        if (ledgers != null) {
            List<LedgerWithTranslation> displayList = ledgers;
            if (filterTypes != null && !filterTypes.isEmpty()) {
                displayList = ledgers.stream()
                        .filter(awt -> filterTypes.contains(awt.ledger.getType()))
                        .collect(Collectors.toList());
            }
            adapter.setLedgers(displayList, selectedId);
        }

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
}
