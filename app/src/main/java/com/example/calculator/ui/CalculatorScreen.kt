package com.example.calculator.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.R
import com.example.calculator.CalculatorViewModel
import com.example.ui.theme.LocalCalculatorColors
import kotlinx.coroutines.launch

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalCalculatorColors.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    var containerHeightPx by remember { mutableFloatStateOf(1800f) }
    val drawerReveal = remember { Animatable(0f) }

    LaunchedEffect(uiState.isHistoryOpen) {
        val target = if (uiState.isHistoryOpen) 1f else 0f
        drawerReveal.animateTo(
            targetValue = target,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    val openDragThresholdPx = with(density) { 64.dp.toPx() }
    val maxPullDistancePx = (containerHeightPx * 0.72f).coerceAtLeast(300f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .onSizeChanged { size ->
                if (size.height > 0) {
                    containerHeightPx = size.height.toFloat()
                }
            }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isLandscapeCompactHeight = maxWidth > maxHeight && maxHeight < 520.dp

            if (isLandscapeCompactHeight) {
                Row(modifier = Modifier.fillMaxSize()) {
                    CalculatorDisplay(
                        uiState = uiState,
                        onOpenHistoryClick = { viewModel.openHistory() },
                        onVerticalDragStart = { },
                        onVerticalDrag = { delta ->
                            if (delta > 0f || drawerReveal.value > 0f) {
                                scope.launch {
                                    val next = (drawerReveal.value + delta / maxPullDistancePx).coerceIn(0f, 1f)
                                    drawerReveal.snapTo(next)
                                }
                            }
                        },
                        onVerticalDragEnd = { totalDelta ->
                            if (totalDelta > openDragThresholdPx || drawerReveal.value > 0.28f) {
                                viewModel.openHistory()
                            } else {
                                scope.launch {
                                    drawerReveal.animateTo(0f, spring())
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )

                    CalculatorKeypad(
                        viewModel = viewModel,
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxHeight()
                    )
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    // TOP HALF: Calculation Display (4 recent history lines above, expression middle, large result bottom)
                    CalculatorDisplay(
                        uiState = uiState,
                        onOpenHistoryClick = { viewModel.openHistory() },
                        onVerticalDragStart = { },
                        onVerticalDrag = { delta ->
                            if (delta > 0f || drawerReveal.value > 0f) {
                                scope.launch {
                                    val next = (drawerReveal.value + delta / maxPullDistancePx).coerceIn(0f, 1f)
                                    drawerReveal.snapTo(next)
                                }
                            }
                        },
                        onVerticalDragEnd = { totalDelta ->
                            if (totalDelta > openDragThresholdPx || drawerReveal.value > 0.25f) {
                                viewModel.openHistory()
                            } else {
                                scope.launch {
                                    drawerReveal.animateTo(0f, spring())
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )

                    // BOTTOM HALF: Basic Arithmetic Keypad
                    CalculatorKeypad(
                        viewModel = viewModel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }
            }
        }

        HistoryDrawerOverlay(
            isOpen = uiState.isHistoryOpen,
            revealProgress = drawerReveal.value,
            history = uiState.history,
            containerHeightPx = containerHeightPx,
            onClose = { viewModel.closeHistory() },
            onClearHistory = { viewModel.clearHistory() },
            onSelectEntry = { entry -> viewModel.useHistoryEntry(entry) },
            onSwipeUpDelta = { delta ->
                if (delta < 0f || drawerReveal.value < 1f) {
                    scope.launch {
                        val next = (drawerReveal.value + delta / maxPullDistancePx).coerceIn(0f, 1f)
                        drawerReveal.snapTo(next)
                    }
                }
            },
            onSwipeUpEnd = { totalDelta ->
                if (totalDelta < -openDragThresholdPx || drawerReveal.value < 0.72f) {
                    viewModel.closeHistory()
                } else {
                    scope.launch {
                        drawerReveal.animateTo(1f, spring())
                    }
                }
            }
        )
    }
}

@Composable
private fun CalculatorKeypad(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    val paddedModifier = modifier
        .drawBehind {
            val glowAlpha = if (colors.isDark) 0.12f else 0.22f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.divideKeyBackground.copy(alpha = glowAlpha),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.20f, size.height * 0.25f),
                    radius = size.maxDimension * 0.65f
                ),
                radius = size.maxDimension * 0.65f,
                center = Offset(size.width * 0.20f, size.height * 0.25f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.equalsKeyBackground.copy(alpha = glowAlpha),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.82f, size.height * 0.80f),
                    radius = size.maxDimension * 0.60f
                ),
                radius = size.maxDimension * 0.60f,
                center = Offset(size.width * 0.82f, size.height * 0.80f)
            )
        }
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(horizontal = 14.dp, vertical = 14.dp)

    if (BuildConfig.IS_HORIZONTAL_SYMBOLS) {
        CalHKeypad(viewModel = viewModel, modifier = paddedModifier)
    } else {
        CalVKeypad(viewModel = viewModel, modifier = paddedModifier)
    }
}

@Composable
private fun CalVKeypad(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val keySpacing = 10.dp

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(keySpacing)
    ) {
        // Row 1: Bold arithmetic operators (÷, ×, −, +) with unified dark-on-light color
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(keySpacing)
        ) {
            OperatorKey("÷", ArithmeticSymbol.DIVIDE, "key_divide", stringResource(R.string.key_divide_cd), { viewModel.onOperator('÷') }, Modifier.weight(1f).fillMaxHeight())
            OperatorKey("×", ArithmeticSymbol.MULTIPLY, "key_multiply", stringResource(R.string.key_multiply_cd), { viewModel.onOperator('×') }, Modifier.weight(1f).fillMaxHeight())
            OperatorKey("−", ArithmeticSymbol.SUBTRACT, "key_subtract", stringResource(R.string.key_subtract_cd), { viewModel.onOperator('−') }, Modifier.weight(1f).fillMaxHeight())
            OperatorKey("+", ArithmeticSymbol.ADD, "key_add", stringResource(R.string.key_add_cd), { viewModel.onOperator('+') }, Modifier.weight(1f).fillMaxHeight())
        }

        // Row 2: 7, 8, 9
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(keySpacing)
        ) {
            DigitKey("7", viewModel, Modifier.weight(1f).fillMaxHeight())
            DigitKey("8", viewModel, Modifier.weight(1f).fillMaxHeight())
            DigitKey("9", viewModel, Modifier.weight(1f).fillMaxHeight())
        }

        // Row 3: 4, 5, 6
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(keySpacing)
        ) {
            DigitKey("4", viewModel, Modifier.weight(1f).fillMaxHeight())
            DigitKey("5", viewModel, Modifier.weight(1f).fillMaxHeight())
            DigitKey("6", viewModel, Modifier.weight(1f).fillMaxHeight())
        }

        // Row 4: 1, 2, 3
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(keySpacing)
        ) {
            DigitKey("1", viewModel, Modifier.weight(1f).fillMaxHeight())
            DigitKey("2", viewModel, Modifier.weight(1f).fillMaxHeight())
            DigitKey("3", viewModel, Modifier.weight(1f).fillMaxHeight())
        }

        // Row 5: Decimal (.), 0, Cut (⌫), Light Green Equal (=)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(keySpacing)
        ) {
            DecimalKey(viewModel, Modifier.weight(1f).fillMaxHeight())
            DigitKey("0", viewModel, Modifier.weight(1f).fillMaxHeight())
            CutKey(viewModel, Modifier.weight(1f).fillMaxHeight())
            EqualsKey(viewModel, Modifier.weight(1f).fillMaxHeight())
        }
    }
}

