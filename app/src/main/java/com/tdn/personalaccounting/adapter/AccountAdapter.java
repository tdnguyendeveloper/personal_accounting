package com.tdn.personalaccounting.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.persistance.Account;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class AccountAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM = 1;

    public interface OnAccountActionListener {
        void onAccountClick(Account account);
    }

    private final List<Object> items = new ArrayList<>();
    private final OnAccountActionListener listener;

    public AccountAdapter(OnAccountActionListener listener) {
        this.listener = listener;
    }

    public void setAccounts(List<Account> accounts) {
        items.clear();
        if (accounts != null && !accounts.isEmpty()) {
            Map<Account.AccountType, List<Account>> grouped = new TreeMap<>();
            for (Account account : accounts) {
                grouped.computeIfAbsent(account.getType(), k -> new ArrayList<>()).add(account);
            }

            for (Map.Entry<Account.AccountType, List<Account>> entry : grouped.entrySet()) {
                items.add(entry.getKey().toString()); // Header
                items.addAll(entry.getValue()); // Items
            }
        }
        notifyDataSetChanged();
    }

    public Object getItemAt(int position) {
        return items.get(position);
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position) instanceof String ? TYPE_HEADER : TYPE_ITEM;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_account_header, parent, false);
            return new HeaderViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_account, parent, false);
            return new AccountViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderViewHolder) {
            ((HeaderViewHolder) holder).titleTextView.setText((String) items.get(position));
        } else if (holder instanceof AccountViewHolder) {
            Account account = (Account) items.get(position);
            ((AccountViewHolder) holder).nameTextView.setText(account.getName());
            ((AccountViewHolder) holder).itemView.setOnClickListener(v -> listener.onAccountClick(account));
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView titleTextView;

        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.header_title);
        }
    }

    public static class AccountViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView;

        public AccountViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.account_name);
            // Hide specific buttons if we use swipe/click
            View editButton = itemView.findViewById(R.id.edit_button);
            if (editButton != null) editButton.setVisibility(View.GONE);
            View deleteButton = itemView.findViewById(R.id.delete_button);
            if (deleteButton != null) deleteButton.setVisibility(View.GONE);
            
            TextView typeTextView = itemView.findViewById(R.id.account_type);
            if (typeTextView != null) typeTextView.setVisibility(View.GONE);
        }
    }
}
