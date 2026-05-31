package com.tdn.personalaccounting.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.repository.entity.LedgerIcon;
import com.tdn.personalaccounting.util.IconUtils;
import com.tdn.personalaccounting.util.LedgerIconLibrary;

import java.util.ArrayList;
import java.util.List;

public class IconAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_STRING = 0;
    private static final int TYPE_ACCOUNT_ICON = 1;

    public interface OnIconSelectedListener {
        void onIconSelected(Object icon);
    }

    private final Context context;
    private final List<Object> items;
    private final OnIconSelectedListener listener;
    private int selectedPosition = 0;

    public IconAdapter(Context context, List<?> items, OnIconSelectedListener listener) {
        this.context = context;
        this.items = new ArrayList<>(items);
        this.listener = listener;
    }

    public void setSelectedIcon(String name) {
        selectedPosition = -1;
        if (name != null) {
            for (int i = 0; i < items.size(); i++) {
                Object item = items.get(i);
                if (item instanceof String && item.equals(name)) {
                    selectedPosition = i;
                    break;
                } else if (item instanceof LedgerIcon && ((LedgerIcon) item).getName().equals(name)) {
                    selectedPosition = i;
                    break;
                } else if (item instanceof LedgerIconLibrary.IconInfo && ((LedgerIconLibrary.IconInfo) item).name.equals(name)) {
                    selectedPosition = i;
                    break;
                }
            }
        }
        notifyDataSetChanged();
    }

    public Object getSelectedItem() {
        return (selectedPosition >= 0 && selectedPosition < items.size()) ? items.get(selectedPosition) : null;
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position) instanceof String ? TYPE_STRING : TYPE_ACCOUNT_ICON;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_icon_select, parent, false);
        return new IconViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        IconViewHolder iconHolder = (IconViewHolder) holder;
        Object item = items.get(position);

        int color = ContextCompat.getColor(context, R.color.on_surface);

        if (item instanceof String) {
            iconHolder.iconView.setImageDrawable(IconUtils.getNamedIcon(context, (String) item, color));
        } else if (item instanceof LedgerIcon) {
            LedgerIcon ledgerIcon = (LedgerIcon) item;
            iconHolder.iconView.setImageDrawable(IconUtils.getLedgerIcon(context, ledgerIcon.getSvgPath(), ledgerIcon.getResId(), color));
        } else if (item instanceof LedgerIconLibrary.IconInfo) {
            LedgerIconLibrary.IconInfo info = (LedgerIconLibrary.IconInfo) item;
            iconHolder.iconView.setImageDrawable(IconUtils.getLedgerIcon(context, info.svgPath, info.resId, color));
        }

        boolean isSelected = position == selectedPosition;
        iconHolder.card.setStrokeColor(isSelected ? ContextCompat.getColor(context, R.color.primary) : Color.TRANSPARENT);
        iconHolder.card.setCardBackgroundColor(isSelected ? ContextCompat.getColor(context, R.color.primary_fixed) : ContextCompat.getColor(context, R.color.surface_container_low));

        iconHolder.itemView.setOnClickListener(v -> {
            int previous = selectedPosition;
            selectedPosition = iconHolder.getAdapterPosition();
            notifyItemChanged(previous);
            notifyItemChanged(selectedPosition);
            listener.onIconSelected(item);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class IconViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView card;
        ImageView iconView;

        IconViewHolder(View v) {
            super(v);
            card = v.findViewById(R.id.icon_card);
            iconView = v.findViewById(R.id.icon_view);
        }
    }
}
