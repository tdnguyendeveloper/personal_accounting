package com.tdn.personalaccounting.adapter;

import android.content.Context;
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

    private List<Object> items = new ArrayList<>();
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
        LedgerEntry entry = (LedgerEntry) items.get(position);
        LedgerItemViewHolder vh = (LedgerItemViewHolder) holder;

        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd", Locale.getDefault());
        vh.date.setText(sdf.format(entry.date));
        
        // Show the corresponding (offset) account name instead of the description
        vh.description.setText(entry.offsetAccountName != null ? entry.offsetAccountName : entry.description);

        if (entry.journalEntry.getType() == JournalEntry.EntryType.DEBIT) {
            vh.debit.setText(formatCurrency(entry.journalEntry.getAmount()));
            vh.credit.setText("");
        } else {
            vh.debit.setText("");
            vh.credit.setText(formatCurrency(entry.journalEntry.getAmount()));
        }

        vh.balance.setText(formatCurrency(entry.runningBalance));

        vh.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(entry.transactionId);
            }
        });
    }

    private String formatCurrency(BigDecimal amount) {
        return String.format(Locale.getDefault(), "$%.2f", amount != null ? amount : BigDecimal.ZERO);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class LedgerItemViewHolder extends RecyclerView.ViewHolder {
        TextView date, description, debit, credit, balance;

        public LedgerItemViewHolder(@NonNull View itemView) {
            super(itemView);
            date = itemView.findViewById(R.id.ledger_date);
            description = itemView.findViewById(R.id.ledger_description);
            debit = itemView.findViewById(R.id.ledger_debit);
            credit = itemView.findViewById(R.id.ledger_credit);
            balance = itemView.findViewById(R.id.ledger_balance);
        }
    }
}
