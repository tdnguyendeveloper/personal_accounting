package com.tdn.personalaccounting.model;

import androidx.room.Embedded;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.repository.entity.AccountIcon;

public class AccountWithIconAndTranslation {
    @Embedded
    public Account account;
    public String translatedName;
    @Embedded(prefix = "icon_")
    public AccountIcon icon;
}
