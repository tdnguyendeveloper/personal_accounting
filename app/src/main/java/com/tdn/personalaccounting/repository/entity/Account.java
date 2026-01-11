package com.tdn.personalaccounting.repository.entity;

import android.content.Context;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import com.tdn.personalaccounting.R;

@Entity(tableName = "accounts")
public class Account {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String name;
    private AccountType type;

    public enum AccountType {
        CURRENT_ASSET,
        FIX_ASSET,
        CURRENT_LIABILITY,
        LONG_TERM_LIABILITY,
        INCOME,
        EXPENSE;

        public String getDisplayName(Context context) {
            switch (this) {
                case CURRENT_ASSET: return context.getString(R.string.current_assets);
                case FIX_ASSET: return context.getString(R.string.fixed_assets);
                case CURRENT_LIABILITY: return context.getString(R.string.current_liabilities);
                case LONG_TERM_LIABILITY: return context.getString(R.string.long_term_liabilities);
                case INCOME: return context.getString(R.string.incomes);
                case EXPENSE: return context.getString(R.string.expenses_label);
                default: return name();
            }
        }
    }

    public Account() {}

    public Account(long id, String name, AccountType type) {
        this.id = id;
        this.name = name;
        this.type = type;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public AccountType getType() {
        return type;
    }

    public void setType(AccountType type) {
        this.type = type;
    }
}
