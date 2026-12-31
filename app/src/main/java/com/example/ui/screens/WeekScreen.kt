package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DaySummary
import com.example.ui.CampusFitUiState
import com.example.ui.components.ActivityEntryRow
import com.example.ui.theme.DeepForest
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeOnLightText
import com.example.ui.theme.OutlineSage
import com.example.ui.theme.RingTrack
import com.example.ui.theme.SoftLimeSurface
import com.example.ui.theme.SoftSageSurface
import com.example.ui.theme.WaterTeal
import com.example.ui.theme.WaterTint

@Composable
fun WeekScreen(
    uiState: CampusFitUiState,
    onSelectDay: (String) -> Unit,
    onOpenClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val firstDay = uiState.weekDays.firstOrNull()?.day
    val lastDay = uiState.weekDays.lastOrNull()?.day
    val rangeLabel = if (firstDay != null && lastDay != null) {
        "${firstDay.formatShortDayMonth()} – ${lastDay.formatShortDayMonth()}"
    } else {
        ""
    }
    val selectedSummary = uiState.selectedWeekDaySummary
    val maxDayMinutes = uiState.weekDays.maxOfOrNull { it.activeMinutes }?.coerceAtLeast(1) ?: 1

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .testTag("week_screen_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.week_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = LimeOnLightText
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = rangeLabel,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.testTag("week_date_range_text")
                        )
                    }
                    IconButton(
                        onClick = onOpenClearAll,
                        enabled = uiState.totalStoredRecords > 0,
                        modifier = Modifier.testTag("week_clear_all_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteSweep,
                            contentDescription = stringResource(R.string.clear_all_content_description),
                            tint = if (uiState.totalStoredRecords > 0) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                OutlineSage
                            },
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Weekly total card
            item(key = "weekly_total_card") {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, OutlineSage),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = stringResource(R.string.week_total_title),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = uiState.weeklyActiveMinutes.toString(),
                                    style = MaterialTheme.typography.displayMedium,
                                    color = DeepForest,
                                    modifier = Modifier.testTag("weekly_total_minutes_text")
                                )
                                Text(
                                    text = stringResource(R.string.active_minutes_unit),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(SoftLimeSurface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.BarChart,
                                contentDescription = null,
                                tint = DeepForest,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            // 7-day bar chart card
            item(key = "bars_card") {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, OutlineSage),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.week_daily_bars_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            uiState.weekDays.forEach { daySummary ->
                                val isSelected = daySummary.day.key == uiState.selectedWeekDayKey
                                WeekDayBarColumn(
                                    summary = daySummary,
                                    maxMinutes = maxDayMinutes,
                                    isSelected = isSelected,
                                    onClick = { onSelectDay(daySummary.day.key) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        if (uiState.isWeekEmpty) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = SoftSageSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp)
                                    .testTag("week_empty_banner")
                            ) {
                                Text(
                                    text = stringResource(R.string.week_empty_banner),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Selected day detail
            if (selectedSummary != null) {
                item(key = "selected_day_header") {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, OutlineSage),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("selected_day_detail_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = selectedSummary.day.formatLongDate(),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.testTag("selected_day_title")
                                    )
                                    if (selectedSummary.isToday) {
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = SoftLimeSurface
                                        ) {
                                            Text(
                                                text = stringResource(R.string.selected_day_today_tag),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = LimeOnLightText,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = SoftSageSurface,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = stringResource(R.string.activity_type_label),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = stringResource(
                                                R.string.minutes_value_format,
                                                selectedSummary.activeMinutes
                                            ),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = DeepForest,
                                            modifier = Modifier.testTag("selected_day_minutes_text")
                                        )
                                    }
                                }

                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = WaterTint,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.WaterDrop,
                                            contentDescription = null,
                                            tint = WaterTeal,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column {
                                            Text(
                                                text = stringResource(R.string.selected_day_water_label),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = stringResource(
                                                    R.string.water_ml_format,
                                                    selectedSummary.waterMl
                                                ),
                                                style = MaterialTheme.typography.titleLarge,
                                                color = WaterTeal,
                                                modifier = Modifier.testTag("selected_day_water_text")
                                            )
                                        }
                                    }
                                }
                            }

                            if (selectedSummary.entries.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.selected_day_empty),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .testTag("selected_day_empty_text")
                                )
                            }
                        }
                    }
                }

                items(items = selectedSummary.entries, key = { it.id }) { entry ->
                    ActivityEntryRow(entry = entry)
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun WeekDayBarColumn(
    summary: DaySummary,
    maxMinutes: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val barAreaHeight = 112.dp
    val heightFraction = if (summary.activeMinutes > 0) {
        (summary.activeMinutes.toFloat() / maxMinutes.toFloat()).coerceIn(0.10f, 1f)
    } else {
        0f
    }
    val selectedSuffix = if (isSelected) stringResource(R.string.week_bar_selected_suffix) else ""
    val a11yLabel = stringResource(
        R.string.week_bar_content_description,
        summary.day.formatLongDate(),
        summary.activeMinutes,
        selectedSuffix
    )

    val barColor = when {
        summary.activeMinutes == 0 -> RingTrack
        isSelected -> LimeAccent
        else -> DeepForest
    }

    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) SoftLimeSurface else MaterialTheme.colorScheme.surface)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                role = Role.Tab,
                onClick = onClick
            )
            .semantics(mergeDescendants = true) {
                contentDescription = a11yLabel
                selected = isSelected
            }
            .padding(vertical = 8.dp, horizontal = 2.dp)
            .testTag("week_bar_${summary.day.key}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Explicit minute label (shows 0 for missing days)
        Text(
            text = summary.activeMinutes.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = if (summary.activeMinutes > 0) DeepForest else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )

        // Bar track
        Box(
            modifier = Modifier
                .width(22.dp)
                .height(barAreaHeight)
                .clip(RoundedCornerShape(8.dp))
                .background(RingTrack),
            contentAlignment = Alignment.BottomCenter
        ) {
            if (heightFraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(barAreaHeight * heightFraction)
                        .clip(RoundedCornerShape(8.dp))
                        .background(barColor)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = summary.day.formatShortWeekday().take(3),
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) DeepForest else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = summary.day.formatDayNumber(),
                style = MaterialTheme.typography.labelMedium,
                color = if (isSelected) DeepForest else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
