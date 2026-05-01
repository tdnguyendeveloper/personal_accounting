package com.tdn.personalaccounting.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.LedgerWithTranslation;
import com.tdn.personalaccounting.repository.entity.Category;
import com.tdn.personalaccounting.repository.entity.JournalEntry;
import com.tdn.personalaccounting.repository.entity.TransactionStatus;
import com.tdn.personalaccounting.repository.entity.TransactionWithJournalEntries;
import com.tdn.personalaccounting.ui.AddEditTransactionDialogFragment;

import java.math.BigDecimal;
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
    private Map<Long, String> ledgerIdToNameMap;
    private final LayoutInflater inflater;
    private final Context context;
    private BigDecimal reportingRate = BigDecimal.ONE;
    private String displayCurrency = "USD";

    public TransactionWithJournalEntriesAdapter(Context context) {
        this.inflater = LayoutInflater.from(context);
        this.context = context;
    }

    public void setReportingContext(BigDecimal rate, String currency) {
        this.reportingRate = rate != null ? rate : BigDecimal.ONE;
        this.displayCurrency = currency != null ? currency : "USD";
        notifyDataSetChanged();
    }

    public void setLedgers(List<LedgerWithTranslation> accounts) {
        if (accounts != null) {
            this.ledgerIdToNameMap = accounts.stream().collect(Collectors.toMap(awt -> awt.ledger.getId(), awt -> awt.translatedName));
            notifyDataSetChanged();
        }
    }

    public void setTransactions(List<TransactionWithJournalEntries> newTransactionList) {
        displayList.clear();
        if (newTransactionList != null && !newTransactionList.isEmpty()) {
            Calendar cal = Calendar.getInstance();
            int lastDay = -1;
            int lastMonth = -1;
            int lastYear = -1;

            for (TransactionWithJournalEntries transaction : newTransactionList) {
                cal.setTime(transaction.transaction.getDate());
                int currentDay = cal.get(Calendar.DAY_OF_MONTH);
                int currentMonth = cal.get(Calendar.MONTH);
                int currentYear = cal.get(Calendar.YEAR);

                if (currentDay != lastDay || currentMonth != lastMonth || currentYear != lastYear) {
                    SimpleDateFormat sdf = new SimpleDateFormat("MMMM d, yyyy", Locale.getDefault());
                    displayList.add(sdf.format(transaction.transaction.getDate()).toUpperCase());
                    lastDay = currentDay;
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
            String dateHeader = (String) displayList.get(position);
            ((HeaderViewHolder) holder).dateTextView.setText(dateHeader);
        } else if (holder instanceof TransactionViewHolder) {
            TransactionViewHolder vh = (TransactionViewHolder) holder;
            TransactionWithJournalEntries twj = (TransactionWithJournalEntries) displayList.get(position);

            vh.description.setText(twj.transaction.getDescription());

            Category category = twj.category;
            if (category != null) {
                vh.category.setText(category.getName());
                int resId = context.getResources().getIdentifier(category.getIconResName(), "drawable", context.getPackageName());
                if (resId != 0) {
                    vh.icon.setImageResource(resId);
                } else {
                    vh.icon.setImageResource(R.drawable.ic_dashboard_black_24dp);
                }
                if (category.getColor() != null) {
                    vh.iconContainer.setCardBackgroundColor(Color.parseColor(category.getColor()));
                    vh.icon.setImageTintList(ColorStateList.valueOf(Color.WHITE));
                }
            } else {
                vh.category.setText(R.string.choose_category);
                vh.icon.setImageResource(R.drawable.ic_assessment_black_24dp);
                vh.iconContainer.setCardBackgroundColor(ContextCompat.getColor(context, R.color.surface_container_low));
                vh.icon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.on_surface)));
            }

            BigDecimal totalAmount = BigDecimal.ZERO;
            for (JournalEntry entry : twj.journalEntries) {
                if (entry.getType() == JournalEntry.EntryType.DEBIT) {
                    totalAmount = totalAmount.add(entry.getAmount());
                }
            }
            
            // Convert functional base amount to display currency
            BigDecimal displayAmount = totalAmount.multiply(reportingRate);
            vh.amount.setText(com.tdn.personalaccounting.util.CurrencyUtils.formatAmount(displayAmount, displayCurrency));

            // Original Currency Display
            if (twj.transaction.getCurrency() != null && !twj.transaction.getCurrency().equals(displayCurrency) 
                    && twj.transaction.getOriginalAmount() != null && twj.transaction.getOriginalAmount().compareTo(BigDecimal.ZERO) != 0) {
                vh.originalAmount.setVisibility(View.VISIBLE);
                vh.originalAmount.setText(com.tdn.personalaccounting.util.CurrencyUtils.formatAmount(twj.transaction.getOriginalAmount(), twj.transaction.getCurrency()));
            } else {
                vh.originalAmount.setVisibility(View.GONE);
            }

            TransactionStatus status = twj.transaction.getStatus();
            if (status == null) status = TransactionStatus.CLEARED;
            vh.status.setText(status.name());

            vh.entriesContainer.removeAllViews();
            if (ledgerIdToNameMap != null) {
                for (JournalEntry entry : twj.journalEntries) {
                    View entryView = inflater.inflate(R.layout.item_journal_entry_detail, vh.entriesContainer, false);
                    View indicator = entryView.findViewById(R.id.entry_indicator);
                    TextView typeLabel = entryView.findViewById(R.id.entry_type_label);
                    TextView accountName = entryView.findViewById(R.id.entry_account_name);
                    TextView amount = entryView.findViewById(R.id.entry_amount);

                    boolean isDebit = entry.getType() == JournalEntry.EntryType.DEBIT;
                    indicator.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, isDebit ? R.color.color_income : R.color.color_expenses)));
                    typeLabel.setText(isDebit ? R.string.debits : R.string.credits);
                    accountName.setText(ledgerIdToNameMap.getOrDefault(entry.getLedgerId(), "Unknown"));
                    
                    BigDecimal entryDisplayAmount = entry.getAmount().multiply(reportingRate);
                    amount.setText(com.tdn.personalaccounting.util.CurrencyUtils.formatAmount(entryDisplayAmount, displayCurrency));

                    amount.setTextColor(ContextCompat.getColor(context, isDebit ? R.color.color_income : R.color.color_expenses));

                    vh.entriesContainer.addView(entryView);
                }
            }

            holder.itemView.setOnClickListener(v -> {
                if (context instanceof AppCompatActivity) {
                    AddEditTransactionDialogFragment.newInstance(twj.transaction.getId())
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
        private final TextView description;
        private final TextView category;
        private final TextView amount;
        private final TextView originalAmount;
        private final TextView status;
        private final ImageView icon;
        private final com.google.android.material.card.MaterialCardView iconContainer;
        private final LinearLayout entriesContainer;

        public TransactionViewHolder(View view) {
            super(view);
            description = view.findViewById(R.id.journal_description);
            category = view.findViewById(R.id.journal_category);
            amount = view.findViewById(R.id.journal_amount);
            originalAmount = view.findViewById(R.id.journal_original_amount);
            status = view.findViewById(R.id.journal_status);
            icon = view.findViewById(R.id.journal_icon);
            iconContainer = view.findViewById(R.id.journal_icon_container);
            entriesContainer = view.findViewById(R.id.journal_entries_container);
        }
    }

    public static class HeaderViewHolder extends RecyclerView.ViewHolder {
        private final TextView dateTextView;

        public HeaderViewHolder(View view) {
            super(view);
            dateTextView = view.findViewById(R.id.month_text_view);
        }
    }
}
