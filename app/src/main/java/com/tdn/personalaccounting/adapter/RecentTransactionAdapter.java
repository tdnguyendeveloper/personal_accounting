package com.tdn.personalaccounting.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.persistance.JournalEntry;
import com.tdn.personalaccounting.persistance.TransactionWithJournalEntries;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class RecentTransactionAdapter extends RecyclerView.Adapter<RecentTransactionAdapter.RecentTransactionViewHolder> {

    private final List<TransactionWithJournalEntries> transactionList;
    private final Map<Long, String> accountIdToNameMap;
    private final Context context;

    public RecentTransactionAdapter(List<TransactionWithJournalEntries> transactionList, List<Account> accounts, Context context) {
        this.transactionList = transactionList;
        this.accountIdToNameMap = accounts.stream().collect(Collectors.toMap(Account::getId, Account::getName));
        this.context = context;
    }

    @NonNull
    @Override
    public RecentTransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recent_transaction, parent, false);
        return new RecentTransactionViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull RecentTransactionViewHolder holder, int position) {
        TransactionWithJournalEntries transaction = transactionList.get(position);
        holder.descriptionTextView.setText(transaction.transaction.getDescription());

        String accounts = transaction.journalEntries.stream()
                .map(entry -> accountIdToNameMap.get(entry.getAccountId()))
                .collect(Collectors.joining(", "));
        holder.categoryTextView.setText(accounts);

        if (!transaction.journalEntries.isEmpty()) {
            JournalEntry firstEntry = transaction.journalEntries.get(0);
            holder.amountTextView.setText(String.format(Locale.getDefault(), "$%.2f", firstEntry.getAmount()));
            if (firstEntry.getType() == JournalEntry.EntryType.DEBIT) {
                holder.amountTextView.setTextColor(ContextCompat.getColor(context, R.color.debit_color));
            } else {
                holder.amountTextView.setTextColor(ContextCompat.getColor(context, R.color.credit_color));
            }
        } else {
            holder.amountTextView.setText("$0.00");
            holder.amountTextView.setTextColor(ContextCompat.getColor(context, R.color.black));
        }
    }

    @Override
    public int getItemCount() {
        return transactionList.size();
    }

    public static class RecentTransactionViewHolder extends RecyclerView.ViewHolder {
        public ImageView iconImageView;
        public TextView descriptionTextView;
        public TextView categoryTextView;
        public TextView amountTextView;

        public RecentTransactionViewHolder(View view) {
            super(view);
            iconImageView = view.findViewById(R.id.transaction_icon);
            descriptionTextView = view.findViewById(R.id.transaction_description);
            categoryTextView = view.findViewById(R.id.transaction_category);
            amountTextView = view.findViewById(R.id.transaction_amount);
        }
    }
}
