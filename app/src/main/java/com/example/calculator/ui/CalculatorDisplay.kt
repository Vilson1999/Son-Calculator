package com.example.calculator.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.calculator.CalculatorUiState
import com.example.ui.theme.LocalCalculatorColors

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
    val expressionScrollState = rememberScrollState()

    LaunchedEffect(uiState.formattedExpression) {
        expressionScrollState.animateScrollTo(expressionScrollState.maxValue)
    }

    val expressionAlpha by animateFloatAsState(
        targetValue = if (uiState.hasEvaluated) 0.62f else 1f,
        animationSpec = spring(),
        label = "expr_alpha"
    )

    val expressionFontSize = remember(uiState.formattedExpression.length) {
        when {
            uiState.formattedExpression.length <= 10 -> 38.sp
            uiState.formattedExpression.length <= 16 -> 32.sp
            uiState.formattedExpression.length <= 22 -> 26.sp
            else -> 22.sp
        }
    }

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

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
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
            },
        color = colors.displaySurfaceBottom,
        shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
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
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // TOP: Swipe-down affordance + up to 4 recent history lines (non-editable)
            Column(
                modifier = Modifier.fillMaxWidth(),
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
                    Surface(
                        color = colors.historySubtitle.copy(alpha = 0.35f),
                        shape = CircleShape,
                        modifier = Modifier
                            .width(36.dp)
                            .height(4.dp)
                    ) {}
                }

                Spacer(modifier = Modifier.height(4.dp))

                val recentLines = uiState.recentHistoryLines
                if (recentLines.isEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = colors.historySubtitle.copy(alpha = 0.7f),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.history_open_hint),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 24.sp,
                                lineHeight = 28.sp
                            ),
                            color = colors.historySubtitle.copy(alpha = 0.7f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .testTag("last_history_subtitle")
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("recent_history_list"),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        recentLines.forEachIndexed { index, line ->
                            val isMostRecent = index == recentLines.lastIndex
                            Text(
                                text = line,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 26.sp,
                                    lineHeight = 30.sp
                                ),
                                color = colors.historySubtitle.copy(
                                    alpha = if (isMostRecent) 0.95f else 0.72f
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.End,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("recent_history_line_$index")
                            )
                        }
                    }
                }
            }

            // MIDDLE: Typed numbers / arithmetic expression (positioned 50% closer to answer)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = BiasAlignment(horizontalBias = 1f, verticalBias = 0.55f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(expressionScrollState),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = uiState.formattedExpression,
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = expressionFontSize,
                            lineHeight = expressionFontSize * 1.15f
                        ),
                        color = colors.expressionText,
                        maxLines = 1,
                        softWrap = false,
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .alpha(expressionAlpha)
                            .testTag("expression_display")
                    )
                }
            }

            // BOTTOM: Calculated result in large font
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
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
                        Text(
                            text = target,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 26.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colors.errorText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                            modifier = Modifier.testTag("result_display")
                        )
                    } else {
                        Text(
                            text = target,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = resultFontSize,
                                lineHeight = resultFontSize * 1.1f
                            ),
                            color = colors.resultText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                            modifier = Modifier.testTag("result_display")
                        )
                    }
                }
            }
        }
    }
}
