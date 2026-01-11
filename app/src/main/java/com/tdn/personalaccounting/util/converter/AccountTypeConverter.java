package com.tdn.personalaccounting.util.converter;

import androidx.room.TypeConverter;
import com.tdn.personalaccounting.repository.entity.Account;

public class AccountTypeConverter {
    @TypeConverter
    public static Account.AccountType fromString(String value) {
        return value == null ? null : Account.AccountType.valueOf(value);
    }

    @TypeConverter
    public static String toString(Account.AccountType value) {
        return value == null ? null : value.name();
    }
}
