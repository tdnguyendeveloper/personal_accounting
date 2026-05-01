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

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.LedgerEntry;
import com.tdn.personalaccounting.repository.entity.Ledger;
import com.tdn.personalaccounting.util.CurrencyUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LedgerEntryAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(long transactionId);
    }

    private List<LedgerEntry> items = new ArrayList<>();
    private final LayoutInflater inflater;
    private OnItemClickListener listener;
    private BigDecimal reportingRate = BigDecimal.ONE;
    private String displayCurrency = "USD";

    public LedgerEntryAdapter(Context context) {
        this.inflater = LayoutInflater.from(context);
    }

    public void setReportingContext(BigDecimal rate, String currency) {
        this.reportingRate = rate != null ? rate : BigDecimal.ONE;
        this.displayCurrency = currency != null ? currency : "USD";
        notifyDataSetChanged();
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setLedgerEntries(List<LedgerEntry> entries) {
        items.clear();
        if (entries != null) {
            items.addAll(entries);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = inflater.inflate(R.layout.item_ledger_entry, parent, false);
        return new LedgerItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        LedgerEntry entry = items.get(position);
        LedgerItemViewHolder vh = (LedgerItemViewHolder) holder;

        Context context = vh.itemView.getContext();
        
        // Use the journal entry amount directly to avoid 0.00 issues
        BigDecimal amount = (entry.journalEntry != null) ? entry.journalEntry.getAmount() : BigDecimal.ZERO;
        boolean isDebit = entry.primaryParty == LedgerEntry.PrimaryParty.DEBIT;
        
        // Determine if this entry increases or decreases the account balance
        boolean isIncrease = isAccountIncrease(entry.ledgerType, entry.primaryParty);
        
        String contraPartyText = isDebit ? "Credit" : "Debit";
        String contraAccount = isDebit ? entry.creditLedgerName : entry.debitLedgerName;

        vh.description.setText(entry.description);
        
        String categoryText = entry.categoryName != null ? entry.categoryName : "Uncategorized";
        vh.contraAccount.setText(String.format("%s • %s: %s", categoryText, contraPartyText, contraAccount != null && !contraAccount.isEmpty() ? contraAccount : "Unspecified"));
        
        // Use + or - based on financial impact (Increase = Green/+, Decrease = Red/-)
        BigDecimal displayAmount = amount.multiply(reportingRate);
        vh.amount.setText(String.format(Locale.getDefault(), "%s%s", isIncrease ? "+" : "-", CurrencyUtils.formatAmount(displayAmount, displayCurrency)));
        vh.amount.setTextColor(ContextCompat.getColor(context, isIncrease ? R.color.primary : R.color.tertiary));
        
        // Original Currency Display
        if (entry.currency != null && !entry.currency.equals(displayCurrency) && entry.originalAmount != null && entry.originalAmount.compareTo(BigDecimal.ZERO) != 0) {
            vh.originalAmount.setVisibility(View.VISIBLE);
            vh.originalAmount.setText(CurrencyUtils.formatAmount(entry.originalAmount, entry.currency));
        } else {
            vh.originalAmount.setVisibility(View.GONE);
        }
        
        // Sovereign Icon Logic
        int iconRes = isDebit ? R.drawable.ic_ledger_balance : R.drawable.ic_credit_card;
        vh.icon.setImageResource(iconRes);
        
        int themeColor = ContextCompat.getColor(context, isIncrease ? R.color.primary : R.color.tertiary);
        int backgroundTint = ContextCompat.getColor(context, isIncrease ? R.color.primary_fixed : R.color.tertiary_fixed);
        
        vh.icon.setImageTintList(ColorStateList.valueOf(themeColor));
        ((View)vh.icon.getParent()).setBackgroundTintList(ColorStateList.valueOf(backgroundTint));

        vh.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(entry.transactionId);
            }
        });
    }

    private boolean isAccountIncrease(Ledger.LedgerType type, LedgerEntry.PrimaryParty party) {
        if (type == null) return party == LedgerEntry.PrimaryParty.DEBIT; // Default to Debit=+
        
        switch (type) {
            case CURRENT_ASSET:
            case FIX_ASSET:
            case EXPENSE:
                return party == LedgerEntry.PrimaryParty.DEBIT;
            case CURRENT_LIABILITY:
            case LONG_TERM_LIABILITY:
            case EQUITY:
            case INCOME:
                return party == LedgerEntry.PrimaryParty.CREDIT;
            default:
                return party == LedgerEntry.PrimaryParty.DEBIT;
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class LedgerItemViewHolder extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView description, contraAccount, amount, originalAmount;

        public LedgerItemViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.entry_icon);
            description = itemView.findViewById(R.id.ledger_description);
            contraAccount = itemView.findViewById(R.id.contra_account_label);
            amount = itemView.findViewById(R.id.ledger_amount);
            originalAmount = itemView.findViewById(R.id.ledger_original_amount);
        }
    }
}
