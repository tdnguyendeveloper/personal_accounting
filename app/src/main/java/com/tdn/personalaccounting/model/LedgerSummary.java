package com.tdn.personalaccounting.model;

import com.tdn.personalaccounting.repository.entity.Ledger;
import com.tdn.personalaccounting.repository.entity.LedgerIcon;

import java.math.BigDecimal;

public class LedgerSummary {
    public final Ledger ledger;
    public final String translatedName;
    public final BigDecimal openingBalance;
    public final BigDecimal debitTotal;
    public final BigDecimal creditTotal;
    public final BigDecimal closingBalance;
    public final LedgerIcon icon;

    public LedgerSummary(Ledger ledger, String translatedName, BigDecimal openingBalance, BigDecimal debitTotal, BigDecimal creditTotal, BigDecimal closingBalance, LedgerIcon icon) {
        this.ledger = ledger;
        this.translatedName = translatedName;
        this.openingBalance = openingBalance;
        this.debitTotal = debitTotal;
        this.creditTotal = creditTotal;
        this.closingBalance = closingBalance;
        this.icon = icon;
    }
}
