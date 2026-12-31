package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.CalendarDay
import com.example.ui.components.ClearAllConfirmationDialog
import com.example.ui.components.EditGoalDialog
import com.example.ui.components.LogActivitySheet
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.WeekScreen
import com.example.ui.theme.DeepForest
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.OutlineSage
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@Composable
fun CampusFitApp(viewModel: CampusFitViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var showLogSheet by rememberSaveable { mutableStateOf(false) }
    var showEditGoalDialog by rememberSaveable { mutableStateOf(false) }
    var showClearAllDialog by rememberSaveable { mutableStateOf(false) }

    // Refresh local calendar date whenever app resumes.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshDate()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Refresh local calendar date right after midnight if the app stays open.
    LaunchedEffect(uiState.today) {
        while (isActive) {
            delay(CalendarDay.millisUntilNextMidnight())
            viewModel.refreshDate()
        }
    }

    // Return to Today when pressing system Back on the Week tab.
    BackHandler(enabled = uiState.selectedTab == CampusFitTab.WEEK) {
        viewModel.selectTab(CampusFitTab.TODAY)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavigationRail) {
                    CampusFitBottomBar(
                        selectedTab = uiState.selectedTab,
                        onSelectTab = viewModel::selectTab
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    CampusFitNavigationRail(
                        selectedTab = uiState.selectedTab,
                        onSelectTab = viewModel::selectTab
                    )
                    VerticalDivider(thickness = 1.dp, color = OutlineSage)
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (uiState.selectedTab) {
                        CampusFitTab.TODAY -> TodayScreen(
                            uiState = uiState,
                            onOpenLogActivity = { showLogSheet = true },
                            onOpenEditGoal = { showEditGoalDialog = true },
                            onAddWater = { viewModel.addWaterDrink() },
                            onUndoWater = { viewModel.undoLastWaterDrinkToday() },
                            onDeleteEntry = { entry ->
                                val removed = viewModel.deleteActivity(entry.id) ?: return@TodayScreen
                                val label = context.getString(removed.type.labelRes)
                                val message = context.getString(
                                    R.string.deleted_entry_message,
                                    label,
                                    removed.minutes
                                )
                                val undoLabel = context.getString(R.string.undo_action)
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    val result = snackbarHostState.showSnackbar(
                                        message = message,
                                        actionLabel = undoLabel,
                                        duration = SnackbarDuration.Short
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        viewModel.undoLastDelete()
                                    }
                                }
                            },
                            onOpenClearAll = { showClearAllDialog = true }
                        )

                        CampusFitTab.WEEK -> WeekScreen(
                            uiState = uiState,
                            onSelectDay = viewModel::selectWeekDay,
                            onOpenClearAll = { showClearAllDialog = true }
                        )
                    }
                }
            }
        }
    }

    if (showLogSheet) {
        LogActivitySheet(
            onDismiss = { showLogSheet = false },
            onSave = { type, rawMinutes -> viewModel.logActivity(type, rawMinutes) }
        )
    }

    if (showEditGoalDialog) {
        EditGoalDialog(
            currentGoalMinutes = uiState.dailyGoalMinutes,
            onDismiss = { showEditGoalDialog = false },
            onSave = { rawGoal -> viewModel.updateDailyGoal(rawGoal) }
        )
    }

    if (showClearAllDialog) {
        ClearAllConfirmationDialog(
            onDismiss = { showClearAllDialog = false },
            onConfirm = {
                viewModel.clearAllData()
                val clearedMessage = context.getString(R.string.cleared_all_message)
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = clearedMessage,
                        duration = SnackbarDuration.Short
                    )
                }
            }
        )
    }
}

@Composable
private fun CampusFitBottomBar(
    selectedTab: CampusFitTab,
    onSelectTab: (CampusFitTab) -> Unit
) {
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = DeepForest,
        selectedTextColor = DeepForest,
        indicatorColor = LimeAccent,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    androidx.compose.foundation.layout.Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
        HorizontalDivider(thickness = 1.dp, color = OutlineSage)
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            modifier = Modifier.navigationBarsPadding()
        ) {
            NavigationBarItem(
                selected = selectedTab == CampusFitTab.TODAY,
                onClick = { onSelectTab(CampusFitTab.TODAY) },
                icon = {
                    Icon(
                        imageVector = if (selectedTab == CampusFitTab.TODAY) {
                            Icons.Rounded.Today
                        } else {
                            Icons.Outlined.Today
                        },
                        contentDescription = null
                    )
                },
                label = { Text(stringResource(R.string.tab_today)) },
                colors = itemColors,
                modifier = Modifier.testTag("nav_tab_today")
            )
            NavigationBarItem(
                selected = selectedTab == CampusFitTab.WEEK,
                onClick = { onSelectTab(CampusFitTab.WEEK) },
                icon = {
                    Icon(
                        imageVector = if (selectedTab == CampusFitTab.WEEK) {
                            Icons.Rounded.DateRange
                        } else {
                            Icons.Outlined.DateRange
                        },
                        contentDescription = null
                    )
                },
                label = { Text(stringResource(R.string.tab_week)) },
                colors = itemColors,
                modifier = Modifier.testTag("nav_tab_week")
            )
        }
    }
}

@Composable
private fun CampusFitNavigationRail(
    selectedTab: CampusFitTab,
    onSelectTab: (CampusFitTab) -> Unit
) {
    val itemColors = NavigationRailItemDefaults.colors(
        selectedIconColor = DeepForest,
        selectedTextColor = DeepForest,
        indicatorColor = LimeAccent,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.width(88.dp)
    ) {
        Spacer(modifier = Modifier.padding(top = 12.dp))
        NavigationRailItem(
            selected = selectedTab == CampusFitTab.TODAY,
            onClick = { onSelectTab(CampusFitTab.TODAY) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == CampusFitTab.TODAY) {
                        Icons.Rounded.Today
                    } else {
                        Icons.Outlined.Today
                    },
                    contentDescription = null
                )
            },
            label = { Text(stringResource(R.string.tab_today)) },
            colors = itemColors,
            modifier = Modifier.testTag("rail_tab_today")
        )
        NavigationRailItem(
            selected = selectedTab == CampusFitTab.WEEK,
            onClick = { onSelectTab(CampusFitTab.WEEK) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == CampusFitTab.WEEK) {
                        Icons.Rounded.DateRange
                    } else {
                        Icons.Outlined.DateRange
                    },
                    contentDescription = null
                )
            },
            label = { Text(stringResource(R.string.tab_week)) },
            colors = itemColors,
            modifier = Modifier.testTag("rail_tab_week")
        )
    }
}
