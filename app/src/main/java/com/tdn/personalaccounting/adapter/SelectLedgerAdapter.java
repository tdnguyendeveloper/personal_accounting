package com.tdn.personalaccounting.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.LedgerWithTranslation;
import com.tdn.personalaccounting.repository.entity.Ledger;
import com.tdn.personalaccounting.util.IconUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SelectLedgerAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ACCOUNT = 1;

    public interface OnAccountSelectedListener {
        void onAccountSelected(LedgerWithTranslation account);
    }

    private final Context context;
    private final OnAccountSelectedListener listener;
    private final List<Object> items = new ArrayList<>();
    private final List<LedgerWithTranslation> originalAccounts = new ArrayList<>();
    private final Set<String> collapsedGroups = new HashSet<>();
    private long selectedLedgerId = -1;
    private String currentQuery = "";

    public SelectLedgerAdapter(Context context, OnAccountSelectedListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setLedgers(List<LedgerWithTranslation> accounts, long selectedId) {
        this.originalAccounts.clear();
        this.originalAccounts.addAll(accounts);
        this.selectedLedgerId = selectedId;
        updateItems();
    }

    public void filter(String query) {
        this.currentQuery = query;
        updateItems();
    }

    private void updateItems() {
        items.clear();
        List<LedgerWithTranslation> assets = new ArrayList<>();
        List<LedgerWithTranslation> liabilities = new ArrayList<>();
        List<LedgerWithTranslation> income = new ArrayList<>();
        List<LedgerWithTranslation> expenses = new ArrayList<>();

        for (LedgerWithTranslation awt : originalAccounts) {
            String displayName = awt.translatedName != null ? awt.translatedName : awt.ledger.getName();
            if (currentQuery.isEmpty() || displayName.toLowerCase().contains(currentQuery.toLowerCase())) {
                Ledger.LedgerType type = awt.ledger.getType();
                if (type == Ledger.LedgerType.CURRENT_ASSET || type == Ledger.LedgerType.FIX_ASSET || type == Ledger.LedgerType.EQUITY) {
                    assets.add(awt);
                } else if (type == Ledger.LedgerType.CURRENT_LIABILITY || type == Ledger.LedgerType.LONG_TERM_LIABILITY) {
                    liabilities.add(awt);
                } else if (type == Ledger.LedgerType.INCOME) {
                    income.add(awt);
                } else if (type == Ledger.LedgerType.EXPENSE) {
                    expenses.add(awt);
                }
            }
        }

        addSection(context.getString(R.string.label_assets_equity), assets);
        addSection(context.getString(R.string.label_liabilities_caps), liabilities);
        addSection(context.getString(R.string.label_income_caps), income);
        addSection(context.getString(R.string.label_expenses_caps), expenses);
        notifyDataSetChanged();
    }

    private void addSection(String title, List<LedgerWithTranslation> list) {
        if (!list.isEmpty()) {
            items.add(title);
            if (!collapsedGroups.contains(title)) {
                items.addAll(list);
            }
        }
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position) instanceof String ? TYPE_HEADER : TYPE_ACCOUNT;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_select_account_header, parent, false);
            return new HeaderViewHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.item_select_account, parent, false);
            return new AccountViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderViewHolder) {
            String title = (String) items.get(position);
            HeaderViewHolder hvh = (HeaderViewHolder) holder;
            hvh.title.setText(title);
            int color = getHeaderColor(title);
            hvh.dot.setBackgroundTintList(ColorStateList.valueOf(color));
            
            boolean isCollapsed = collapsedGroups.contains(title);
            hvh.arrow.setRotation(isCollapsed ? -90 : 0);
            
            hvh.itemView.setOnClickListener(v -> {
                if (collapsedGroups.contains(title)) {
                    collapsedGroups.remove(title);
                } else {
                    collapsedGroups.add(title);
                }
                updateItems();
            });
        } else {
            LedgerWithTranslation awt = (LedgerWithTranslation) items.get(position);
            AccountViewHolder avh = (AccountViewHolder) holder;
            avh.name.setText(awt.translatedName != null ? awt.translatedName : awt.ledger.getName());
            
            boolean isSelected = awt.ledger.getId() == selectedLedgerId;
            int typeColor = getThemeColorForAccount(awt.ledger.getType());
            
            if (isSelected) {
                avh.card.setCardBackgroundColor(typeColor);
                avh.name.setTextColor(Color.WHITE);
                avh.iconContainer.setCardBackgroundColor(Color.parseColor("#33FFFFFF")); // 20% white
                avh.icon.setImageTintList(ColorStateList.valueOf(Color.WHITE));
            } else {
                avh.card.setCardBackgroundColor(getAttrColor(R.attr.cardSecondaryBackgroundColor));
                avh.name.setTextColor(getAttrColor(R.attr.textColor));
                avh.iconContainer.setCardBackgroundColor(getAttrColor(R.attr.surfaceVariant));
                avh.icon.setImageTintList(ColorStateList.valueOf(typeColor));
            }

            String svgPath = (awt.icon != null) ? awt.icon.getSvgPath() : null;
            int resId = (awt.icon != null) ? awt.icon.getResId() : R.drawable.ic_ledger_balance;
            avh.icon.setImageDrawable(IconUtils.getLedgerIcon(context, svgPath, resId, isSelected ? Color.WHITE : typeColor));

            avh.itemView.setOnClickListener(v -> listener.onAccountSelected(awt));
        }
    }

    private int getAttrColor(int attr) {
        TypedValue typedValue = new TypedValue();
        if (context.getTheme().resolveAttribute(attr, typedValue, true)) {
            if (typedValue.type >= TypedValue.TYPE_FIRST_COLOR_INT && typedValue.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                return typedValue.data;
            } else if (typedValue.resourceId != 0) {
                return ContextCompat.getColor(context, typedValue.resourceId);
            }
        }
        return Color.BLACK;
    }

    private int getHeaderColor(String title) {
        if (title.equals(context.getString(R.string.label_assets_equity))) return ContextCompat.getColor(context, R.color.color_assets);
        if (title.equals(context.getString(R.string.label_liabilities_caps))) return ContextCompat.getColor(context, R.color.color_liabilities);
        if (title.equals(context.getString(R.string.label_income_caps))) return ContextCompat.getColor(context, R.color.color_income);
        if (title.equals(context.getString(R.string.label_expenses_caps))) return ContextCompat.getColor(context, R.color.color_expenses);
        return ContextCompat.getColor(context, R.color.secondary_container);
    }

    private int getThemeColorForAccount(Ledger.LedgerType type) {
        switch (type) {
            case CURRENT_ASSET:
            case FIX_ASSET:
            case EQUITY:
                return ContextCompat.getColor(context, R.color.color_assets);
            case CURRENT_LIABILITY:
            case LONG_TERM_LIABILITY:
                return ContextCompat.getColor(context, R.color.color_liabilities);
            case INCOME:
                return ContextCompat.getColor(context, R.color.color_income);
            case EXPENSE:
                return ContextCompat.getColor(context, R.color.color_expenses);
            default:
                return ContextCompat.getColor(context, R.color.color_income);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        View dot;
        ImageView arrow;
        HeaderViewHolder(View v) {
            super(v);
            title = v.findViewById(R.id.header_title);
            dot = v.findViewById(R.id.header_dot);
            arrow = v.findViewById(R.id.header_arrow);
        }
    }

    static class AccountViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView card, iconContainer;
        TextView name;
        ImageView icon;
        AccountViewHolder(View v) {
            super(v);
            card = v.findViewById(R.id.account_card);
            iconContainer = v.findViewById(R.id.icon_container);
            name = v.findViewById(R.id.ledger_name);
            icon = v.findViewById(R.id.ledger_icon);
        }
    }
}
