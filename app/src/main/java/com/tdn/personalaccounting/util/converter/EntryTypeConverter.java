package com.tdn.personalaccounting.util.converter;

import androidx.room.TypeConverter;

import com.tdn.personalaccounting.repository.entity.JournalEntry;

public class EntryTypeConverter {
    @TypeConverter
    public static JournalEntry.EntryType fromString(String value) {
        return value == null ? null : JournalEntry.EntryType.valueOf(value);
    }

    @TypeConverter
    public static String toString(JournalEntry.EntryType value) {
        return value == null ? null : value.name();
    }
}
