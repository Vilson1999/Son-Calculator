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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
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

fun Modifier.waterDropSurface(
    baseColor: Color,
    shape: Shape,
    isDark: Boolean,
    isPressed: Boolean = false,
    shadowElevation: Dp = 7.dp,
    cornerRadius: Dp? = null
): Modifier = this
    .shadow(
        elevation = if (isPressed) 2.dp else shadowElevation,
        shape = shape,
        ambientColor = baseColor.copy(alpha = 0.35f),
        spotColor = Color.Black.copy(alpha = if (isDark) 0.60f else 0.24f)
    )
    .clip(shape)
    .background(baseColor)
    .drawBehind {
        val w = size.width
        val h = size.height
        val minDim = minOf(w, h)
        val radiusPx = (cornerRadius?.toPx() ?: (minDim * 0.5f)).coerceAtMost(minDim * 0.5f)

        // 1. Convex 3D dome shading: sunlit top-left curving down to deeper liquid rim
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (isDark) 0.16f else 0.42f),
                    Color.Transparent,
                    Color.Black.copy(alpha = if (isDark) 0.28f else 0.11f)
                ),
                center = Offset(w * 0.28f, h * 0.22f),
                radius = maxOf(w, h) * 0.98f
            )
        )

        // 2. Bottom refracted caustic glow (light focusing through the lower curve of the droplet)
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (isDark) (if (isPressed) 0.20f else 0.14f) else (if (isPressed) 0.44f else 0.34f)),
                    Color.Transparent
                ),
                center = Offset(w * 0.62f, h * 0.94f),
                radius = minDim * 0.72f
            )
        )

        // 3. Soft liquid meniscus rim along outer contour
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (isDark) 0.24f else 0.65f),
                    Color.Black.copy(alpha = if (isDark) 0.26f else 0.10f)
                )
            ),
            cornerRadius = CornerRadius(radiusPx, radiusPx),
            style = Stroke(width = 1.6.dp.toPx())
        )

        // 4. Signature top-left water-drop specular catchlight oval + tiny sparkle dot
        val spotW = (minDim * 0.25f).coerceIn(10.dp.toPx(), 20.dp.toPx())
        val spotH = (minDim * 0.105f).coerceIn(4.5.dp.toPx(), 8.5.dp.toPx())
        val spotCenter = Offset(x = w * 0.22f, y = h * 0.17f)
        val highlightAlpha = if (isDark) (if (isPressed) 0.56f else 0.44f) else (if (isPressed) 0.92f else 0.84f)

        rotate(degrees = -26f, pivot = spotCenter) {
            drawOval(
                color = Color.White.copy(alpha = highlightAlpha),
                topLeft = Offset(spotCenter.x - spotW / 2f, spotCenter.y - spotH / 2f),
                size = Size(spotW, spotH)
            )
        }

        val dotRadius = (minDim * 0.030f).coerceIn(1.8.dp.toPx(), 3.2.dp.toPx())
        drawCircle(
            color = Color.White.copy(alpha = highlightAlpha * 0.88f),
            radius = dotRadius,
            center = Offset(
                x = spotCenter.x + spotW * 0.66f,
                y = spotCenter.y - spotH * 0.40f
            )
        )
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
                targetValue = 0.89f,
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
        targetValue = if (isPressed) 20.dp else 30.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "waterdrop_corner"
    )

    val shape = RoundedCornerShape(cornerRadius)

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
            .waterDropSurface(
                baseColor = backgroundColor,
                shape = shape,
                isDark = colors.isDark,
                isPressed = isPressed,
                cornerRadius = cornerRadius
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
                            bounceScale.snapTo(0.89f)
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
