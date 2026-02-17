package com.tdn.personalaccounting.model;

import com.tdn.personalaccounting.repository.entity.Account;
import java.math.BigDecimal;

public class AccountWithBalance {
    public Account account;
    public String translatedName;
    public BigDecimal balance;

    public AccountWithBalance(Account account, String translatedName, BigDecimal balance) {
        this.account = account;
        this.translatedName = translatedName;
        this.balance = balance;
    }
}
