package com.tdn.personalaccounting.model;

import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.repository.entity.AccountIcon;
import java.math.BigDecimal;

public class AccountSummary {
    public final Account account;
    public final String translatedName;
    public final BigDecimal openingBalance;
    public final BigDecimal debitTotal;
    public final BigDecimal creditTotal;
    public final BigDecimal closingBalance;
    public final AccountIcon icon;

    public AccountSummary(Account account, String translatedName, BigDecimal openingBalance, BigDecimal debitTotal, BigDecimal creditTotal, BigDecimal closingBalance, AccountIcon icon) {
        this.account = account;
        this.translatedName = translatedName;
        this.openingBalance = openingBalance;
        this.debitTotal = debitTotal;
        this.creditTotal = creditTotal;
        this.closingBalance = closingBalance;
        this.icon = icon;
    }
}
