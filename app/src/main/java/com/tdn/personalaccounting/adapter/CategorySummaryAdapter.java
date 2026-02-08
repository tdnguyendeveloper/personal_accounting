package com.tdn.personalaccounting.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.CategorySummary;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

public class CategorySummaryAdapter extends RecyclerView.Adapter<CategorySummaryAdapter.ViewHolder> {

    private List<CategorySummary> summaries;

    public CategorySummaryAdapter(List<CategorySummary> summaries) {
        this.summaries = summaries;
    }

    public void updateData(List<CategorySummary> newSummaries) {
        this.summaries = newSummaries;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category_summary, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategorySummary summary = summaries.get(position);
        holder.categoryName.setText(summary.getCategoryName());
        holder.amount.setText(String.format(Locale.getDefault(), "$%.2f", summary.getTotalAmount()));
    }

    @Override
    public int getItemCount() {
        return summaries != null ? summaries.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView categoryName;
        TextView amount;

        ViewHolder(View itemView) {
            super(itemView);
            categoryName = itemView.findViewById(R.id.category_name);
            amount = itemView.findViewById(R.id.category_amount);
        }
    }
}
