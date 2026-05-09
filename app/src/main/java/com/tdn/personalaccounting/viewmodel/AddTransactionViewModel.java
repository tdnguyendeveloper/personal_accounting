package com.tdn.personalaccounting.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.tdn.personalaccounting.model.CategoryWithTranslation;
import com.tdn.personalaccounting.model.LedgerWithTranslation;
import com.tdn.personalaccounting.repository.AppDatabase;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.GeneralLedger;
import com.tdn.personalaccounting.repository.entity.Category;
import com.tdn.personalaccounting.repository.entity.CategoryTranslation;
import com.tdn.personalaccounting.repository.entity.JournalEntry;
import com.tdn.personalaccounting.repository.entity.Ledger;
import com.tdn.personalaccounting.repository.entity.TransactionType;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class AddTransactionViewModel extends AndroidViewModel {

    private final MutableLiveData<String> currentLocale = new MutableLiveData<>();
    private final MutableLiveData<TransactionType> currentTransactionType = new MutableLiveData<>(TransactionType.EXPENSE);
    private final MutableLiveData<String> validationError = new MutableLiveData<>();
    private final LiveData<AppDatabase> dbObservable;
    private final LiveData<List<LedgerWithTranslation>> ledgerList;
    private final LiveData<List<CategoryWithTranslation>> categoryList;
    private final MutableLiveData<Boolean> transactionSaved = new MutableLiveData<>();

    private final MutableLiveData<LedgerWithTranslation> selectedDebitLedger = new MutableLiveData<>();
    private final MutableLiveData<LedgerWithTranslation> selectedCreditLedger = new MutableLiveData<>();
    private final MutableLiveData<CategoryWithTranslation> selectedCategory = new MutableLiveData<>();
    private final MutableLiveData<Date> selectedDate = new MutableLiveData<>(new Date());
    private final MutableLiveData<String> selectedCurrency = new MutableLiveData<>();
    private final MutableLiveData<BigDecimal> exchangeRate = new MutableLiveData<>(BigDecimal.ONE);

    public AddTransactionViewModel(@NonNull Application application) {
        super(application);
        dbObservable = DatabaseClient.getInstance(application).getDbObservable();
        currentLocale.setValue(Locale.getDefault().getLanguage());

        android.content.SharedPreferences prefs = application.getSharedPreferences(com.tdn.personalaccounting.util.Constants.GLOBAL_PREFS, android.content.Context.MODE_PRIVATE);
        String displayCurrency = prefs.getString(com.tdn.personalaccounting.util.Constants.CURRENCY_KEY, "USD");
        selectedCurrency.setValue(displayCurrency);

        ledgerList = Transformations.switchMap(dbObservable, db -> Transformations.switchMap(currentLocale, locale -> db.ledgerDao().getAllWithTranslation(locale)));

        categoryList = Transformations.switchMap(dbObservable, db -> Transformations.switchMap(currentLocale, locale -> Transformations.switchMap(currentTransactionType, type -> {
            Category.CategoryType categoryType = mapTransactionTypeToCategoryType(type);
            return db.categoryDao().getByTypeWithTranslation(locale, categoryType);
        })));

        // Fetch initial exchange rate when DB is ready
        dbObservable.observeForever(new androidx.lifecycle.Observer<>() {
            @Override
            public void onChanged(AppDatabase db) {
                if (db != null) {
                    updateDefaultExchangeRate(selectedCurrency.getValue());
                    dbObservable.removeObserver(this);
                }
            }
        });
    }

    private Category.CategoryType mapTransactionTypeToCategoryType(TransactionType type) {
        return switch (type) {
            case INCOME -> Category.CategoryType.INCOME;
            case FINANCIAL -> Category.CategoryType.FINANCIAL;
            case EXPENSE -> Category.CategoryType.EXPENSE;
        };
    }

    public void setTransactionType(TransactionType type) {
        currentTransactionType.setValue(type);

        // Smart reset: only clear if current selection is not supported by new type
        LedgerWithTranslation debit = selectedDebitLedger.getValue();
        if (debit != null && !isLedgerSupported(debit.ledger, type, true)) {
            selectedDebitLedger.setValue(null);
        }

        LedgerWithTranslation credit = selectedCreditLedger.getValue();
        if (credit != null && !isLedgerSupported(credit.ledger, type, false)) {
            selectedCreditLedger.setValue(null);
        }

        // Clear selected category if it doesn't match new type
        CategoryWithTranslation current = selectedCategory.getValue();
        if (current != null && current.category.getType() != mapTransactionTypeToCategoryType(type)) {
            selectedCategory.setValue(null);
        }
    }

    private boolean isLedgerSupported(Ledger ledger, TransactionType txType, boolean isDebit) {
        Ledger.LedgerType type = ledger.getType();
        return switch (txType) {
            case EXPENSE -> isDebit ? type == Ledger.LedgerType.EXPENSE : (type == Ledger.LedgerType.CURRENT_ASSET || type == Ledger.LedgerType.FIX_ASSET || type == Ledger.LedgerType.CURRENT_LIABILITY || type == Ledger.LedgerType.LONG_TERM_LIABILITY);
            case INCOME -> isDebit ? (type == Ledger.LedgerType.CURRENT_ASSET || type == Ledger.LedgerType.FIX_ASSET) : type == Ledger.LedgerType.INCOME;
            case FINANCIAL -> (type == Ledger.LedgerType.CURRENT_ASSET || type == Ledger.LedgerType.FIX_ASSET || type == Ledger.LedgerType.CURRENT_LIABILITY || type == Ledger.LedgerType.LONG_TERM_LIABILITY);
        };
    }

    public LiveData<String> getValidationError() {
        return validationError;
    }

    public LiveData<List<LedgerWithTranslation>> getLedgerList() {
        return ledgerList;
    }

    public LiveData<List<CategoryWithTranslation>> getCategoryList() {
        return categoryList;
    }

    public LiveData<Boolean> getTransactionSaved() {
        return transactionSaved;
    }

    public MutableLiveData<LedgerWithTranslation> getSelectedDebitLedger() {
        return selectedDebitLedger;
    }

    public MutableLiveData<LedgerWithTranslation> getSelectedCreditLedger() {
        return selectedCreditLedger;
    }

    public MutableLiveData<CategoryWithTranslation> getSelectedCategory() {
        return selectedCategory;
    }

    public MutableLiveData<Date> getSelectedDate() {
        return selectedDate;
    }

    public MutableLiveData<String> getSelectedCurrency() {
        return selectedCurrency;
    }

    public MutableLiveData<BigDecimal> getExchangeRate() {
        return exchangeRate;
    }

    public void selectDebitLedger(LedgerWithTranslation ledger) {
        selectedDebitLedger.setValue(ledger);
    }

    public void selectCreditLedger(LedgerWithTranslation ledger) {
        selectedCreditLedger.setValue(ledger);
    }

    public void selectCategory(CategoryWithTranslation category) {
        selectedCategory.setValue(category);
    }

    public void selectDate(Date date) {
        selectedDate.setValue(date);
    }

    public void selectCurrency(String currency) {
        selectedCurrency.setValue(currency);
        // Ensure we have a DB before fetching rate
        AppDatabase db = dbObservable.getValue();
        if (db != null) {
            updateDefaultExchangeRate(currency);
        } else {
            // Queue it for when DB is ready
            dbObservable.observeForever(new androidx.lifecycle.Observer<AppDatabase>() {
                @Override
                public void onChanged(AppDatabase appDatabase) {
                    if (appDatabase != null) {
                        updateDefaultExchangeRate(currency);
                        dbObservable.removeObserver(this);
                    }
                }
            });
        }
    }

    private void updateDefaultExchangeRate(String transactionCurrency) {
        AppDatabase db = dbObservable.getValue();
        if (db == null) return;

        android.content.SharedPreferences prefs = getApplication().getSharedPreferences(com.tdn.personalaccounting.util.Constants.GLOBAL_PREFS, android.content.Context.MODE_PRIVATE);
        String displayCurrency = prefs.getString(com.tdn.personalaccounting.util.Constants.CURRENCY_KEY, "USD");

        if (transactionCurrency.equals(displayCurrency)) {
            exchangeRate.setValue(BigDecimal.ONE);
        } else {
            CompletableFuture.runAsync(() -> {
                // Calculate rate: 1 Transaction = X Display
                com.tdn.personalaccounting.repository.entity.ExchangeRate displayRateEntity = db.exchangeRateDao().getByCurrency(displayCurrency);
                com.tdn.personalaccounting.repository.entity.ExchangeRate transRateEntity = db.exchangeRateDao().getByCurrency(transactionCurrency);

                BigDecimal fToD = (displayRateEntity != null) ? displayRateEntity.getRate() : BigDecimal.ONE;
                BigDecimal fToT = (transRateEntity != null) ? transRateEntity.getRate() : BigDecimal.ONE;

                // Rate = fToD / fToT
                BigDecimal rate = fToD.divide(fToT, 6, java.math.RoundingMode.HALF_UP);
                exchangeRate.postValue(rate);
            });
        }
    }

    public void setExchangeRate(BigDecimal rate) {
        exchangeRate.setValue(rate);
    }

    public void syncExchangeRate() {
        String transactionCurrency = selectedCurrency.getValue();
        if (transactionCurrency == null) return;

        android.content.SharedPreferences prefs = getApplication().getSharedPreferences(com.tdn.personalaccounting.util.Constants.GLOBAL_PREFS, android.content.Context.MODE_PRIVATE);
        String functionalCurrency = prefs.getString(com.tdn.personalaccounting.util.Constants.FUNCTIONAL_CURRENCY_KEY, "USD");
        String displayCurrency = prefs.getString(com.tdn.personalaccounting.util.Constants.CURRENCY_KEY, "USD");

        if (transactionCurrency.equals(displayCurrency)) {
            exchangeRate.setValue(BigDecimal.ONE);
            return;
        }

        CompletableFuture.runAsync(() -> {
            try {
                // Fetch latest rates based on Functional Currency
                java.net.URL url = new java.net.URL("https://open.er-api.com/v6/latest/" + functionalCurrency);
                java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                if (conn.getResponseCode() == 200) {
                    java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) response.append(line);
                    reader.close();

                    org.json.JSONObject json = new org.json.JSONObject(response.toString());
                    org.json.JSONObject rates = json.getJSONObject("rates");

                    if (rates.has(transactionCurrency) && rates.has(displayCurrency)) {
                        BigDecimal fToT = new BigDecimal(rates.getString(transactionCurrency));
                        BigDecimal fToD = new BigDecimal(rates.getString(displayCurrency));

                        // UI Rate (Display/Trans) = fToD / fToT
                        BigDecimal rate = fToD.divide(fToT, 6, java.math.RoundingMode.HALF_UP);
                        exchangeRate.postValue(rate);

                        // Update the database as well
                        AppDatabase db = dbObservable.getValue();
                        if (db != null) {
                            long now = System.currentTimeMillis();
                            db.exchangeRateDao().insert(new com.tdn.personalaccounting.repository.entity.ExchangeRate(transactionCurrency, fToT, now));
                            db.exchangeRateDao().insert(new com.tdn.personalaccounting.repository.entity.ExchangeRate(displayCurrency, fToD, now));
                        }
                    }
                }
            } catch (Exception e) {
                // Handle error or log
            }
        });
    }

    public void saveTransaction(long transactionId, String description, String amount, Date date, TransactionType type) {
        saveTransaction(transactionId, description, amount, date, type, selectedCurrency.getValue(), exchangeRate.getValue());
    }

    public void saveTransaction(long transactionId, String description, String amount, Date date, TransactionType type, String currency, BigDecimal uiRate) {
        validationError.setValue(null);
        LedgerWithTranslation debit = selectedDebitLedger.getValue();
        LedgerWithTranslation credit = selectedCreditLedger.getValue();
        CategoryWithTranslation category = selectedCategory.getValue();
        AppDatabase db = dbObservable.getValue();

        if (debit == null || credit == null || amount == null || amount.isEmpty() || db == null) {
            return;
        }

        CompletableFuture.runAsync(() -> {
            android.content.SharedPreferences prefs = getApplication().getSharedPreferences(com.tdn.personalaccounting.util.Constants.GLOBAL_PREFS, android.content.Context.MODE_PRIVATE);
            String displayCurrency = prefs.getString(com.tdn.personalaccounting.util.Constants.CURRENCY_KEY, "USD");
            BigDecimal originalAmount = new BigDecimal(amount);

            // 1. Validation: Check for sufficient balance if it's an expense or financial transfer from asset
            if (type == TransactionType.EXPENSE || type == TransactionType.FINANCIAL) {
                GeneralLedger gl = new GeneralLedger(db);
                BigDecimal balance = gl.getBalanceForLedgerAtDate(credit.ledger.getId(), date != null ? date : new Date());

                BigDecimal oldBaseAmount = BigDecimal.ZERO;
                if (transactionId != -1) {
                    // Try to find the old entry for this ledger in this transaction
                    List<JournalEntry> oldEntries = db.journalEntryDao().getEntriesForTransactionSync(transactionId);
                    for (JournalEntry je : oldEntries) {
                        if (je.getLedgerId() == credit.ledger.getId() && je.getType() == JournalEntry.EntryType.CREDIT) {
                            oldBaseAmount = je.getAmount(); // Amount is always positive in JE
                            break;
                        }
                    }
                }

                // Adjust balance for validation: Current Balance + Old Amount (because it's already deducted/accounted for in DB)
                BigDecimal availableBalance = balance.add(oldBaseAmount);

                // Convert functional base amount for validation
                BigDecimal amountInDisplay = originalAmount.multiply(uiRate != null ? uiRate : BigDecimal.ONE);
                com.tdn.personalaccounting.repository.entity.ExchangeRate displayRateEntity = db.exchangeRateDao().getByCurrency(displayCurrency);
                BigDecimal fToD = (displayRateEntity != null) ? displayRateEntity.getRate() : BigDecimal.ONE;
                BigDecimal baseAmountNeeded = amountInDisplay.divide(fToD, 4, java.math.RoundingMode.HALF_UP);

                if (credit.ledger.getType() == Ledger.LedgerType.CURRENT_ASSET || credit.ledger.getType() == Ledger.LedgerType.FIX_ASSET) {
                    if (availableBalance.compareTo(baseAmountNeeded) < 0) {
                        validationError.postValue(getApplication().getString(com.tdn.personalaccounting.R.string.msg_insufficient_balance));
                        return;
                    }
                }
            }

            // 2. Convert Original (Transaction Currency) to Display Currency
            BigDecimal amountInDisplay = originalAmount.multiply(uiRate != null ? uiRate : BigDecimal.ONE);

            // 2. Convert Display Currency to Functional Currency
            com.tdn.personalaccounting.repository.entity.ExchangeRate displayRateEntity = db.exchangeRateDao().getByCurrency(displayCurrency);
            BigDecimal fToD = (displayRateEntity != null) ? displayRateEntity.getRate() : BigDecimal.ONE;

            BigDecimal baseAmount = amountInDisplay.divide(fToD, 4, java.math.RoundingMode.HALF_UP);

            // 3. Final effective rate (Functional / Transaction) for DB storage
            BigDecimal effectiveRate = amountInDisplay.divide(originalAmount.compareTo(BigDecimal.ZERO) != 0 ? originalAmount : BigDecimal.ONE, 8, java.math.RoundingMode.HALF_UP).divide(fToD, 8, java.math.RoundingMode.HALF_UP);

            GeneralLedger generalLedger = new GeneralLedger(db);
            ArrayList<JournalEntry> entries = new ArrayList<>();
            entries.add(new JournalEntry(debit.ledger.getId(), 0, JournalEntry.EntryType.DEBIT, baseAmount));
            entries.add(new JournalEntry(credit.ledger.getId(), 0, JournalEntry.EntryType.CREDIT, baseAmount));

            Long catId = (category != null) ? category.category.getId() : null;

            if (transactionId == -1) {
                generalLedger.addTransaction(description, entries, date, catId, type, com.tdn.personalaccounting.repository.entity.TransactionStatus.CLEARED, currency, effectiveRate, originalAmount);
            } else {
                generalLedger.updateTransaction(transactionId, description, entries, date, catId, type, com.tdn.personalaccounting.repository.entity.TransactionStatus.CLEARED, currency, effectiveRate, originalAmount);
            }
            transactionSaved.postValue(true);
        });
    }

    public void addNewCategory(String defaultName, String iconResName, String colorHex, Map<String, String> translations) {
        AppDatabase db = dbObservable.getValue();
        if (db == null) return;

        CompletableFuture.runAsync(() -> {
            TransactionType currentType = currentTransactionType.getValue();
            Category.CategoryType categoryType = mapTransactionTypeToCategoryType(currentType != null ? currentType : TransactionType.EXPENSE);
            Category category = new Category(defaultName, iconResName, colorHex, categoryType);
            long id = db.categoryDao().insert(category);

            for (Map.Entry<String, String> entry : translations.entrySet()) {
                if (entry.getValue() != null && !entry.getValue().trim().isEmpty()) {
                    CategoryTranslation translation = new CategoryTranslation(id, entry.getKey(), entry.getValue().trim());
                    db.categoryTranslationDao().insert(translation);
                }
            }
            String locale = currentLocale.getValue();
            if (locale != null && !translations.containsKey(locale)) {
                CategoryTranslation translation = new CategoryTranslation(id, locale, defaultName);
                db.categoryTranslationDao().insert(translation);
            }
        });
    }
}
