package com.tdn.personalaccounting.repository.entity;

import android.content.Context;
import android.text.TextUtils;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import com.tdn.personalaccounting.R;

@Entity(tableName = "accounts")
public class Account {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String name;
    private String nameKey;
    private AccountType type;
    private String iconName;
    private String svgPathData;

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

    public Account(long id, String name, String nameKey, AccountType type) {
        this(id, name, nameKey, type, null, null);
    }

    public Account(long id, String name, AccountType type) {
        this(id, name, null, type, null, null);
    }

    public Account(long id, String name, String nameKey, AccountType type, String iconName, String svgPathData) {
        this.id = id;
        this.name = name;
        this.nameKey = nameKey;
        this.type = type;
        this.iconName = iconName;
        this.svgPathData = svgPathData;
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

    public int getIconResourceId(Context context) {
        if (TextUtils.isEmpty(iconName)) {
            return R.drawable.ic_account_circle; // default icon
        }
        int resId = context.getResources().getIdentifier(iconName, "drawable", context.getPackageName());
        return resId != 0 ? resId : R.drawable.ic_account_circle;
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

    public AccountType getType() {
        return type;
    }

    public void setType(AccountType type) {
        this.type = type;
    }

    public String getIconName() {
        return iconName;
    }

    public void setIconName(String iconName) {
        this.iconName = iconName;
    }

    public String getSvgPathData() {
        return svgPathData;
    }

    public void setSvgPathData(String svgPathData) {
        this.svgPathData = svgPathData;
    }
}
