package com.tdn.personalaccounting.repository.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.tdn.personalaccounting.repository.entity.CategoryTranslation;

import java.util.List;

@Dao
public interface CategoryTranslationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(CategoryTranslation translation);

    @Update
    void update(CategoryTranslation translation);

    @Delete
    void delete(CategoryTranslation translation);

    @Query("SELECT * FROM category_translations WHERE categoryId = :categoryId")
    List<CategoryTranslation> getByCategoryId(long categoryId);

    @Query("SELECT name FROM category_translations WHERE categoryId = :categoryId AND locale = :locale")
    String getTranslation(long categoryId, String locale);
}
