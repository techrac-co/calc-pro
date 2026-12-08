package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.math.AngleUnit
import com.example.domain.units.DataUnit
import com.example.domain.units.MeasuringCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.calcDataStore: DataStore<Preferences> by preferencesDataStore(name = "calcpro_prefs")

enum class ThemePreference {
  SYSTEM,
  DARK,
  LIGHT,
}

data class UserPreferences(
  val themePreference: ThemePreference = ThemePreference.LIGHT,
  val angleUnit: AngleUnit = AngleUnit.DEG,
  val fromCurrency: String = "USD",
  val toCurrency: String = "EUR",
  val fromDataUnit: DataUnit = DataUnit.GIGABYTE,
  val toDataUnit: DataUnit = DataUnit.GIBIBYTE,
  val measuringCategory: MeasuringCategory = MeasuringCategory.LENGTH,
)

class PreferencesRepository(private val context: Context) {
  private object Keys {
    val THEME = stringPreferencesKey("theme_pref")
    val ANGLE = stringPreferencesKey("angle_unit")
    val FROM_CURRENCY = stringPreferencesKey("from_currency")
    val TO_CURRENCY = stringPreferencesKey("to_currency")
    val FROM_DATA_UNIT = stringPreferencesKey("from_data_unit")
    val TO_DATA_UNIT = stringPreferencesKey("to_data_unit")
    val MEASURING_CATEGORY = stringPreferencesKey("measuring_category")
  }

  val preferences: Flow<UserPreferences> =
    context.calcDataStore.data.map { prefs ->
      UserPreferences(
        themePreference =
          prefs[Keys.THEME]?.let { runCatching { ThemePreference.valueOf(it) }.getOrNull() }
            ?: ThemePreference.DARK,
        angleUnit =
          prefs[Keys.ANGLE]?.let { runCatching { AngleUnit.valueOf(it) }.getOrNull() }
            ?: AngleUnit.DEG,
        fromCurrency = prefs[Keys.FROM_CURRENCY] ?: "USD",
        toCurrency = prefs[Keys.TO_CURRENCY] ?: "EUR",
        fromDataUnit =
          prefs[Keys.FROM_DATA_UNIT]?.let { runCatching { DataUnit.valueOf(it) }.getOrNull() }
            ?: DataUnit.GIGABYTE,
        toDataUnit =
          prefs[Keys.TO_DATA_UNIT]?.let { runCatching { DataUnit.valueOf(it) }.getOrNull() }
            ?: DataUnit.GIBIBYTE,
        measuringCategory =
          prefs[Keys.MEASURING_CATEGORY]?.let {
            runCatching { MeasuringCategory.valueOf(it) }.getOrNull()
          } ?: MeasuringCategory.LENGTH,
      )
    }

  suspend fun setThemePreference(theme: ThemePreference) {
    context.calcDataStore.edit { it[Keys.THEME] = theme.name }
  }

  suspend fun setAngleUnit(angleUnit: AngleUnit) {
    context.calcDataStore.edit { it[Keys.ANGLE] = angleUnit.name }
  }

  suspend fun setCurrencyPair(from: String, to: String) {
    context.calcDataStore.edit {
      it[Keys.FROM_CURRENCY] = from
      it[Keys.TO_CURRENCY] = to
    }
  }

  suspend fun setDataUnitPair(from: DataUnit, to: DataUnit) {
    context.calcDataStore.edit {
      it[Keys.FROM_DATA_UNIT] = from.name
      it[Keys.TO_DATA_UNIT] = to.name
    }
  }

  suspend fun setMeasuringCategory(category: MeasuringCategory) {
    context.calcDataStore.edit { it[Keys.MEASURING_CATEGORY] = category.name }
  }
}
