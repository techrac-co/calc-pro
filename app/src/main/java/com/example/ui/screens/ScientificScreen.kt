package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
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
import com.example.ui.theme.JetBrainsMonoFontFamily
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
  var showExtraSciRow by remember { mutableStateOf(true) }
  val exprScroll = rememberScrollState()
  val clipboardManager = LocalClipboardManager.current

  LaunchedEffect(state.expression) {
    exprScroll.animateScrollTo(exprScroll.maxValue)
  }

  BoxWithConstraints(modifier = modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 6.dp)) {
    val compactHeight = maxHeight < 560.dp

    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      // Display Card
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth().weight(if (compactHeight) 0.28f else 0.30f),
      ) {
        Column(
          modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          // Top Telemetry Bar: Angle Mode, Memory Pill, Copy, Expand Sci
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
                onClick = onToggleAngleUnit,
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.testTag("angle_unit_toggle"),
              ) {
                Text(
                  text = if (state.angleUnit == AngleUnit.DEG) "DEG" else "RAD",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
              }

              if (state.hasMemory) {
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = MaterialTheme.colorScheme.tertiaryContainer,
                ) {
                  Text(
                    text = "M",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  )
                }
              }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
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
              IconButton(
                onClick = { showExtraSciRow = !showExtraSciRow },
                modifier = Modifier.size(40.dp).testTag("toggle_sci_panel_button"),
              ) {
                Icon(
                  imageVector =
                    if (showExtraSciRow) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                  contentDescription = "Toggle extra scientific keys",
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }

          // Main Expression + Live Preview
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
                  displayExpr.length > 18 -> 24.sp
                  displayExpr.length > 12 -> 30.sp
                  else -> 38.sp
                }
              Text(
                text = displayExpr,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = dynamicSize,
                lineHeight = 44.sp,
                color =
                  if (state.expression.isEmpty())
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                  else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                maxLines = 1,
                modifier = Modifier.testTag("scientific_expression_text"),
              )
            }

            Spacer(modifier = Modifier.height(4.dp))

            val subLineText =
              when {
                state.errorMessage != null -> state.errorMessage
                state.previewResult.isNotBlank() -> "= ${state.previewResult}"
                else -> " "
              }
            Text(
              text = subLineText,
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 20.sp,
              color =
                if (state.errorMessage != null) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.primary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.testTag("scientific_preview_text"),
            )
          }
        }
      }

      // Memory + Scientific Functions Strip
      AnimatedVisibility(visible = showExtraSciRow) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          // Row 1: INV, sin/asin, cos/acos, tan/atan, ln/e^x, log/10^x
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            CalcKeyButton(
              label = "2nd",
              onClick = onToggleInverse,
              style = if (state.isInverseMode) KeyStyle.PRIMARY_ACTION else KeyStyle.OPERATOR,
              testTag = "sci_inv_button",
              fontSize = 13.sp,
              useMonoFont = false,
              modifier = Modifier.weight(1f).height(40.dp),
              shape = RoundedCornerShape(12.dp),
            )
            CalcKeyButton(
              label = if (state.isInverseMode) "sin⁻¹" else "sin",
              onClick = { onInput(if (state.isInverseMode) "asin(" else "sin(") },
              style = KeyStyle.FUNCTION,
              testTag = "sci_sin_button",
              fontSize = 13.sp,
              useMonoFont = false,
              modifier = Modifier.weight(1f).height(40.dp),
              shape = RoundedCornerShape(12.dp),
            )
            CalcKeyButton(
              label = if (state.isInverseMode) "cos⁻¹" else "cos",
              onClick = { onInput(if (state.isInverseMode) "acos(" else "cos(") },
              style = KeyStyle.FUNCTION,
              testTag = "sci_cos_button",
              fontSize = 13.sp,
              useMonoFont = false,
              modifier = Modifier.weight(1f).height(40.dp),
              shape = RoundedCornerShape(12.dp),
            )
            CalcKeyButton(
              label = if (state.isInverseMode) "tan⁻¹" else "tan",
              onClick = { onInput(if (state.isInverseMode) "atan(" else "tan(") },
              style = KeyStyle.FUNCTION,
              testTag = "sci_tan_button",
              fontSize = 13.sp,
              useMonoFont = false,
              modifier = Modifier.weight(1f).height(40.dp),
              shape = RoundedCornerShape(12.dp),
            )
            CalcKeyButton(
              label = if (state.isInverseMode) "eˣ" else "ln",
              onClick = { onInput(if (state.isInverseMode) "exp(" else "ln(") },
              style = KeyStyle.FUNCTION,
              testTag = "sci_ln_button",
              fontSize = 13.sp,
              useMonoFont = false,
              modifier = Modifier.weight(1f).height(40.dp),
              shape = RoundedCornerShape(12.dp),
            )
            CalcKeyButton(
              label = if (state.isInverseMode) "10ˣ" else "log",
              onClick = { onInput(if (state.isInverseMode) "10^" else "log(") },
              style = KeyStyle.FUNCTION,
              testTag = "sci_log_button",
              fontSize = 13.sp,
              useMonoFont = false,
              modifier = Modifier.weight(1f).height(40.dp),
              shape = RoundedCornerShape(12.dp),
            )
          }

          // Row 2: √ / x², x^y / ∛, π, e, n!, |x|
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            CalcKeyButton(
              label = if (state.isInverseMode) "x²" else "√",
              onClick = { onInput(if (state.isInverseMode) "²" else "√(") },
              style = KeyStyle.FUNCTION,
              testTag = "sci_sqrt_button",
              fontSize = 15.sp,
              modifier = Modifier.weight(1f).height(40.dp),
              shape = RoundedCornerShape(12.dp),
            )
            CalcKeyButton(
              label = if (state.isInverseMode) "∛" else "xʸ",
              onClick = { onInput(if (state.isInverseMode) "∛(" else "^") },
              style = KeyStyle.FUNCTION,
              testTag = "sci_power_button",
              fontSize = 14.sp,
              modifier = Modifier.weight(1f).height(40.dp),
              shape = RoundedCornerShape(12.dp),
            )
            CalcKeyButton(
              label = "π",
              onClick = { onInput("π") },
              style = KeyStyle.FUNCTION,
              testTag = "sci_pi_button",
              fontSize = 16.sp,
              modifier = Modifier.weight(1f).height(40.dp),
              shape = RoundedCornerShape(12.dp),
            )
            CalcKeyButton(
              label = "e",
              onClick = { onInput("e") },
              style = KeyStyle.FUNCTION,
              testTag = "sci_e_button",
              fontSize = 15.sp,
              modifier = Modifier.weight(1f).height(40.dp),
              shape = RoundedCornerShape(12.dp),
            )
            CalcKeyButton(
              label = "n!",
              onClick = { onInput("!") },
              style = KeyStyle.FUNCTION,
              testTag = "sci_fact_button",
              fontSize = 14.sp,
              modifier = Modifier.weight(1f).height(40.dp),
              shape = RoundedCornerShape(12.dp),
            )
            CalcKeyButton(
              label = if (state.isInverseMode) "ANS" else "|x|",
              onClick = { onInput(if (state.isInverseMode) state.lastAnswer else "abs(") },
              style = KeyStyle.FUNCTION,
              testTag = "sci_abs_button",
              fontSize = 13.sp,
              useMonoFont = false,
              modifier = Modifier.weight(1f).height(40.dp),
              shape = RoundedCornerShape(12.dp),
            )
          }

          // Row 3: MC, MR, M+, M-, (, )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            CalcKeyButton(
              label = "MC",
              onClick = onMemoryClear,
              style = KeyStyle.FUNCTION,
              fontSize = 12.sp,
              useMonoFont = false,
              modifier = Modifier.weight(1f).height(38.dp),
              shape = RoundedCornerShape(11.dp),
            )
            CalcKeyButton(
              label = "MR",
              onClick = onMemoryRecall,
              style = KeyStyle.FUNCTION,
              fontSize = 12.sp,
              useMonoFont = false,
              modifier = Modifier.weight(1f).height(38.dp),
              shape = RoundedCornerShape(11.dp),
            )
            CalcKeyButton(
              label = "M+",
              onClick = onMemoryAdd,
              style = KeyStyle.FUNCTION,
              fontSize = 12.sp,
              useMonoFont = false,
              modifier = Modifier.weight(1f).height(38.dp),
              shape = RoundedCornerShape(11.dp),
            )
            CalcKeyButton(
              label = "M−",
              onClick = onMemorySubtract,
              style = KeyStyle.FUNCTION,
              fontSize = 12.sp,
              useMonoFont = false,
              modifier = Modifier.weight(1f).height(38.dp),
              shape = RoundedCornerShape(11.dp),
            )
            CalcKeyButton(
              label = "(",
              onClick = { onInput("(") },
              style = KeyStyle.OPERATOR,
              testTag = "sci_lparen_button",
              fontSize = 16.sp,
              modifier = Modifier.weight(1f).height(38.dp),
              shape = RoundedCornerShape(11.dp),
            )
            CalcKeyButton(
              label = ")",
              onClick = { onInput(")") },
              style = KeyStyle.OPERATOR,
              testTag = "sci_rparen_button",
              fontSize = 16.sp,
              modifier = Modifier.weight(1f).height(38.dp),
              shape = RoundedCornerShape(11.dp),
            )
          }
        }
      }

      // Main 4-Column Keypad
      Column(
        modifier = Modifier.fillMaxWidth().weight(0.70f),
        verticalArrangement = Arrangement.spacedBy(8.dp),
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
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            row.forEach { key ->
              when (key) {
                "AC" ->
                  CalcKeyButton(
                    label = "AC",
                    onClick = onClear,
                    style = KeyStyle.DANGER,
                    testTag = "sci_clear_button",
                    fontSize = 18.sp,
                    useMonoFont = false,
                    modifier = Modifier.weight(1f).fillMaxSize(),
                  )
                "±" ->
                  CalcKeyButton(
                    label = "±",
                    onClick = onToggleSign,
                    style = KeyStyle.OPERATOR,
                    testTag = "sci_sign_button",
                    modifier = Modifier.weight(1f).fillMaxSize(),
                  )
                "%" ->
                  CalcKeyButton(
                    label = "%",
                    onClick = { onInput("%") },
                    style = KeyStyle.OPERATOR,
                    testTag = "sci_percent_button",
                    modifier = Modifier.weight(1f).fillMaxSize(),
                  )
                "÷", "×", "−", "+" ->
                  CalcKeyButton(
                    label = key,
                    onClick = { onInput(key) },
                    style = KeyStyle.OPERATOR,
                    testTag = "sci_op_$key",
                    fontSize = 24.sp,
                    modifier = Modifier.weight(1f).fillMaxSize(),
                  )
                "BS" ->
                  CalcKeyButton(
                    label = "⌫",
                    onClick = onBackspace,
                    style = KeyStyle.FUNCTION,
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
                    fontSize = 26.sp,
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
