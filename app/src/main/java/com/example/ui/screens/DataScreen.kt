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
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Speed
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.units.DataUnit
import com.example.ui.components.ConverterNumericKeypad
import com.example.ui.components.DataUnitPickerSheet
import com.example.ui.components.SpeedUnitPickerSheet
import com.example.ui.theme.JetBrainsMonoFontFamily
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
  onSelectTransferUnits: (DataUnit, com.example.domain.units.SpeedRateUnit) -> Unit,
  onSaveHistory: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var pickingDataUnitFor by remember { mutableStateOf<String?>(null) } // "FROM", "TO", "TRANSFER_SIZE"
  var pickingSpeedUnit by remember { mutableStateOf(false) }
  var swapTurns by remember { mutableFloatStateOf(0f) }
  val swapRotation by
    animateFloatAsState(
      targetValue = swapTurns * 180f,
      animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
      label = "data_swap_rotation",
    )

  BoxWithConstraints(modifier = modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 6.dp)) {
    val compactHeight = maxHeight < 580.dp
    val keyHeight = if (compactHeight) 46.dp else 52.dp

    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(
        modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Sub-mode selector + Save button
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DataSubMode.entries.forEach { mode ->
              val selected = state.subMode == mode
              Surface(
                onClick = { onSubModeChange(mode) },
                shape = RoundedCornerShape(12.dp),
                color =
                  if (selected) MaterialTheme.colorScheme.primaryContainer
                  else MaterialTheme.colorScheme.surfaceVariant,
                border =
                  if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                  else null,
                modifier = Modifier.testTag("data_mode_${mode.name.lowercase()}"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector =
                      if (mode == DataSubMode.STORAGE) Icons.Outlined.Storage
                      else Icons.Outlined.Speed,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint =
                      if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                      else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = mode.label,
                    style = MaterialTheme.typography.labelLarge,
                    color =
                      if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                      else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }

          IconButton(
            onClick = onSaveHistory,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("data_save_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.BookmarkAdd,
              contentDescription = "Save data calculation to history",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        if (state.subMode == DataSubMode.STORAGE) {
          // Storage Unit Converter View
          Box(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              DataUnitCard(
                unit = state.fromUnit,
                amountText = state.inputText,
                isPrimaryInput = true,
                onPickUnit = { pickingDataUnitFor = "FROM" },
                pickerTag = "data_from_picker",
                valueTag = "data_input_value",
              )
              DataUnitCard(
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
              contentColor = MaterialTheme.colorScheme.onPrimary,
              shadowElevation = 4.dp,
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
            text = "All Equivalents (SI Decimal & IEC Binary)",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            state.equivalents.forEach { item ->
              Surface(
                onClick = { onSelectUnits(state.fromUnit, item.unit) },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                  Text(
                    text = item.unit.symbol,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = item.valueText,
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
              }
            }
          }
        } else {
          // Transfer Time Calculator View
          val sizeFocused = state.activeTransferField == TransferField.SIZE
          val speedFocused = state.activeTransferField == TransferField.SPEED

          Surface(
            onClick = { onSelectTransferField(TransferField.SIZE) },
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border =
              BorderStroke(
                width = if (sizeFocused) 1.5.dp else 1.dp,
                color =
                  if (sizeFocused) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outlineVariant,
              ),
            modifier = Modifier.fillMaxWidth().testTag("transfer_size_card"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                onClick = { pickingDataUnitFor = "TRANSFER_SIZE" },
                shape = RoundedCornerShape(12.dp),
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
                  Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = "Select size unit", modifier = Modifier.size(18.dp))
                }
              }

              Text(
                text = state.transferSizeText,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }

          Surface(
            onClick = { onSelectTransferField(TransferField.SPEED) },
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border =
              BorderStroke(
                width = if (speedFocused) 1.5.dp else 1.dp,
                color =
                  if (speedFocused) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outlineVariant,
              ),
            modifier = Modifier.fillMaxWidth().testTag("transfer_speed_card"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                onClick = { pickingSpeedUnit = true },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column {
                    Text(
                      text = "Speed",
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
                  Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = "Select speed unit", modifier = Modifier.size(18.dp))
                }
              }

              Text(
                text = state.transferSpeedText,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }

          // Result Banner
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
              Text(
                text = "Estimated Transfer Duration",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = state.transferEstimate?.formattedDuration ?: "Enter speed > 0",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("transfer_duration_result"),
              )
              state.transferEstimate?.let { est ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Throughput: ${est.megabytesPerSecond} (${est.megabitsPerSecond})",
                  fontFamily = JetBrainsMonoFontFamily,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                )
              }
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
      title = "Select Data Unit",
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
private fun DataUnitCard(
  unit: DataUnit,
  amountText: String,
  isPrimaryInput: Boolean,
  onPickUnit: () -> Unit,
  pickerTag: String,
  valueTag: String,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = if (isPrimaryInput) 1.5.dp else 1.dp,
        color =
          if (isPrimaryInput) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
          else MaterialTheme.colorScheme.outlineVariant,
      ),
    tonalElevation = if (isPrimaryInput) 2.dp else 1.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        onClick = onPickUnit,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.testTag(pickerTag),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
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
            contentDescription = "Select data unit",
            modifier = Modifier.size(18.dp),
          )
        }
      }

      Spacer(modifier = Modifier.width(12.dp))

      Text(
        text = amountText,
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = if (amountText.length > 10) 20.sp else 26.sp,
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
