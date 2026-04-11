package com.tdn.personalaccounting.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.LedgerWithTranslation;
import com.tdn.personalaccounting.repository.entity.Ledger;
import com.tdn.personalaccounting.util.IconUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

public class LedgerAdapter extends ListAdapter<LedgerAdapter.AccountListItem, RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM = 1;

    public interface OnLedgerActionListener {
        void onLedgerClick(LedgerWithTranslation account);
    }

    private final OnLedgerActionListener listener;
    private final Set<Ledger.LedgerType> collapsedGroups = new HashSet<>();
    private List<LedgerWithTranslation> originalAccounts = new ArrayList<>();

    public LedgerAdapter(OnLedgerActionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    public void setLedgers(List<LedgerWithTranslation> accounts) {
        this.originalAccounts = accounts;
        updateList();
    }

    private void updateList() {
        List<AccountListItem> listItems = new ArrayList<>();
        if (originalAccounts != null && !originalAccounts.isEmpty()) {
            Map<Ledger.LedgerType, List<LedgerWithTranslation>> grouped = new TreeMap<>();
            for (LedgerWithTranslation awt : originalAccounts) {
                grouped.computeIfAbsent(awt.ledger.getType(), k -> new ArrayList<>()).add(awt);
            }

            for (Map.Entry<Ledger.LedgerType, List<LedgerWithTranslation>> entry : grouped.entrySet()) {
                Ledger.LedgerType type = entry.getKey();
                listItems.add(new HeaderItem(type, collapsedGroups.contains(type)));
                if (!collapsedGroups.contains(type)) {
                    for (LedgerWithTranslation awt : entry.getValue()) {
                        listItems.add(new AccountItem(awt));
                    }
                }
            }
        }
        submitList(listItems);
    }

    private void toggleGroup(Ledger.LedgerType type) {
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
            return ((HeaderItem) item).ledgerType;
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
            hvh.titleTextView.setText(header.ledgerType.getDisplayName(holder.itemView.getContext()));
            hvh.expandIcon.setRotation(header.isCollapsed ? -90 : 0);
            hvh.itemView.setOnClickListener(v -> toggleGroup(header.ledgerType));
        } else if (holder instanceof AccountViewHolder && item instanceof AccountItem) {
            LedgerWithTranslation awt = ((AccountItem) item).account;
            AccountViewHolder avh = (AccountViewHolder) holder;
            avh.nameTextView.setText(awt.translatedName);
            
            int themeColor = getThemeColorForLedger(avh.itemView.getContext(), awt.ledger.getType());
            if (avh.accentBar != null) {
                avh.accentBar.setBackgroundColor(themeColor);
            }

            String svgPath = (awt.icon != null) ? awt.icon.getSvgPath() : null;
            int resId = (awt.icon != null) ? awt.icon.getResId() : R.drawable.ic_account_circle;

            avh.iconView.setImageDrawable(IconUtils.getLedgerIcon(avh.itemView.getContext(),
                    svgPath,
                    resId,
                    themeColor));
            
            avh.itemView.setOnClickListener(v -> listener.onLedgerClick(awt));
        }
    }

    private int getThemeColorForLedger(android.content.Context context, Ledger.LedgerType type) {
        int colorRes;
        switch (type) {
            case CURRENT_ASSET:
            case FIX_ASSET:
            case EQUITY:
                colorRes = R.color.color_assets;
                break;
            case CURRENT_LIABILITY:
            case LONG_TERM_LIABILITY:
                colorRes = R.color.color_liabilities;
                break;
            case INCOME:
                colorRes = R.color.color_income;
                break;
            case EXPENSE:
            default:
                colorRes = R.color.color_expenses;
                break;
        }
        return ContextCompat.getColor(context, colorRes);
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
        final View accentBar;

        public AccountViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.ledger_name);
            iconView = itemView.findViewById(R.id.ledger_icon);
            accentBar = itemView.findViewById(R.id.ledger_type_accent);
        }
    }

    public abstract static class AccountListItem {
        abstract int getType();
        abstract Object getId();
    }

    private static class HeaderItem extends AccountListItem {
        final Ledger.LedgerType ledgerType;
        final boolean isCollapsed;
        HeaderItem(Ledger.LedgerType ledgerType, boolean isCollapsed) {
            this.ledgerType = ledgerType;
            this.isCollapsed = isCollapsed;
        }
        @Override int getType() { return TYPE_HEADER; }
        @Override Object getId() { return "header_" + ledgerType.name(); }
    }

    private static class AccountItem extends AccountListItem {
        final LedgerWithTranslation account;
        AccountItem(LedgerWithTranslation account) { this.account = account; }
        @Override int getType() { return TYPE_ITEM; }
        @Override Object getId() { return account.ledger.getId(); }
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
                LedgerWithTranslation oldAcc = ((AccountItem) oldItem).account;
                LedgerWithTranslation newAcc = ((AccountItem) newItem).account;
                return Objects.equals(oldAcc.translatedName, newAcc.translatedName) &&
                       oldAcc.ledger.getType() == newAcc.ledger.getType() &&
                       (oldAcc.icon == null && newAcc.icon == null || 
                        (oldAcc.icon != null && newAcc.icon != null && oldAcc.icon.getId() == newAcc.icon.getId()));
            }
            return Objects.equals(oldItem, newItem);
        }
    };
}
