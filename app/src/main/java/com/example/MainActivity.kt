package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.ThemePreference
import com.example.ui.components.HistoryBottomSheet
import com.example.ui.components.LiquidGlassFloatingNavBar
import com.example.ui.screens.CurrencyScreen
import com.example.ui.screens.DataScreen
import com.example.ui.screens.MeasuringScreen
import com.example.ui.screens.ScientificScreen
import com.example.ui.theme.CalcProTheme
import com.example.ui.theme.LocalCalcColors
import com.example.ui.viewmodel.CalcDestination
import com.example.ui.viewmodel.CalcViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent { CalcProApp() }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalcProApp(viewModel: CalcViewModel = viewModel()) {
  val themePref by viewModel.themePreference.collectAsStateWithLifecycle()
  val isDark =
    when (themePref) {
      ThemePreference.DARK -> true
      ThemePreference.LIGHT -> false
      ThemePreference.SYSTEM -> isSystemInDarkTheme()
    }

  val destination by viewModel.currentDestination.collectAsStateWithLifecycle()
  val sciState by viewModel.scientificState.collectAsStateWithLifecycle()
  val currencyState by viewModel.currencyState.collectAsStateWithLifecycle()
  val dataState by viewModel.dataState.collectAsStateWithLifecycle()
  val measuringState by viewModel.measuringState.collectAsStateWithLifecycle()
  val history by viewModel.history.collectAsStateWithLifecycle()

  var showHistorySheet by remember { mutableStateOf(false) }
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  if (destination != CalcDestination.SCIENTIFIC && !showHistorySheet) {
    BackHandler { viewModel.selectDestination(CalcDestination.SCIENTIFIC) }
  }

  CalcProTheme(darkTheme = isDark) {
    val calcColors = LocalCalcColors.current
    val bgBrush = Brush.verticalGradient(colors = listOf(calcColors.bgTop, calcColors.bgBottom))

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(bgBrush)) {
      // Subtle ambient Liquid Glass glow orbs behind content
      Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(calcColors.ambientGlowOne, Color.Transparent),
              center = Offset(size.width * 0.85f, size.height * 0.14f),
              radius = size.maxDimension * 0.45f,
            ),
          radius = size.maxDimension * 0.45f,
          center = Offset(size.width * 0.85f, size.height * 0.14f),
        )
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(calcColors.ambientGlowTwo, Color.Transparent),
              center = Offset(size.width * 0.12f, size.height * 0.72f),
              radius = size.maxDimension * 0.42f,
            ),
          radius = size.maxDimension * 0.42f,
          center = Offset(size.width * 0.12f, size.height * 0.72f),
        )
      }

      val useNavRail = maxWidth >= 600.dp

      Row(modifier = Modifier.fillMaxSize()) {
        if (useNavRail) {
          NavigationRail(
            containerColor = calcColors.glassSurface,
            modifier = Modifier.fillMaxHeight().windowInsetsPadding(WindowInsets.safeDrawing),
          ) {
            Spacer(modifier = Modifier.weight(1f))
            CalcDestination.entries.forEach { dest ->
              val selected = destination == dest
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectDestination(dest) },
                icon = {
                  Icon(
                    imageVector = destinationIcon(dest, selected),
                    contentDescription = dest.label,
                  )
                },
                label = { Text(dest.label) },
                modifier = Modifier.testTag("nav_${dest.name.lowercase()}"),
              )
            }
            Spacer(modifier = Modifier.weight(1f))
          }
        }

        Scaffold(
          containerColor = Color.Transparent,
          contentWindowInsets = WindowInsets.safeDrawing,
          snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
          topBar = {
            TopAppBar(
              colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
              title = {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(36.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(
                        imageVector = destinationIcon(destination, true),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                      )
                    }
                  }
                  Column {
                    Text(
                      text = stringResource(R.string.app_name),
                      style = MaterialTheme.typography.titleLarge,
                      fontWeight = FontWeight.Bold,
                    )
                    Text(
                      text = destinationSubtitle(destination),
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              },
              actions = {
                Surface(
                  shape = CircleShape,
                  color = calcColors.glassSurface.copy(alpha = 0.8f),
                  shadowElevation = 2.dp,
                  modifier = Modifier.padding(end = 6.dp),
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                      onClick = { showHistorySheet = true },
                      modifier = Modifier.testTag("history_button"),
                    ) {
                      BadgedBox(
                        badge = {
                          if (history.isNotEmpty()) {
                            Badge(
                              containerColor = MaterialTheme.colorScheme.primary,
                              contentColor = Color.White,
                            ) {
                              Text(
                                text = if (history.size > 99) "99+" else history.size.toString()
                              )
                            }
                          }
                        }
                      ) {
                        Icon(
                          imageVector = Icons.Outlined.History,
                          contentDescription = "Calculation history",
                        )
                      }
                    }
                    IconButton(
                      onClick = viewModel::cycleTheme,
                      modifier = Modifier.testTag("theme_toggle_button"),
                    ) {
                      Icon(
                        imageVector =
                          when (themePref) {
                            ThemePreference.DARK -> Icons.Outlined.DarkMode
                            ThemePreference.LIGHT -> Icons.Outlined.LightMode
                            ThemePreference.SYSTEM -> Icons.Outlined.BrightnessAuto
                          },
                        contentDescription = "Switch appearance",
                      )
                    }
                  }
                }
              },
            )
          },
          bottomBar = {
            if (!useNavRail) {
              LiquidGlassFloatingNavBar(
                destinations = CalcDestination.entries,
                selectedDestination = destination,
                iconProvider = ::destinationIcon,
                onSelect = viewModel::selectDestination,
              )
            }
          },
        ) { innerPadding ->
          Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
          ) {
            Box(modifier = Modifier.fillMaxSize().widthIn(max = 680.dp)) {
              when (destination) {
                CalcDestination.SCIENTIFIC ->
                  ScientificScreen(
                    state = sciState,
                    onInput = viewModel::onScientificInput,
                    onBackspace = viewModel::onScientificBackspace,
                    onClear = viewModel::onScientificClear,
                    onEquals = viewModel::onScientificEquals,
                    onToggleAngleUnit = viewModel::toggleAngleUnit,
                    onToggleInverse = viewModel::toggleInverseMode,
                    onToggleSign = viewModel::onScientificToggleSign,
                    onMemoryClear = viewModel::onMemoryClear,
                    onMemoryRecall = viewModel::onMemoryRecall,
                    onMemoryAdd = { viewModel.onMemoryAdd(subtract = false) },
                    onMemorySubtract = { viewModel.onMemoryAdd(subtract = true) },
                    onCopied = {
                      scope.launch { snackbarHostState.showSnackbar("Copied to clipboard") }
                    },
                  )
                CalcDestination.CURRENCY ->
                  CurrencyScreen(
                    state = currencyState,
                    onDigit = viewModel::onCurrencyDigit,
                    onBackspace = viewModel::onCurrencyBackspace,
                    onClear = viewModel::onCurrencyClear,
                    onSwap = viewModel::swapCurrencies,
                    onSelectPair = viewModel::setCurrencyPair,
                    onRefresh = { viewModel.refreshCurrencyRates(silent = false) },
                    onSaveHistory = {
                      viewModel.saveCurrencyToHistory()
                      scope.launch { snackbarHostState.showSnackbar("Saved to history") }
                    },
                    onCopied = {
                      scope.launch { snackbarHostState.showSnackbar("Copied to clipboard") }
                    },
                  )
                CalcDestination.DATA ->
                  DataScreen(
                    state = dataState,
                    onSubModeChange = viewModel::setDataSubMode,
                    onDigit = viewModel::onDataDigit,
                    onBackspace = viewModel::onDataBackspace,
                    onClear = viewModel::onDataClear,
                    onSelectUnits = viewModel::setDataUnits,
                    onSwapUnits = viewModel::swapDataUnits,
                    onSelectTransferField = viewModel::setActiveTransferField,
                    onSelectTransferUnits = viewModel::setTransferUnits,
                    onSaveHistory = {
                      viewModel.saveDataToHistory()
                      scope.launch { snackbarHostState.showSnackbar("Saved to history") }
                    },
                  )
                CalcDestination.MEASURING ->
                  MeasuringScreen(
                    state = measuringState,
                    onSelectCategory = viewModel::selectMeasuringCategory,
                    onSelectUnits = viewModel::setMeasuringUnits,
                    onSwapUnits = viewModel::swapMeasuringUnits,
                    onDigit = viewModel::onMeasuringDigit,
                    onBackspace = viewModel::onMeasuringBackspace,
                    onClear = viewModel::onMeasuringClear,
                    onToggleSign = viewModel::onMeasuringToggleSign,
                    onSaveHistory = {
                      viewModel.saveMeasuringToHistory()
                      scope.launch { snackbarHostState.showSnackbar("Saved to history") }
                    },
                  )
              }
            }
          }
        }
      }

      if (showHistorySheet) {
        HistoryBottomSheet(
          history = history,
          onDismiss = { showHistorySheet = false },
          onSelectResult = { item ->
            viewModel.useHistoryItem(item, useResult = true)
            showHistorySheet = false
          },
          onSelectExpression = { item ->
            viewModel.useHistoryItem(item, useResult = false)
            showHistorySheet = false
          },
          onDeleteItem = viewModel::deleteHistoryItem,
          onClearAll = viewModel::clearAllHistory,
        )
      }
    }
  }
}

private fun destinationIcon(dest: CalcDestination, selected: Boolean): ImageVector =
  when (dest) {
    CalcDestination.SCIENTIFIC ->
      if (selected) Icons.Filled.Calculate else Icons.Outlined.Calculate
    CalcDestination.CURRENCY ->
      if (selected) Icons.Filled.CurrencyExchange else Icons.Outlined.CurrencyExchange
    CalcDestination.DATA -> if (selected) Icons.Filled.Storage else Icons.Outlined.Storage
    CalcDestination.MEASURING ->
      if (selected) Icons.Filled.Straighten else Icons.Outlined.Straighten
  }

private fun destinationSubtitle(dest: CalcDestination): String =
  when (dest) {
    CalcDestination.SCIENTIFIC -> "Basic & scientific math"
    CalcDestination.CURRENCY -> "Live world exchange rates"
    CalcDestination.DATA -> "File sizes & download time"
    CalcDestination.MEASURING -> "Length, weight, temp & more"
  }
