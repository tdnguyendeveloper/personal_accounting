package com.tdn.personalaccounting.repository.entity;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "categories")
public class Category {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String name;
    private String iconResName; // Resource name for the icon
    private String color; // Hex color code
    private CategoryType type;

    public enum CategoryType {
        INCOME,
        EXPENSE,
        TRANSFER
    }

    public Category() {
    }

    @Ignore
    public Category(String name, String iconResName, String color, CategoryType type) {
        this.name = name;
        this.iconResName = iconResName;
        this.color = color;
        this.type = type;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIconResName() {
        return iconResName;
    }

    public void setIconResName(String iconResName) {
        this.iconResName = iconResName;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public CategoryType getType() {
        return type;
    }

    public void setType(CategoryType type) {
        this.type = type;
    }
}
