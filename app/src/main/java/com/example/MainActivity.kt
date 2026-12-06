package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ActiveDetailSheet
import com.example.data.StudioSection
import com.example.ui.StudioViewModel
import com.example.ui.components.AmbientBurgundyBackdrop
import com.example.ui.components.CommandPaletteOverlay
import com.example.ui.components.CompactStudioDockStrip
import com.example.ui.components.FloatingTimerPill
import com.example.ui.components.StudioBottomNavigationBar
import com.example.ui.components.StudioDockSidebar
import com.example.ui.components.StudioTopHeader
import com.example.ui.screens.ActivityScreen
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.ClientsScreen
import com.example.ui.screens.InboxScreen
import com.example.ui.screens.InvoicesScreen
import com.example.ui.screens.MediaScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudioSheetHost
import com.example.ui.screens.TeamScreen
import com.example.ui.theme.VelvetStudioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VelvetStudioApp()
        }
    }
}

@Composable
fun VelvetStudioApp(
    viewModel: StudioViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler(
        enabled = state.isCommandPaletteOpen ||
            state.activeSheet != null ||
            state.backStack.size > 1 ||
            state.currentSection != StudioSection.OVERVIEW
    ) {
        viewModel.navigateBack()
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage ?: return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = msg,
            actionLabel = if (state.canUndo) "Undo" else null,
            duration = SnackbarDuration.Short
        )
        if (result == SnackbarResult.ActionPerformed) {
            viewModel.undoLastAction()
        }
        viewModel.consumeSnackbar()
    }

    VelvetStudioTheme(preset = state.themePreset) {
        AmbientBurgundyBackdrop(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 700.dp
                val isExpandedLayout = maxWidth >= 860.dp
                val unreadCount = state.inbox.count { it.unread }
                val activeTimerProject = state.projects.find { it.id == state.timerProjectId }?.title ?: "Studio Timer"

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = {
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .padding(bottom = if (isWideScreen) 76.dp else 68.dp)
                        )
                    },
                    bottomBar = {
                        if (!isWideScreen) {
                            StudioBottomNavigationBar(
                                currentSection = state.currentSection,
                                unreadInboxCount = unreadCount,
                                onSelectSection = { viewModel.navigateTo(it) }
                            )
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (isWideScreen) {
                            StudioDockSidebar(
                                currentSection = state.currentSection,
                                unreadInboxCount = unreadCount,
                                onSelectSection = { viewModel.navigateTo(it) },
                                onOpenSearch = { viewModel.openCommandPalette() }
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (!isWideScreen) {
                                StudioTopHeader(
                                    currentSection = state.currentSection,
                                    onOpenSearch = { viewModel.openCommandPalette() },
                                    onOpenSettings = { viewModel.navigateTo(StudioSection.SETTINGS) }
                                )
                                AnimatedVisibility(visible = !state.compactDensity) {
                                    CompactStudioDockStrip(
                                        currentSection = state.currentSection,
                                        unreadInboxCount = unreadCount,
                                        onSelectSection = { viewModel.navigateTo(it) }
                                    )
                                }
                            } else {
                                StudioTopHeader(
                                    currentSection = state.currentSection,
                                    onOpenSearch = { viewModel.openCommandPalette() },
                                    onOpenSettings = { viewModel.navigateTo(StudioSection.SETTINGS) }
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .widthIn(max = 1120.dp)
                            ) {
                                AnimatedContent(
                                    targetState = state.currentSection,
                                    transitionSpec = {
                                        val enter = fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMedium)) +
                                            slideInVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) { it / 28 }
                                        val exit = fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMedium)) +
                                            slideOutVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) { -it / 36 }
                                        enter togetherWith exit
                                    },
                                    label = "studio_section_transition"
                                ) { section ->
                                    when (section) {
                                        StudioSection.OVERVIEW -> OverviewScreen(
                                            state = state,
                                            isWideScreen = isExpandedLayout,
                                            onSelectTimeframe = viewModel::setTimeframe,
                                            onNavigate = viewModel::navigateTo,
                                            onOpenSheet = viewModel::openSheet,
                                            onExportCsv = viewModel::openCsvExport
                                        )

                                        StudioSection.ANALYTICS -> AnalyticsScreen(
                                            state = state,
                                            onSelectTimeframe = viewModel::setTimeframe,
                                            onNavigate = viewModel::navigateTo
                                        )

                                        StudioSection.PROJECTS -> ProjectsScreen(
                                            state = state,
                                            isWideScreen = isExpandedLayout,
                                            onSelectStageFilter = viewModel::setProjectStageFilter,
                                            onMoveStage = viewModel::moveProjectStage,
                                            onOpenSheet = viewModel::openSheet
                                        )

                                        StudioSection.CLIENTS -> ClientsScreen(
                                            state = state,
                                            onOpenSheet = viewModel::openSheet
                                        )

                                        StudioSection.INVOICES -> InvoicesScreen(
                                            state = state,
                                            onSelectFilter = viewModel::setInvoiceFilter,
                                            onUpdateStatus = viewModel::updateInvoiceStatus,
                                            onExportCsv = viewModel::openCsvExport,
                                            onOpenSheet = viewModel::openSheet
                                        )

                                        StudioSection.TEAM -> TeamScreen(
                                            state = state,
                                            onCycleAvailability = viewModel::cycleMemberAvailability
                                        )

                                        StudioSection.SCHEDULE -> ScheduleScreen(
                                            state = state,
                                            onSelectDay = viewModel::selectScheduleDay,
                                            onOpenSheet = viewModel::openSheet
                                        )

                                        StudioSection.INBOX -> InboxScreen(
                                            state = state,
                                            onToggleUnreadOnly = viewModel::toggleInboxUnreadOnly,
                                            onOpenThread = { threadId ->
                                                viewModel.markThreadRead(threadId)
                                                viewModel.openSheet(ActiveDetailSheet.ThreadDetail(threadId))
                                            }
                                        )

                                        StudioSection.MEDIA -> MediaScreen(
                                            state = state,
                                            isWideScreen = isWideScreen,
                                            onOpenSheet = viewModel::openSheet
                                        )

                                        StudioSection.ACTIVITY -> ActivityScreen(
                                            state = state,
                                            onSelectCategory = viewModel::setActivityFilter
                                        )

                                        StudioSection.SETTINGS -> SettingsScreen(
                                            state = state,
                                            onSelectTheme = viewModel::setThemePreset,
                                            onToggleOdometer = viewModel::toggleOdometer,
                                            onToggleCompact = viewModel::toggleCompactDensity,
                                            onResetDemoData = viewModel::resetDemoData
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Global Floating Persistent Time Tracker Pill
                FloatingTimerPill(
                    projectTitle = activeTimerProject,
                    elapsedSeconds = state.timerSeconds,
                    isRunning = state.isTimerRunning,
                    onToggleRunning = { viewModel.toggleTimerRunning() },
                    onOpenControl = { viewModel.openSheet(ActiveDetailSheet.TimeTrackerControl) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .then(
                            if (isWideScreen) {
                                Modifier
                                    .navigationBarsPadding()
                                    .padding(end = 20.dp, bottom = 20.dp)
                            } else {
                                Modifier
                                    .navigationBarsPadding()
                                    .padding(end = 16.dp, bottom = 92.dp)
                            }
                        )
                )

                // Global ⌘K Command Palette Search
                CommandPaletteOverlay(
                    visible = state.isCommandPaletteOpen,
                    state = state,
                    onQueryChange = viewModel::updateCommandQuery,
                    onDismiss = viewModel::closeCommandPalette,
                    onNavigate = viewModel::navigateTo,
                    onOpenSheet = viewModel::openSheet,
                    onExportCsv = viewModel::openCsvExport,
                    onToggleTimer = viewModel::toggleTimerRunning
                )

                // Detail, Form, Time Tracker, and CSV Export Sheets
                StudioSheetHost(
                    sheet = state.activeSheet,
                    state = state,
                    viewModel = viewModel
                )
            }
        }
    }
}
