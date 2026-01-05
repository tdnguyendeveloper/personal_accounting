package com.tdn.personalaccounting.adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.tdn.personalaccounting.LedgerActivity;
import com.tdn.personalaccounting.R;
import com.tdn.personalaccounting.model.AccountWithBalance;

import java.util.ArrayList;
import java.util.List;

public class AccountBalanceAdapter extends RecyclerView.Adapter<AccountBalanceAdapter.AccountBalanceViewHolder> {

    private final List<AccountWithBalance> accountList = new ArrayList<>();

    @NonNull
    @Override
    public AccountBalanceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_account_balance, parent, false);
        return new AccountBalanceViewHolder(itemView);
    }

    public void setData(List<AccountWithBalance> newAccountList) {
        this.accountList.clear();
        this.accountList.addAll(newAccountList);
        notifyDataSetChanged();
    }

    @Override
    public void onBindViewHolder(@NonNull AccountBalanceViewHolder holder, int position) {
        AccountWithBalance accountWithBalance = accountList.get(position);
        holder.accountNameTextView.setText(accountWithBalance.account.getName());
        holder.accountBalanceTextView.setText(String.format("$%.2f", accountWithBalance.balance));
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), LedgerActivity.class);
            intent.putExtra("accountId", accountWithBalance.account.getId());
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return accountList.size();
    }

    public static class AccountBalanceViewHolder extends RecyclerView.ViewHolder {
        public TextView accountNameTextView;
        public TextView accountBalanceTextView;

        public AccountBalanceViewHolder(View view) {
            super(view);
            accountNameTextView = view.findViewById(R.id.account_name_text_view);
            accountBalanceTextView = view.findViewById(R.id.account_balance_text_view);
        }
    }
}
