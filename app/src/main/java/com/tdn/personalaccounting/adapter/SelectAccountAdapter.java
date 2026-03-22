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
import com.tdn.personalaccounting.model.AccountWithTranslation;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.util.IconUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SelectAccountAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ACCOUNT = 1;

    public interface OnAccountSelectedListener {
        void onAccountSelected(AccountWithTranslation account);
    }

    private final Context context;
    private final OnAccountSelectedListener listener;
    private final List<Object> items = new ArrayList<>();
    private final List<AccountWithTranslation> originalAccounts = new ArrayList<>();
    private final Set<String> collapsedGroups = new HashSet<>();
    private long selectedAccountId = -1;
    private String currentQuery = "";

    public SelectAccountAdapter(Context context, OnAccountSelectedListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setAccounts(List<AccountWithTranslation> accounts, long selectedId) {
        this.originalAccounts.clear();
        this.originalAccounts.addAll(accounts);
        this.selectedAccountId = selectedId;
        updateItems();
    }

    public void filter(String query) {
        this.currentQuery = query;
        updateItems();
    }

    private void updateItems() {
        items.clear();
        List<AccountWithTranslation> assets = new ArrayList<>();
        List<AccountWithTranslation> liabilities = new ArrayList<>();
        List<AccountWithTranslation> income = new ArrayList<>();
        List<AccountWithTranslation> expenses = new ArrayList<>();

        for (AccountWithTranslation awt : originalAccounts) {
            String displayName = awt.translatedName != null ? awt.translatedName : awt.account.getName();
            if (currentQuery.isEmpty() || displayName.toLowerCase().contains(currentQuery.toLowerCase())) {
                Account.AccountType type = awt.account.getType();
                if (type == Account.AccountType.CURRENT_ASSET || type == Account.AccountType.FIX_ASSET || type == Account.AccountType.EQUITY) {
                    assets.add(awt);
                } else if (type == Account.AccountType.CURRENT_LIABILITY || type == Account.AccountType.LONG_TERM_LIABILITY) {
                    liabilities.add(awt);
                } else if (type == Account.AccountType.INCOME) {
                    income.add(awt);
                } else if (type == Account.AccountType.EXPENSE) {
                    expenses.add(awt);
                }
            }
        }

        addSection("ASSETS", assets);
        addSection("LIABILITIES", liabilities);
        addSection("INCOME", income);
        addSection("EXPENSES", expenses);
        notifyDataSetChanged();
    }

    private void addSection(String title, List<AccountWithTranslation> list) {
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
            AccountWithTranslation awt = (AccountWithTranslation) items.get(position);
            AccountViewHolder avh = (AccountViewHolder) holder;
            avh.name.setText(awt.translatedName != null ? awt.translatedName : awt.account.getName());
            
            boolean isSelected = awt.account.getId() == selectedAccountId;
            int typeColor = getThemeColorForAccount(awt.account.getType());
            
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
            int resId = (awt.icon != null) ? awt.icon.getResId() : R.drawable.ic_account_balance;
            avh.icon.setImageDrawable(IconUtils.getAccountIcon(context, svgPath, resId, isSelected ? Color.WHITE : typeColor));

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
        if (title.equals("ASSETS")) return ContextCompat.getColor(context, R.color.color_assets);
        if (title.equals("LIABILITIES")) return ContextCompat.getColor(context, R.color.color_liabilities);
        if (title.equals("INCOME")) return ContextCompat.getColor(context, R.color.color_income);
        if (title.equals("EXPENSES")) return ContextCompat.getColor(context, R.color.color_expenses);
        return ContextCompat.getColor(context, R.color.secondary_container);
    }

    private int getThemeColorForAccount(Account.AccountType type) {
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
            name = v.findViewById(R.id.account_name);
            icon = v.findViewById(R.id.account_icon);
        }
    }
}
