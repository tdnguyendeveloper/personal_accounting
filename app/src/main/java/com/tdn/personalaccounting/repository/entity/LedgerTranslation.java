package com.tdn.personalaccounting.repository.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "ledger_translations",
        foreignKeys = @ForeignKey(entity = Ledger.class,
                parentColumns = "id",
                childColumns = "ledgerId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index(value = {"ledgerId", "locale"}, unique = true)})
public class LedgerTranslation {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private long ledgerId;
    private String locale; // e.g., "en", "vi"
    private String name;

    public LedgerTranslation(long ledgerId, String locale, String name) {
        this.ledgerId = ledgerId;
        this.locale = locale;
        this.name = name;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getLedgerId() {
        return ledgerId;
    }

    public void setLedgerId(long ledgerId) {
        this.ledgerId = ledgerId;
    }

    public String getLocale() {
        return locale;
    }

    public void setLocale(String locale) {
        this.locale = locale;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
