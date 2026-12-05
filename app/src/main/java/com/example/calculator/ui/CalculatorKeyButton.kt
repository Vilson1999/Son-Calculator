package com.example.calculator.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalCalculatorColors
import com.example.ui.theme.LocalCalculatorTypography
import kotlinx.coroutines.launch

enum class ArithmeticSymbol {
    DIVIDE,
    MULTIPLY,
    SUBTRACT,
    ADD,
    EQUALS
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CalculatorKeyButton(
    label: String,
    backgroundColor: Color,
    contentColor: Color,
    testTag: String,
    contentDescriptionText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    iconPainter: Painter? = null,
    iconSize: Dp = 34.dp,
    symbol: ArithmeticSymbol? = null,
    fontSize: TextUnit = 34.sp,
    fontWeight: FontWeight = FontWeight.Bold
) {
    val colors = LocalCalculatorColors.current
    val typography = LocalCalculatorTypography.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val bounceScale = remember { Animatable(1f) }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            bounceScale.animateTo(
                targetValue = 0.88f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessHigh
                )
            )
        } else {
            bounceScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    val cornerRadius by animateDpAsState(
        targetValue = if (isPressed) 16.dp else 26.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "key_corner"
    )

    val shape = RoundedCornerShape(cornerRadius)
    val isDark = colors.isDark
    val baseGlassBrush = remember(backgroundColor, isDark, isPressed) {
        val topAlpha = if (isDark) (if (isPressed) 0.90f else 0.82f) else (if (isPressed) 0.92f else 0.86f)
        val bottomAlpha = if (isDark) (if (isPressed) 0.74f else 0.66f) else (if (isPressed) 0.78f else 0.70f)
        Brush.verticalGradient(
            colors = listOf(
                backgroundColor.copy(alpha = topAlpha),
                backgroundColor.copy(alpha = bottomAlpha)
            )
        )
    }
    val glassBorderBrush = remember(isDark, isPressed) {
        val topBorderAlpha = if (isDark) (if (isPressed) 0.52f else 0.40f) else (if (isPressed) 0.95f else 0.85f)
        val bottomBorderAlpha = if (isDark) 0.10f else 0.28f
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = topBorderAlpha),
                Color.White.copy(alpha = bottomBorderAlpha)
            )
        )
    }

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .testTag(testTag)
            .semantics { contentDescription = contentDescriptionText }
            .graphicsLayer {
                val s = bounceScale.value
                scaleX = s
                scaleY = s
            }
            .shadow(
                elevation = if (isPressed) 1.dp else 5.dp,
                shape = shape,
                ambientColor = backgroundColor.copy(alpha = 0.35f),
                spotColor = Color.Black.copy(alpha = if (isDark) 0.45f else 0.16f)
            )
            .clip(shape)
            .background(brush = baseGlassBrush)
            .drawBehind {
                // Top frosted glass specular sheen
                val sheenTopAlpha = if (isDark) (if (isPressed) 0.22f else 0.14f) else (if (isPressed) 0.48f else 0.34f)
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = sheenTopAlpha),
                            Color.White.copy(alpha = 0.02f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.56f
                    ),
                    size = Size(size.width, size.height * 0.56f)
                )
                // Diagonal glass highlight
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isDark) 0.10f else 0.24f),
                            Color.Transparent
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width * 0.75f, size.height * 0.75f)
                    )
                )
            }
            .border(
                width = 1.2.dp,
                brush = glassBorderBrush,
                shape = shape
            )
            .combinedClickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Button,
                onLongClick = onLongClick?.let { longAction ->
                    {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        longAction()
                    }
                },
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    scope.launch {
                        if (bounceScale.value > 0.94f) {
                            bounceScale.snapTo(0.88f)
                            bounceScale.animateTo(
                                targetValue = 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                        }
                    }
                    onClick()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        when {
            symbol != null -> {
                BoldArithmeticSymbol(
                    symbol = symbol,
                    color = contentColor,
                    modifier = Modifier.size(32.dp)
                )
            }
            iconPainter != null -> {
                Image(
                    painter = iconPainter,
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(contentColor),
                    modifier = Modifier.size(iconSize)
                )
            }
            else -> {
                BasicText(
                    text = label,
                    style = typography.headlineMedium.copy(
                        color = contentColor,
                        fontFamily = FontFamily.SansSerif,
                        fontSize = fontSize,
                        fontWeight = fontWeight,
                        lineHeight = fontSize
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun BoldArithmeticSymbol(
    symbol: ArithmeticSymbol,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val stroke = 4.4.dp.toPx()

        when (symbol) {
            ArithmeticSymbol.ADD -> {
                val half = w * 0.36f
                drawLine(
                    color = color,
                    start = Offset(cx - half, cy),
                    end = Offset(cx + half, cy),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = color,
                    start = Offset(cx, cy - half),
                    end = Offset(cx, cy + half),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }
            ArithmeticSymbol.SUBTRACT -> {
                val half = w * 0.36f
                drawLine(
                    color = color,
                    start = Offset(cx - half, cy),
                    end = Offset(cx + half, cy),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }
            ArithmeticSymbol.MULTIPLY -> {
                val half = w * 0.28f
                drawLine(
                    color = color,
                    start = Offset(cx - half, cy - half),
                    end = Offset(cx + half, cy + half),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = color,
                    start = Offset(cx + half, cy - half),
                    end = Offset(cx - half, cy + half),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }
            ArithmeticSymbol.DIVIDE -> {
                val half = w * 0.36f
                val dotOffset = h * 0.27f
                val dotRadius = 3.0.dp.toPx()
                drawLine(
                    color = color,
                    start = Offset(cx - half, cy),
                    end = Offset(cx + half, cy),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = color,
                    radius = dotRadius,
                    center = Offset(cx, cy - dotOffset)
                )
                drawCircle(
                    color = color,
                    radius = dotRadius,
                    center = Offset(cx, cy + dotOffset)
                )
            }
            ArithmeticSymbol.EQUALS -> {
                val half = w * 0.36f
                val gap = h * 0.16f
                drawLine(
                    color = color,
                    start = Offset(cx - half, cy - gap),
                    end = Offset(cx + half, cy - gap),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = color,
                    start = Offset(cx - half, cy + gap),
                    end = Offset(cx + half, cy + gap),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
