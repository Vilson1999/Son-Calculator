package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class CalculatorColors(
    val screenBackground: Color,
    val displaySurfaceTop: Color,
    val displaySurfaceBottom: Color,
    val numberKeyBackground: Color,
    val numberKeyContent: Color,
    val operatorKeyBackground: Color,
    val operatorKeyContent: Color,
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
    screenBackground = LightScreenBackground,
    displaySurfaceTop = LightDisplaySurfaceTop,
    displaySurfaceBottom = LightDisplaySurfaceBottom,
    numberKeyBackground = FixedNumberKeyBackground,
    numberKeyContent = FixedNumberKeyContent,
    operatorKeyBackground = FixedOperatorKeyBackground,
    operatorKeyContent = FixedOperatorKeyContent,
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
    screenBackground = DarkScreenBackground,
    displaySurfaceTop = DarkDisplaySurfaceTop,
    displaySurfaceBottom = DarkDisplaySurfaceBottom,
    numberKeyBackground = FixedNumberKeyBackground,
    numberKeyContent = FixedNumberKeyContent,
    operatorKeyBackground = FixedOperatorKeyBackground,
    operatorKeyContent = FixedOperatorKeyContent,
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

private val LightM3ColorScheme = lightColorScheme(
    primary = FixedOperatorKeyContent,
    onPrimary = FixedOperatorKeyBackground,
    primaryContainer = FixedOperatorKeyBackground,
    onPrimaryContainer = FixedOperatorKeyContent,
    secondaryContainer = FixedEqualsKeyBackground,
    onSecondaryContainer = FixedEqualsKeyContent,
    background = LightScreenBackground,
    onBackground = LightResultText,
    surface = LightHistorySheetSurface,
    onSurface = LightResultText,
    surfaceVariant = LightDisplaySurfaceBottom,
    onSurfaceVariant = LightHistorySubtitle,
    error = LightErrorText
)

private val DarkM3ColorScheme = darkColorScheme(
    primary = FixedOperatorKeyBackground,
    onPrimary = FixedOperatorKeyContent,
    primaryContainer = FixedOperatorKeyBackground,
    onPrimaryContainer = FixedOperatorKeyContent,
    secondaryContainer = FixedEqualsKeyBackground,
    onSecondaryContainer = FixedEqualsKeyContent,
    background = DarkScreenBackground,
    onBackground = DarkResultText,
    surface = DarkHistorySheetSurface,
    onSurface = DarkResultText,
    surfaceVariant = DarkDisplaySurfaceTop,
    onSurfaceVariant = DarkHistorySubtitle,
    error = DarkErrorText
)

@Composable
fun CalculatorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val calcColors = if (darkTheme) DarkCalcColors else LightCalcColors
    val m3Colors = if (darkTheme) DarkM3ColorScheme else LightM3ColorScheme

    CompositionLocalProvider(LocalCalculatorColors provides calcColors) {
        MaterialTheme(
            colorScheme = m3Colors,
            typography = CalculatorTypography,
            content = content
        )
    }
}
