package com.example.ui.theme

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Immutable
data class CalculatorColors(
    val isDark: Boolean,
    val screenBackground: Color,
    val displaySurfaceTop: Color,
    val displaySurfaceBottom: Color,
    val numberKeyBackground: Color,
    val numberKeyContent: Color,
    val operatorKeyBackground: Color,
    val operatorKeyContent: Color,
    val divideKeyBackground: Color,
    val divideKeyContent: Color,
    val multiplyKeyBackground: Color,
    val multiplyKeyContent: Color,
    val subtractKeyBackground: Color,
    val subtractKeyContent: Color,
    val addKeyBackground: Color,
    val addKeyContent: Color,
    val equalsKeyBackground: Color,
    val equalsKeyContent: Color,
    val utilityKeyBackground: Color,
    val utilityKeyContent: Color,
    val historySubtitle: Color,
    val expressionText: Color,
    val resultText: Color,
    val historySheetSurface: Color,
    val historyItemSurface: Color,
    val errorText: Color,
    val dividerSubtle: Color
)

private val LightCalcColors = CalculatorColors(
    isDark = false,
    screenBackground = LightScreenBackground,
    displaySurfaceTop = LightDisplaySurfaceTop,
    displaySurfaceBottom = LightDisplaySurfaceBottom,
    numberKeyBackground = FixedNumberKeyBackground,
    numberKeyContent = FixedNumberKeyContent,
    operatorKeyBackground = FixedOperatorKeyBackground,
    operatorKeyContent = FixedOperatorKeyContent,
    divideKeyBackground = FixedDivideKeyBackground,
    divideKeyContent = FixedDivideKeyContent,
    multiplyKeyBackground = FixedMultiplyKeyBackground,
    multiplyKeyContent = FixedMultiplyKeyContent,
    subtractKeyBackground = FixedSubtractKeyBackground,
    subtractKeyContent = FixedSubtractKeyContent,
    addKeyBackground = FixedAddKeyBackground,
    addKeyContent = FixedAddKeyContent,
    equalsKeyBackground = FixedEqualsKeyBackground,
    equalsKeyContent = FixedEqualsKeyContent,
    utilityKeyBackground = FixedCutKeyBackground,
    utilityKeyContent = FixedCutKeyContent,
    historySubtitle = LightHistorySubtitle,
    expressionText = LightExpressionText,
    resultText = LightResultText,
    historySheetSurface = LightHistorySheetSurface,
    historyItemSurface = LightHistoryItemSurface,
    errorText = LightErrorText,
    dividerSubtle = LightDividerSubtle
)

private val DarkCalcColors = CalculatorColors(
    isDark = true,
    screenBackground = DarkScreenBackground,
    displaySurfaceTop = DarkDisplaySurfaceTop,
    displaySurfaceBottom = DarkDisplaySurfaceBottom,
    numberKeyBackground = DarkNumberKeyBackground,
    numberKeyContent = DarkNumberKeyContent,
    operatorKeyBackground = FixedOperatorKeyBackground,
    operatorKeyContent = FixedOperatorKeyContent,
    divideKeyBackground = FixedDivideKeyBackground,
    divideKeyContent = FixedDivideKeyContent,
    multiplyKeyBackground = FixedMultiplyKeyBackground,
    multiplyKeyContent = FixedMultiplyKeyContent,
    subtractKeyBackground = FixedSubtractKeyBackground,
    subtractKeyContent = FixedSubtractKeyContent,
    addKeyBackground = FixedAddKeyBackground,
    addKeyContent = FixedAddKeyContent,
    equalsKeyBackground = FixedEqualsKeyBackground,
    equalsKeyContent = FixedEqualsKeyContent,
    utilityKeyBackground = FixedCutKeyBackground,
    utilityKeyContent = FixedCutKeyContent,
    historySubtitle = DarkHistorySubtitle,
    expressionText = DarkExpressionText,
    resultText = DarkResultText,
    historySheetSurface = DarkHistorySheetSurface,
    historyItemSurface = DarkHistoryItemSurface,
    errorText = DarkErrorText,
    dividerSubtle = DarkDividerSubtle
)

val LocalCalculatorColors = staticCompositionLocalOf { LightCalcColors }

private object SubtlePressIndication : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode {
        return SubtlePressIndicationNode(interactionSource)
    }

    override fun hashCode(): Int = -1
    override fun equals(other: Any?): Boolean = other === this
}

private class SubtlePressIndicationNode(
    private val interactionSource: InteractionSource
) : Modifier.Node(), DrawModifierNode {
    private var isPressed = false

    override fun onAttach() {
        coroutineScope.launch {
            var pressCount = 0
            interactionSource.interactions.collectLatest { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> pressCount++
                    is PressInteraction.Release,
                    is PressInteraction.Cancel -> pressCount = (pressCount - 1).coerceAtLeast(0)
                }
                val pressed = pressCount > 0
                if (isPressed != pressed) {
                    isPressed = pressed
                    invalidateDraw()
                }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        if (isPressed) {
            drawRect(color = Color.Black.copy(alpha = 0.08f), size = size)
        }
    }
}

@Composable
fun CalculatorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val calcColors = if (darkTheme) DarkCalcColors else LightCalcColors

    CompositionLocalProvider(
        LocalCalculatorColors provides calcColors,
        LocalCalculatorTypography provides CalculatorTypography,
        LocalIndication provides SubtlePressIndication,
        content = content
    )
}
