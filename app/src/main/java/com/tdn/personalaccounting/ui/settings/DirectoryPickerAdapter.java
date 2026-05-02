package com.tdn.personalaccounting.ui.settings;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.FileItem;

import java.util.List;

public class DirectoryPickerAdapter extends RecyclerView.Adapter<DirectoryPickerAdapter.ViewHolder> {
    private List<FileItem> mItems;
    private OnItemClickListener mListener;
    private OnItemLongClickListener mLongListener;

    public interface OnItemClickListener {
        void onItemClick(FileItem item);
    }

    public interface OnItemLongClickListener {
        void onItemLongClick(FileItem item);
    }

    public DirectoryPickerAdapter(List<FileItem> items, OnItemClickListener listener) {
        this.mItems = items;
        this.mListener = listener;
    }

    public void setItems(List<FileItem> items) {
        this.mItems = items;
        notifyDataSetChanged();
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.mListener = listener;
    }

    public void setOnItemLongClickListener(OnItemLongClickListener longListener) {
        this.mLongListener = longListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_directory, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FileItem item = mItems.get(position);
        holder.nameText.setText(item.getName());
        holder.iconView.setImageResource(item.isDirectory() ? R.drawable.ic_book_black_24dp : R.drawable.ic_assessment_black_24dp);
        holder.itemView.setOnClickListener(v -> {
            if (mListener != null) mListener.onItemClick(item);
        });
        holder.itemView.setOnLongClickListener(v -> {
            if (mLongListener != null) mLongListener.onItemLongClick(item);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return mItems != null ? mItems.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nameText;
        ImageView iconView;

        ViewHolder(View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.directory_name);
            iconView = itemView.findViewById(R.id.directory_icon);
        }
    }
}
