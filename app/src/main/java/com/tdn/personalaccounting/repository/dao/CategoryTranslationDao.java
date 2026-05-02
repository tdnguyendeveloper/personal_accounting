package com.tdn.personalaccounting.repository.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.tdn.personalaccounting.repository.entity.CategoryTranslation;

@Dao
public interface CategoryTranslationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(CategoryTranslation translation);

    @Query("SELECT name FROM category_translations WHERE categoryId = :categoryId AND locale = :locale")
    String getTranslation(long categoryId, String locale);
}
