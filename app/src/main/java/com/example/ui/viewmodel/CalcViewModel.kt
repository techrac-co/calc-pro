package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CalcDatabase
import com.example.data.local.CalculationHistoryEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.ThemePreference
import com.example.data.repository.CalcRepository
import com.example.data.repository.CurrencyRatesSnapshot
import com.example.domain.math.AngleUnit
import com.example.domain.math.EvalResult
import com.example.domain.math.ScientificEvaluator
import com.example.domain.units.CurrencyCatalog
import com.example.domain.units.DataConverter
import com.example.domain.units.DataUnit
import com.example.domain.units.MeasuringCategory
import com.example.domain.units.MeasuringConverter
import com.example.domain.units.MeasuringUnit
import com.example.domain.units.SpeedRateUnit
import com.example.domain.units.TransferEstimate
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class CalcDestination(val label: String) {
  SCIENTIFIC("Scientific"),
  CURRENCY("Currency"),
  DATA("Data"),
  MEASURING("Measure"),
}

enum class DataSubMode(val label: String) {
  STORAGE("Storage Units"),
  TRANSFER("Transfer Time"),
}

enum class TransferField {
  SIZE,
  SPEED,
}

data class CurrencyPreviewItem(
  val code: String,
  val flag: String,
  val symbol: String,
  val convertedAmount: String,
)

data class DataEquivalentItem(
  val unit: DataUnit,
  val valueText: String,
)

data class MeasuringEquivalentItem(
  val unit: MeasuringUnit,
  val valueText: String,
)

data class ScientificUiState(
  val expression: String = "",
  val previewResult: String = "",
  val errorMessage: String? = null,
  val justEvaluated: Boolean = false,
  val angleUnit: AngleUnit = AngleUnit.DEG,
  val isInverseMode: Boolean = false,
  val memoryValue: Double = 0.0,
  val hasMemory: Boolean = false,
  val lastAnswer: String = "0",
)

data class CurrencyUiState(
  val inputText: String = "100",
  val fromCode: String = "USD",
  val toCode: String = "EUR",
  val convertedText: String = "92",
  val unitRateText: String = "1 USD = 0.92 EUR",
  val isRefreshing: Boolean = false,
  val statusText: String = "Offline reference rates",
  val isLiveCached: Boolean = false,
  val refreshError: String? = null,
  val quickPreviews: List<CurrencyPreviewItem> = emptyList(),
)

data class DataUiState(
  val subMode: DataSubMode = DataSubMode.STORAGE,
  val inputText: String = "1",
  val fromUnit: DataUnit = DataUnit.GIGABYTE,
  val toUnit: DataUnit = DataUnit.GIBIBYTE,
  val convertedText: String = "0.93132257",
  val equivalents: List<DataEquivalentItem> = emptyList(),
  val transferSizeText: String = "4.5",
  val transferSizeUnit: DataUnit = DataUnit.GIGABYTE,
  val transferSpeedText: String = "100",
  val transferSpeedUnit: SpeedRateUnit = SpeedRateUnit.MBPS,
  val activeTransferField: TransferField = TransferField.SIZE,
  val transferEstimate: TransferEstimate? = null,
)

data class MeasuringUiState(
  val category: MeasuringCategory = MeasuringCategory.LENGTH,
  val inputText: String = "1",
  val fromUnit: MeasuringUnit =
    MeasuringConverter.unitsByCategory.getValue(MeasuringCategory.LENGTH)[2], // m
  val toUnit: MeasuringUnit =
    MeasuringConverter.unitsByCategory.getValue(MeasuringCategory.LENGTH)[5], // ft
  val convertedText: String = "3.2808399",
  val equivalents: List<MeasuringEquivalentItem> = emptyList(),
)

class CalcViewModel(application: Application) : AndroidViewModel(application) {

  private val database = CalcDatabase.getInstance(application)
  private val preferencesRepo = PreferencesRepository(application)
  private val repository =
    CalcRepository(
      historyDao = database.calculationHistoryDao(),
      currencyRateDao = database.currencyRateDao(),
    )

  private val _currentDestination = MutableStateFlow(CalcDestination.SCIENTIFIC)
  val currentDestination: StateFlow<CalcDestination> = _currentDestination.asStateFlow()

  private val _themePreference = MutableStateFlow(ThemePreference.DARK)
  val themePreference: StateFlow<ThemePreference> = _themePreference.asStateFlow()

