package com.tdn.personalaccounting.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.repository.entity.AccountIcon;
import com.tdn.personalaccounting.util.IconUtils;

import java.util.List;

public class IconAdapter extends RecyclerView.Adapter<IconAdapter.ViewHolder> {

    public interface OnIconClickListener {
        void onIconClick(AccountIcon icon);
    }

    private final List<AccountIcon> icons;
    private final OnIconClickListener listener;
    private int selectedPosition = -1;

    public IconAdapter(List<AccountIcon> icons, OnIconClickListener listener) {
        this.icons = icons;
        this.listener = listener;
    }

    public void setSelectedIcon(String iconName) {
        if (iconName == null) return;
        for (int i = 0; i < icons.size(); i++) {
            if (iconName.equals(icons.get(i).getName())) {
                selectedPosition = i;
                notifyDataSetChanged();
                break;
            }
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_icon_selection, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AccountIcon icon = icons.get(position);
        holder.iconView.setImageDrawable(IconUtils.getAccountIcon(holder.itemView.getContext(), icon.getSvgPath(), icon.getResId()));
        
        holder.itemView.setBackgroundResource(selectedPosition == position ? R.drawable.bg_circle_light : 0);
        holder.itemView.setOnClickListener(v -> {
            int oldPos = selectedPosition;
            selectedPosition = holder.getBindingAdapterPosition();
            if (oldPos != -1) notifyItemChanged(oldPos);
            notifyItemChanged(selectedPosition);
            listener.onIconClick(icon);
        });
    }

    @Override
    public int getItemCount() {
        return icons.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView iconView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            iconView = (ImageView) itemView;
        }
    }
}
