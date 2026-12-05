package com.example.calculator.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.calculator.HistoryEntry
import com.example.ui.theme.LocalCalculatorColors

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

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxSize(panelHeightFraction)
                .graphicsLayer {
                    this.translationY = translationY
                }
                .testTag("history_drawer"),
            color = colors.historySheetSurface,
            shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
            tonalElevation = 6.dp,
            shadowElevation = 12.dp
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
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = colors.operatorKeyContent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.operatorKeyBackground)
                                .padding(8.dp)
                                .size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.history_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.resultText
                        )
                    }

                    if (history.isNotEmpty()) {
                        FilledTonalButton(
                            onClick = onClearHistory,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = colors.utilityKeyBackground,
                                contentColor = colors.utilityKeyContent
                            ),
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("clear_history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.history_clear_cd),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.history_clear),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                HorizontalDivider(color = colors.dividerSubtle.copy(alpha = 0.7f))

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
                            Surface(
                                color = colors.operatorKeyBackground.copy(alpha = 0.65f),
                                shape = CircleShape,
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = colors.operatorKeyContent,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = stringResource(R.string.history_empty_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.resultText,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.history_empty_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.historySubtitle,
                                textAlign = TextAlign.Center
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
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { onSelectEntry(entry) }
                                    .testTag("history_item_$index"),
                                color = colors.historyItemSurface,
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 14.dp),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text(
                                        text = entry.expression,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = colors.historySubtitle,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.End
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "= ${entry.result}",
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = colors.resultText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.End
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
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("close_history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowUp,
                                contentDescription = stringResource(R.string.history_close_cd),
                                tint = colors.historySubtitle
                            )
                        }
                        Surface(
                            color = colors.historySubtitle.copy(alpha = 0.35f),
                            shape = CircleShape,
                            modifier = Modifier
                                .width(40.dp)
                                .height(4.dp)
                        ) {}
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }
    }
}
