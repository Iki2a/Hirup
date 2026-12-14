package com.hirup.app.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import com.hirup.app.location.LocationHelper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import java.time.LocalTime
import com.hirup.app.data.local.entity.WorkoutSessionEntity
import com.hirup.app.domain.model.HirupUiState
import com.hirup.app.ui.components.FloatingNav
import com.hirup.app.ui.components.HirupBackground
import com.hirup.app.ui.components.HirupTab
import com.hirup.app.ui.screens.ActiveHoursDialog
import com.hirup.app.ui.screens.AddLocationSearchDialog
import com.hirup.app.ui.screens.AllSessionsDialog
import com.hirup.app.ui.screens.EditNameDialog
import com.hirup.app.ui.screens.HistoryScreen
import com.hirup.app.ui.screens.HomeScreen
import com.hirup.app.ui.screens.HourlyScreen
import com.hirup.app.ui.screens.LocationPickerDialog
import com.hirup.app.ui.screens.LogWorkoutSessionDialog
import com.hirup.app.ui.screens.NotificationsHistoryDialog
import com.hirup.app.ui.screens.OnboardingScreen
import com.hirup.app.ui.screens.ProfileScreen
import com.hirup.app.ui.screens.ScoreInfoDialog
import com.hirup.app.ui.theme.ColorBrand
import com.hirup.app.ui.theme.ColorInk
import com.hirup.app.ui.theme.ColorOnBrand
import com.hirup.app.viewmodel.HirupViewModel

