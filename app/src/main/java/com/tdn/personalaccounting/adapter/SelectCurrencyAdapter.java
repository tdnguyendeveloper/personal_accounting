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
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.repository.entity.ExchangeRate;

import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class SelectCurrencyAdapter extends RecyclerView.Adapter<SelectCurrencyAdapter.ViewHolder> {

    public interface OnCurrencyActionListener {
        void onCurrencySelected(String currencyCode);
        void onSyncIndividual(String currencyCode);
    }

    private final List<String> currencies = new ArrayList<>();
    private final Map<String, ExchangeRate> rateMap = new HashMap<>();
    private final OnCurrencyActionListener listener;
    private String selectedCurrency = "";
    private String baseCurrency = "USD";

    public SelectCurrencyAdapter(OnCurrencyActionListener listener) {
        this.listener = listener;
    }

    public void setData(List<String> codes, String selected, String base, List<ExchangeRate> rates) {
        this.currencies.clear();
        this.currencies.addAll(codes);
        this.selectedCurrency = selected;
        this.baseCurrency = base;
        this.rateMap.clear();
        if (rates != null) {
            for (ExchangeRate r : rates) {
                rateMap.put(r.getCurrencyCode(), r);
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_select_currency, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String code = currencies.get(position);
        boolean isSelected = code.equals(selectedCurrency);
        Context context = holder.itemView.getContext();
        
        try {
            Currency currency = Currency.getInstance(code);
            holder.name.setText(String.format("%s - %s", code, currency.getDisplayName()));
        } catch (Exception e) {
            holder.name.setText(code);
        }

        ExchangeRate rate = rateMap.get(code);
        if (code.equals(baseCurrency)) {
            holder.rateText.setText("Primary Functional Currency");
        } else if (rate != null) {
            holder.rateText.setText(String.format("1 %s = %s %s", baseCurrency, rate.getRate().toPlainString(), code));
        } else {
            holder.rateText.setText("Rate not synchronized");
        }

        int primaryColor = ContextCompat.getColor(context, R.color.primary);
        int onPrimary = ContextCompat.getColor(context, R.color.on_primary);
        int textColor = getAttrColor(context, R.attr.textColor);
        int secondaryText = getAttrColor(context, R.attr.textSecondaryColor);
        int cardBg = getAttrColor(context, R.attr.cardBackgroundColor);
        int surfaceHighest = getAttrColor(context, R.attr.surface_container_highest);

        if (isSelected) {
            holder.card.setCardBackgroundColor(primaryColor);
            holder.name.setTextColor(onPrimary);
            holder.rateText.setTextColor(getAlphaColor(onPrimary, 0.8f));
            holder.iconContainer.setCardBackgroundColor(getAlphaColor(onPrimary, 0.15f));
            holder.icon.setImageTintList(ColorStateList.valueOf(onPrimary));
            holder.check.setVisibility(View.VISIBLE);
            holder.check.setImageTintList(ColorStateList.valueOf(onPrimary));
            holder.btnSync.setColorFilter(onPrimary);
        } else {
            holder.card.setCardBackgroundColor(cardBg);
            holder.name.setTextColor(textColor);
            holder.rateText.setTextColor(secondaryText);
            holder.iconContainer.setCardBackgroundColor(surfaceHighest);
            holder.icon.setImageTintList(ColorStateList.valueOf(primaryColor));
            holder.check.setVisibility(View.GONE);
            holder.btnSync.setColorFilter(primaryColor);
        }

        holder.itemView.setOnClickListener(v -> listener.onCurrencySelected(code));
        holder.btnSync.setOnClickListener(v -> listener.onSyncIndividual(code));
        holder.btnSync.setVisibility(code.equals(baseCurrency) ? View.GONE : View.VISIBLE);
    }

    private int getAttrColor(Context context, int attr) {
        android.util.TypedValue typedValue = new android.util.TypedValue();
        if (context.getTheme().resolveAttribute(attr, typedValue, true)) {
            return typedValue.data;
        }
        return ContextCompat.getColor(context, R.color.black);
    }

    private int getAlphaColor(int color, float alpha) {
        return Color.argb(Math.round(alpha * 255), Color.red(color), Color.green(color), Color.blue(color));
    }

    @Override
    public int getItemCount() {
        return currencies.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView card, iconContainer;
        TextView name, rateText;
        ImageView icon, check;
        android.widget.ImageButton btnSync;
        ViewHolder(View v) {
            super(v);
            card = v.findViewById(R.id.currency_card);
            iconContainer = v.findViewById(R.id.icon_container);
            name = v.findViewById(R.id.currency_name);
            rateText = v.findViewById(R.id.exchange_rate_text);
            icon = v.findViewById(R.id.currency_icon);
            check = v.findViewById(R.id.check_indicator);
            btnSync = v.findViewById(R.id.btn_sync_individual);
        }
    }
}
