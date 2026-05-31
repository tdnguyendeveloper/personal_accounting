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

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ProfileDataSeeder {

    public static void seed(Context context, AppDatabase targetDb, String strategy, String sourceProfile, Set<String> flags) {
        SharedPreferences profilePrefs = context.getSharedPreferences(Constants.getProfilePrefsName(Constants.getCurrentProfileName(context)), Context.MODE_PRIVATE);
        Set<String> ledgerIdsStr = profilePrefs.getStringSet("selected_ledger_ids", null);
        Set<String> categoryIdsStr = profilePrefs.getStringSet("selected_category_ids", null);
        Set<String> rateCodes = profilePrefs.getStringSet("selected_rate_codes", null);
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
                LedgerDataHelper.createLedgers(context, targetDb, ledgerNames);
                LedgerDataHelper.seedDefaultCategories(context, targetDb, null, categoryNames);
                break;
            case Constants.STRATEGY_COPY_ALL:
                copyFromProfile(context, targetDb, sourceProfile,
                        true, true, true,
                        ledgerIds, categoryIds, rateCodes);
                break;
        }
    }

    private static void copyFromProfile(Context context, AppDatabase targetDb, String sourceProfileName,
                                        boolean copyLedgers, boolean copyCategories, boolean copyRates,
                                        Set<Long> selectedLedgerIds, Set<Long> selectedCategoryIds,
                                        Set<String> selectedRateCodes) {
        if (sourceProfileName == null) return;

        // Guard: Check actual count before proceeding to avoid doubling in concurrent scenarios
        boolean shouldCopyLedgers = copyLedgers && targetDb.ledgerDao().count() == 0;
        boolean shouldCopyCategories = copyCategories && targetDb.categoryDao().count() == 0;

        AppDatabase sourceDb = DatabaseClient.getInstance(context).getDatabaseForProfile(sourceProfileName);

        try {
            // Important: Seed icons in target DB before copying ledgers
            targetDb.ledgerIconDao().insertAll(com.tdn.personalaccounting.util.LedgerIconLibrary.getAllIconsAsEntities());

            if (shouldCopyLedgers) {
                List<Ledger> sourceLedgers = sourceDb.ledgerDao().getAllSync();
                for (Ledger l : sourceLedgers) {
                    if (selectedLedgerIds != null && !selectedLedgerIds.contains(l.getId()))
                        continue;
                    long oldId = l.getId();
                    l.setId(0);
                    long newId = targetDb.ledgerDao().insert(l);

                    String en = sourceDb.ledgerTranslationDao().getTranslation(oldId, "en");
                    String vi = sourceDb.ledgerTranslationDao().getTranslation(oldId, "vi");
                    if (en != null)
                        targetDb.ledgerTranslationDao().insert(new LedgerTranslation(newId, "en", en));
                    if (vi != null)
                        targetDb.ledgerTranslationDao().insert(new LedgerTranslation(newId, "vi", vi));
                }
            }

            if (shouldCopyCategories) {
                List<Category> sourceCategories = sourceDb.categoryDao().getAllSync();
                for (Category c : sourceCategories) {
                    if (selectedCategoryIds != null && !selectedCategoryIds.contains(c.getId()))
                        continue;
                    long oldId = c.getId();
                    c.setId(0);
                    long newId = targetDb.categoryDao().insert(c);

                    String en = sourceDb.categoryTranslationDao().getTranslation(oldId, "en");
                    String vi = sourceDb.categoryTranslationDao().getTranslation(oldId, "vi");
                    if (en != null)
                        targetDb.categoryTranslationDao().insert(new CategoryTranslation(newId, "en", en));
                    if (vi != null)
                        targetDb.categoryTranslationDao().insert(new CategoryTranslation(newId, "vi", vi));
                }
            }

            if (copyRates) {
                List<ExchangeRate> sourceRates = sourceDb.exchangeRateDao().getAllSync();
                if (selectedRateCodes != null) {
                    List<ExchangeRate> filtered = new ArrayList<>();
                    for (ExchangeRate r : sourceRates) {
                        if (selectedRateCodes.contains(r.getCurrencyCode())) filtered.add(r);
                    }
                    targetDb.exchangeRateDao().insertAll(filtered);
                } else {
                    targetDb.exchangeRateDao().insertAll(sourceRates);
                }
            }
        } finally {
            sourceDb.close();
        }
    }
}
