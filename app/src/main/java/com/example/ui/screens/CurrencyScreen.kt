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
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.units.CurrencyCatalog
import com.example.ui.components.ConverterNumericKeypad
import com.example.ui.components.CurrencyPickerSheet
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.LocalCalcColors
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.viewmodel.CurrencyUiState

@Composable
fun CurrencyScreen(
  state: CurrencyUiState,
  onDigit: (String) -> Unit,
  onBackspace: () -> Unit,
  onClear: () -> Unit,
  onSwap: () -> Unit,
  onSelectPair: (String, String) -> Unit,
  onRefresh: () -> Unit,
  onSaveHistory: () -> Unit,
  onCopied: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var pickingFrom by remember { mutableStateOf<Boolean?>(null) }
  var swapTurns by remember { mutableFloatStateOf(0f) }
  val swapRotation by
    animateFloatAsState(
      targetValue = swapTurns * 180f,
      animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
      label = "swap_rotation",
    )
  val clipboardManager = LocalClipboardManager.current
  val calcColors = LocalCalcColors.current

  val fromInfo = remember(state.fromCode) { CurrencyCatalog.findByCode(state.fromCode) }
  val toInfo = remember(state.toCode) { CurrencyCatalog.findByCode(state.toCode) }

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
        // Friendly Live Status Pill & Refresh / Save Buttons
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = CircleShape,
            color =
              if (state.isLiveCached) calcColors.liveMintContainer
              else MaterialTheme.colorScheme.secondaryContainer,
          ) {
            Text(
              text = state.statusText,
              style = MaterialTheme.typography.labelMedium,
              color =
                if (state.isLiveCached) MaterialTheme.colorScheme.onTertiaryContainer
                else MaterialTheme.colorScheme.onSecondaryContainer,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = onSaveHistory,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("currency_save_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.BookmarkAdd,
                contentDescription = "Save conversion",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Surface(
              onClick = onRefresh,
              enabled = !state.isRefreshing,
              shape = CircleShape,
              color = MaterialTheme.colorScheme.primaryContainer,
              modifier = Modifier.testTag("currency_refresh_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                if (state.isRefreshing) {
                  CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                } else {
                  Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = "Refresh rates",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                  )
                }
                Text(
                  text = "Update",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }

        if (state.refreshError != null) {
          Text(
            text = state.refreshError,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
          )
        }

        // Stacked From / To Liquid Glass Cards with Overlapping Swap Button
        Box(modifier = Modifier.fillMaxWidth()) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // FROM Card
            LiquidGlassCard(
              isHighlighted = true,
              shape = RoundedCornerShape(24.dp),
              contentPadding = 16.dp,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "Convert from",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  onClick = { pickingFrom = true },
                  shape = RoundedCornerShape(16.dp),
                  color = MaterialTheme.colorScheme.surfaceVariant,
                  modifier = Modifier.testTag("currency_from_picker"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(text = fromInfo.flag, fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                      Text(
                        text = fromInfo.code,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                      )
                      Text(
                        text = fromInfo.name,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                      imageVector = Icons.Outlined.KeyboardArrowDown,
                      contentDescription = "Change source currency",
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                  Text(
                    text = fromInfo.symbol,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Text(
                    text = state.inputText,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (state.inputText.length > 10) 24.sp else 30.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("currency_input_amount"),
                  )
                }
              }
            }

            // TO Card
            LiquidGlassCard(
              shape = RoundedCornerShape(24.dp),
              contentPadding = 16.dp,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Equals",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = state.unitRateText,
                  fontFamily = OutfitFontFamily,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  onClick = { pickingFrom = false },
                  shape = RoundedCornerShape(16.dp),
                  color = MaterialTheme.colorScheme.surfaceVariant,
                  modifier = Modifier.testTag("currency_to_picker"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(text = toInfo.flag, fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                      Text(
                        text = toInfo.code,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                      )
                      Text(
                        text = toInfo.name,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                      imageVector = Icons.Outlined.KeyboardArrowDown,
                      contentDescription = "Change target currency",
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = toInfo.symbol,
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(
                      onClick = {
                        clipboardManager.setText(AnnotatedString(state.convertedText))
                        onCopied()
                      },
                      modifier = Modifier.size(28.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = "Copy converted amount",
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                  Text(
                    text = state.convertedText,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (state.convertedText.length > 10) 24.sp else 30.sp,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("currency_converted_amount"),
                  )
                }
              }
            }
          }

          // Floating Glass Swap Pill
          Surface(
            onClick = {
              swapTurns += 1f
              onSwap()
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
                .testTag("currency_swap_button"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Outlined.SwapVert,
                contentDescription = "Swap currencies",
                modifier = Modifier.size(22.dp),
              )
            }
          }
        }

        // Quick Compare Popular Currencies
        if (state.quickPreviews.isNotEmpty()) {
          Text(
            text = "Quick compare (tap to switch)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
          )
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            state.quickPreviews.forEach { item ->
              LiquidGlassCard(
                onClick = { onSelectPair(state.fromCode, item.code) },
                shape = RoundedCornerShape(16.dp),
                contentPadding = 10.dp,
              ) {
                Text(
                  text = "${item.flag} ${item.code}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = "${item.symbol}${item.convertedAmount}",
                  fontFamily = OutfitFontFamily,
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
        keyHeight = keyHeight,
      )
    }
  }

  pickingFrom?.let { isFrom ->
    CurrencyPickerSheet(
      title = if (isFrom) "Choose Source Currency" else "Choose Target Currency",
      selectedCode = if (isFrom) state.fromCode else state.toCode,
      onSelect = { selected ->
        if (isFrom) onSelectPair(selected.code, state.toCode)
        else onSelectPair(state.fromCode, selected.code)
        pickingFrom = null
      },
      onDismiss = { pickingFrom = null },
    )
  }
}
