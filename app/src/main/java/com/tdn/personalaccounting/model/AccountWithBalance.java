package com.tdn.personalaccounting.model;

import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.repository.entity.AccountIcon;
import java.math.BigDecimal;

public class AccountWithBalance {
    public Account account;
    public String translatedName;
    public BigDecimal balance;
    public AccountIcon icon;

    public AccountWithBalance(Account account, String translatedName, BigDecimal balance, AccountIcon icon) {
        this.account = account;
        this.translatedName = translatedName;
        this.balance = balance;
        this.icon = icon;
    }
}
