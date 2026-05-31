package com.tdn.personalaccounting.util.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.tdn.personalaccounting.repository.AppDatabase;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.entity.Category;
import com.tdn.personalaccounting.repository.entity.CategoryTranslation;
import com.tdn.personalaccounting.repository.entity.ExchangeRate;
import com.tdn.personalaccounting.repository.entity.Ledger;
import com.tdn.personalaccounting.repository.entity.LedgerTranslation;
import com.tdn.personalaccounting.util.Constants;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ProfileDataSeeder {

    public static void seed(Context context, AppDatabase targetDb, String strategy, String sourceProfile, Set<String> flags) {
        SharedPreferences profilePrefs = context.getSharedPreferences(Constants.getProfilePrefsName(Constants.getCurrentProfileName(context)), Context.MODE_PRIVATE);
        Set<String> ledgerIdsStr = profilePrefs.getStringSet("selected_ledger_ids", null);
        Set<String> categoryIdsStr = profilePrefs.getStringSet("selected_category_ids", null);
        Set<String> ledgerNames = profilePrefs.getStringSet("selected_ledger_names", null);
        Set<String> categoryNames = profilePrefs.getStringSet("selected_category_names", null);

        Set<Long> ledgerIds = null;
        if (ledgerIdsStr != null) {
            ledgerIds = new HashSet<>();
            for (String s : ledgerIdsStr) ledgerIds.add(Long.parseLong(s));
        }

        Set<Long> categoryIds = null;
        if (categoryIdsStr != null) {
            categoryIds = new HashSet<>();
            for (String s : categoryIdsStr) categoryIds.add(Long.parseLong(s));
        }

        switch (strategy) {
            case Constants.STRATEGY_EMPTY:
                break;
            case Constants.STRATEGY_DEFAULT:
                LedgerDataHelper.createLedgers(context, targetDb);
                LedgerDataHelper.seedDefaultCategories(context, targetDb, null);
                break;
            case Constants.STRATEGY_COPY_ALL:
                copyFromProfile(context, targetDb, sourceProfile, true, true, true, null, null);
                break;
            case Constants.STRATEGY_SELECTIVE_COPY:
                copyFromProfile(context, targetDb, sourceProfile,
                        ledgerIds != null && !ledgerIds.isEmpty(),
                        categoryIds != null && !categoryIds.isEmpty(),
                        profilePrefs.getBoolean("copy_rates", false),
                        ledgerIds, categoryIds);
                break;
            case Constants.STRATEGY_SELECTIVE_DEFAULT:
                if (ledgerNames != null && !ledgerNames.isEmpty()) {
                    LedgerDataHelper.createLedgers(context, targetDb, ledgerNames);
                }
                if (categoryNames != null && !categoryNames.isEmpty()) {
                    LedgerDataHelper.seedDefaultCategories(context, targetDb, null, categoryNames);
                }
                break;
        }
    }

    private static void copyFromProfile(Context context, AppDatabase targetDb, String sourceProfileName, 
                                        boolean copyLedgers, boolean copyCategories, boolean copyRates,
                                        Set<Long> selectedLedgerIds, Set<Long> selectedCategoryIds) {
        if (sourceProfileName == null) return;

        AppDatabase sourceDb = DatabaseClient.getInstance(context).getDatabaseForProfile(sourceProfileName);

        try {
            if (copyLedgers) {
                List<Ledger> sourceLedgers = sourceDb.ledgerDao().getAllSync();
                for (Ledger l : sourceLedgers) {
                    if (selectedLedgerIds != null && !selectedLedgerIds.contains(l.getId())) continue;
                    long oldId = l.getId();
                    l.setId(0);
                    long newId = targetDb.ledgerDao().insert(l);

                    String en = sourceDb.ledgerTranslationDao().getTranslation(oldId, "en");
                    String vi = sourceDb.ledgerTranslationDao().getTranslation(oldId, "vi");
                    if (en != null) targetDb.ledgerTranslationDao().insert(new LedgerTranslation(newId, "en", en));
                    if (vi != null) targetDb.ledgerTranslationDao().insert(new LedgerTranslation(newId, "vi", vi));
                }
            }

            if (copyCategories) {
                List<Category> sourceCategories = sourceDb.categoryDao().getAllSync();
                for (Category c : sourceCategories) {
                    if (selectedCategoryIds != null && !selectedCategoryIds.contains(c.getId())) continue;
                    long oldId = c.getId();
                    c.setId(0);
                    long newId = targetDb.categoryDao().insert(c);

                    String en = sourceDb.categoryTranslationDao().getTranslation(oldId, "en");
                    String vi = sourceDb.categoryTranslationDao().getTranslation(oldId, "vi");
                    if (en != null) targetDb.categoryTranslationDao().insert(new CategoryTranslation(newId, "en", en));
                    if (vi != null) targetDb.categoryTranslationDao().insert(new CategoryTranslation(newId, "vi", vi));
                }
            }

            if (copyRates) {
                List<ExchangeRate> sourceRates = sourceDb.exchangeRateDao().getAllSync();
                targetDb.exchangeRateDao().insertAll(sourceRates);
            }
        } finally {
            sourceDb.close();
        }
    }
}
