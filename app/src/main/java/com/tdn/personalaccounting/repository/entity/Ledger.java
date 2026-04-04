package com.tdn.personalaccounting.repository.entity;

import android.content.Context;
import android.text.TextUtils;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import com.tdn.personalaccounting.R;

@Entity(tableName = "ledgers")
public class Ledger {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String name;
    private String nameKey;
    private LedgerType type;
    private long iconId;

    public enum LedgerType {
        CURRENT_ASSET,
        FIX_ASSET,
        CURRENT_LIABILITY,
        LONG_TERM_LIABILITY,
        EQUITY,
        INCOME,
        EXPENSE;

        public String getDisplayName(Context context) {
            switch (this) {
                case CURRENT_ASSET:
                    return context.getString(R.string.current_assets);
                case FIX_ASSET:
                    return context.getString(R.string.fixed_assets);
                case CURRENT_LIABILITY:
                    return context.getString(R.string.current_liabilities);
                case LONG_TERM_LIABILITY:
                    return context.getString(R.string.long_term_liabilities);
                case EQUITY:
                    return context.getString(R.string.equity);
                case INCOME:
                    return context.getString(R.string.incomes);
                case EXPENSE:
                    return context.getString(R.string.expenses_label);
                default:
                    return name();
            }
        }
    }

    public Ledger() {
    }

    @Ignore
    public Ledger(long id, String name, String nameKey, LedgerType type) {
        this(id, name, nameKey, type, 0);
    }

    @Ignore
    public Ledger(long id, String name, LedgerType type) {
        this(id, name, null, type, 0);
    }

    @Ignore
    public Ledger(long id, String name, String nameKey, LedgerType type, long iconId) {
        this.id = id;
        this.name = name;
        this.nameKey = nameKey;
        this.type = type;
        this.iconId = iconId;
    }

    public String getDisplayName(Context context) {
        if (!TextUtils.isEmpty(nameKey)) {
            int resId = context.getResources().getIdentifier(nameKey, "string", context.getPackageName());
            if (resId != 0) {
                return context.getString(resId);
            }
        }
        return name;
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

    public String getNameKey() {
        return nameKey;
    }

    public void setNameKey(String nameKey) {
        this.nameKey = nameKey;
    }

    public LedgerType getType() {
        return type;
    }

    public void setType(LedgerType type) {
        this.type = type;
    }

    public long getIconId() {
        return iconId;
    }

    public void setIconId(long iconId) {
        this.iconId = iconId;
    }
}
