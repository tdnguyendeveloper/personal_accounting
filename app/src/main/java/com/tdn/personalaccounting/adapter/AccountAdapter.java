package com.tdn.personalaccounting.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.AccountWithTranslation;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.util.IconUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

public class AccountAdapter extends ListAdapter<AccountAdapter.AccountListItem, RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM = 1;

    public interface OnAccountActionListener {
        void onAccountClick(AccountWithTranslation account);
    }

    private final OnAccountActionListener listener;
    private final Set<Account.AccountType> collapsedGroups = new HashSet<>();
    private List<AccountWithTranslation> originalAccounts = new ArrayList<>();

    public AccountAdapter(OnAccountActionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    public void setAccounts(List<AccountWithTranslation> accounts) {
        this.originalAccounts = accounts;
        updateList();
    }

    private void updateList() {
        List<AccountListItem> listItems = new ArrayList<>();
        if (originalAccounts != null && !originalAccounts.isEmpty()) {
            Map<Account.AccountType, List<AccountWithTranslation>> grouped = new TreeMap<>();
            for (AccountWithTranslation awt : originalAccounts) {
                grouped.computeIfAbsent(awt.account.getType(), k -> new ArrayList<>()).add(awt);
            }

            for (Map.Entry<Account.AccountType, List<AccountWithTranslation>> entry : grouped.entrySet()) {
                Account.AccountType type = entry.getKey();
                listItems.add(new HeaderItem(type, collapsedGroups.contains(type)));
                if (!collapsedGroups.contains(type)) {
                    for (AccountWithTranslation awt : entry.getValue()) {
                        listItems.add(new AccountItem(awt));
                    }
                }
            }
        }
        submitList(listItems);
    }

    private void toggleGroup(Account.AccountType type) {
        if (collapsedGroups.contains(type)) {
            collapsedGroups.remove(type);
        } else {
            collapsedGroups.add(type);
        }
        updateList();
    }

    public Object getItemAt(int position) {
        AccountListItem item = getItem(position);
        if (item instanceof HeaderItem) {
            return ((HeaderItem) item).accountType;
        } else if (item instanceof AccountItem) {
            return ((AccountItem) item).account;
        }
        return null;
    }

    @Override
    public int getItemViewType(int position) {
        return getItem(position).getType();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_HEADER) {
            return new HeaderViewHolder(inflater.inflate(R.layout.item_account_header, parent, false));
        } else {
            return new AccountViewHolder(inflater.inflate(R.layout.item_account, parent, false));
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        AccountListItem item = getItem(position);
        if (holder instanceof HeaderViewHolder && item instanceof HeaderItem) {
            HeaderItem header = (HeaderItem) item;
            HeaderViewHolder hvh = (HeaderViewHolder) holder;
            hvh.titleTextView.setText(header.accountType.getDisplayName(holder.itemView.getContext()));
            hvh.expandIcon.setRotation(header.isCollapsed ? -90 : 0);
            hvh.itemView.setOnClickListener(v -> toggleGroup(header.accountType));
        } else if (holder instanceof AccountViewHolder && item instanceof AccountItem) {
            AccountWithTranslation awt = ((AccountItem) item).account;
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

    public static class HeaderViewHolder extends RecyclerView.ViewHolder {
        final TextView titleTextView;
        final ImageView expandIcon;

        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.header_title);
            expandIcon = itemView.findViewById(R.id.expand_icon);
        }
    }

    public static class AccountViewHolder extends RecyclerView.ViewHolder {
        final TextView nameTextView;
        final ImageView iconView;

        public AccountViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.account_name);
            iconView = itemView.findViewById(R.id.account_icon);
        }
    }

    public abstract static class AccountListItem {
        abstract int getType();
        abstract Object getId();
    }

    private static class HeaderItem extends AccountListItem {
        final Account.AccountType accountType;
        final boolean isCollapsed;
        HeaderItem(Account.AccountType accountType, boolean isCollapsed) { 
            this.accountType = accountType; 
            this.isCollapsed = isCollapsed;
        }
        @Override int getType() { return TYPE_HEADER; }
        @Override Object getId() { return "header_" + accountType.name(); }
    }

    private static class AccountItem extends AccountListItem {
        final AccountWithTranslation account;
        AccountItem(AccountWithTranslation account) { this.account = account; }
        @Override int getType() { return TYPE_ITEM; }
        @Override Object getId() { return account.account.getId(); }
    }

    private static final DiffUtil.ItemCallback<AccountListItem> DIFF_CALLBACK = new DiffUtil.ItemCallback<AccountListItem>() {
        @Override
        public boolean areItemsTheSame(@NonNull AccountListItem oldItem, @NonNull AccountListItem newItem) {
            return Objects.equals(oldItem.getId(), newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull AccountListItem oldItem, @NonNull AccountListItem newItem) {
            if (oldItem instanceof HeaderItem && newItem instanceof HeaderItem) {
                return ((HeaderItem) oldItem).isCollapsed == ((HeaderItem) newItem).isCollapsed;
            }
            if (oldItem instanceof AccountItem && newItem instanceof AccountItem) {
                AccountWithTranslation oldAcc = ((AccountItem) oldItem).account;
                AccountWithTranslation newAcc = ((AccountItem) newItem).account;
                return Objects.equals(oldAcc.translatedName, newAcc.translatedName) &&
                       oldAcc.account.getType() == newAcc.account.getType() &&
                       (oldAcc.icon == null && newAcc.icon == null || 
                        (oldAcc.icon != null && newAcc.icon != null && oldAcc.icon.getId() == newAcc.icon.getId()));
            }
            return Objects.equals(oldItem, newItem);
        }
    };
}
