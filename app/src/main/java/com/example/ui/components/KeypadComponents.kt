package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalcColors
import com.example.ui.theme.SpaceGroteskFontFamily

enum class KeyStyle {
  DIGIT,
  OPERATOR,
  FUNCTION,
  PRIMARY_ACTION,
  DANGER,
}

@Composable
fun CalcKeyButton(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  style: KeyStyle = KeyStyle.DIGIT,
  testTag: String? = null,
  icon: ImageVector? = null,
  contentDescription: String? = null,
  fontSize: TextUnit = 21.sp,
  shape: Shape = RoundedCornerShape(16.dp),
  useMonoFont: Boolean = true,
) {
  val haptic = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.94f else 1f,
      animationSpec = spring(dampingRatio = 0.65f, stiffness = 700f),
      label = "key_scale",
    )

  val calcColors = LocalCalcColors.current
  val containerColor: Color
  val contentColor: Color
  val borderColor: Color

  when (style) {
    KeyStyle.DIGIT -> {
      containerColor = calcColors.keyDigit
      contentColor = MaterialTheme.colorScheme.onSurface
      borderColor = MaterialTheme.colorScheme.outlineVariant
    }
    KeyStyle.OPERATOR -> {
      containerColor = calcColors.keyOperator
      contentColor = MaterialTheme.colorScheme.primary
      borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
    }
    KeyStyle.FUNCTION -> {
      containerColor = calcColors.keyFunction
      contentColor = MaterialTheme.colorScheme.onSurfaceVariant
      borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    }
    KeyStyle.PRIMARY_ACTION -> {
      containerColor = MaterialTheme.colorScheme.primary
      contentColor = MaterialTheme.colorScheme.onPrimary
      borderColor = MaterialTheme.colorScheme.primary
    }
    KeyStyle.DANGER -> {
      containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
      contentColor = MaterialTheme.colorScheme.error
      borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.25f)
    }
  }

  Surface(
    onClick = {
      haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
      onClick()
    },
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .scale(scale)
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    shape = shape,
    color = containerColor,
    contentColor = contentColor,
    border = BorderStroke(1.dp, borderColor),
    interactionSource = interactionSource,
  ) {
    Box(
      modifier = Modifier.fillMaxSize().padding(PaddingValues(horizontal = 4.dp, vertical = 2.dp)),
      contentAlignment = Alignment.Center,
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = contentDescription ?: label,
          modifier = Modifier.size(22.dp),
        )
      } else {
        Text(
          text = label,
          fontFamily = if (useMonoFont) JetBrainsMonoFontFamily else SpaceGroteskFontFamily,
          fontWeight =
            if (style == KeyStyle.PRIMARY_ACTION || style == KeyStyle.OPERATOR) {
              FontWeight.Bold
            } else {
              FontWeight.Medium
            },
          fontSize = fontSize,
          maxLines = 1,
          overflow = TextOverflow.Clip,
        )
      }
    }
  }
}

@Composable
fun ConverterNumericKeypad(
  onDigit: (String) -> Unit,
  onBackspace: () -> Unit,
  onClear: () -> Unit,
  modifier: Modifier = Modifier,
  showSignToggle: Boolean = false,
  onToggleSign: () -> Unit = {},
  keyHeight: Dp = 54.dp,
) {
  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    val rows =
      listOf(
        listOf("7", "8", "9", "AC"),
        listOf("4", "5", "6", "BS"),
        listOf("1", "2", "3", if (showSignToggle) "±" else "00"),
        listOf("0", ".", if (showSignToggle) "00" else "", ""),
      )

    rows.forEachIndexed { rowIndex, row ->
      if (rowIndex < 3) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          row.forEach { key ->
            when (key) {
              "AC" ->
                CalcKeyButton(
                  label = "AC",
                  onClick = onClear,
                  style = KeyStyle.DANGER,
                  testTag = "converter_clear_button",
                  fontSize = 17.sp,
                  useMonoFont = false,
                  modifier = Modifier.weight(1f).height(keyHeight),
                )
              "BS" ->
                CalcKeyButton(
                  label = "⌫",
                  onClick = onBackspace,
                  style = KeyStyle.FUNCTION,
                  testTag = "converter_backspace_button",
                  icon = Icons.AutoMirrored.Outlined.Backspace,
                  contentDescription = "Backspace",
                  modifier = Modifier.weight(1f).height(keyHeight),
                )
              "±" ->
                CalcKeyButton(
                  label = "±",
                  onClick = onToggleSign,
                  style = KeyStyle.OPERATOR,
                  testTag = "converter_sign_button",
                  modifier = Modifier.weight(1f).height(keyHeight),
                )
              "00" ->
                CalcKeyButton(
                  label = "00",
                  onClick = { onDigit("00") },
                  style = KeyStyle.FUNCTION,
                  testTag = "converter_key_00",
                  fontSize = 18.sp,
                  modifier = Modifier.weight(1f).height(keyHeight),
                )
              else ->
                CalcKeyButton(
                  label = key,
                  onClick = { onDigit(key) },
                  style = KeyStyle.DIGIT,
                  testTag = "converter_key_$key",
                  modifier = Modifier.weight(1f).height(keyHeight),
                )
            }
          }
        }
      } else {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          CalcKeyButton(
            label = "0",
            onClick = { onDigit("0") },
            style = KeyStyle.DIGIT,
            testTag = "converter_key_0",
            modifier = Modifier.weight(2f).height(keyHeight),
          )
          CalcKeyButton(
            label = ".",
            onClick = { onDigit(".") },
            style = KeyStyle.DIGIT,
            testTag = "converter_key_dot",
            modifier = Modifier.weight(1f).height(keyHeight),
          )
          if (showSignToggle) {
            CalcKeyButton(
              label = "00",
              onClick = { onDigit("00") },
              style = KeyStyle.FUNCTION,
              testTag = "converter_key_00_bottom",
              fontSize = 18.sp,
              modifier = Modifier.weight(1f).height(keyHeight),
            )
          } else {
            CalcKeyButton(
              label = "C",
              onClick = onClear,
              style = KeyStyle.OPERATOR,
              testTag = "converter_key_clear_bottom",
              fontSize = 18.sp,
              useMonoFont = false,
              modifier = Modifier.weight(1f).height(keyHeight),
            )
          }
        }
      }
    }
  }
}
