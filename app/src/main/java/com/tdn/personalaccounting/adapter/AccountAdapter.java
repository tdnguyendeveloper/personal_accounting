package com.tdn.personalaccounting.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.AccountWithTranslation;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.util.IconUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class AccountAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM = 1;

    public interface OnAccountActionListener {
        void onAccountClick(AccountWithTranslation account);
    }

    private final List<Object> items = new ArrayList<>();
    private final OnAccountActionListener listener;

    public AccountAdapter(OnAccountActionListener listener) {
        this.listener = listener;
    }

    public void setAccounts(List<AccountWithTranslation> accounts) {
        items.clear();
        if (accounts != null && !accounts.isEmpty()) {
            Map<Account.AccountType, List<AccountWithTranslation>> grouped = new TreeMap<>();
            for (AccountWithTranslation awt : accounts) {
                grouped.computeIfAbsent(awt.account.getType(), k -> new ArrayList<>()).add(awt);
            }

            for (Map.Entry<Account.AccountType, List<AccountWithTranslation>> entry : grouped.entrySet()) {
                items.add(entry.getKey()); 
                items.addAll(entry.getValue()); 
            }
        }
        notifyDataSetChanged();
    }

    public Object getItemAt(int position) {
        return items.get(position);
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position) instanceof Account.AccountType ? TYPE_HEADER : TYPE_ITEM;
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
            Account.AccountType type = (Account.AccountType) items.get(position);
            ((HeaderViewHolder) holder).titleTextView.setText(type.getDisplayName(holder.itemView.getContext()));
        } else if (holder instanceof AccountViewHolder) {
            AccountWithTranslation awt = (AccountWithTranslation) items.get(position);
            AccountViewHolder avh = (AccountViewHolder) holder;
            avh.nameTextView.setText(awt.translatedName);
            
            String svgPath = (awt.icon != null) ? awt.icon.getSvgPath() : null;
            int resId = (awt.icon != null) ? awt.icon.getResId() : R.drawable.ic_account_circle;

            avh.iconView.setImageDrawable(IconUtils.getAccountIcon(avh.itemView.getContext(),
                    svgPath,
                    resId,
                    awt.account.getType()));
            
            avh.itemView.setOnClickListener(v -> listener.onAccountClick(awt));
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
        ImageView iconView;

        public AccountViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.account_name);
            iconView = itemView.findViewById(R.id.account_icon);
        }
    }
}