  private val _scientificState = MutableStateFlow(ScientificUiState())
  val scientificState: StateFlow<ScientificUiState> = _scientificState.asStateFlow()

  private val _currencyState = MutableStateFlow(CurrencyUiState())
  val currencyState: StateFlow<CurrencyUiState> = _currencyState.asStateFlow()

  private val _dataState = MutableStateFlow(DataUiState())
  val dataState: StateFlow<DataUiState> = _dataState.asStateFlow()

  private val _measuringState = MutableStateFlow(MeasuringUiState())
  val measuringState: StateFlow<MeasuringUiState> = _measuringState.asStateFlow()

  val history: StateFlow<List<CalculationHistoryEntity>> =
    repository.recentHistory.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  private var latestRatesSnapshot =
    CurrencyRatesSnapshot(
      ratesFromUsd = CurrencyCatalog.currencies.associate { it.code to it.defaultUsdRate },
      updatedAtMillis = null,
      sourceLabel = "Offline reference rates",
      isLiveCached = false,
    )

  init {
    observePreferences()
    observeCurrencyRates()
    recomputeData()
    recomputeMeasuring()
    refreshCurrencyRates(silent = true)
  }

  private fun observePreferences() {
    viewModelScope.launch {
      preferencesRepo.preferences.collectLatest { prefs ->
        _themePreference.value = prefs.themePreference
        _scientificState.update { it.copy(angleUnit = prefs.angleUnit) }
        _currencyState.update { it.copy(fromCode = prefs.fromCurrency, toCode = prefs.toCurrency) }
        _dataState.update { it.copy(fromUnit = prefs.fromDataUnit, toUnit = prefs.toDataUnit) }
        recomputeScientificPreview()
        recomputeCurrency()
        recomputeData()
      }
    }
  }

  private fun observeCurrencyRates() {
    viewModelScope.launch {
      repository.currencyRates.collectLatest { snapshot ->
        latestRatesSnapshot = snapshot
        recomputeCurrency()
      }
    }
  }

  fun selectDestination(destination: CalcDestination) {
    _currentDestination.value = destination
  }

  fun cycleTheme() {
    val next =
      when (_themePreference.value) {
        ThemePreference.DARK -> ThemePreference.LIGHT
        ThemePreference.LIGHT -> ThemePreference.SYSTEM
        ThemePreference.SYSTEM -> ThemePreference.DARK
      }
    _themePreference.value = next
    viewModelScope.launch { preferencesRepo.setThemePreference(next) }
  }

  // ==================== SCIENTIFIC CALCULATOR ====================

  fun toggleAngleUnit() {
    val next =
      if (_scientificState.value.angleUnit == AngleUnit.DEG) AngleUnit.RAD else AngleUnit.DEG
    _scientificState.update { it.copy(angleUnit = next, errorMessage = null) }
    recomputeScientificPreview()
    viewModelScope.launch { preferencesRepo.setAngleUnit(next) }
  }

  fun toggleInverseMode() {
    _scientificState.update { it.copy(isInverseMode = !it.isInverseMode) }
  }

  fun onScientificInput(token: String) {
    val current = _scientificState.value
    val isOperatorToken = token in listOf("+", "−", "×", "÷", "^", "%", "!", "²", "³")
    val baseExpr =
      if (current.justEvaluated) {
        if (isOperatorToken) {
          current.expression
        } else {
          ""
        }
      } else {
        current.expression
      }

    // Prevent consecutive binary operators (replace last binary operator cleanly)
    val binaryOps = setOf('+', '−', '×', '÷', '^')
    val updatedExpr =
      if (
        token.length == 1 &&
          token[0] in binaryOps &&
          baseExpr.isNotEmpty() &&
          baseExpr.last() in binaryOps
      ) {
        if (token == "−" && baseExpr.last() != '−' && baseExpr.last() != '+') {
          baseExpr + token
        } else {
          baseExpr.dropLast(1) + token
        }
      } else if (baseExpr.isEmpty() && token in listOf("+", "×", "÷", "^", "%", "!", "²", "³", ")")) {
        baseExpr
      } else {
        baseExpr + token
      }

    _scientificState.update {
      it.copy(expression = updatedExpr, errorMessage = null, justEvaluated = false)
    }
    recomputeScientificPreview()
  }

