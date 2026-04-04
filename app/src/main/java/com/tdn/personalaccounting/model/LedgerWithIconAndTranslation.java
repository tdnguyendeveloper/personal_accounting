package com.tdn.personalaccounting.model;

import androidx.room.Embedded;

import com.tdn.personalaccounting.repository.entity.Ledger;
import com.tdn.personalaccounting.repository.entity.LedgerIcon;

public class LedgerWithIconAndTranslation {
    @Embedded
    public Ledger ledger;
    public String translatedName;
    @Embedded(prefix = "icon_")
    public LedgerIcon icon;
}
