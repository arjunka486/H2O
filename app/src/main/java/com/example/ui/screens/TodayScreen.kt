package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ActivityEntry
import com.example.ui.CampusFitUiState
import com.example.ui.components.ActivityEntryRow
import com.example.ui.components.ActivityProgressRing
import com.example.ui.theme.DeepForest
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeOnLightText
import com.example.ui.theme.OutlineSage
import com.example.ui.theme.SoftLimeSurface
import com.example.ui.theme.SoftSageSurface
import com.example.ui.theme.WaterTeal
import com.example.ui.theme.WaterTint

@Composable
fun TodayScreen(
    uiState: CampusFitUiState,
    onOpenLogActivity: () -> Unit,
    onOpenEditGoal: () -> Unit,
    onAddWater: () -> Unit,
    onUndoWater: () -> Unit,
    onDeleteEntry: (ActivityEntry) -> Unit,
    onOpenClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateText = uiState.today.formatLongDate()
    val goalReached = uiState.todayActiveMinutes >= uiState.dailyGoalMinutes
    val remainingMinutes = (uiState.dailyGoalMinutes - uiState.todayActiveMinutes).coerceAtLeast(0)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .testTag("today_screen_list"),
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
                            text = stringResource(R.string.today_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = LimeOnLightText
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = dateText,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.testTag("today_date_text")
                        )
                    }
                    IconButton(
                        onClick = onOpenClearAll,
                        enabled = uiState.totalStoredRecords > 0,
                        modifier = Modifier.testTag("clear_all_button")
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

            // Progress ring hero card
            item(key = "progress_card") {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, OutlineSage),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        val useHorizontal = maxWidth >= 340.dp
                        if (useHorizontal) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                ActivityProgressRing(
                                    activeMinutes = uiState.todayActiveMinutes,
                                    goalMinutes = uiState.dailyGoalMinutes,
                                    ringSize = 152.dp,
                                    strokeWidth = 14.dp
                                )
                                GoalSummaryColumn(
                                    goalMinutes = uiState.dailyGoalMinutes,
                                    goalReached = goalReached,
                                    remainingMinutes = remainingMinutes,
                                    onOpenEditGoal = onOpenEditGoal,
                                    horizontalAlignment = Alignment.Start,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                ActivityProgressRing(
                                    activeMinutes = uiState.todayActiveMinutes,
                                    goalMinutes = uiState.dailyGoalMinutes,
                                    ringSize = 160.dp,
                                    strokeWidth = 14.dp
                                )
                                GoalSummaryColumn(
                                    goalMinutes = uiState.dailyGoalMinutes,
                                    goalReached = goalReached,
                                    remainingMinutes = remainingMinutes,
                                    onOpenEditGoal = onOpenEditGoal,
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            // Primary Log Activity button
            item(key = "log_activity_cta") {
                Button(
                    onClick = onOpenLogActivity,
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimeAccent,
                        contentColor = DeepForest
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("log_activity_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.log_activity),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            // Hydration card
            item(key = "water_card") {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, OutlineSage),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("water_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(WaterTint),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.WaterDrop,
                                        contentDescription = null,
                                        tint = WaterTeal,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.water_section_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = when (uiState.todayDrinkCount) {
                                            0 -> stringResource(R.string.water_drinks_none)
                                            1 -> stringResource(R.string.water_drinks_count_one)
                                            else -> stringResource(R.string.water_drinks_count_other, uiState.todayDrinkCount)
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = stringResource(R.string.water_ml_format, uiState.todayWaterMl),
                                style = MaterialTheme.typography.headlineSmall,
                                color = WaterTeal,
                                modifier = Modifier.testTag("today_water_total_text")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onAddWater,
                                shape = MaterialTheme.shapes.small,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DeepForest,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .weight(1.4f)
                                    .heightIn(min = 48.dp)
                                    .testTag("add_water_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.water_add_250),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            OutlinedButton(
                                onClick = onUndoWater,
                                enabled = uiState.canUndoWaterToday,
                                shape = MaterialTheme.shapes.small,
                                border = BorderStroke(
                                    1.dp,
                                    if (uiState.canUndoWaterToday) OutlineSage else SoftSageSurface
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("undo_water_button")
                            ) {
                                Text(
                                    text = stringResource(R.string.water_undo),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (uiState.canUndoWaterToday) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        OutlineSage
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Today's entries header
            item(key = "entries_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.today_entries_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = when (uiState.todayEntries.size) {
                            1 -> stringResource(R.string.entries_count_one)
                            else -> stringResource(R.string.entries_count_other, uiState.todayEntries.size)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (uiState.todayEntries.isEmpty()) {
                item(key = "empty_entries") {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = SoftSageSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("today_empty_state")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FitnessCenter,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = stringResource(R.string.empty_today_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = stringResource(R.string.empty_today_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(items = uiState.todayEntries, key = { it.id }) { entry ->
                    ActivityEntryRow(
                        entry = entry,
                        onDelete = { onDeleteEntry(entry) }
                    )
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun GoalSummaryColumn(
    goalMinutes: Int,
    goalReached: Boolean,
    remainingMinutes: Int,
    onOpenEditGoal: () -> Unit,
    horizontalAlignment: Alignment.Horizontal,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = horizontalAlignment,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.goal_format, goalMinutes),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("today_goal_text")
        )

        Surface(
            shape = RoundedCornerShape(999.dp),
            color = if (goalReached) SoftLimeSurface else SoftSageSurface
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (goalReached) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = LimeOnLightText,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = if (goalReached) {
                        stringResource(R.string.goal_reached)
                    } else {
                        stringResource(R.string.goal_remaining_format, remainingMinutes)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (goalReached) LimeOnLightText else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("goal_status_pill")
                )
            }
        }

        TextButton(
            onClick = onOpenEditGoal,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("edit_goal_button")
        ) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = stringResource(R.string.edit_goal_content_description),
                tint = DeepForest,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.edit_goal_action),
                style = MaterialTheme.typography.labelLarge,
                color = DeepForest
            )
        }
    }
}
