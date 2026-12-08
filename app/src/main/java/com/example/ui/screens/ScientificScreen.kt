package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.math.AngleUnit
import com.example.ui.components.CalcKeyButton
import com.example.ui.components.KeyStyle
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.viewmodel.ScientificUiState

@Composable
fun ScientificScreen(
  state: ScientificUiState,
  onInput: (String) -> Unit,
  onBackspace: () -> Unit,
  onClear: () -> Unit,
  onEquals: () -> Unit,
  onToggleAngleUnit: () -> Unit,
  onToggleInverse: () -> Unit,
  onToggleSign: () -> Unit,
  onMemoryClear: () -> Unit,
  onMemoryRecall: () -> Unit,
  onMemoryAdd: () -> Unit,
  onMemorySubtract: () -> Unit,
  onCopied: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showScientificKeys by remember { mutableStateOf(true) }
  val exprScroll = rememberScrollState()
  val clipboardManager = LocalClipboardManager.current

  LaunchedEffect(state.expression) { exprScroll.animateScrollTo(exprScroll.maxValue) }

  BoxWithConstraints(
    modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 4.dp)
  ) {
    val compactHeight = maxHeight < 540.dp

    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Liquid Glass Calculator Display
      LiquidGlassCard(
        modifier = Modifier.fillMaxWidth().weight(if (compactHeight) 0.28f else 0.31f),
        shape = RoundedCornerShape(28.dp),
        contentPadding = 16.dp,
      ) {
        Column(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          // Friendly Controls Row: Basic/Scientific Pill + Angle Unit Pill + Copy
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                onClick = { showScientificKeys = !showScientificKeys },
                shape = CircleShape,
                color =
                  if (showScientificKeys) MaterialTheme.colorScheme.primaryContainer
                  else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.testTag("toggle_sci_panel_button"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Outlined.Functions,
                    contentDescription = null,
                    tint =
                      if (showScientificKeys) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = if (showScientificKeys) "Scientific" else "Basic",
                    style = MaterialTheme.typography.labelLarge,
                    color =
                      if (showScientificKeys) MaterialTheme.colorScheme.onPrimaryContainer
                      else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              if (showScientificKeys) {
                Surface(
                  onClick = onToggleAngleUnit,
                  shape = CircleShape,
                  color = MaterialTheme.colorScheme.secondaryContainer,
                  modifier = Modifier.testTag("angle_unit_toggle"),
                ) {
                  Text(
                    text = if (state.angleUnit == AngleUnit.DEG) "Degrees" else "Radians",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                  )
                }
              }

              if (state.hasMemory) {
                Surface(
                  onClick = onMemoryClear,
                  shape = CircleShape,
                  color = MaterialTheme.colorScheme.tertiaryContainer,
                ) {
                  Text(
                    text = "Mem ×",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                  )
                }
              }
            }

            IconButton(
              onClick = {
                val textToCopy = state.previewResult.ifBlank { state.expression }
                if (textToCopy.isNotBlank()) {
                  clipboardManager.setText(AnnotatedString(textToCopy))
                  onCopied()
                }
              },
              modifier = Modifier.size(40.dp).testTag("copy_result_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.ContentCopy,
                contentDescription = "Copy result",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
              )
            }
          }

          // Expression & Live Preview
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.End,
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(exprScroll),
              horizontalArrangement = Arrangement.End,
            ) {
              val displayExpr = state.expression.ifEmpty { "0" }
              val dynamicSize =
                when {
                  displayExpr.length > 18 -> 28.sp
                  displayExpr.length > 12 -> 34.sp
                  else -> 44.sp
                }
              Text(
                text = displayExpr,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = dynamicSize,
                lineHeight = 48.sp,
                color =
                  if (state.expression.isEmpty())
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                  else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                maxLines = 1,
                modifier = Modifier.testTag("scientific_expression_text"),
              )
            }

            Spacer(modifier = Modifier.height(2.dp))

            val subLineText =
              when {
                state.errorMessage != null -> state.errorMessage
                state.previewResult.isNotBlank() -> "= ${state.previewResult}"
                else -> "Tap keys below to calculate"
              }
            Text(
              text = subLineText,
              fontFamily = OutfitFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = if (state.errorMessage != null || state.previewResult.isNotBlank()) 20.sp else 13.sp,
              color =
                when {
                  state.errorMessage != null -> MaterialTheme.colorScheme.error
                  state.previewResult.isNotBlank() -> MaterialTheme.colorScheme.primary
                  else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                },
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.testTag("scientific_preview_text"),
            )
          }
        }
      }

      // Clean 2-Row Scientific Strip (collapsible for Basic mode!)
      AnimatedVisibility(
        visible = showScientificKeys,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
          ) {
            CalcKeyButton(
              label = "2nd",
              onClick = onToggleInverse,
              style = if (state.isInverseMode) KeyStyle.PRIMARY_ACTION else KeyStyle.UTILITY,
              testTag = "sci_inv_button",
              fontSize = 13.sp,
              useDisplayFont = false,
              modifier = Modifier.weight(1f).height(40.dp),
              shape = CircleShape,
            )
            CalcKeyButton(
              label = if (state.isInverseMode) "sin⁻¹" else "sin",
              onClick = { onInput(if (state.isInverseMode) "asin(" else "sin(") },
              style = KeyStyle.FUNCTION,
              testTag = "sci_sin_button",
              fontSize = 13.sp,
              useDisplayFont = false,
              modifier = Modifier.weight(1f).height(40.dp),
              shape = CircleShape,
            )
            CalcKeyButton(
              label = if (state.isInverseMode) "cos⁻¹" else "cos",
              onClick = { onInput(if (state.isInverseMode) "acos(" else "cos(") },
              style = KeyStyle.FUNCTION,
              testTag = "sci_cos_button",
              fontSize = 13.sp,
              useDisplayFont = false,
              modifier = Modifier.weight(1f).height(40.dp),
              shape = CircleShape,
            )
            CalcKeyButton(
              label = if (state.isInverseMode) "tan⁻¹" else "tan",
              onClick = { onInput(if (state.isInverseMode) "atan(" else "tan(") },
              style = KeyStyle.FUNCTION,
              testTag = "sci_tan_button",
              fontSize = 13.sp,
              useDisplayFont = false,
              modifier = Modifier.weight(1f).height(40.dp),
              shape = CircleShape,
            )
            CalcKeyButton(
              label = if (state.isInverseMode) "eˣ" else "ln",
              onClick = { onInput(if (state.isInverseMode) "exp(" else "ln(") },
              style = KeyStyle.FUNCTION,
              testTag = "sci_ln_button",
              fontSize = 13.sp,
              useDisplayFont = false,
              modifier = Modifier.weight(1f).height(40.dp),
              shape = CircleShape,
            )
            CalcKeyButton(
              label = if (state.isInverseMode) "10ˣ" else "log",
              onClick = { onInput(if (state.isInverseMode) "10^" else "log(") },
              style = KeyStyle.FUNCTION,
              testTag = "sci_log_button",
              fontSize = 13.sp,
              useDisplayFont = false,
              modifier = Modifier.weight(1f).height(40.dp),
              shape = CircleShape,
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
          ) {
            CalcKeyButton(
              label = if (state.isInverseMode) "x²" else "√",
              onClick = { onInput(if (state.isInverseMode) "²" else "√(") },
              style = KeyStyle.FUNCTION,
              testTag = "sci_sqrt_button",
              fontSize = 15.sp,
              modifier = Modifier.weight(1f).height(40.dp),
              shape = CircleShape,
            )
            CalcKeyButton(
              label = if (state.isInverseMode) "∛" else "xʸ",
              onClick = { onInput(if (state.isInverseMode) "∛(" else "^") },
              style = KeyStyle.FUNCTION,
              testTag = "sci_power_button",
              fontSize = 14.sp,
              modifier = Modifier.weight(1f).height(40.dp),
              shape = CircleShape,
            )
            CalcKeyButton(
              label = if (state.isInverseMode) "e" else "π",
              onClick = { onInput(if (state.isInverseMode) "e" else "π") },
              style = KeyStyle.FUNCTION,
              testTag = "sci_pi_button",
              fontSize = 16.sp,
              modifier = Modifier.weight(1f).height(40.dp),
              shape = CircleShape,
            )
            CalcKeyButton(
              label = if (state.isInverseMode) "M+" else "n!",
              onClick = { if (state.isInverseMode) onMemoryAdd() else onInput("!") },
              style = KeyStyle.FUNCTION,
              testTag = "sci_fact_button",
              fontSize = 14.sp,
              modifier = Modifier.weight(1f).height(40.dp),
              shape = CircleShape,
            )
            CalcKeyButton(
              label = if (state.isInverseMode) "MR" else "(",
              onClick = { if (state.isInverseMode) onMemoryRecall() else onInput("(") },
              style = KeyStyle.FUNCTION,
              testTag = "sci_lparen_button",
              fontSize = 15.sp,
              modifier = Modifier.weight(1f).height(40.dp),
              shape = CircleShape,
            )
            CalcKeyButton(
              label = if (state.isInverseMode) "ANS" else ")",
              onClick = { onInput(if (state.isInverseMode) state.lastAnswer else ")") },
              style = KeyStyle.FUNCTION,
              testTag = "sci_rparen_button",
              fontSize = 14.sp,
              modifier = Modifier.weight(1f).height(40.dp),
              shape = CircleShape,
            )
          }
        }
      }

      // Main iOS 27 Rounded Pill Keypad
      Column(
        modifier = Modifier.fillMaxWidth().weight(0.69f),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        val mainRows =
          listOf(
            listOf("AC", "±", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "−"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "BS", "="),
          )

        mainRows.forEach { row ->
          Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            row.forEach { key ->
              when (key) {
                "AC" ->
                  CalcKeyButton(
                    label = "AC",
                    onClick = onClear,
                    style = KeyStyle.UTILITY,
                    testTag = "sci_clear_button",
                    fontSize = 19.sp,
                    useDisplayFont = false,
                    modifier = Modifier.weight(1f).fillMaxSize(),
                  )
                "±" ->
                  CalcKeyButton(
                    label = "+/−",
                    onClick = onToggleSign,
                    style = KeyStyle.UTILITY,
                    testTag = "sci_sign_button",
                    fontSize = 19.sp,
                    modifier = Modifier.weight(1f).fillMaxSize(),
                  )
                "%" ->
                  CalcKeyButton(
                    label = "%",
                    onClick = { onInput("%") },
                    style = KeyStyle.UTILITY,
                    testTag = "sci_percent_button",
                    fontSize = 21.sp,
                    modifier = Modifier.weight(1f).fillMaxSize(),
                  )
                "÷", "×", "−", "+" ->
                  CalcKeyButton(
                    label = key,
                    onClick = { onInput(key) },
                    style = KeyStyle.OPERATOR,
                    testTag = "sci_op_$key",
                    fontSize = 27.sp,
                    modifier = Modifier.weight(1f).fillMaxSize(),
                  )
                "BS" ->
                  CalcKeyButton(
                    label = "⌫",
                    onClick = onBackspace,
                    style = KeyStyle.DIGIT,
                    testTag = "sci_backspace_button",
                    icon = Icons.AutoMirrored.Outlined.Backspace,
                    contentDescription = "Backspace",
                    modifier = Modifier.weight(1f).fillMaxSize(),
                  )
                "=" ->
                  CalcKeyButton(
                    label = "=",
                    onClick = onEquals,
                    style = KeyStyle.PRIMARY_ACTION,
                    testTag = "sci_equals_button",
                    fontSize = 28.sp,
                    modifier = Modifier.weight(1f).fillMaxSize(),
                  )
                else ->
                  CalcKeyButton(
                    label = key,
                    onClick = { onInput(key) },
                    style = KeyStyle.DIGIT,
                    testTag = "sci_key_$key",
                    modifier = Modifier.weight(1f).fillMaxSize(),
                  )
              }
            }
          }
        }
      }
    }
  }
}
