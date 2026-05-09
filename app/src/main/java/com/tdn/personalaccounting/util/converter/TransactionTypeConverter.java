package com.tdn.personalaccounting.util.converter;

import androidx.room.TypeConverter;

import com.tdn.personalaccounting.repository.entity.TransactionType;

public class TransactionTypeConverter {
    @TypeConverter
    public static TransactionType toTransactionType(String value) {
        if ("TRANSFER".equals(value)) return TransactionType.FINANCIAL;
        return value == null ? null : TransactionType.valueOf(value);
    }

    @TypeConverter
    public static String fromTransactionType(TransactionType type) {
        return type == null ? null : type.name();
    }
}
