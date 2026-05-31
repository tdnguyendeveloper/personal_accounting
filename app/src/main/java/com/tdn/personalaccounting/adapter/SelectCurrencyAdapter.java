package com.tdn.personalaccounting.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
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
import com.tdn.personalaccounting.util.ChartColorUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Currency;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

        ExchangeRate rateEntity = rateMap.get(code);
        ExchangeRate selectedRateEntity = rateMap.get(selectedCurrency);

        BigDecimal r_code = (rateEntity != null) ? rateEntity.getRate() : null;
        if (code.equals(baseCurrency)) r_code = BigDecimal.ONE;

        BigDecimal r_sel = (selectedRateEntity != null) ? selectedRateEntity.getRate() : null;
        if (selectedCurrency.equals(baseCurrency)) r_sel = BigDecimal.ONE;

        if (code.equals(selectedCurrency)) {
            holder.rateText.setText(context.getString(R.string.label_current_display));
        } else if (r_code != null && r_sel != null) {
            // 1 [Code] = (R_sel / R_code) [Selected]
            try {
                // Use higher precision for internal calculation then strip trailing zeros
                BigDecimal displayRate = r_sel.divide(r_code, 6, RoundingMode.HALF_UP).stripTrailingZeros();
                String rateStr = displayRate.toPlainString();
                holder.rateText.setText(String.format("1 %s = %s %s", code, rateStr, selectedCurrency));
            } catch (Exception e) {
                holder.rateText.setText(R.string.status_error);
            }
        } else {
            holder.rateText.setText(R.string.status_not_synced);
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
            holder.rateText.setTextColor(ChartColorUtils.getAlphaColor(onPrimary, 0.8f));
            holder.iconContainer.setCardBackgroundColor(ChartColorUtils.getAlphaColor(onPrimary, 0.15f));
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