@Composable
private fun CalHKeypad(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val keySpacing = 10.dp

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(keySpacing)
    ) {
        // Left side: 4 rows of numbers + decimal + cut
        Column(
            modifier = Modifier
                .weight(3f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(keySpacing)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(keySpacing)
            ) {
                DigitKey("7", viewModel, Modifier.weight(1f).fillMaxHeight())
                DigitKey("8", viewModel, Modifier.weight(1f).fillMaxHeight())
                DigitKey("9", viewModel, Modifier.weight(1f).fillMaxHeight())
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(keySpacing)
            ) {
                DigitKey("4", viewModel, Modifier.weight(1f).fillMaxHeight())
                DigitKey("5", viewModel, Modifier.weight(1f).fillMaxHeight())
                DigitKey("6", viewModel, Modifier.weight(1f).fillMaxHeight())
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(keySpacing)
            ) {
                DigitKey("1", viewModel, Modifier.weight(1f).fillMaxHeight())
                DigitKey("2", viewModel, Modifier.weight(1f).fillMaxHeight())
                DigitKey("3", viewModel, Modifier.weight(1f).fillMaxHeight())
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(keySpacing)
            ) {
                DecimalKey(viewModel, Modifier.weight(1f).fillMaxHeight())
                DigitKey("0", viewModel, Modifier.weight(1f).fillMaxHeight())
                CutKey(viewModel, Modifier.weight(1f).fillMaxHeight())
            }
        }

        // Right side: ÷, ×, −, +, = stacked in right column
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(keySpacing)
        ) {
            OperatorKey("÷", ArithmeticSymbol.DIVIDE, "key_divide", stringResource(R.string.key_divide_cd), { viewModel.onOperator('÷') }, Modifier.fillMaxWidth().weight(1f))
            OperatorKey("×", ArithmeticSymbol.MULTIPLY, "key_multiply", stringResource(R.string.key_multiply_cd), { viewModel.onOperator('×') }, Modifier.fillMaxWidth().weight(1f))
            OperatorKey("−", ArithmeticSymbol.SUBTRACT, "key_subtract", stringResource(R.string.key_subtract_cd), { viewModel.onOperator('−') }, Modifier.fillMaxWidth().weight(1f))
            OperatorKey("+", ArithmeticSymbol.ADD, "key_add", stringResource(R.string.key_add_cd), { viewModel.onOperator('+') }, Modifier.fillMaxWidth().weight(1f))
            EqualsKey(viewModel, Modifier.fillMaxWidth().weight(1f))
        }
    }
}

