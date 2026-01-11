package com.tdn.personalaccounting.persistance;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.math.BigDecimal;

@Entity(tableName = "accounts")
public class Account {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String name;
    private AccountType type;
    private BigDecimal openingBalance = BigDecimal.ZERO;

    public enum AccountType {
        ASSET,
        LIABILITY,
        INCOME,
        EXPENSE
    }

    public Account() {}

    public Account(long id, String name, AccountType type) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.openingBalance = BigDecimal.ZERO;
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

    public BigDecimal getOpeningBalance() {
        return openingBalance;
    }

    public void setOpeningBalance(BigDecimal openingBalance) {
        this.openingBalance = openingBalance;
    }
}
