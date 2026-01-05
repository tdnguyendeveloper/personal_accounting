package com.tdn.personalaccounting.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.persistance.Account;
import com.tdn.personalaccounting.persistance.JournalEntry;
import com.tdn.personalaccounting.persistance.TransactionWithJournalEntries;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class TransactionWithJournalEntriesAdapter extends RecyclerView.Adapter<TransactionWithJournalEntriesAdapter.TransactionViewHolder> {

    private final List<TransactionWithJournalEntries> transactionList;
    private final Map<Long, String> accountIdToNameMap;
    private final LayoutInflater inflater;
    private final Context context;

    public TransactionWithJournalEntriesAdapter(List<TransactionWithJournalEntries> transactionList, List<Account> accounts, Context context) {
        this.transactionList = transactionList;
        this.accountIdToNameMap = accounts.stream().collect(Collectors.toMap(Account::getId, Account::getName));
        this.inflater = LayoutInflater.from(context);
        this.context = context;
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = inflater.inflate(R.layout.item_journal_entry, parent, false);
        return new TransactionViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        TransactionWithJournalEntries transaction = transactionList.get(position);
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd", Locale.getDefault());
        holder.date.setText(sdf.format(transaction.transaction.getDate()));
        holder.description.setText(transaction.transaction.getDescription());

        holder.entriesContainer.removeAllViews();

        for (JournalEntry entry : transaction.journalEntries) {
            View entryView = inflater.inflate(R.layout.item_journal_entry_detail, holder.entriesContainer, false);
            TextView accountName = entryView.findViewById(R.id.entry_account_name);
            TextView debitAmount = entryView.findViewById(R.id.entry_debit_amount);
            TextView creditAmount = entryView.findViewById(R.id.entry_credit_amount);

            accountName.setText(accountIdToNameMap.get(entry.getAccountId()));

            if (entry.getType() == JournalEntry.EntryType.DEBIT) {
                debitAmount.setText(String.format(Locale.getDefault(), "$%.2f", entry.getAmount()));
                debitAmount.setTextColor(ContextCompat.getColor(context, R.color.debit_color));
                creditAmount.setText("");
            } else {
                debitAmount.setText("");
                creditAmount.setText(String.format(Locale.getDefault(), "$%.2f", entry.getAmount()));
                creditAmount.setTextColor(ContextCompat.getColor(context, R.color.credit_color));
            }
            holder.entriesContainer.addView(entryView);
        }
    }

    @Override
    public int getItemCount() {
        return transactionList.size();
    }

    public static class TransactionViewHolder extends RecyclerView.ViewHolder {
        private final TextView date;
        private final TextView description;
        private final LinearLayout entriesContainer;

        public TransactionViewHolder(View view) {
            super(view);
            date = view.findViewById(R.id.journal_date);
            description = view.findViewById(R.id.journal_description);
            entriesContainer = view.findViewById(R.id.journal_entries_container);
        }
    }
}
