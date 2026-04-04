package com.tdn.personalaccounting.util.converter;

import androidx.room.TypeConverter;

import com.tdn.personalaccounting.repository.entity.TransactionStatus;

public class TransactionStatusConverter {
    @TypeConverter
    public static TransactionStatus toStatus(String value) {
        return value == null ? null : TransactionStatus.valueOf(value);
    }

    @TypeConverter
    public static String fromStatus(TransactionStatus status) {
        return status == null ? null : status.name();
    }
}
