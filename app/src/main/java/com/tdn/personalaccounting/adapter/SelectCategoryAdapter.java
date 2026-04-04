package com.tdn.personalaccounting.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.CategoryWithTranslation;
import com.tdn.personalaccounting.repository.entity.Category;

import java.util.ArrayList;
import java.util.List;

public class SelectCategoryAdapter extends RecyclerView.Adapter<SelectCategoryAdapter.CategoryViewHolder> {

    public interface OnCategorySelectedListener {
        void onCategorySelected(CategoryWithTranslation category);
    }

    private final Context context;
    private final OnCategorySelectedListener listener;
    private final List<CategoryWithTranslation> categories = new ArrayList<>();
    private long selectedCategoryId = -1;

    public SelectCategoryAdapter(Context context, OnCategorySelectedListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setCategories(List<CategoryWithTranslation> categories, long selectedId) {
        this.categories.clear();
        this.categories.addAll(categories);
        this.selectedCategoryId = selectedId;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_select_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        CategoryWithTranslation cwt = categories.get(position);
        Category category = cwt.category;
        String displayName = (cwt.translatedName != null && !cwt.translatedName.isEmpty()) ? cwt.translatedName : category.getName();

        holder.name.setText(displayName);

        boolean isSelected = category.getId() == selectedCategoryId;
        int color = Color.parseColor(category.getColor() != null ? category.getColor() : "#006b47");

        if (isSelected) {
            holder.card.setCardBackgroundColor(color);
            holder.name.setTextColor(Color.WHITE);
            holder.icon.setImageTintList(ColorStateList.valueOf(Color.WHITE));
        } else {
            holder.card.setCardBackgroundColor(Color.parseColor("#F2F4F6")); // surface-container-low
            holder.name.setTextColor(Color.parseColor("#191c1e")); // on-surface
            holder.icon.setImageTintList(ColorStateList.valueOf(color));
        }

        int resId = 0;
        if (category.getIconResName() != null) {
            resId = context.getResources().getIdentifier(category.getIconResName(), "drawable", context.getPackageName());
        }

        if (resId != 0) {
            holder.icon.setImageResource(resId);
        } else {
            holder.icon.setImageResource(R.drawable.ic_dashboard_black_24dp);
        }

        holder.itemView.setOnClickListener(v -> listener.onCategorySelected(cwt));
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView card;
        TextView name;
        ImageView icon;

        CategoryViewHolder(View v) {
            super(v);
            card = v.findViewById(R.id.category_card);
            name = v.findViewById(R.id.category_name);
            icon = v.findViewById(R.id.category_icon);
        }
    }
}
