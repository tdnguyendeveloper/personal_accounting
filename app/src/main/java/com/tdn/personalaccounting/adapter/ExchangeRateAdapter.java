package com.tdn.personalaccounting.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.repository.entity.ExchangeRate;

import java.util.ArrayList;
import java.util.List;

public class ExchangeRateAdapter extends RecyclerView.Adapter<ExchangeRateAdapter.ViewHolder> {

    private final List<ExchangeRate> items = new ArrayList<>();

    public void setItems(List<ExchangeRate> items) {
        this.items.clear();
        if (items != null) {
            this.items.addAll(items);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_exchange_rate, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ExchangeRate rate = items.get(position);
        holder.code.setText(rate.getCurrencyCode());
        holder.value.setText(rate.getRate().toPlainString());
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView code, value;
        ViewHolder(View v) {
            super(v);
            code = v.findViewById(R.id.currency_code);
            value = v.findViewById(R.id.rate_value);
        }
    }
}
