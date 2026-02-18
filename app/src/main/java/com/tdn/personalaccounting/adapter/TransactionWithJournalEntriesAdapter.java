package com.tdn.personalaccounting.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.AccountWithTranslation;
import com.tdn.personalaccounting.repository.entity.JournalEntry;
import com.tdn.personalaccounting.repository.entity.TransactionWithJournalEntries;
import com.tdn.personalaccounting.ui.AddEditTransactionDialogFragment;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class TransactionWithJournalEntriesAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM = 1;

    private List<Object> displayList = new ArrayList<>();
    private Map<Long, String> accountIdToNameMap;
    private final LayoutInflater inflater;
    private final Context context;

    public TransactionWithJournalEntriesAdapter(Context context) {
        this.inflater = LayoutInflater.from(context);
        this.context = context;
    }

    public void setAccounts(List<AccountWithTranslation> accounts) {
        if (accounts != null) {
            this.accountIdToNameMap = accounts.stream().collect(Collectors.toMap(awt -> awt.account.getId(), awt -> awt.translatedName));
            notifyDataSetChanged();
        }
    }

    public void setTransactions(List<TransactionWithJournalEntries> newTransactionList) {
        displayList.clear();
        if (newTransactionList != null && !newTransactionList.isEmpty()) {
            Calendar cal = Calendar.getInstance();
            int lastMonth = -1;
            int lastYear = -1;

            for (TransactionWithJournalEntries transaction : newTransactionList) {
                cal.setTime(transaction.transaction.getDate());
                int currentMonth = cal.get(Calendar.MONTH);
                int currentYear = cal.get(Calendar.YEAR);

                if (currentMonth != lastMonth || currentYear != lastYear) {
                    SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
                    displayList.add(sdf.format(transaction.transaction.getDate()));
                    lastMonth = currentMonth;
                    lastYear = currentYear;
                }
                displayList.add(transaction);
            }
        }
        notifyDataSetChanged();
    }

    public Object getItemAt(int position) {
        return displayList.get(position);
    }

    @Override
    public int getItemViewType(int position) {
        if (displayList.get(position) instanceof String) {
            return TYPE_HEADER;
        }
        return TYPE_ITEM;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View itemView = inflater.inflate(R.layout.item_month_header, parent, false);
            return new HeaderViewHolder(itemView);
        } else {
            View itemView = inflater.inflate(R.layout.item_journal_entry, parent, false);
            return new TransactionViewHolder(itemView);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderViewHolder) {
            String monthHeader = (String) displayList.get(position);
            ((HeaderViewHolder) holder).monthTextView.setText(monthHeader);
        } else if (holder instanceof TransactionViewHolder) {
            if (accountIdToNameMap == null) {
                return; // Accounts not set yet
            }
            TransactionWithJournalEntries transaction = (TransactionWithJournalEntries) displayList.get(position);
            
            SimpleDateFormat daySdf = new SimpleDateFormat("dd", Locale.getDefault());
            SimpleDateFormat monthSdf = new SimpleDateFormat("MMM", Locale.getDefault());
            
            String dayStr = daySdf.format(transaction.transaction.getDate());
            String monthStr = monthSdf.format(transaction.transaction.getDate()).toUpperCase();
            
            ((TransactionViewHolder) holder).date.setText(dayStr + "\n" + monthStr);
            ((TransactionViewHolder) holder).description.setText(transaction.transaction.getDescription());

            ((TransactionViewHolder) holder).entriesContainer.removeAllViews();

            for (JournalEntry entry : transaction.journalEntries) {
                View entryView = inflater.inflate(R.layout.item_journal_entry_detail, ((TransactionViewHolder) holder).entriesContainer, false);
                TextView accountName = entryView.findViewById(R.id.entry_account_name);
                TextView debitAmount = entryView.findViewById(R.id.entry_debit_amount);
                TextView creditAmount = entryView.findViewById(R.id.entry_credit_amount);

                accountName.setText(accountIdToNameMap.get(entry.getAccountId()));

                if (entry.getType() == JournalEntry.EntryType.DEBIT) {
                    debitAmount.setText(String.format(Locale.getDefault(), "$%.2f", entry.getAmount()));
                    debitAmount.setTextColor(ContextCompat.getColor(context, R.color.debit_text_color));
                    creditAmount.setText("");
                } else {
                    debitAmount.setText("");
                    creditAmount.setText(String.format(Locale.getDefault(), "$%.2f", entry.getAmount()));
                    creditAmount.setTextColor(ContextCompat.getColor(context, R.color.credit_text_color));
                }
                ((TransactionViewHolder) holder).entriesContainer.addView(entryView);
            }

            holder.itemView.setOnClickListener(v -> {
                if (context instanceof AppCompatActivity) {
                    AddEditTransactionDialogFragment.newInstance(transaction.transaction.getId())
                            .show(((AppCompatActivity) context).getSupportFragmentManager(), "edit_transaction");
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return displayList.size();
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

    public static class HeaderViewHolder extends RecyclerView.ViewHolder {
        private final TextView monthTextView;

        public HeaderViewHolder(View view) {
            super(view);
            monthTextView = (TextView) view;
        }
    }
}
