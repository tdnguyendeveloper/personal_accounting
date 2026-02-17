package com.tdn.personalaccounting.repository.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "account_translations",
        foreignKeys = @ForeignKey(entity = Account.class,
                parentColumns = "id",
                childColumns = "accountId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index(value = {"accountId", "locale"}, unique = true)})
public class AccountTranslation {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private long accountId;
    private String locale; // e.g., "en", "vi"
    private String name;

    public AccountTranslation(long accountId, String locale, String name) {
        this.accountId = accountId;
        this.locale = locale;
        this.name = name;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getAccountId() { return accountId; }
    public void setAccountId(long accountId) { this.accountId = accountId; }
    public String getLocale() { return locale; }
    public void setLocale(String locale) { this.locale = locale; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
