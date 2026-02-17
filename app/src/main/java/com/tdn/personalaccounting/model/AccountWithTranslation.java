package com.tdn.personalaccounting.model;

import androidx.room.Embedded;
import com.tdn.personalaccounting.repository.entity.Account;

public class AccountWithTranslation {
    @Embedded
    public Account account;
    public String translatedName;
}
