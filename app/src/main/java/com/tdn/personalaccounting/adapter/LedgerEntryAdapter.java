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
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.LedgerEntry;
import com.tdn.personalaccounting.repository.entity.Account;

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

        // Date format: Month (Small) and Day (Bold)
        if (entry.date != null) {
            SimpleDateFormat monthSdf = new SimpleDateFormat("MMM", Locale.getDefault());
            SimpleDateFormat daySdf = new SimpleDateFormat("dd", Locale.getDefault());
            
            String month = monthSdf.format(entry.date).toUpperCase();
            String day = daySdf.format(entry.date);
            SpannableString dateSpannable = new SpannableString(month + "\n" + day);
            dateSpannable.setSpan(new RelativeSizeSpan(0.8f), 0, month.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            dateSpannable.setSpan(new StyleSpan(Typeface.BOLD), month.length() + 1, dateSpannable.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            vh.date.setText(dateSpannable);
        } else {
            vh.date.setText("");
        }
        
        vh.description.setText(entry.description != null ? entry.description : "");
        vh.balance.setText(formatValue(entry.runningBalance));

        // Binding Debit/Credit details with conditional dimming
        vh.debitAccount.setText(entry.debitAccountName != null ? entry.debitAccountName : "N/A");
        vh.debitValue.setText(formatValue(entry.debitAmount));
        
        vh.creditAccount.setText(entry.creditAccountName != null ? entry.creditAccountName : "N/A");
        vh.creditValue.setText(formatValue(entry.creditAmount));

        updateHeadersAndColors(vh, entry);
        applyVisualEffect(vh, entry);

        vh.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(entry.transactionId);
            }
        });
    }

    private void updateHeadersAndColors(LedgerItemViewHolder vh, LedgerEntry entry) {
        Context context = vh.itemView.getContext();
        int green = ContextCompat.getColor(context, R.color.debit_text_color);
        int red = ContextCompat.getColor(context, R.color.credit_text_color);

        if (entry.accountType != null) {
            boolean isAssetOrExpense = entry.accountType == Account.AccountType.CURRENT_ASSET ||
                                       entry.accountType == Account.AccountType.FIX_ASSET ||
                                       entry.accountType == Account.AccountType.EXPENSE;
            
            if (isAssetOrExpense) {
                vh.debitHeader.setText("DEBIT (+)");
                vh.debitHeader.setTextColor(green);
                vh.debitValue.setTextColor(green);
                
                vh.creditHeader.setText("CREDIT (-)");
                vh.creditHeader.setTextColor(red);
                vh.creditValue.setTextColor(red);
            } else {
                vh.debitHeader.setText("DEBIT (-)");
                vh.debitHeader.setTextColor(red);
                vh.debitValue.setTextColor(red);
                
                vh.creditHeader.setText("CREDIT (+)");
                vh.creditHeader.setTextColor(green);
                vh.creditValue.setTextColor(green);
            }
        } else {
            // General Ledger default
            vh.debitHeader.setText("DEBIT (+)");
            vh.debitHeader.setTextColor(green);
            vh.debitValue.setTextColor(green);
            
            vh.creditHeader.setText("CREDIT (-)");
            vh.creditHeader.setTextColor(red);
            vh.creditValue.setTextColor(red);
        }
    }

    private void applyVisualEffect(LedgerItemViewHolder vh, LedgerEntry entry) {
        float dimAlpha = 0.4f;
        float fullAlpha = 1.0f;

        if (vh.debitGroup != null) {
            vh.debitGroup.setAlpha(entry.primaryParty == LedgerEntry.PrimaryParty.CREDIT ? dimAlpha : fullAlpha);
        }
        if (vh.creditGroup != null) {
            vh.creditGroup.setAlpha(entry.primaryParty == LedgerEntry.PrimaryParty.DEBIT ? dimAlpha : fullAlpha);
        }
    }

    private String formatValue(BigDecimal amount) {
        if (amount == null) return "$0.00";
        return String.format(Locale.getDefault(), "$%,.2f", amount.abs());
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class LedgerItemViewHolder extends RecyclerView.ViewHolder {
        TextView date, description, balance;
        TextView debitAccount, debitValue, creditAccount, creditValue;
        TextView debitHeader, creditHeader;
        View debitGroup, creditGroup;

        public LedgerItemViewHolder(@NonNull View itemView) {
            super(itemView);
            date = itemView.findViewById(R.id.ledger_date);
            description = itemView.findViewById(R.id.ledger_description);
            balance = itemView.findViewById(R.id.ledger_balance);
            
            debitAccount = itemView.findViewById(R.id.debit_account);
            debitValue = itemView.findViewById(R.id.ledger_debit);
            creditAccount = itemView.findViewById(R.id.credit_account);
            creditValue = itemView.findViewById(R.id.ledger_credit);

            debitHeader = itemView.findViewById(R.id.debit_header);
            creditHeader = itemView.findViewById(R.id.credit_header);

            // Access parents carefully as they might be different in future layout changes
            debitGroup = (debitAccount != null) ? (View) debitAccount.getParent() : null;
            creditGroup = (creditAccount != null) ? (View) creditAccount.getParent() : null;
        }
    }
}
