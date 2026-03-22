package com.tdn.personalaccounting.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.tdn.personalaccounting.model.AccountWithTranslation;
import com.tdn.personalaccounting.repository.DatabaseClient;
import com.tdn.personalaccounting.repository.GeneralLedger;
import com.tdn.personalaccounting.repository.entity.Account;
import com.tdn.personalaccounting.repository.entity.Category;
import com.tdn.personalaccounting.repository.entity.JournalEntry;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public class AddTransactionViewModel extends AndroidViewModel {

    private final MutableLiveData<String> currentLocale = new MutableLiveData<>();
    private final LiveData<List<AccountWithTranslation>> accountList;
    private final LiveData<List<Category>> categoryList;
    private final MutableLiveData<Boolean> transactionSaved = new MutableLiveData<>();

    private final MutableLiveData<AccountWithTranslation> selectedDebitAccount = new MutableLiveData<>();
    private final MutableLiveData<AccountWithTranslation> selectedCreditAccount = new MutableLiveData<>();
    private final MutableLiveData<Category> selectedCategory = new MutableLiveData<>();
    private final MutableLiveData<Date> selectedDate = new MutableLiveData<>(new Date());

    public AddTransactionViewModel(@NonNull Application application) {
        super(application);
        currentLocale.setValue(Locale.getDefault().getLanguage());
        
        accountList = Transformations.switchMap(currentLocale, locale -> 
            DatabaseClient.getInstance(application).getAppDatabase().accountDao().getAllWithTranslation(locale));
            
        categoryList = DatabaseClient.getInstance(application).getAppDatabase().categoryDao().getAll();
    }

    public LiveData<List<AccountWithTranslation>> getAccountList() {
        return accountList;
    }

    public LiveData<List<Category>> getCategoryList() {
        return categoryList;
    }

    public LiveData<Boolean> getTransactionSaved() {
        return transactionSaved;
    }

    public MutableLiveData<AccountWithTranslation> getSelectedDebitAccount() { return selectedDebitAccount; }
    public MutableLiveData<AccountWithTranslation> getSelectedCreditAccount() { return selectedCreditAccount; }
    public MutableLiveData<Category> getSelectedCategory() { return selectedCategory; }
    public MutableLiveData<Date> getSelectedDate() { return selectedDate; }

    public void selectDebitAccount(AccountWithTranslation account) { selectedDebitAccount.setValue(account); }
    public void selectCreditAccount(AccountWithTranslation account) { selectedCreditAccount.setValue(account); }
    public void selectCategory(Category category) { selectedCategory.setValue(category); }
    public void selectDate(Date date) { selectedDate.setValue(date); }

    public void saveTransaction(long transactionId, String description, String amount, Date date) {
        AccountWithTranslation debit = selectedDebitAccount.getValue();
        AccountWithTranslation credit = selectedCreditAccount.getValue();
        Category category = selectedCategory.getValue();

        if (debit == null || credit == null || amount == null || amount.isEmpty()) {
            return;
        }

        CompletableFuture.runAsync(() -> {
            GeneralLedger generalLedger = new GeneralLedger(DatabaseClient.getInstance(getApplication()).getAppDatabase());
            ArrayList<JournalEntry> entries = new ArrayList<>();
            BigDecimal val = new BigDecimal(amount);
            entries.add(new JournalEntry(debit.account.getId(), 0, JournalEntry.EntryType.DEBIT, val));
            entries.add(new JournalEntry(credit.account.getId(), 0, JournalEntry.EntryType.CREDIT, val));

            Long catId = (category != null) ? category.getId() : null;

            if (transactionId == -1) {
                generalLedger.addTransaction(description, entries, date, catId);
            } else {
                generalLedger.updateTransaction(transactionId, description, entries, date, catId);
            }
            transactionSaved.postValue(true);
        });
    }
}