  fun onScientificBackspace() {
    val current = _scientificState.value
    if (current.expression.isEmpty()) return
    val functionSuffixes =
      listOf("asin(", "acos(", "atan(", "sinh(", "cosh(", "tanh(", "log2(", "sqrt(", "cbrt(", "sin(", "cos(", "tan(", "abs(", "exp(", "log(", "ln(", "√(", "∛(")
    val matchedFunc = functionSuffixes.firstOrNull { current.expression.endsWith(it) }
    val updated =
      if (matchedFunc != null) {
        current.expression.dropLast(matchedFunc.length)
      } else {
        current.expression.dropLast(1)
      }
    _scientificState.update {
      it.copy(expression = updated, errorMessage = null, justEvaluated = false)
    }
    recomputeScientificPreview()
  }

  fun onScientificClear() {
    _scientificState.update {
      it.copy(expression = "", previewResult = "", errorMessage = null, justEvaluated = false)
    }
  }

  fun onScientificToggleSign() {
    val expr = _scientificState.value.expression
    if (expr.isEmpty()) {
      _scientificState.update { it.copy(expression = "−", justEvaluated = false) }
      return
    }
    val updated =
      if (expr.startsWith("−") && expr.drop(1).all { it.isDigit() || it == '.' }) {
        expr.drop(1)
      } else if (expr.all { it.isDigit() || it == '.' }) {
        "−$expr"
      } else {
        "−($expr)"
      }
    _scientificState.update { it.copy(expression = updated, errorMessage = null, justEvaluated = false) }
    recomputeScientificPreview()
  }

  fun onScientificEquals() {
    val state = _scientificState.value
    if (state.expression.isBlank()) return
    when (val res = ScientificEvaluator.evaluate(state.expression, state.angleUnit, autoCloseParens = true)) {
      is EvalResult.Success -> {
        val originalExpr = state.expression
        _scientificState.update {
          it.copy(
            expression = res.formatted,
            previewResult = "",
            errorMessage = null,
            justEvaluated = true,
            lastAnswer = res.formatted,
          )
        }
        viewModelScope.launch {
          repository.saveCalculation(
            expression = originalExpr,
            result = res.formatted,
            mode = "SCIENTIFIC",
            angleMode = state.angleUnit.name,
          )
        }
      }
      is EvalResult.Error -> {
        _scientificState.update { it.copy(errorMessage = res.message.ifEmpty { "Syntax error" }) }
      }
    }
  }

  fun onMemoryClear() {
    _scientificState.update { it.copy(memoryValue = 0.0, hasMemory = false) }
  }

  fun onMemoryRecall() {
    val memStr = ScientificEvaluator.formatNumber(_scientificState.value.memoryValue)
    onScientificInput(memStr)
  }

  fun onMemoryAdd(subtract: Boolean = false) {
    val state = _scientificState.value
    val targetExpr = state.expression.ifBlank { return }
    val eval = ScientificEvaluator.evaluate(targetExpr, state.angleUnit, autoCloseParens = true)
    if (eval is EvalResult.Success) {
      val delta = if (subtract) -eval.value else eval.value
      _scientificState.update {
        it.copy(memoryValue = it.memoryValue + delta, hasMemory = true)
      }
    }
  }

  fun useHistoryItem(item: CalculationHistoryEntity, useResult: Boolean) {
    val text = if (useResult) item.result else item.expression
    _scientificState.update {
      it.copy(expression = text, errorMessage = null, justEvaluated = useResult)
    }
    _currentDestination.value = CalcDestination.SCIENTIFIC
    recomputeScientificPreview()
  }

  fun deleteHistoryItem(id: Long) {
    viewModelScope.launch { repository.deleteHistoryItem(id) }
  }

  fun clearAllHistory() {
    viewModelScope.launch { repository.clearHistory() }
  }

  private fun recomputeScientificPreview() {
    val state = _scientificState.value
    if (state.expression.isBlank() || state.justEvaluated) {
      _scientificState.update { it.copy(previewResult = "") }
      return
    }
    // Don't show preview if expression is just a bare number
    val isPlainNumber = state.expression.replace('−', '-').toDoubleOrNull() != null
    if (isPlainNumber) {
      _scientificState.update { it.copy(previewResult = "") }
      return
    }
    when (val res = ScientificEvaluator.evaluate(state.expression, state.angleUnit, autoCloseParens = true)) {
      is EvalResult.Success -> _scientificState.update { it.copy(previewResult = res.formatted) }
      is EvalResult.Error -> _scientificState.update { it.copy(previewResult = "") }
    }
  }

