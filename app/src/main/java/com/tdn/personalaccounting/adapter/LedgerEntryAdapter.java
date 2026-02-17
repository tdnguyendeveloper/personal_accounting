package com.tdn.personalaccounting.adapter;

import android.content.Context;
import android.graphics.Typeface;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.LedgerEntry;
import com.tdn.personalaccounting.repository.entity.JournalEntry;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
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

    public LedgerEntryAdapter(Context context) {
        this.inflater = LayoutInflater.from(context);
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

        // Date format: Day in bold, Month/Year small below
        SimpleDateFormat daySdf = new SimpleDateFormat("dd", Locale.getDefault());
        SimpleDateFormat monthYearSdf = new SimpleDateFormat("MMM\nyyyy", Locale.getDefault());
        
        String day = daySdf.format(entry.date);
        String monthYear = monthYearSdf.format(entry.date);
        SpannableString dateSpannable = new SpannableString(day + "\n" + monthYear);
        dateSpannable.setSpan(new StyleSpan(Typeface.BOLD), 0, day.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        dateSpannable.setSpan(new RelativeSizeSpan(0.7f), day.length(), dateSpannable.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        vh.date.setText(dateSpannable);
        
        vh.description.setText(entry.description);
        
        // Ref: Account type prefix + translated account name
        if (entry.offsetAccountTypePrefix != null && !entry.offsetAccountTypePrefix.isEmpty()) {
            vh.ref.setText(String.format("%s: %s", entry.offsetAccountTypePrefix, entry.offsetAccountName));
            vh.ref.setVisibility(View.VISIBLE);
        } else {
            vh.ref.setText(entry.offsetAccountName);
        }

        if (entry.journalEntry.getType() == JournalEntry.EntryType.DEBIT) {
            vh.debit.setText(formatValue(entry.journalEntry.getAmount()));
            vh.credit.setText("—");
        } else {
            vh.debit.setText("—");
            vh.credit.setText(formatValue(entry.journalEntry.getAmount()));
        }

        vh.balance.setText(formatValue(entry.runningBalance));

        vh.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(entry.transactionId);
            }
        });
    }

    private String formatValue(BigDecimal amount) {
        if (amount == null) return "0.00";
        return String.format(Locale.getDefault(), "%,.2f", amount.abs());
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class LedgerItemViewHolder extends RecyclerView.ViewHolder {
        TextView date, description, ref, debit, credit, balance;

        public LedgerItemViewHolder(@NonNull View itemView) {
            super(itemView);
            date = itemView.findViewById(R.id.ledger_date);
            description = itemView.findViewById(R.id.ledger_description);
            ref = itemView.findViewById(R.id.ledger_ref);
            debit = itemView.findViewById(R.id.ledger_debit);
            credit = itemView.findViewById(R.id.ledger_credit);
            balance = itemView.findViewById(R.id.ledger_balance);
        }
    }
}
