package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalCalcColors
import com.example.ui.viewmodel.CalcDestination

@Composable
fun LiquidGlassCard(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(26.dp),
  isHighlighted: Boolean = false,
  onClick: (() -> Unit)? = null,
  contentPadding: Dp = 16.dp,
  content: @Composable ColumnScope.() -> Unit,
) {
  val calcColors = LocalCalcColors.current
  val borderBrush =
    if (isHighlighted) {
      Brush.verticalGradient(
        colors =
          listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
          )
      )
    } else {
      Brush.verticalGradient(
        colors =
          listOf(
            calcColors.glassHighlight.copy(alpha = if (calcColors.isDark) 0.22f else 0.95f),
            calcColors.glassBorder.copy(alpha = if (calcColors.isDark) 0.08f else 0.45f),
          )
      )
    }

  val bgBrush =
    Brush.verticalGradient(
      colors =
        if (calcColors.isDark) {
          listOf(
            calcColors.glassSurface.copy(alpha = 0.88f),
            calcColors.glassSurface.copy(alpha = 0.72f),
          )
        } else {
          listOf(
            Color.White.copy(alpha = 0.92f),
            Color.White.copy(alpha = 0.76f),
          )
        }
    )

  val shadowElevation = if (calcColors.isDark) 8.dp else 10.dp
  val shadowColor =
    if (calcColors.isDark) Color.Black.copy(alpha = 0.35f)
    else Color(0xFF64748B).copy(alpha = 0.12f)

  val baseModifier =
    modifier
      .shadow(
        elevation = shadowElevation,
        shape = shape,
        ambientColor = shadowColor,
        spotColor = shadowColor,
      )
      .clip(shape)
      .background(bgBrush)
      .border(width = if (isHighlighted) 1.5.dp else 1.dp, brush = borderBrush, shape = shape)
      .then(
        if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
      )
      .padding(contentPadding)

  Column(modifier = baseModifier, content = content)
}

@Composable
fun LiquidGlassFloatingNavBar(
  destinations: List<CalcDestination>,
  selectedDestination: CalcDestination,
  iconProvider: (CalcDestination, Boolean) -> ImageVector,
  onSelect: (CalcDestination) -> Unit,
  modifier: Modifier = Modifier,
) {
  val calcColors = LocalCalcColors.current
  val pillShape = RoundedCornerShape(32.dp)

  val barBrush =
    Brush.verticalGradient(
      colors =
        if (calcColors.isDark) {
          listOf(Color(0xE6222838), Color(0xD9171B26))
        } else {
          listOf(Color(0xF5FFFFFF), Color(0xE6F4F7FC))
        }
    )

  val borderBrush =
    Brush.verticalGradient(
      colors =
        if (calcColors.isDark) {
          listOf(Color(0x40FFFFFF), Color(0x14FFFFFF))
        } else {
          listOf(Color(0xFFFFFFFF), Color(0xFFD6DFEE))
        }
    )

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(horizontal = 16.dp, vertical = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .shadow(
            elevation = if (calcColors.isDark) 14.dp else 16.dp,
            shape = pillShape,
            ambientColor = Color.Black.copy(alpha = if (calcColors.isDark) 0.45f else 0.14f),
            spotColor = Color.Black.copy(alpha = if (calcColors.isDark) 0.45f else 0.14f),
          )
          .clip(pillShape)
          .background(barBrush)
          .border(1.dp, borderBrush, pillShape)
          .padding(horizontal = 6.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      destinations.forEach { dest ->
        val selected = dest == selectedDestination
        val pillBg by
          animateColorAsState(
            targetValue =
              if (selected) {
                if (calcColors.isDark) MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
                else MaterialTheme.colorScheme.primary.copy(alpha = 0.13f)
              } else {
                Color.Transparent
              },
            animationSpec = spring(stiffness = 500f),
            label = "nav_pill_bg",
          )
        val contentColor by
          animateColorAsState(
            targetValue =
              if (selected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
            animationSpec = spring(stiffness = 500f),
            label = "nav_pill_fg",
          )

        Box(
          modifier =
            Modifier.weight(1f)
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(26.dp))
              .background(pillBg)
              .then(
                if (selected) {
                  Modifier.border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(26.dp),
                  )
                } else {
                  Modifier
                }
              )
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { onSelect(dest) },
              )
              .padding(vertical = 8.dp, horizontal = 4.dp)
              .testTag("nav_${dest.name.lowercase()}"),
          contentAlignment = Alignment.Center,
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = iconProvider(dest, selected),
              contentDescription = dest.label,
              tint = contentColor,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = dest.label,
              color = contentColor,
              fontSize = 11.sp,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

@Composable
fun GlassSegmentPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  testTag: String? = null,
) {
  val calcColors = LocalCalcColors.current
  val containerColor =
    if (selected) MaterialTheme.colorScheme.primary
    else if (calcColors.isDark) Color(0x9923293A)
    else Color(0xCCFFFFFF)
  val contentColor =
    if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
  val borderColor =
    if (selected) MaterialTheme.colorScheme.primary
    else if (calcColors.isDark) Color(0x26FFFFFF)
    else Color(0xFFD6DFEE)

  Surface(
    onClick = onClick,
    shape = CircleShape,
    color = containerColor,
    contentColor = contentColor,
    border = BorderStroke(1.dp, borderColor),
    shadowElevation = if (selected) 4.dp else 0.dp,
    modifier = modifier.then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      if (icon != null) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp))
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        maxLines = 1,
      )
    }
  }
}
