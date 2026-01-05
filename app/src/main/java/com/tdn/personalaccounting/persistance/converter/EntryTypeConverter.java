package com.tdn.personalaccounting.persistance.converter;

import androidx.room.TypeConverter;
import com.tdn.personalaccounting.persistance.JournalEntry;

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
