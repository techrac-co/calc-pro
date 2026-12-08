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
import androidx.compose.ui.graphics.Color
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
import com.example.ui.components.GlassSegmentPill
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.MeasuringUnitPickerSheet
import com.example.ui.theme.OutfitFontFamily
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
        // Scrollable Friendly Category Pills + Save Button
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            MeasuringCategory.entries.forEach { category ->
              GlassSegmentPill(
                label = category.title,
                selected = state.category == category,
                onClick = { onSelectCategory(category) },
                icon = categoryIcon(category),
                testTag = "measure_cat_${category.name.lowercase()}",
              )
            }
          }

          IconButton(
            onClick = onSaveHistory,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("measure_save_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.BookmarkAdd,
              contentDescription = "Save measurement",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        // Stacked From / To Glass Cards
        Box(modifier = Modifier.fillMaxWidth()) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MeasuringUnitGlassCard(
              headerLabel = "Convert from",
              unit = state.fromUnit,
              amountText = state.inputText,
              isPrimaryInput = true,
              onPickUnit = { pickingFrom = true },
              pickerTag = "measure_from_picker",
              valueTag = "measure_input_value",
            )
            MeasuringUnitGlassCard(
              headerLabel = "Equals",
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
            contentColor = Color.White,
            shadowElevation = 8.dp,
            border = BorderStroke(2.dp, Color.White.copy(alpha = 0.7f)),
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

        Text(
          text = "Other ${state.category.title.lowercase()} units (tap to switch)",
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
      title = "Choose ${state.category.title} Unit",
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
private fun MeasuringUnitGlassCard(
  headerLabel: String,
  unit: MeasuringUnit,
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
            contentDescription = "Choose unit",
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
