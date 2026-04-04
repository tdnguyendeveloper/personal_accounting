package com.tdn.personalaccounting.repository.entity;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "ledger_icons")
public class LedgerIcon {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String name;
    private int resId;
    private String svgPath;

    public LedgerIcon() {
    }

    @Ignore
    public LedgerIcon(String name, int resId, String svgPath) {
        this.name = name;
        this.resId = resId;
        this.svgPath = svgPath;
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

    public int getResId() {
        return resId;
    }

    public void setResId(int resId) {
        this.resId = resId;
    }

    public String getSvgPath() {
        return svgPath;
    }

    public void setSvgPath(String svgPath) {
        this.svgPath = svgPath;
    }
}
