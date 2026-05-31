package com.tdn.personalaccounting.adapter.pager;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.adapter.IconAdapter;
import com.tdn.personalaccounting.util.LedgerIconLibrary;

import java.util.List;

public class IconPagerAdapter extends RecyclerView.Adapter<IconPagerAdapter.ViewHolder> {

    private final List<String> categories;
    private final IconAdapter.OnIconSelectedListener listener;
    private String selectedIconName;
    private final java.util.Map<Integer, IconAdapter> activeAdapters = new java.util.HashMap<>();

    public IconPagerAdapter(IconAdapter.OnIconSelectedListener listener) {
        this.categories = LedgerIconLibrary.getCategories();
        this.listener = listener;
    }

    public void setSelectedIcon(String name) {
        this.selectedIconName = name;
        for (IconAdapter adapter : activeAdapters.values()) {
            adapter.setSelectedIcon(name);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_icon_grid_page, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String category = categories.get(position);
        List<LedgerIconLibrary.IconInfo> icons = LedgerIconLibrary.getIconsByCategory(category);
        
        holder.recyclerView.setLayoutManager(new GridLayoutManager(holder.itemView.getContext(), 5));
        IconAdapter adapter = new IconAdapter(holder.itemView.getContext(), icons, icon -> {
            if (icon instanceof LedgerIconLibrary.IconInfo) {
                selectedIconName = ((LedgerIconLibrary.IconInfo) icon).name;
            } else if (icon instanceof String) {
                selectedIconName = (String) icon;
            }
            // Update other adapters to clear their selection
            for (java.util.Map.Entry<Integer, IconAdapter> entry : activeAdapters.entrySet()) {
                if (entry.getKey() != position) {
                    entry.getValue().setSelectedIcon(null);
                }
            }
            listener.onIconSelected(icon);
        });
        
        if (selectedIconName != null) {
            adapter.setSelectedIcon(selectedIconName);
        }
        
        holder.recyclerView.setAdapter(adapter);
        activeAdapters.put(position, adapter);
    }

    @Override
    public void onViewRecycled(@NonNull ViewHolder holder) {
        super.onViewRecycled(holder);
        activeAdapters.remove(holder.getBindingAdapterPosition());
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    public String getCategory(int position) {
        return categories.get(position);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        RecyclerView recyclerView;

        ViewHolder(View itemView) {
            super(itemView);
            recyclerView = (RecyclerView) itemView;
        }
    }
}
