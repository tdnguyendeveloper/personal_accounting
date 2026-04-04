package com.tdn.personalaccounting.model;

import com.tdn.personalaccounting.repository.entity.Ledger;
import com.tdn.personalaccounting.repository.entity.LedgerIcon;

import java.math.BigDecimal;

public class LedgerWithBalance {
    public Ledger ledger;
    public String translatedName;
    public BigDecimal balance;
    public LedgerIcon icon;

    public LedgerWithBalance(Ledger ledger, String translatedName, BigDecimal balance, LedgerIcon icon) {
        this.ledger = ledger;
        this.translatedName = translatedName;
        this.balance = balance;
        this.icon = icon;
    }
}
