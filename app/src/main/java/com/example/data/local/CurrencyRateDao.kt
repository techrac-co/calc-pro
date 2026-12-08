package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CurrencyRateDao {
  @Query("SELECT * FROM currency_rates ORDER BY code ASC")
  fun observeAllRates(): Flow<List<CurrencyRateEntity>>

  @Query("SELECT * FROM currency_rates ORDER BY code ASC")
  suspend fun getAllRatesOnce(): List<CurrencyRateEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(rates: List<CurrencyRateEntity>)
}
