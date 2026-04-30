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
import com.tdn.personalaccounting.model.CategoryWithTranslation;
import com.tdn.personalaccounting.repository.entity.Category;
import com.tdn.personalaccounting.util.IconUtils;

import java.util.List;
import java.util.Objects;

public class CategoryAdapter extends ListAdapter<CategoryWithTranslation, CategoryAdapter.ViewHolder> {

    public interface OnCategoryActionListener {
        void onCategoryClick(CategoryWithTranslation category);
    }

    private final OnCategoryActionListener listener;

    public CategoryAdapter(OnCategoryActionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategoryWithTranslation cwt = getItem(position);
        holder.nameTextView.setText(cwt.translatedName != null ? cwt.translatedName : cwt.category.getName());
        
        int themeColor = getThemeColorForCategory(holder.itemView.getContext(), cwt.category.getType());
        holder.accentBar.setBackgroundColor(themeColor);

        // For categories, iconResName might be a string reference
        int resId = 0;
        if (cwt.category.getIconResName() != null) {
            resId = holder.itemView.getContext().getResources().getIdentifier(cwt.category.getIconResName(), "drawable", holder.itemView.getContext().getPackageName());
        }
        if (resId == 0) resId = R.drawable.ic_assessment_black_24dp;

        holder.iconView.setImageResource(resId);
        holder.iconView.setColorFilter(themeColor);
        
        holder.itemView.setOnClickListener(v -> listener.onCategoryClick(cwt));
    }

    private int getThemeColorForCategory(android.content.Context context, Category.CategoryType type) {
        int colorRes;
        if (type == null) {
            return ContextCompat.getColor(context, R.color.primary);
        }
        switch (type) {
            case INCOME:
                colorRes = R.color.color_income;
                break;
            case TRANSFER:
                colorRes = R.color.color_assets;
                break;
            case EXPENSE:
            default:
                colorRes = R.color.color_expenses;
                break;
        }
        return ContextCompat.getColor(context, colorRes);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView nameTextView;
        final ImageView iconView;
        final View accentBar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.category_name);
            iconView = itemView.findViewById(R.id.category_icon);
            accentBar = itemView.findViewById(R.id.category_type_accent);
        }
    }

    private static final DiffUtil.ItemCallback<CategoryWithTranslation> DIFF_CALLBACK = new DiffUtil.ItemCallback<CategoryWithTranslation>() {
        @Override
        public boolean areItemsTheSame(@NonNull CategoryWithTranslation oldItem, @NonNull CategoryWithTranslation newItem) {
            return oldItem.category.getId() == newItem.category.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull CategoryWithTranslation oldItem, @NonNull CategoryWithTranslation newItem) {
            return Objects.equals(oldItem.translatedName, newItem.translatedName) &&
                   oldItem.category.getType() == newItem.category.getType() &&
                   Objects.equals(oldItem.category.getIconResName(), newItem.category.getIconResName());
        }
    };
}
