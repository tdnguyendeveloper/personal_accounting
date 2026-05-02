package com.tdn.personalaccounting.model;

import androidx.room.Embedded;

import com.tdn.personalaccounting.repository.entity.Category;

public class CategoryWithTranslation {
    @Embedded
    public Category category;
    public String translatedName;
}
