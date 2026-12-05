package com.example.calculator.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.calculator.CalculatorUiState
import com.example.ui.theme.LocalCalculatorColors
import com.example.ui.theme.LocalCalculatorTypography

@Composable
fun CalculatorDisplay(
    uiState: CalculatorUiState,
    onOpenHistoryClick: () -> Unit,
    onVerticalDragStart: () -> Unit,
    onVerticalDrag: (Float) -> Unit,
    onVerticalDragEnd: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalculatorColors.current
    val typography = LocalCalculatorTypography.current
    val expressionScrollState = rememberScrollState()
    var expressionLineCount by remember { mutableIntStateOf(1) }

    LaunchedEffect(uiState.formattedExpression) {
        expressionScrollState.animateScrollTo(expressionScrollState.maxValue)
    }

    val expressionAlpha by animateFloatAsState(
        targetValue = if (uiState.hasEvaluated) 0.62f else 1f,
        animationSpec = spring(),
        label = "expr_alpha"
    )

    // Keep typed expression size constant and bold; never decrease text size.
    val expressionFontSize = 38.sp

    val showHomeHistory = expressionLineCount <= 5
    val latestHistory = uiState.latestHistoryEntry

    val renderedResult = remember(uiState.resultText, uiState.hasEvaluated, uiState.isError) {
        if (!uiState.isError && uiState.hasEvaluated && uiState.resultText.isNotEmpty()) {
            "= ${uiState.resultText}"
        } else {
            uiState.resultText
        }
    }

    val resultFontSize = remember(renderedResult.length) {
        when {
            renderedResult.length <= 9 -> 54.sp
            renderedResult.length <= 13 -> 44.sp
            renderedResult.length <= 18 -> 36.sp
            else -> 30.sp
        }
    }

    val displayShape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)

    Box(
        modifier = modifier
            .clip(displayShape)
            .background(colors.displaySurfaceBottom)
            .pointerInput(Unit) {
                var totalDelta = 0f
                detectVerticalDragGestures(
                    onDragStart = {
                        totalDelta = 0f
                        onVerticalDragStart()
                    },
                    onVerticalDrag = { _, dragAmount ->
                        totalDelta += dragAmount
                        onVerticalDrag(dragAmount)
                    },
                    onDragEnd = {
                        onVerticalDragEnd(totalDelta)
                    },
                    onDragCancel = {
                        onVerticalDragEnd(0f)
                    }
                )
            }
    ) {
        Column(
            modifier = Modifier
                .drawBehind {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(colors.displaySurfaceTop, colors.displaySurfaceBottom)
                        )
                    )
                }
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // TOP: Swipe-down affordance + 1-row home history (never cuts '= answer')
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onOpenHistoryClick
                        )
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .testTag("history_pull_handle"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(36.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(colors.historySubtitle.copy(alpha = 0.35f))
                    )
                }

                if (showHomeHistory) {
                    Spacer(modifier = Modifier.height(4.dp))

                    if (latestHistory == null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_chevron_down),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(colors.historySubtitle.copy(alpha = 0.7f)),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            BasicText(
                                text = stringResource(R.string.history_open_hint),
                                style = typography.bodyMedium.copy(
                                    color = colors.historySubtitle.copy(alpha = 0.7f),
                                    fontSize = 24.sp,
                                    lineHeight = 28.sp,
                                    textAlign = TextAlign.End
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .testTag("last_history_subtitle")
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("recent_history_list"),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BasicText(
                                text = latestHistory.expression,
                                style = typography.bodyMedium.copy(
                                    color = colors.historySubtitle.copy(alpha = 0.85f),
                                    fontSize = 26.sp,
                                    lineHeight = 30.sp,
                                    textAlign = TextAlign.End
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .testTag("recent_history_expression")
                            )
                            BasicText(
                                text = " = ${latestHistory.result}",
                                style = typography.bodyMedium.copy(
                                    color = colors.historySubtitle,
                                    fontSize = 26.sp,
                                    lineHeight = 30.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.testTag("recent_history_result")
                            )
                        }
                    }
                }
            }

            // MIDDLE: Multi-row bold typed numbers / arithmetic expression at fixed 38sp
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(
                        state = expressionScrollState,
                        enabled = expressionScrollState.maxValue > 0
                    ),
                contentAlignment = BiasAlignment(horizontalBias = 1f, verticalBias = 0.80f)
            ) {
                BasicText(
                    text = uiState.formattedExpression,
                    style = typography.displayMedium.copy(
                        color = colors.expressionText,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = expressionFontSize,
                        lineHeight = 44.sp,
                        textAlign = TextAlign.End
                    ),
                    softWrap = true,
                    maxLines = Int.MAX_VALUE,
                    onTextLayout = { layoutResult ->
                        if (expressionLineCount != layoutResult.lineCount) {
                            expressionLineCount = layoutResult.lineCount
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(expressionAlpha)
                        .testTag("expression_display")
                )
            }

            // BOTTOM: Calculated result in large font
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                contentAlignment = Alignment.BottomEnd
            ) {
                val displayResult = when {
                    uiState.isDivideByZero -> stringResource(R.string.error_divide_by_zero)
                    uiState.isError -> stringResource(R.string.error_invalid_expression)
                    else -> renderedResult
                }

                AnimatedContent(
                    targetState = displayResult,
                    transitionSpec = {
                        (fadeIn() + slideInVertically { it / 4 }) togetherWith fadeOut()
                    },
                    label = "result_anim"
                ) { target ->
                    if (uiState.isError) {
                        BasicText(
                            text = target,
                            style = typography.headlineMedium.copy(
                                color = colors.errorText,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.End
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("result_display")
                        )
                    } else {
                        BasicText(
                            text = target,
                            style = typography.displayLarge.copy(
                                color = colors.resultText,
                                fontSize = resultFontSize,
                                lineHeight = resultFontSize * 1.1f,
                                textAlign = TextAlign.End
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("result_display")
                        )
                    }
                }
            }
        }
    }
}
