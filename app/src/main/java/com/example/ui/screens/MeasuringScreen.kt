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
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Compress
import androidx.compose.material.icons.outlined.CropSquare
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.RotateRight
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.Thermostat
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.units.MeasuringCategory
import com.example.domain.units.MeasuringConverter
import com.example.domain.units.MeasuringUnit
import com.example.ui.components.ConverterNumericKeypad
import com.example.ui.components.MeasuringUnitPickerSheet
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.MeasuringUiState

@Composable
fun MeasuringScreen(
  state: MeasuringUiState,
  onSelectCategory: (MeasuringCategory) -> Unit,
  onSelectUnits: (MeasuringUnit, MeasuringUnit) -> Unit,
  onSwapUnits: () -> Unit,
  onDigit: (String) -> Unit,
  onBackspace: () -> Unit,
  onClear: () -> Unit,
  onToggleSign: () -> Unit,
  onSaveHistory: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var pickingFrom by remember { mutableStateOf<Boolean?>(null) }
  var swapTurns by remember { mutableFloatStateOf(0f) }
  val swapRotation by
    animateFloatAsState(
      targetValue = swapTurns * 180f,
      animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
      label = "measure_swap_rotation",
    )

  val categoryUnits =
    remember(state.category) { MeasuringConverter.unitsByCategory.getValue(state.category) }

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
        // Category Chips + Save Button
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            MeasuringCategory.entries.forEach { category ->
              val selected = state.category == category
              Surface(
                onClick = { onSelectCategory(category) },
                shape = RoundedCornerShape(12.dp),
                color =
                  if (selected) MaterialTheme.colorScheme.primaryContainer
                  else MaterialTheme.colorScheme.surfaceVariant,
                border =
                  if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                  else null,
                modifier = Modifier.testTag("measure_cat_${category.name.lowercase()}"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = categoryIcon(category),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint =
                      if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                      else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = category.title,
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
            modifier = Modifier.minimumInteractiveComponentSize().testTag("measure_save_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.BookmarkAdd,
              contentDescription = "Save measurement to history",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        // Stacked From / To Measuring Unit Cards
        Box(modifier = Modifier.fillMaxWidth()) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MeasuringUnitCard(
              unit = state.fromUnit,
              amountText = state.inputText,
              isPrimaryInput = true,
              onPickUnit = { pickingFrom = true },
              pickerTag = "measure_from_picker",
              valueTag = "measure_input_value",
            )
            MeasuringUnitCard(
              unit = state.toUnit,
              amountText = state.convertedText,
              isPrimaryInput = false,
              onPickUnit = { pickingFrom = false },
              pickerTag = "measure_to_picker",
              valueTag = "measure_converted_value",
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
                .testTag("measure_swap_button"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Outlined.SwapVert,
                contentDescription = "Swap measuring units",
                modifier = Modifier.size(22.dp),
              )
            }
          }
        }

        // All Equivalents Strip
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
      }

      Spacer(modifier = Modifier.height(8.dp))

      ConverterNumericKeypad(
        onDigit = onDigit,
        onBackspace = onBackspace,
        onClear = onClear,
        showSignToggle = state.category == MeasuringCategory.TEMPERATURE,
        onToggleSign = onToggleSign,
        keyHeight = keyHeight,
      )
    }
  }

  pickingFrom?.let { isFrom ->
    MeasuringUnitPickerSheet(
      title = "Select ${state.category.title} Unit",
      units = categoryUnits,
      selectedUnit = if (isFrom) state.fromUnit else state.toUnit,
      onSelect = { unit ->
        if (isFrom) onSelectUnits(unit, state.toUnit)
        else onSelectUnits(state.fromUnit, unit)
        pickingFrom = null
      },
      onDismiss = { pickingFrom = null },
    )
  }
}

@Composable
private fun MeasuringUnitCard(
  unit: MeasuringUnit,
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
              text = unit.name,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Spacer(modifier = Modifier.width(6.dp))
          Icon(
            imageVector = Icons.Outlined.KeyboardArrowDown,
            contentDescription = "Select unit",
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

private fun categoryIcon(category: MeasuringCategory): ImageVector =
  when (category) {
    MeasuringCategory.LENGTH -> Icons.Outlined.Straighten
    MeasuringCategory.MASS -> Icons.Outlined.Scale
    MeasuringCategory.TEMPERATURE -> Icons.Outlined.Thermostat
    MeasuringCategory.VOLUME -> Icons.Outlined.LocalDrink
    MeasuringCategory.AREA -> Icons.Outlined.CropSquare
    MeasuringCategory.SPEED -> Icons.Outlined.Speed
    MeasuringCategory.TIME -> Icons.Outlined.Schedule
    MeasuringCategory.PRESSURE -> Icons.Outlined.Compress
    MeasuringCategory.ENERGY -> Icons.Outlined.Bolt
    MeasuringCategory.ANGLE -> Icons.Outlined.RotateRight
  }
