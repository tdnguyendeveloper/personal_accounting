package com.tdn.personalaccounting.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.tdn.personalaccounting.model.LedgerWithTranslation;
import com.tdn.personalaccounting.model.CategoryWithTranslation;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.GeneralLedger;
import com.tdn.personalaccounting.repository.entity.Category;
import com.tdn.personalaccounting.repository.entity.CategoryTranslation;
import com.tdn.personalaccounting.repository.entity.JournalEntry;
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
    private final LiveData<List<LedgerWithTranslation>> ledgerList;
    private final LiveData<List<CategoryWithTranslation>> categoryList;
    private final MutableLiveData<Boolean> transactionSaved = new MutableLiveData<>();

    private final MutableLiveData<LedgerWithTranslation> selectedDebitLedger = new MutableLiveData<>();
    private final MutableLiveData<LedgerWithTranslation> selectedCreditLedger = new MutableLiveData<>();
    private final MutableLiveData<CategoryWithTranslation> selectedCategory = new MutableLiveData<>();
    private final MutableLiveData<Date> selectedDate = new MutableLiveData<>(new Date());

    public AddTransactionViewModel(@NonNull Application application) {
        super(application);
        currentLocale.setValue(Locale.getDefault().getLanguage());

        ledgerList = Transformations.switchMap(currentLocale, locale ->
                DatabaseClient.getInstance(application).getAppDatabase().ledgerDao().getAllWithTranslation(locale));

        categoryList = Transformations.switchMap(currentLocale, locale ->
                Transformations.switchMap(currentTransactionType, type -> {
                    Category.CategoryType categoryType = mapTransactionTypeToCategoryType(type);
                    return DatabaseClient.getInstance(application).getAppDatabase().categoryDao().getByTypeWithTranslation(locale, categoryType);
                }));
    }

    private Category.CategoryType mapTransactionTypeToCategoryType(TransactionType type) {
        if (type == TransactionType.INCOME) return Category.CategoryType.INCOME;
        if (type == TransactionType.TRANSFER) return Category.CategoryType.TRANSFER;
        return Category.CategoryType.EXPENSE;
    }

    public void setTransactionType(TransactionType type) {
        currentTransactionType.setValue(type);
        // Clear selected category if it doesn't match new type
        CategoryWithTranslation current = selectedCategory.getValue();
        if (current != null && current.category.getType() != mapTransactionTypeToCategoryType(type)) {
            selectedCategory.setValue(null);
        }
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

    public void saveTransaction(long transactionId, String description, String amount, Date date, TransactionType type) {
        LedgerWithTranslation debit = selectedDebitLedger.getValue();
        LedgerWithTranslation credit = selectedCreditLedger.getValue();
        CategoryWithTranslation category = selectedCategory.getValue();

        if (debit == null || credit == null || amount == null || amount.isEmpty()) {
            return;
        }

        CompletableFuture.runAsync(() -> {
            GeneralLedger generalLedger = new GeneralLedger(DatabaseClient.getInstance(getApplication()).getAppDatabase());
            ArrayList<JournalEntry> entries = new ArrayList<>();
            BigDecimal val = new BigDecimal(amount);
            entries.add(new JournalEntry(debit.ledger.getId(), 0, JournalEntry.EntryType.DEBIT, val));
            entries.add(new JournalEntry(credit.ledger.getId(), 0, JournalEntry.EntryType.CREDIT, val));

            Long catId = (category != null) ? category.category.getId() : null;

            if (transactionId == -1) {
                generalLedger.addTransaction(description, entries, date, catId, type);
            } else {
                generalLedger.updateTransaction(transactionId, description, entries, date, catId, type);
            }
            transactionSaved.postValue(true);
        });
    }

    public void addNewCategory(String defaultName, String iconResName, String colorHex, Map<String, String> translations) {
        CompletableFuture.runAsync(() -> {
            TransactionType currentType = currentTransactionType.getValue();
            Category.CategoryType categoryType = mapTransactionTypeToCategoryType(currentType != null ? currentType : TransactionType.EXPENSE);
            Category category = new Category(defaultName, iconResName, colorHex, categoryType);
            long id = DatabaseClient.getInstance(getApplication()).getAppDatabase().categoryDao().insert(category);

            for (Map.Entry<String, String> entry : translations.entrySet()) {
                if (entry.getValue() != null && !entry.getValue().trim().isEmpty()) {
                    CategoryTranslation translation = new CategoryTranslation(id, entry.getKey(), entry.getValue().trim());
                    DatabaseClient.getInstance(getApplication()).getAppDatabase().categoryTranslationDao().insert(translation);
                }
            }
            String locale = currentLocale.getValue();
            if (locale != null && !translations.containsKey(locale)) {
                CategoryTranslation translation = new CategoryTranslation(id, locale, defaultName);
                DatabaseClient.getInstance(getApplication()).getAppDatabase().categoryTranslationDao().insert(translation);
            }
        });
    }
}
