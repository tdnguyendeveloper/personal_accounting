package com.tdn.personalaccounting.adapter;

import android.content.Context;
import android.util.TypedValue;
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

import com.google.android.material.card.MaterialCardView;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.CategoryWithTranslation;
import com.tdn.personalaccounting.util.IconUtils;
import com.tdn.personalaccounting.util.ThemeUtils;

import java.util.List;
import java.util.Objects;

/**
 * Adapter for selecting a category, optimized with ListAdapter.
 * Follows "Editorial Auditor" design with semantic colors and accents.
 */
public class SelectCategoryAdapter extends ListAdapter<CategoryWithTranslation, SelectCategoryAdapter.CategoryViewHolder> {

    public interface OnCategorySelectedListener {
        void onCategorySelected(CategoryWithTranslation category);
    }

    private final Context context;
    private final OnCategorySelectedListener listener;
    private long selectedCategoryId = -1;

    public SelectCategoryAdapter(Context context, OnCategorySelectedListener listener) {
        super(DIFF_CALLBACK);
        this.context = context;
        this.listener = listener;
    }

    public void setCategories(List<CategoryWithTranslation> list, long selectedId) {
        this.selectedCategoryId = selectedId;
        submitList(list);
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_select_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        CategoryWithTranslation cwt = getItem(position);
        boolean isSelected = cwt.category.getId() == selectedCategoryId;

        String displayName = (cwt.translatedName != null && !cwt.translatedName.isEmpty()) 
                ? cwt.translatedName : cwt.category.getName();
        holder.name.setText(displayName);
        
        int typeColor = ThemeUtils.getThemeColorForCategory(context, cwt.category.getType());
        int onPrimary = ContextCompat.getColor(context, R.color.white);
        int surface = getThemeColor(com.google.android.material.R.attr.colorSurface);
        int onSurface = getThemeColor(com.google.android.material.R.attr.colorOnSurface);

        holder.accent.setBackgroundColor(typeColor);

        if (isSelected) {
            holder.card.setCardBackgroundColor(typeColor);
            holder.name.setTextColor(onPrimary);
            holder.icon.setImageDrawable(IconUtils.getNamedIcon(context, cwt.category.getIconResName(), onPrimary));
        } else {
            holder.card.setCardBackgroundColor(surface);
            holder.name.setTextColor(onSurface);
            holder.icon.setImageDrawable(IconUtils.getNamedIcon(context, cwt.category.getIconResName(), typeColor));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCategorySelected(cwt);
            }
        });
    }

    private int getThemeColor(int attr) {
        TypedValue typedValue = new TypedValue();
        context.getTheme().resolveAttribute(attr, typedValue, true);
        return typedValue.data;
    }

    public static class CategoryViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView card;
        TextView name;
        ImageView icon;
        View accent;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.category_card);
            name = itemView.findViewById(R.id.category_name);
            icon = itemView.findViewById(R.id.category_icon);
            accent = itemView.findViewById(R.id.category_accent);
        }
    }

    private static final DiffUtil.ItemCallback<CategoryWithTranslation> DIFF_CALLBACK = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull CategoryWithTranslation oldItem, @NonNull CategoryWithTranslation newItem) {
            return oldItem.category.getId() == newItem.category.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull CategoryWithTranslation oldItem, @NonNull CategoryWithTranslation newItem) {
            return Objects.equals(oldItem.translatedName, newItem.translatedName) &&
                   oldItem.category.getType() == newItem.category.getType();
        }
    };
}
