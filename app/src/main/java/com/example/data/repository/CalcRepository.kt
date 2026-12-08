package com.example.data.repository

import com.example.data.local.CalculationHistoryDao
import com.example.data.local.CalculationHistoryEntity
import com.example.data.local.CurrencyRateDao
import com.example.data.local.CurrencyRateEntity
import com.example.data.remote.CurrencyNetworkClient
import com.example.data.remote.FrankfurterApiService
import com.example.data.remote.OpenErApiService
import com.example.domain.units.CurrencyCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

data class CurrencyRatesSnapshot(
  val ratesFromUsd: Map<String, Double>,
  val updatedAtMillis: Long?,
  val sourceLabel: String,
  val isLiveCached: Boolean,
)

class CalcRepository(
  private val historyDao: CalculationHistoryDao,
  private val currencyRateDao: CurrencyRateDao,
  private val openErApi: OpenErApiService = CurrencyNetworkClient.openErApi,
  private val frankfurterApi: FrankfurterApiService = CurrencyNetworkClient.frankfurterApi,
) {
  val recentHistory: Flow<List<CalculationHistoryEntity>> = historyDao.getRecentHistory()

  val currencyRates: Flow<CurrencyRatesSnapshot> =
    currencyRateDao.observeAllRates().map { entities ->
      if (entities.isEmpty()) {
        CurrencyRatesSnapshot(
          ratesFromUsd = CurrencyCatalog.currencies.associate { it.code to it.defaultUsdRate },
          updatedAtMillis = null,
          sourceLabel = "Offline reference rates",
          isLiveCached = false,
        )
      } else {
        val merged = CurrencyCatalog.currencies.associate { it.code to it.defaultUsdRate }.toMutableMap()
        entities.forEach { merged[it.code] = it.rateFromUsd }
        merged["USD"] = 1.0
        val latestEntity = entities.maxByOrNull { it.updatedAtMillis }
        CurrencyRatesSnapshot(
          ratesFromUsd = merged,
          updatedAtMillis = latestEntity?.updatedAtMillis,
          sourceLabel = latestEntity?.sourceLabel ?: "Cached rates",
          isLiveCached = true,
        )
      }
    }

  suspend fun saveCalculation(
    expression: String,
    result: String,
    mode: String,
    angleMode: String = "DEG",
  ) {
    historyDao.insert(
      CalculationHistoryEntity(
        expression = expression,
        result = result,
        mode = mode,
        angleMode = angleMode,
      )
    )
  }

  suspend fun deleteHistoryItem(id: Long) {
    historyDao.deleteById(id)
  }

  suspend fun clearHistory() {
    historyDao.clearAll()
  }

  suspend fun refreshCurrencyRates(): Result<String> =
    withContext(Dispatchers.IO) {
      val now = System.currentTimeMillis()
      // Primary: open.er-api.com (160+ world currencies)
      val primaryAttempt = runCatching {
        val response = openErApi.getLatestUsdRates()
        val rates = response.rates
        if (response.result == "success" && !rates.isNullOrEmpty()) {
          val entities =
            rates.map { (code, rate) ->
              CurrencyRateEntity(
                code = code,
                rateFromUsd = rate,
                updatedAtMillis = now,
                sourceLabel = "Live FX rates",
              )
            }
          currencyRateDao.upsertAll(entities)
          "Live FX rates"
        } else {
          throw IllegalStateException("Empty rates from primary FX API")
        }
      }

      if (primaryAttempt.isSuccess) {
        return@withContext primaryAttempt
      }

      // Secondary fallback: Frankfurter ECB API
      val secondaryAttempt = runCatching {
        val response = frankfurterApi.getLatestRates("USD")
        val rates = response.rates
        if (!rates.isNullOrEmpty()) {
          val entities =
            (rates + ("USD" to 1.0)).map { (code, rate) ->
              CurrencyRateEntity(
                code = code,
                rateFromUsd = rate,
                updatedAtMillis = now,
                sourceLabel = "Live ECB rates",
              )
            }
          currencyRateDao.upsertAll(entities)
          "Live ECB rates"
        } else {
          throw IllegalStateException("Empty rates from ECB API")
        }
      }

      secondaryAttempt
    }
}
