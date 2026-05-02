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
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.LedgerEntry;
import com.tdn.personalaccounting.repository.entity.Ledger;
import com.tdn.personalaccounting.util.CurrencyUtils;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Objects;

/**
 * High-performance adapter for ledger entries using ListAdapter and DiffUtil.
 */
public class LedgerEntryAdapter extends ListAdapter<LedgerEntry, LedgerEntryAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(long transactionId);
    }

    private final LayoutInflater inflater;
    private OnItemClickListener listener;
    private BigDecimal reportingRate = BigDecimal.ONE;
    private String displayCurrency = "USD";

    public LedgerEntryAdapter(Context context) {
        super(DIFF_CALLBACK);
        this.inflater = LayoutInflater.from(context);
    }

    public void setReportingContext(BigDecimal rate, String currency) {
        this.reportingRate = rate != null ? rate : BigDecimal.ONE;
        this.displayCurrency = currency != null ? currency : "USD";
        notifyItemRangeChanged(0, getItemCount());
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = inflater.inflate(R.layout.item_ledger_entry, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LedgerEntry entry = getItem(position);
        Context context = holder.itemView.getContext();

        BigDecimal amount = (entry.journalEntry != null) ? entry.journalEntry.getAmount() : BigDecimal.ZERO;
        boolean isDebit = entry.primaryParty == LedgerEntry.PrimaryParty.DEBIT;
        boolean isIncrease = isAccountIncrease(entry.ledgerType, entry.primaryParty);

        String contraPartyText = isDebit ? "Credit" : "Debit";
        String contraAccount = isDebit ? entry.creditLedgerName : entry.debitLedgerName;

        holder.description.setText(entry.description);

        String categoryText = entry.categoryName != null ? entry.categoryName : "Uncategorized";
        holder.contraAccount.setText(String.format("%s • %s: %s", categoryText, contraPartyText, contraAccount != null && !contraAccount.isEmpty() ? contraAccount : "Unspecified"));

        BigDecimal displayAmount = amount.multiply(reportingRate);
        holder.amount.setText(String.format(Locale.getDefault(), "%s%s", isIncrease ? "+" : "-", CurrencyUtils.formatAmount(displayAmount, displayCurrency)));
        holder.amount.setTextColor(ContextCompat.getColor(context, isIncrease ? R.color.primary : R.color.tertiary));

        if (entry.currency != null && !entry.currency.equals(displayCurrency) && entry.originalAmount != null && entry.originalAmount.compareTo(BigDecimal.ZERO) != 0) {
            holder.originalAmount.setVisibility(View.VISIBLE);
            holder.originalAmount.setText(CurrencyUtils.formatAmount(entry.originalAmount, entry.currency));
        } else {
            holder.originalAmount.setVisibility(View.GONE);
        }

        int iconRes = isDebit ? R.drawable.ic_ledger_balance : R.drawable.ic_credit_card;
        holder.icon.setImageResource(iconRes);

        int themeColor = ContextCompat.getColor(context, isIncrease ? R.color.primary : R.color.tertiary);
        int backgroundTint = ContextCompat.getColor(context, isIncrease ? R.color.primary_fixed : R.color.tertiary_fixed);

        holder.icon.setImageTintList(ColorStateList.valueOf(themeColor));
        ((View) holder.icon.getParent()).setBackgroundTintList(ColorStateList.valueOf(backgroundTint));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(entry.transactionId);
            }
        });
    }

    private boolean isAccountIncrease(Ledger.LedgerType type, LedgerEntry.PrimaryParty party) {
        if (type == null) return party == LedgerEntry.PrimaryParty.DEBIT;

        return switch (type) {
            case CURRENT_ASSET, FIX_ASSET, EXPENSE -> party == LedgerEntry.PrimaryParty.DEBIT;
            case CURRENT_LIABILITY, LONG_TERM_LIABILITY, EQUITY, INCOME ->
                    party == LedgerEntry.PrimaryParty.CREDIT;
        };
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView description, contraAccount, amount, originalAmount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.entry_icon);
            description = itemView.findViewById(R.id.ledger_description);
            contraAccount = itemView.findViewById(R.id.contra_account_label);
            amount = itemView.findViewById(R.id.ledger_amount);
            originalAmount = itemView.findViewById(R.id.ledger_original_amount);
        }
    }

    private static final DiffUtil.ItemCallback<LedgerEntry> DIFF_CALLBACK = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull LedgerEntry oldItem, @NonNull LedgerEntry newItem) {
            return oldItem.transactionId == newItem.transactionId && Objects.equals(oldItem.journalEntry.getId(), newItem.journalEntry.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull LedgerEntry oldItem, @NonNull LedgerEntry newItem) {
            return oldItem.transactionId == newItem.transactionId && Objects.equals(oldItem.description, newItem.description) && Objects.equals(oldItem.categoryName, newItem.categoryName) && oldItem.journalEntry.getAmount().compareTo(newItem.journalEntry.getAmount()) == 0 && oldItem.primaryParty == newItem.primaryParty;
        }
    };
}
