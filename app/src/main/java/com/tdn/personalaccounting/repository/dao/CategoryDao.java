package com.tdn.personalaccounting.repository.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.tdn.personalaccounting.model.CategoryWithTranslation;
import com.tdn.personalaccounting.repository.entity.Category;

import java.util.List;

@Dao
public interface CategoryDao {
    @Query("SELECT * FROM categories")
    LiveData<List<Category>> getAll();

    @Transaction
    @Query("SELECT c.*, t.name as translatedName " +
            "FROM categories c " +
            "LEFT JOIN category_translations t ON c.id = t.categoryId AND t.locale = :locale")
    LiveData<List<CategoryWithTranslation>> getAllWithTranslation(String locale);

    @Transaction
    @Query("SELECT c.*, t.name as translatedName " +
            "FROM categories c " +
            "LEFT JOIN category_translations t ON c.id = t.categoryId AND t.locale = :locale " +
            "WHERE c.type = :type")
    LiveData<List<CategoryWithTranslation>> getByTypeWithTranslation(String locale, Category.CategoryType type);

    @Query("SELECT * FROM categories")
    List<Category> getAllSync();

    @Query("SELECT * FROM categories WHERE id = :id")
    LiveData<Category> getById(long id);

    @Query("SELECT * FROM categories WHERE id = :id")
    Category getByIdSync(long id);

    @Query("SELECT COUNT(*) FROM categories")
    int count();

    @Insert
    long insert(Category category);

    @Update
    void update(Category category);

    @Delete
    void delete(Category category);
}
