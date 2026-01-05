package com.tdn.personalaccounting.persistance.converter;

import androidx.room.TypeConverter;
import com.tdn.personalaccounting.persistance.Account;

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
