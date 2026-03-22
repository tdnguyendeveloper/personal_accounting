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
import com.tdn.personalaccounting.adapter.SelectAccountAdapter;
import com.tdn.personalaccounting.model.AccountWithTranslation;

import java.util.ArrayList;
import java.util.List;

public class SelectAccountBottomSheet extends BottomSheetDialogFragment {

    private static final String ARG_SELECTED_ID = "selected_id";
    private static final String ARG_ACCOUNTS = "accounts";

    public interface OnAccountSelectedListener {
        void onAccountSelected(AccountWithTranslation account);
    }

    private OnAccountSelectedListener listener;
    private List<AccountWithTranslation> accounts;
    private long selectedId;
    private SelectAccountAdapter adapter;

    public static SelectAccountBottomSheet newInstance(List<AccountWithTranslation> accounts, long selectedId) {
        SelectAccountBottomSheet fragment = new SelectAccountBottomSheet();
        Bundle args = new Bundle();
        args.putLong(ARG_SELECTED_ID, selectedId);
        // Note: Passing large lists via bundle isn't ideal, but for typical account counts it's fine.
        // If it becomes an issue, we should use a shared ViewModel.
        fragment.setArguments(args);
        fragment.accounts = accounts;
        return fragment;
    }

    public void setListener(OnAccountSelectedListener listener) {
        this.listener = listener;
    }

    @Override
    public int getTheme() {
        return R.style.AppBottomSheetDialogTheme;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_select_account, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            selectedId = getArguments().getLong(ARG_SELECTED_ID, -1);
        }

        view.findViewById(R.id.btn_close).setOnClickListener(v -> dismiss());

        EditText searchInput = view.findViewById(R.id.search_input);
        RecyclerView recyclerView = view.findViewById(R.id.account_recycler_view);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new SelectAccountAdapter(requireContext(), account -> {
            if (listener != null) {
                listener.onAccountSelected(account);
            }
            dismiss();
        });
        recyclerView.setAdapter(adapter);

        if (accounts != null) {
            adapter.setAccounts(accounts, selectedId);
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