@Composable
fun HirupApp(viewModel: HirupViewModel = viewModel()) {
    val uiState by viewModel.getUiState().observeAsState(HirupUiState.initial())
    val snackbarHostState = remember { SnackbarHostState() }

    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val locationGranted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (locationGranted) {
            viewModel.refreshGpsLocation()
        } else {
            viewModel.onLocationPermissionDenied()
        }
    }

    val requestLocationAndNotifications = {
        val perms = mutableListOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        permissionsLauncher.launch(perms.toTypedArray())
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    if (!uiState.isInitialized) {
        HirupBackground {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ColorBrand)
            }
        }
        return
    }

    if (!uiState.preferences.onboardingCompleted) {
        OnboardingScreen(
            initialName = uiState.preferences.userName,
            onComplete = { name, activity, sensitive, startH, endH ->
                viewModel.completeOnboarding(name, activity, sensitive, startH, endH)
            }
        )
        return
    }

    val context = LocalContext.current
    var autoPermissionTriggered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!autoPermissionTriggered) {
            autoPermissionTriggered = true
            val missingLocation = ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
            val missingNotification = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(
                        context, Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED
            if (missingLocation || missingNotification) {
                requestLocationAndNotifications()
            } else if (uiState.primaryLocation == null) {
                viewModel.refreshGpsLocation()
            }
        }
    }

    var activeTab by rememberSaveable { mutableStateOf(HirupTab.HOME) }
    val mountedTabs = remember { mutableStateListOf(HirupTab.HOME) }

    // Warm up remaining tabs quietly after Home renders so every tab switch is 0ms instant
    LaunchedEffect(Unit) {
        for (tab in listOf(HirupTab.HOURLY, HirupTab.HISTORY, HirupTab.PROFILE)) {
            delay(150)
            if (tab !in mountedTabs) mountedTabs.add(tab)
        }
    }

    // Keep real-time "Skor sekarang" fresh if the clock crosses into a new hour while app stays open
    LaunchedEffect(Unit) {
        var lastHour = LocalTime.now().hour
        while (true) {
            delay(60_000L)
            val nowHour = LocalTime.now().hour
            if (nowHour != lastHour) {
                lastHour = nowHour
                viewModel.refreshClockState()
            }
        }
    }

    BackHandler(enabled = activeTab != HirupTab.HOME) {
        activeTab = HirupTab.HOME
    }

    var showLocationPicker by remember { mutableStateOf(false) }
    var showAddLocation by remember { mutableStateOf(false) }
    var showLogSession by remember { mutableStateOf(false) }
    var editingSession by remember { mutableStateOf<WorkoutSessionEntity?>(null) }
    var showActiveHours by remember { mutableStateOf(false) }
    var showEditName by remember { mutableStateOf(false) }
    var showScoreInfo by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    var showAllSessions by remember { mutableStateOf(false) }

    val navigateToTab: (HirupTab) -> Unit = { tab ->
        if (tab !in mountedTabs) mountedTabs.add(tab)
        activeTab = tab
    }

    val handleEnableLocation: () -> Unit = {
        val helper = LocationHelper(context)
        if (!helper.hasLocationPermission()) {
            requestLocationAndNotifications()
        } else if (!helper.isLocationServiceEnabled()) {
            context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
        } else {
            viewModel.refreshGpsLocation()
        }
    }

    HirupBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxSize()) {
                mountedTabs.forEach { tab ->
                    key(tab.route) {
                        val isActive = tab == activeTab
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .zIndex(if (isActive) 1f else 0f)
                                .graphicsLayer {
                                    alpha = if (isActive) 1f else 0f
                                    translationX = if (isActive) 0f else 100_000f
                                }
                                .then(if (!isActive) Modifier.clearAndSetSemantics {} else Modifier)
                        ) {
                            when (tab) {
                                HirupTab.HOME -> HomeScreen(
                                    state = uiState,
                                    onOpenLocationPicker = { showLocationPicker = true },
                                    onRequestLocation = handleEnableLocation,
                                    onOpenAddLocation = {
                                        viewModel.clearLocationSearch()
                                        showAddLocation = true
                                    },
                                    onOpenNotifications = { showNotifications = true },
                                    onOpenProfile = { navigateToTab(HirupTab.PROFILE) },
                                    onOpenHourly = { dayTab, hour ->
                                        viewModel.selectHourlyDayTab(dayTab)
                                        if (hour != null) viewModel.selectHourlyHour(hour)
                                        navigateToTab(HirupTab.HOURLY)
                                    },
                                    onOpenHistory = {
                                        viewModel.selectHistoryPeriod(0)
                                        navigateToTab(HirupTab.HISTORY)
                                    },
                                    onSelectTimeChip = { viewModel.selectHomeTimeChip(it) },
                                    onScheduleReminder = { hour, score ->
                                        viewModel.scheduleBestHourReminder(hour, score)
                                    },
                                    onRefresh = { viewModel.refreshForecast() }
                                )

                                HirupTab.HOURLY -> HourlyScreen(
                                    state = uiState,
                                    onOpenLocationPicker = { showLocationPicker = true },
                                    onRequestLocation = handleEnableLocation,
                                    onOpenAddLocation = {
                                        viewModel.clearLocationSearch()
                                        showAddLocation = true
                                    },
                                    onOpenScoreInfo = { showScoreInfo = true },
                                    onSelectDayTab = { viewModel.selectHourlyDayTab(it) },
                                    onSelectHour = { viewModel.selectHourlyHour(it) },
                                    onSelectInterval = { viewModel.selectHourlyInterval(it) },
                                    onScheduleReminder = { hour, score ->
                                        viewModel.scheduleBestHourReminder(hour, score)
                                    },
                                    onRefresh = { viewModel.refreshForecast() }
                                )

                                HirupTab.HISTORY -> HistoryScreen(
                                    state = uiState,
                                    onSelectPeriod = { viewModel.selectHistoryPeriod(it) },
                                    onOpenLogSession = {
                                        editingSession = null
                                        showLogSession = true
                                    },
                                    onEditSession = { session ->
                                        editingSession = session
                                        showLogSession = true
                                    },
                                    onOpenAllSessions = { showAllSessions = true },
                                    onScheduleReminder = { hour, score ->
                                        viewModel.scheduleBestHourReminder(hour, score)
                                    },
                                    onDeleteSession = { viewModel.deleteWorkoutSession(it) }
                                )

                                HirupTab.PROFILE -> ProfileScreen(
                                    state = uiState,
                                    onOpenNotifications = { showNotifications = true },
                                    onEditName = { showEditName = true },
                                    onSelectActivity = { viewModel.updatePrimaryActivity(it) },
                                    onToggleSensitiveMode = { viewModel.updateSensitiveMode(it) },
                                    onToggleTropicalClimateMode = { viewModel.updateTropicalClimateMode(it) },
                                    onEditActiveHours = { showActiveHours = true },
                                    onToggleDaylightOnly = { viewModel.updateDaylightOnly(it) },
                                    onToggleMorningSummary = { viewModel.updateMorningSummary(it) },
                                    onToggleBadAirAlert = { viewModel.updateBadAirAlert(it) },
                                    onCancelReminder = { viewModel.cancelActiveReminder() },
                                    onSelectPrimaryLocation = { loc ->
                                        if (!loc.isPrimary) {
                                            viewModel.selectPrimaryLocation(loc.id)
                                        } else {
                                            showLocationPicker = true
                                        }
                                    },
                                    onOpenAddLocation = {
                                        viewModel.clearLocationSearch()
                                        showAddLocation = true
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Floating Pill Bottom Navigation (Figma 12:667)
            FloatingNav(
                activeTab = activeTab,
                onSelectTab = navigateToTab,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 18.dp)
            )

            // Snackbar feedback above FloatingNav
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 92.dp, start = 20.dp, end = 20.dp)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = ColorInk,
                    contentColor = ColorOnBrand,
                    shape = RoundedCornerShape(18.dp)
                )
            }
        }
    }

    if (showLocationPicker) {
        LocationPickerDialog(
            locations = uiState.savedLocations,
            onSelectLocation = { viewModel.selectPrimaryLocation(it) },
            onUseGps = handleEnableLocation,
            onAddLocationClick = {
                viewModel.clearLocationSearch()
                showAddLocation = true
            },
            onDeleteLocation = { viewModel.deleteLocation(it) },
            onDismiss = { showLocationPicker = false }
        )
    }

    if (showAddLocation) {
        AddLocationSearchDialog(
            isSearching = uiState.isSearchingLocations,
            results = uiState.searchResults,
            onQueryChange = { viewModel.searchLocations(it) },
            onSelectResult = { viewModel.addLocationFromSearch(it, true) },
            onDismiss = {
                viewModel.clearLocationSearch()
                showAddLocation = false
            }
        )
    }

    if (showLogSession) {
        val currentEditing = editingSession
        LogWorkoutSessionDialog(
            locations = uiState.savedLocations,
            defaultActivity = uiState.preferences.primaryActivity,
            defaultLocationId = uiState.primaryLocation?.id ?: 0L,
            editingSession = currentEditing,
            onSave = { date, sh, sm, eh, em, act, locId ->
                if (currentEditing != null) {
                    viewModel.updateWorkoutSession(currentEditing.id, date, sh, sm, eh, em, act, locId)
                } else {
                    viewModel.logWorkoutSession(date, sh, sm, eh, em, act, locId)
                }
            },
            onDismiss = {
                showLogSession = false
                editingSession = null
            }
        )
    }

    if (showActiveHours) {
        ActiveHoursDialog(
            initialStart = uiState.preferences.activeStartHour,
            initialEnd = uiState.preferences.activeEndHour,
            onSave = { s, e -> viewModel.updateActiveHours(s, e) },
            onDismiss = { showActiveHours = false }
        )
    }

    if (showEditName) {
        EditNameDialog(
            currentName = uiState.preferences.userName,
            onSave = { viewModel.updateUserName(it) },
            onDismiss = { showEditName = false }
        )
    }

    if (showScoreInfo) {
        ScoreInfoDialog(
            sensitiveMode = uiState.preferences.sensitiveMode,
            onDismiss = { showScoreInfo = false }
        )
    }

    if (showNotifications) {
        NotificationsHistoryDialog(
            notifications = uiState.notifications,
            activeReminder = uiState.activeReminder,
            onCancelReminder = { viewModel.cancelActiveReminder() },
            onMarkRead = { viewModel.markNotificationRead(it) },
            onMarkAllRead = { viewModel.markAllNotificationsRead() },
            onClearRead = { viewModel.clearReadNotifications() },
            onDismiss = { showNotifications = false }
        )
    }

    if (showAllSessions) {
        AllSessionsDialog(
            sessions = uiState.historySummary?.filteredSessions.orEmpty(),
            onEditSession = { session ->
                showAllSessions = false
                editingSession = session
                showLogSession = true
            },
            onDeleteSession = { viewModel.deleteWorkoutSession(it) },
            onDismiss = { showAllSessions = false }
        )
    }
}