  // ==================== CURRENCY CONVERTER ====================

  fun refreshCurrencyRates(silent: Boolean = false) {
    viewModelScope.launch {
      _currencyState.update { it.copy(isRefreshing = true, refreshError = null) }
      val result = repository.refreshCurrencyRates()
      _currencyState.update {
        it.copy(
          isRefreshing = false,
          refreshError = if (!silent && result.isFailure) "Unable to reach FX server. Using cached rates." else null,
        )
      }
    }
  }

  fun onCurrencyDigit(key: String) {
    val current = _currencyState.value.inputText
    val updated = appendNumericInput(current, key, allowNegative = false)
    _currencyState.update { it.copy(inputText = updated) }
    recomputeCurrency()
  }

  fun onCurrencyBackspace() {
    val current = _currencyState.value.inputText
    val updated = if (current.length <= 1) "0" else current.dropLast(1)
    _currencyState.update { it.copy(inputText = updated) }
    recomputeCurrency()
  }

  fun onCurrencyClear() {
    _currencyState.update { it.copy(inputText = "0") }
    recomputeCurrency()
  }

  fun setCurrencyPair(fromCode: String, toCode: String) {
    _currencyState.update { it.copy(fromCode = fromCode, toCode = toCode) }
    recomputeCurrency()
    viewModelScope.launch { preferencesRepo.setCurrencyPair(fromCode, toCode) }
  }

  fun swapCurrencies() {
    val state = _currencyState.value
    setCurrencyPair(state.toCode, state.fromCode)
  }

  fun saveCurrencyToHistory() {
    val state = _currencyState.value
    viewModelScope.launch {
      repository.saveCalculation(
        expression = "${state.inputText} ${state.fromCode} → ${state.toCode}",
        result = "${state.convertedText} ${state.toCode}",
        mode = "CURRENCY",
      )
    }
  }

  private fun recomputeCurrency() {
    val state = _currencyState.value
    val rates = latestRatesSnapshot.ratesFromUsd
    val fromRate = rates[state.fromCode] ?: CurrencyCatalog.findByCode(state.fromCode).defaultUsdRate
    val toRate = rates[state.toCode] ?: CurrencyCatalog.findByCode(state.toCode).defaultUsdRate
    val amount = state.inputText.toDoubleOrNull() ?: 0.0

    val inUsd = if (fromRate == 0.0) 0.0 else amount / fromRate
    val converted = inUsd * toRate
    val oneUnit = if (fromRate == 0.0) 0.0 else toRate / fromRate

    val previews =
      CurrencyCatalog.popularCodes
        .filter { it != state.fromCode && it != state.toCode }
        .take(4)
        .map { code ->
          val info = CurrencyCatalog.findByCode(code)
          val rate = rates[code] ?: info.defaultUsdRate
          val valConverted = inUsd * rate
          CurrencyPreviewItem(
            code = code,
            flag = info.flag,
            symbol = info.symbol,
            convertedAmount = formatCurrencyAmount(valConverted),
          )
        }

    val statusTime =
      latestRatesSnapshot.updatedAtMillis?.let { millis ->
        val fmt = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
        "${latestRatesSnapshot.sourceLabel} • ${fmt.format(Date(millis))}"
      } ?: latestRatesSnapshot.sourceLabel

    _currencyState.update {
      it.copy(
        convertedText = formatCurrencyAmount(converted),
        unitRateText = "1 ${state.fromCode} = ${formatRate(oneUnit)} ${state.toCode}",
        statusText = statusTime,
        isLiveCached = latestRatesSnapshot.isLiveCached,
        quickPreviews = previews,
      )
    }
  }

  private fun formatCurrencyAmount(value: Double): String {
    if (value.isNaN() || value.isInfinite()) return "0"
    if (value == 0.0) return "0"
    val bd =
      BigDecimal.valueOf(value)
        .setScale(if (value < 1.0) 4 else 2, RoundingMode.HALF_UP)
        .stripTrailingZeros()
    return bd.toPlainString()
  }

