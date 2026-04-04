package com.tdn.personalaccounting.util.converter;

import androidx.room.TypeConverter;

import com.tdn.personalaccounting.repository.entity.Ledger;

public class LedgerTypeConverter {
    @TypeConverter
    public static Ledger.LedgerType fromString(String value) {
        return value == null ? null : Ledger.LedgerType.valueOf(value);
    }

    @TypeConverter
    public static String toString(Ledger.LedgerType value) {
        return value == null ? null : value.name();
    }
}