@Composable
private fun DecimalKey(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    CalculatorKeyButton(
        label = ".",
        backgroundColor = colors.numberKeyBackground,
        contentColor = colors.numberKeyContent,
        testTag = "key_decimal",
        contentDescriptionText = stringResource(R.string.key_decimal_cd),
        fontSize = 34.sp,
        fontWeight = FontWeight.Bold,
        onClick = { viewModel.onDecimal() },
        modifier = modifier
    )
}

@Composable
private fun CutKey(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    CalculatorKeyButton(
        label = "",
        iconPainter = painterResource(R.drawable.ic_backspace),
        iconSize = 34.dp,
        backgroundColor = colors.utilityKeyBackground,
        contentColor = colors.utilityKeyContent,
        testTag = "key_backspace",
        contentDescriptionText = stringResource(R.string.key_backspace_cd),
        onClick = { viewModel.onBackspace() },
        onLongClick = { viewModel.onClear() },
        modifier = modifier
    )
}

@Composable
private fun EqualsKey(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    CalculatorKeyButton(
        label = "=",
        symbol = ArithmeticSymbol.EQUALS,
        backgroundColor = colors.equalsKeyBackground,
        contentColor = colors.equalsKeyContent,
        testTag = "key_equals",
        contentDescriptionText = stringResource(R.string.key_equals_cd),
        onClick = { viewModel.onEquals() },
        modifier = modifier
    )
}

@Composable
private fun OperatorKey(
    label: String,
    symbol: ArithmeticSymbol,
    testTag: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    val (backgroundColor, contentColor) = when (symbol) {
        ArithmeticSymbol.DIVIDE -> colors.divideKeyBackground to colors.divideKeyContent
        ArithmeticSymbol.MULTIPLY -> colors.multiplyKeyBackground to colors.multiplyKeyContent
        ArithmeticSymbol.SUBTRACT -> colors.subtractKeyBackground to colors.subtractKeyContent
        ArithmeticSymbol.ADD -> colors.addKeyBackground to colors.addKeyContent
        ArithmeticSymbol.EQUALS -> colors.equalsKeyBackground to colors.equalsKeyContent
    }
    CalculatorKeyButton(
        label = label,
        symbol = symbol,
        backgroundColor = backgroundColor,
        contentColor = contentColor,
        testTag = testTag,
        contentDescriptionText = contentDescription,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
private fun DigitKey(
    digit: String,
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    CalculatorKeyButton(
        label = digit,
        backgroundColor = colors.numberKeyBackground,
        contentColor = colors.numberKeyContent,
        testTag = "key_$digit",
        contentDescriptionText = digit,
        fontSize = 34.sp,
        fontWeight = FontWeight.Bold,
        onClick = { viewModel.onDigit(digit.first()) },
        modifier = modifier
    )
}
