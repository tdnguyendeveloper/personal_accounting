package com.tdn.personalaccounting.model;

import com.tdn.personalaccounting.repository.entity.Account;
import java.math.BigDecimal;

public class AccountWithBalance {
    public Account account;
    public BigDecimal balance;

    public AccountWithBalance(Account account, BigDecimal balance) {
        this.account = account;
        this.balance = balance;
    }
}
