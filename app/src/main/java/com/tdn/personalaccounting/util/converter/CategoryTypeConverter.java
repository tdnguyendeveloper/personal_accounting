package com.tdn.personalaccounting.util.converter;

import androidx.room.TypeConverter;

import com.tdn.personalaccounting.repository.entity.Category;

public class CategoryTypeConverter {
    @TypeConverter
    public static Category.CategoryType fromString(String value) {
        return value == null ? null : Category.CategoryType.valueOf(value);
    }

    @TypeConverter
    public static String toString(Category.CategoryType value) {
        return value == null ? null : value.name();
    }
}
