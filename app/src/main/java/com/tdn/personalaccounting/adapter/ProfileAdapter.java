package com.tdn.personalaccounting.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.viewmodel.SettingsViewModel;

import java.util.ArrayList;
import java.util.List;

public class ProfileAdapter extends RecyclerView.Adapter<ProfileAdapter.ProfileViewHolder> {

    public interface OnProfileClickListener {
        void onProfileClick(String profileName);
        void onEditClick(String profileName);
        void onDeleteClick(String profileName);
    }

    private final List<String> profiles = new ArrayList<>();
    private String currentProfile;
    private final OnProfileClickListener listener;
    private SettingsViewModel viewModel;
    private boolean allowDelete;

    public ProfileAdapter(OnProfileClickListener listener) {
        this.listener = listener;
    }

    public void setProfiles(List<String> newProfiles, String current, SettingsViewModel viewModel, boolean allowDelete) {
        profiles.clear();
        if (newProfiles != null) {
            profiles.addAll(newProfiles);
        }
        this.currentProfile = current;
        this.viewModel = viewModel;
        this.allowDelete = allowDelete;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProfileViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_profile, parent, false);
        return new ProfileViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProfileViewHolder holder, int position) {
        String profile = profiles.get(position);
        holder.name.setText(profile);
        
        if (viewModel != null) {
            holder.description.setText(viewModel.getProfileDescription(profile));
            String iconName = viewModel.getProfileIcon(profile);
            int resId = holder.itemView.getContext().getResources().getIdentifier(iconName, "drawable", holder.itemView.getContext().getPackageName());
            if (resId != 0) {
                holder.icon.setImageResource(resId);
            } else {
                holder.icon.setImageResource(R.drawable.ic_account_circle);
            }
        }

        boolean isCurrent = profile.equals(currentProfile);
        holder.checkIcon.setVisibility(isCurrent ? View.VISIBLE : View.GONE);
        holder.card.setStrokeWidth(isCurrent ? 4 : 1);
        
        // Only show delete if allowed and it's NOT the current active profile
        holder.deleteButton.setVisibility(allowDelete && !isCurrent ? View.VISIBLE : View.GONE);
        
        holder.itemView.setOnClickListener(v -> listener.onProfileClick(profile));
        holder.editButton.setOnClickListener(v -> listener.onEditClick(profile));
        holder.deleteButton.setOnClickListener(v -> listener.onDeleteClick(profile));
    }

    @Override
    public int getItemCount() {
        return profiles.size();
    }

    static class ProfileViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView card;
        TextView name;
        TextView description;
        ImageView icon;
        ImageView checkIcon;
        View editButton;
        View deleteButton;

        ProfileViewHolder(View v) {
            super(v);
            card = v.findViewById(R.id.profile_card);
            name = v.findViewById(R.id.profile_name);
            description = v.findViewById(R.id.profile_description);
            icon = v.findViewById(R.id.profile_icon);
            checkIcon = v.findViewById(R.id.check_icon);
            editButton = v.findViewById(R.id.btn_edit_profile);
            deleteButton = v.findViewById(R.id.btn_delete_profile);
        }
    }
}
