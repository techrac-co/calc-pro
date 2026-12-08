package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.units.DataUnit
import com.example.domain.units.SpeedRateUnit
import com.example.ui.components.ConverterNumericKeypad
import com.example.ui.components.DataUnitPickerSheet
import com.example.ui.components.GlassSegmentPill
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.SpeedUnitPickerSheet
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.viewmodel.DataSubMode
import com.example.ui.viewmodel.DataUiState
import com.example.ui.viewmodel.TransferField

@Composable
fun DataScreen(
  state: DataUiState,
  onSubModeChange: (DataSubMode) -> Unit,
  onDigit: (String) -> Unit,
  onBackspace: () -> Unit,
  onClear: () -> Unit,
  onSelectUnits: (DataUnit, DataUnit) -> Unit,
  onSwapUnits: () -> Unit,
  onSelectTransferField: (TransferField) -> Unit,
  onSelectTransferUnits: (DataUnit, SpeedRateUnit) -> Unit,
  onSaveHistory: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var pickingDataUnitFor by remember { mutableStateOf<String?>(null) }
  var pickingSpeedUnit by remember { mutableStateOf(false) }
  var swapTurns by remember { mutableFloatStateOf(0f) }
  val swapRotation by
    animateFloatAsState(
      targetValue = swapTurns * 180f,
      animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
      label = "data_swap_rotation",
    )

  BoxWithConstraints(
    modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 4.dp)
  ) {
    val compactHeight = maxHeight < 560.dp
    val keyHeight = if (compactHeight) 46.dp else 52.dp

    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(
        modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Friendly File Size / Download Time Pills + Bookmark
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DataSubMode.entries.forEach { mode ->
              GlassSegmentPill(
                label = mode.label,
                selected = state.subMode == mode,
                onClick = { onSubModeChange(mode) },
                icon =
                  if (mode == DataSubMode.STORAGE) Icons.Outlined.Storage
                  else Icons.Outlined.CloudDownload,
                testTag = "data_mode_${mode.name.lowercase()}",
              )
            }
          }

          IconButton(
            onClick = onSaveHistory,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("data_save_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.BookmarkAdd,
              contentDescription = "Save calculation",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        if (state.subMode == DataSubMode.STORAGE) {
          Box(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              DataUnitGlassCard(
                headerLabel = "Convert from",
                unit = state.fromUnit,
                amountText = state.inputText,
                isPrimaryInput = true,
                onPickUnit = { pickingDataUnitFor = "FROM" },
                pickerTag = "data_from_picker",
                valueTag = "data_input_value",
              )
              DataUnitGlassCard(
                headerLabel = "Equals",
                unit = state.toUnit,
                amountText = state.convertedText,
                isPrimaryInput = false,
                onPickUnit = { pickingDataUnitFor = "TO" },
                pickerTag = "data_to_picker",
                valueTag = "data_converted_value",
              )
            }

            Surface(
              onClick = {
                swapTurns += 1f
                onSwapUnits()
              },
              shape = CircleShape,
              color = MaterialTheme.colorScheme.primary,
              contentColor = Color.White,
              shadowElevation = 8.dp,
              border = BorderStroke(2.dp, Color.White.copy(alpha = 0.7f)),
              modifier =
                Modifier.align(Alignment.Center)
                  .size(44.dp)
                  .rotate(swapRotation)
                  .testTag("data_swap_button"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Outlined.SwapVert,
                  contentDescription = "Swap data units",
                  modifier = Modifier.size(22.dp),
                )
              }
            }
          }

          Text(
            text = "Compare all sizes (tap any to select)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
          )

          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            state.equivalents.forEach { item ->
              LiquidGlassCard(
                onClick = { onSelectUnits(state.fromUnit, item.unit) },
                shape = RoundedCornerShape(16.dp),
                contentPadding = 10.dp,
              ) {
                Text(
                  text = item.unit.symbol,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                  fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = item.valueText,
                  fontFamily = OutfitFontFamily,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
        } else {
          // Friendly Download Time Estimator
          val sizeFocused = state.activeTransferField == TransferField.SIZE
          val speedFocused = state.activeTransferField == TransferField.SPEED

          LiquidGlassCard(
            isHighlighted = sizeFocused,
            onClick = { onSelectTransferField(TransferField.SIZE) },
            shape = RoundedCornerShape(22.dp),
            contentPadding = 14.dp,
            modifier = Modifier.fillMaxWidth().testTag("transfer_size_card"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                onClick = { pickingDataUnitFor = "TRANSFER_SIZE" },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column {
                    Text(
                      text = "File Size",
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                      text = state.transferSizeUnit.symbol,
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                  Spacer(modifier = Modifier.width(6.dp))
                  Icon(
                    Icons.Outlined.KeyboardArrowDown,
                    contentDescription = "Choose file size unit",
                    modifier = Modifier.size(18.dp),
                  )
                }
              }

              Text(
                text = state.transferSizeText,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 28.sp,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }

          LiquidGlassCard(
            isHighlighted = speedFocused,
            onClick = { onSelectTransferField(TransferField.SPEED) },
            shape = RoundedCornerShape(22.dp),
            contentPadding = 14.dp,
            modifier = Modifier.fillMaxWidth().testTag("transfer_speed_card"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                onClick = { pickingSpeedUnit = true },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column {
                    Text(
                      text = "Internet Speed",
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                      text = state.transferSpeedUnit.symbol,
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                  Spacer(modifier = Modifier.width(6.dp))
                  Icon(
                    Icons.Outlined.KeyboardArrowDown,
                    contentDescription = "Choose speed unit",
                    modifier = Modifier.size(18.dp),
                  )
                }
              }

              Text(
                text = state.transferSpeedText,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 28.sp,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }

          LiquidGlassCard(
            isHighlighted = true,
            shape = RoundedCornerShape(22.dp),
            contentPadding = 16.dp,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "Estimated Download Time",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = state.transferEstimate?.formattedDuration ?: "Enter speed above 0",
              fontFamily = OutfitFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 30.sp,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.testTag("transfer_duration_result"),
            )
            state.transferEstimate?.let { est ->
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Real speed: ${est.megabytesPerSecond} (${est.megabitsPerSecond})",
                fontFamily = OutfitFontFamily,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      ConverterNumericKeypad(
        onDigit = onDigit,
        onBackspace = onBackspace,
        onClear = onClear,
        keyHeight = keyHeight,
      )
    }
  }

  pickingDataUnitFor?.let { target ->
    val current =
      when (target) {
        "FROM" -> state.fromUnit
        "TO" -> state.toUnit
        else -> state.transferSizeUnit
      }
    DataUnitPickerSheet(
      title = "Choose Data Unit",
      selectedUnit = current,
      onSelect = { unit ->
        when (target) {
          "FROM" -> onSelectUnits(unit, state.toUnit)
          "TO" -> onSelectUnits(state.fromUnit, unit)
          else -> onSelectTransferUnits(unit, state.transferSpeedUnit)
        }
        pickingDataUnitFor = null
      },
      onDismiss = { pickingDataUnitFor = null },
    )
  }

  if (pickingSpeedUnit) {
    SpeedUnitPickerSheet(
      selectedUnit = state.transferSpeedUnit,
      onSelect = { speedUnit ->
        onSelectTransferUnits(state.transferSizeUnit, speedUnit)
        pickingSpeedUnit = false
      },
      onDismiss = { pickingSpeedUnit = false },
    )
  }
}

@Composable
private fun DataUnitGlassCard(
  headerLabel: String,
  unit: DataUnit,
  amountText: String,
  isPrimaryInput: Boolean,
  onPickUnit: () -> Unit,
  pickerTag: String,
  valueTag: String,
) {
  LiquidGlassCard(
    isHighlighted = isPrimaryInput,
    shape = RoundedCornerShape(24.dp),
    contentPadding = 16.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Text(
      text = headerLabel,
      style = MaterialTheme.typography.labelMedium,
      color =
        if (isPrimaryInput) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        onClick = onPickUnit,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.testTag(pickerTag),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = unit.symbol,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = unit.label,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Spacer(modifier = Modifier.width(6.dp))
          Icon(
            imageVector = Icons.Outlined.KeyboardArrowDown,
            contentDescription = "Choose data unit",
            modifier = Modifier.size(18.dp),
          )
        }
      }

      Spacer(modifier = Modifier.width(10.dp))

      Text(
        text = amountText,
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = if (amountText.length > 10) 22.sp else 28.sp,
        color =
          if (isPrimaryInput) MaterialTheme.colorScheme.onSurface
          else MaterialTheme.colorScheme.primary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.testTag(valueTag),
      )
    }
  }
}