  private fun formatRate(value: Double): String {
    if (value.isNaN() || value.isInfinite()) return "0"
    return BigDecimal.valueOf(value).setScale(4, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
  }

  // ==================== DATA CALCULATOR ====================

  fun setDataSubMode(subMode: DataSubMode) {
    _dataState.update { it.copy(subMode = subMode) }
    recomputeData()
  }

  fun setActiveTransferField(field: TransferField) {
    _dataState.update { it.copy(activeTransferField = field) }
  }

  fun onDataDigit(key: String) {
    val state = _dataState.value
    if (state.subMode == DataSubMode.STORAGE) {
      val updated = appendNumericInput(state.inputText, key, allowNegative = false)
      _dataState.update { it.copy(inputText = updated) }
    } else {
      if (state.activeTransferField == TransferField.SIZE) {
        val updated = appendNumericInput(state.transferSizeText, key, allowNegative = false)
        _dataState.update { it.copy(transferSizeText = updated) }
      } else {
        val updated = appendNumericInput(state.transferSpeedText, key, allowNegative = false)
        _dataState.update { it.copy(transferSpeedText = updated) }
      }
    }
    recomputeData()
  }

  fun onDataBackspace() {
    val state = _dataState.value
    if (state.subMode == DataSubMode.STORAGE) {
      val updated = if (state.inputText.length <= 1) "0" else state.inputText.dropLast(1)
      _dataState.update { it.copy(inputText = updated) }
    } else if (state.activeTransferField == TransferField.SIZE) {
      val updated =
        if (state.transferSizeText.length <= 1) "0" else state.transferSizeText.dropLast(1)
      _dataState.update { it.copy(transferSizeText = updated) }
    } else {
      val updated =
        if (state.transferSpeedText.length <= 1) "0" else state.transferSpeedText.dropLast(1)
      _dataState.update { it.copy(transferSpeedText = updated) }
    }
    recomputeData()
  }

  fun onDataClear() {
    val state = _dataState.value
    if (state.subMode == DataSubMode.STORAGE) {
      _dataState.update { it.copy(inputText = "0") }
    } else if (state.activeTransferField == TransferField.SIZE) {
      _dataState.update { it.copy(transferSizeText = "0") }
    } else {
      _dataState.update { it.copy(transferSpeedText = "0") }
    }
    recomputeData()
  }

  fun setDataUnits(from: DataUnit, to: DataUnit) {
    _dataState.update { it.copy(fromUnit = from, toUnit = to) }
    recomputeData()
    viewModelScope.launch { preferencesRepo.setDataUnitPair(from, to) }
  }

  fun swapDataUnits() {
    val state = _dataState.value
    setDataUnits(state.toUnit, state.fromUnit)
  }

  fun setTransferUnits(sizeUnit: DataUnit, speedUnit: SpeedRateUnit) {
    _dataState.update { it.copy(transferSizeUnit = sizeUnit, transferSpeedUnit = speedUnit) }
    recomputeData()
  }

  fun saveDataToHistory() {
    val state = _dataState.value
    viewModelScope.launch {
      if (state.subMode == DataSubMode.STORAGE) {
        repository.saveCalculation(
          expression = "${state.inputText} ${state.fromUnit.symbol} → ${state.toUnit.symbol}",
          result = "${state.convertedText} ${state.toUnit.symbol}",
          mode = "DATA",
        )
      } else {
        val est = state.transferEstimate ?: return@launch
        repository.saveCalculation(
          expression =
            "${state.transferSizeText} ${state.transferSizeUnit.symbol} @ ${state.transferSpeedText} ${state.transferSpeedUnit.symbol}",
          result = est.formattedDuration,
          mode = "DATA",
        )
      }
    }
  }

  private fun recomputeData() {
    val state = _dataState.value
    val inputBd = state.inputText.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val converted = DataConverter.convert(inputBd, state.fromUnit, state.toUnit)
    val equivalents =
      listOf(
          DataUnit.BYTE,
          DataUnit.KILOBYTE,
          DataUnit.KIBIBYTE,
          DataUnit.MEGABYTE,
          DataUnit.MEBIBYTE,
          DataUnit.GIGABYTE,
          DataUnit.GIBIBYTE,
          DataUnit.TERABYTE,
          DataUnit.TEBIBYTE,
          DataUnit.MEGABIT,
          DataUnit.GIGABIT,
        )
        .filter { it != state.fromUnit }
        .map { unit ->
          DataEquivalentItem(
            unit = unit,
            valueText = DataConverter.formatDataValue(DataConverter.convert(inputBd, state.fromUnit, unit)),
          )
        }

    val sizeBd = state.transferSizeText.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val speedBd = state.transferSpeedText.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val transferEst =
      DataConverter.estimateTransfer(
        sizeValue = sizeBd,
        sizeUnit = state.transferSizeUnit,
        speedValue = speedBd,
        speedUnit = state.transferSpeedUnit,
      )

    _dataState.update {
      it.copy(
        convertedText = DataConverter.formatDataValue(converted),
        equivalents = equivalents,
        transferEstimate = transferEst,
      )
    }
  }

  // ==================== MEASURING CONVERTER ====================

  fun selectMeasuringCategory(category: MeasuringCategory) {
    val units = MeasuringConverter.unitsByCategory.getValue(category)
    val defaultFrom = units.getOrElse(2) { units.first() }
    val defaultTo = units.firstOrNull { it.id != defaultFrom.id } ?: units.first()
    _measuringState.update {
      it.copy(category = category, fromUnit = defaultFrom, toUnit = defaultTo)
    }
    recomputeMeasuring()
    viewModelScope.launch { preferencesRepo.setMeasuringCategory(category) }
  }

  fun setMeasuringUnits(from: MeasuringUnit, to: MeasuringUnit) {
    _measuringState.update { it.copy(fromUnit = from, toUnit = to) }
    recomputeMeasuring()
  }

  fun swapMeasuringUnits() {
    val state = _measuringState.value
    setMeasuringUnits(state.toUnit, state.fromUnit)
  }

  fun onMeasuringDigit(key: String) {
    val current = _measuringState.value.inputText
    val updated = appendNumericInput(current, key, allowNegative = true)
    _measuringState.update { it.copy(inputText = updated) }
    recomputeMeasuring()
  }

  fun onMeasuringBackspace() {
    val current = _measuringState.value.inputText
    val updated =
      if (current.length <= 1 || (current.length == 2 && current.startsWith("-"))) {
        "0"
      } else {
        current.dropLast(1)
      }
    _measuringState.update { it.copy(inputText = updated) }
    recomputeMeasuring()
  }

  fun onMeasuringClear() {
    _measuringState.update { it.copy(inputText = "0") }
    recomputeMeasuring()
  }

  fun onMeasuringToggleSign() {
    val current = _measuringState.value.inputText
    if (current == "0") return
    val updated = if (current.startsWith("-")) current.drop(1) else "-$current"
    _measuringState.update { it.copy(inputText = updated) }
    recomputeMeasuring()
  }

  fun saveMeasuringToHistory() {
    val state = _measuringState.value
    viewModelScope.launch {
      repository.saveCalculation(
        expression = "${state.inputText} ${state.fromUnit.symbol} → ${state.toUnit.symbol}",
        result = "${state.convertedText} ${state.toUnit.symbol}",
        mode = "MEASURING",
      )
    }
  }

  private fun recomputeMeasuring() {
    val state = _measuringState.value
    val inputVal = state.inputText.toDoubleOrNull() ?: 0.0
    val converted = MeasuringConverter.convert(inputVal, state.fromUnit, state.toUnit)
    val allUnits = MeasuringConverter.unitsByCategory.getValue(state.category)
    val equivalents =
      allUnits
        .filter { it.id != state.fromUnit.id }
        .map { unit ->
          MeasuringEquivalentItem(
            unit = unit,
            valueText = MeasuringConverter.formatValue(MeasuringConverter.convert(inputVal, state.fromUnit, unit)),
          )
        }

    _measuringState.update {
      it.copy(
        convertedText = MeasuringConverter.formatValue(converted),
        equivalents = equivalents,
      )
    }
  }

  private fun appendNumericInput(current: String, key: String, allowNegative: Boolean): String {
    if (key == ".") {
      return if (current.contains(".")) current else "$current."
    }
    if (key == "00") {
      return if (current == "0" || current == "-0") current else (current + "00").take(15)
    }
    if (key == "±" && allowNegative) {
      return if (current.startsWith("-")) current.drop(1) else if (current == "0") "0" else "-$current"
    }
    if (current == "0") return key
    if (current == "-0") return "-$key"
    if (current.length >= 15) return current
    return current + key
  }
}
