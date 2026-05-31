package com.tdn.personalaccounting.repository.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.tdn.personalaccounting.repository.entity.ExchangeRate;

import java.util.List;

@Dao
public interface ExchangeRateDao {
    @Query("SELECT * FROM exchange_rates")
    LiveData<List<ExchangeRate>> getAll();

    @Query("SELECT * FROM exchange_rates")
    List<ExchangeRate> getAllSync();

    @Query("SELECT * FROM exchange_rates WHERE currencyCode = :currencyCode")
    ExchangeRate getByCurrency(String currencyCode);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ExchangeRate exchangeRate);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<ExchangeRate> exchangeRates);
}
