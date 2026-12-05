package com.example.calculator.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.calculator.HistoryEntry
import com.example.ui.theme.LocalCalculatorColors
import com.example.ui.theme.LocalCalculatorTypography

@Composable
fun HistoryDrawerOverlay(
    isOpen: Boolean,
    revealProgress: Float,
    history: List<HistoryEntry>,
    containerHeightPx: Float,
    onClose: () -> Unit,
    onClearHistory: () -> Unit,
    onSelectEntry: (HistoryEntry) -> Unit,
    onSwipeUpDelta: (Float) -> Unit,
    onSwipeUpEnd: (Float) -> Unit
) {
    if (revealProgress <= 0.005f && !isOpen) return

    val colors = LocalCalculatorColors.current
    val typography = LocalCalculatorTypography.current

    BackHandler(enabled = isOpen) {
        onClose()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Dimmed backdrop behind the pull-down history sheet
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.36f * revealProgress.coerceIn(0f, 1f)))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = isOpen,
                    onClick = onClose
                )
        )

        val panelHeightFraction = 0.86f
        val maxOffset = (containerHeightPx * panelHeightFraction).coerceAtLeast(1f)
        val translationY = -(1f - revealProgress.coerceIn(0f, 1f)) * maxOffset
        val sheetShape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxSize(panelHeightFraction)
                .graphicsLayer {
                    this.translationY = translationY
                }
                .shadow(elevation = 12.dp, shape = sheetShape)
                .clip(sheetShape)
                .background(colors.historySheetSurface)
                .testTag("history_drawer")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.operatorKeyBackground)
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_history),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(colors.operatorKeyContent),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        BasicText(
                            text = stringResource(R.string.history_title),
                            style = typography.titleLarge.copy(color = colors.resultText)
                        )
                    }

                    if (history.isNotEmpty()) {
                        val clearShape = RoundedCornerShape(16.dp)
                        val clearGlassBrush = Brush.verticalGradient(
                            colors = listOf(
                                colors.utilityKeyBackground.copy(alpha = 0.88f),
                                colors.utilityKeyBackground.copy(alpha = 0.72f)
                            )
                        )
                        val clearBorderBrush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (colors.isDark) 0.36f else 0.80f),
                                Color.White.copy(alpha = if (colors.isDark) 0.10f else 0.24f)
                            )
                        )
                        Row(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .shadow(elevation = 3.dp, shape = clearShape)
                                .clip(clearShape)
                                .background(brush = clearGlassBrush)
                                .border(width = 1.dp, brush = clearBorderBrush, shape = clearShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = LocalIndication.current,
                                    role = Role.Button,
                                    onClick = onClearHistory
                                )
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .testTag("clear_history_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_delete_outline),
                                contentDescription = stringResource(R.string.history_clear_cd),
                                colorFilter = ColorFilter.tint(colors.utilityKeyContent),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            BasicText(
                                text = stringResource(R.string.history_clear),
                                style = typography.labelLarge.copy(color = colors.utilityKeyContent)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(colors.dividerSubtle.copy(alpha = 0.7f))
                )

                // History list or empty state
                if (history.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(colors.operatorKeyBackground.copy(alpha = 0.65f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_history),
                                    contentDescription = null,
                                    colorFilter = ColorFilter.tint(colors.operatorKeyContent),
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            BasicText(
                                text = stringResource(R.string.history_empty_title),
                                style = typography.titleMedium.copy(
                                    color = colors.resultText,
                                    textAlign = TextAlign.Center
                                )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            BasicText(
                                text = stringResource(R.string.history_empty_subtitle),
                                style = typography.bodyMedium.copy(
                                    color = colors.historySubtitle,
                                    textAlign = TextAlign.Center
                                )
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(
                            items = history,
                            key = { _, item -> item.id }
                        ) { index, entry ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(colors.historyItemSurface)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = LocalIndication.current,
                                        role = Role.Button,
                                        onClick = { onSelectEntry(entry) }
                                    )
                                    .testTag("history_item_$index")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 14.dp),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    BasicText(
                                        text = entry.expression,
                                        style = typography.bodyLarge.copy(
                                            color = colors.historySubtitle,
                                            textAlign = TextAlign.End
                                        ),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    BasicText(
                                        text = "= ${entry.result}",
                                        style = typography.headlineMedium.copy(
                                            color = colors.resultText,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.End
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom swipe-up handle + close button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            var totalDelta = 0f
                            detectVerticalDragGestures(
                                onDragStart = { totalDelta = 0f },
                                onVerticalDrag = { _, dragAmount ->
                                    totalDelta += dragAmount
                                    onSwipeUpDelta(dragAmount)
                                },
                                onDragEnd = { onSwipeUpEnd(totalDelta) },
                                onDragCancel = { onSwipeUpEnd(0f) }
                            )
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val closeBorderBrush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (colors.isDark) 0.30f else 0.78f),
                                Color.White.copy(alpha = if (colors.isDark) 0.08f else 0.22f)
                            )
                        )
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clip(CircleShape)
                                .background(colors.historyItemSurface.copy(alpha = 0.78f))
                                .border(width = 1.dp, brush = closeBorderBrush, shape = CircleShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = LocalIndication.current,
                                    role = Role.Button,
                                    onClick = onClose
                                )
                                .testTag("close_history_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_chevron_up),
                                contentDescription = stringResource(R.string.history_close_cd),
                                colorFilter = ColorFilter.tint(colors.historySubtitle),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(colors.historySubtitle.copy(alpha = 0.35f))
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }
    }
}
