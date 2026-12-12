package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.ElectricScooter
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.ElectricScooter
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.alarm.BackgroundMusicPlayer
import com.example.alarm.TourVoicePlayer
import com.example.data.AppThemeMode
import com.example.data.TimerPhase
import com.example.ui.ChargingUiState
import com.example.ui.ChargingViewModel
import com.example.ui.components.AlarmRingingOverlay
import com.example.ui.components.GameTourOverlay
import com.example.ui.components.GameTourStepSpec
import com.example.ui.components.ProvideTourGuideController
import com.example.ui.components.TourGuideController
import com.example.ui.components.TourStepKind
import com.example.ui.components.TourTargetId
import com.example.ui.components.tourTarget
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.appStrings
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.EstimateScreen
import com.example.ui.screens.LanguageSelectionScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TimerScreen
import com.example.ui.theme.SacXeDienTheme
import kotlinx.coroutines.delay

const val ROUTE_ESTIMATE = "estimate"
const val ROUTE_CATALOG = "catalog"
const val ROUTE_TIMER = "timer"
const val ROUTE_SETTINGS = "settings"

private data class NavDestination(
    val route: String,
    val labelSelector: (AppStrings) -> String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
    val tourTargetId: TourTargetId
)

private val appDestinations = listOf(
    NavDestination(
        route = ROUTE_ESTIMATE,
        labelSelector = { it.navEstimate },
        selectedIcon = Icons.Filled.BatteryChargingFull,
        unselectedIcon = Icons.Outlined.BatteryChargingFull,
        testTag = "nav_estimate",
        tourTargetId = TourTargetId.NAV_ESTIMATE
    ),
    NavDestination(
        route = ROUTE_TIMER,
        labelSelector = { it.navTimer },
        selectedIcon = Icons.Filled.Timer,
        unselectedIcon = Icons.Outlined.Timer,
        testTag = "nav_timer",
        tourTargetId = TourTargetId.NAV_TIMER
    ),
    NavDestination(
        route = ROUTE_SETTINGS,
        labelSelector = { it.navSettings },
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings",
        tourTargetId = TourTargetId.NAV_SETTINGS
    )
)

private val defaultGameTourSteps = listOf(
    GameTourStepSpec(0, null, ROUTE_ESTIMATE, kind = TourStepKind.INTRO),
    GameTourStepSpec(1, TourTargetId.NAV_ESTIMATE, ROUTE_ESTIMATE, scrollIndex = 0, isNavStep = true),
    GameTourStepSpec(2, TourTargetId.ESTIMATE_SCOOTER_CARD, ROUTE_ESTIMATE, scrollIndex = 1),
    GameTourStepSpec(3, TourTargetId.ESTIMATE_BATTERY_RANGE, ROUTE_ESTIMATE, scrollIndex = 2),
    GameTourStepSpec(4, TourTargetId.ESTIMATE_HERO_ACTION, ROUTE_ESTIMATE, scrollIndex = 3),
    GameTourStepSpec(5, TourTargetId.NAV_TIMER, ROUTE_ESTIMATE, scrollIndex = null, isNavStep = true),
    GameTourStepSpec(6, TourTargetId.TIMER_CONTROLS_AREA, ROUTE_TIMER),
    GameTourStepSpec(7, TourTargetId.NAV_SETTINGS, ROUTE_TIMER, scrollIndex = null, isNavStep = true),
    GameTourStepSpec(8, TourTargetId.SETTINGS_APPEARANCE, ROUTE_SETTINGS, scrollIndex = 0),
    GameTourStepSpec(9, TourTargetId.SETTINGS_TEXT_FONT, ROUTE_SETTINGS, scrollIndex = 3),
    GameTourStepSpec(10, TourTargetId.SETTINGS_VEHICLE_PROFILE, ROUTE_SETTINGS, scrollIndex = 4),
    GameTourStepSpec(11, TourTargetId.SETTINGS_BGM_ROW, ROUTE_SETTINGS, scrollIndex = 5),
    GameTourStepSpec(12, TourTargetId.SETTINGS_SOUND_SECTION, ROUTE_SETTINGS, scrollIndex = 6),
    GameTourStepSpec(13, TourTargetId.SETTINGS_LOGOUT_ROW, ROUTE_SETTINGS, scrollIndex = 7),
    GameTourStepSpec(14, null, ROUTE_SETTINGS, kind = TourStepKind.OUTRO)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: ChargingViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val isDark = when (uiState.themeMode) {
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            SacXeDienTheme(
                darkTheme = isDark,
                language = uiState.language,
                fontChoice = uiState.fontChoice,
                fontScale = uiState.fontScale
            ) {
                SacXeDienApp(viewModel = viewModel, uiState = uiState)
            }
        }
    }
}

private enum class AppRootStage {
    LANGUAGE,
    ONBOARDING,
    MAIN
}

@Composable
fun SacXeDienApp(
    viewModel: ChargingViewModel,
    uiState: ChargingUiState
) {
    val context = LocalContext.current
    var splashDismissed by rememberSaveable { mutableStateOf(false) }
    val splashExitProgress = remember { Animatable(0f) }

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        BackgroundMusicPlayer.setAppForeground(context, true)
    }

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        BackgroundMusicPlayer.setAppForeground(context, false)
        TourVoicePlayer.stop()
    }

    DisposableEffect(Unit) {
        onDispose {
            BackgroundMusicPlayer.stopAndRelease()
            TourVoicePlayer.stop()
        }
    }

    LaunchedEffect(
        uiState.isLoaded,
        uiState.bgmEnabled,
        uiState.selectedBgmTrack,
        uiState.isCustomBgmSelected,
        uiState.customBgmVersion,
        uiState.bgmVolume,
        uiState.isAlarmRinging,
        uiState.isRecordingVoice,
        uiState.previewingRingtoneId
    ) {
        val suppressed = !uiState.isLoaded ||
            uiState.isAlarmRinging ||
            uiState.isRecordingVoice ||
            uiState.previewingRingtoneId != null
        BackgroundMusicPlayer.syncState(
            context = context,
            enabled = uiState.isLoaded && uiState.bgmEnabled,
            track = uiState.selectedBgmTrack,
            useCustomMedia = uiState.isCustomBgmSelected,
            customMediaVersion = uiState.customBgmVersion,
            volume = uiState.bgmVolume,
            suppressed = suppressed
        )
    }

    LaunchedEffect(uiState.isAlarmRinging) {
        if (uiState.isAlarmRinging) {
            splashDismissed = true
        }
    }

    LaunchedEffect(Unit) {
        if (!splashDismissed) {
            delay(3850L)
            splashExitProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing)
            )
            splashDismissed = true
        }
    }

    val contentStage = when {
        !uiState.onboardingCompleted && !uiState.languageSelected -> AppRootStage.LANGUAGE
        !uiState.onboardingCompleted -> AppRootStage.ONBOARDING
        else -> AppRootStage.MAIN
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Mount target screen as soon as state is loaded so images/layout are warmed up before splash fades out
        if (uiState.isLoaded) {
            Crossfade(
                targetState = contentStage,
                animationSpec = tween(durationMillis = 280),
                label = "app_root_transition"
            ) { currentStage ->
                when (currentStage) {
                    AppRootStage.LANGUAGE -> LanguageSelectionScreen(
                        selectedLanguage = uiState.language,
                        onSelectPreviewLanguage = viewModel::updateLanguage,
                        onConfirmLanguage = viewModel::selectInitialLanguage
                    )
                    AppRootStage.ONBOARDING -> OnboardingScreen(
                        scooters = uiState.allScooters,
                        initialScooter = uiState.selectedScooter,
                        onComplete = viewModel::completeOnboarding
                    )
                    AppRootStage.MAIN -> MainAppShell(
                        viewModel = viewModel,
                        uiState = uiState,
                        splashDismissed = splashDismissed
                    )
                }
            }
        }

        if (!splashDismissed && !uiState.isAlarmRinging) {
            SplashScreen(
                modifier = Modifier.graphicsLayer {
                    val p = splashExitProgress.value
                    alpha = (1f - p).coerceIn(0f, 1f)
                    val exitScale = 1f + 0.025f * p
                    scaleX = exitScale
                    scaleY = exitScale
                }
            )
        }
    }
}

@Composable
private fun MainAppShell(
    viewModel: ChargingViewModel,
    uiState: ChargingUiState,
    splashDismissed: Boolean
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_ESTIMATE
    val context = LocalContext.current

    val tourController = remember { TourGuideController() }
    val showInteractiveTour = uiState.isLoaded &&
        uiState.onboardingCompleted &&
        !uiState.interactiveTourCompleted
    val activeTourStep = if (showInteractiveTour) {
        defaultGameTourSteps.getOrNull(tourController.activeStepIndex)
    } else {
        null
    }

    var pendingNotificationAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        pendingNotificationAction?.invoke()
        pendingNotificationAction = null
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(showInteractiveTour) {
        if (showInteractiveTour) {
            tourController.resetToStart()
            if (currentRoute != ROUTE_ESTIMATE) {
                navigateToTab(ROUTE_ESTIMATE)
            }
        }
    }

    fun runWithNotificationPermission(action: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                pendingNotificationAction = action
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        action()
    }

    fun startTimerWithPermissionCheck() {
        runWithNotificationPermission {
            viewModel.startCountdown()
            navigateToTab(ROUTE_TIMER)
            if (showInteractiveTour && tourController.activeStepIndex == 4) {
                tourController.goToStep(6)
            }
        }
    }

    fun handleTabClick(route: String) {
        navigateToTab(route)
        if (showInteractiveTour) {
            when {
                tourController.activeStepIndex == 1 && route == ROUTE_ESTIMATE ->
                    tourController.goToStep(2)
                tourController.activeStepIndex == 5 && route == ROUTE_TIMER ->
                    tourController.goToStep(6)
                tourController.activeStepIndex == 7 && route == ROUTE_SETTINGS ->
                    tourController.goToStep(8)
            }
        }
    }

    ProvideTourGuideController(tourController) {
        Box(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 600.dp
                val showTopLevelNav = currentRoute != ROUTE_CATALOG

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        if (!useNavRail && showTopLevelNav) {
                            BottomNavBar(
                                currentRoute = currentRoute,
                                uiState = uiState,
                                onNavigate = ::handleTabClick
                            )
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavRail && showTopLevelNav) {
                            SideNavRail(
                                currentRoute = currentRoute,
                                uiState = uiState,
                                onNavigate = ::handleTabClick
                            )
                        }

                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_ESTIMATE,
                            modifier = Modifier.weight(1f)
                        ) {
                            composable(ROUTE_ESTIMATE) {
                                EstimateScreen(
                                    uiState = uiState,
                                    onChangeScooterClick = { navController.navigate(ROUTE_CATALOG) },
                                    onSelectBatteryPack = viewModel::selectBatteryPack,
                                    onSelectChargerWatts = viewModel::setChargerWatts,
                                    onResetDefaultCharger = viewModel::resetToDefaultCharger,
                                    onStartPercentChange = viewModel::updateStartPercent,
                                    onTargetPercentChange = viewModel::updateTargetPercent,
                                    onStartCountdownClick = ::startTimerWithPermissionCheck,
                                    onOpenActiveTimerClick = { handleTabClick(ROUTE_TIMER) },
                                    activeTourStep = activeTourStep,
                                    onTourInteraction = {
                                        if (showInteractiveTour) tourController.markInteracted()
                                    }
                                )
                            }
                            composable(ROUTE_CATALOG) {
                                CatalogScreen(
                                    uiState = uiState,
                                    onBackClick = { navController.popBackStack() },
                                    onSearchQueryChange = viewModel::updateSearchQuery,
                                    onBrandFilterChange = viewModel::selectBrandFilter,
                                    onSelectScooter = { scooter ->
                                        viewModel.selectScooter(scooter)
                                        navController.popBackStack()
                                    },
                                    onAddCustomScooter = viewModel::addCustomScooter,
                                    onDeleteCustomScooter = viewModel::deleteCustomScooter
                                )
                            }
                            composable(ROUTE_TIMER) {
                                TimerScreen(
                                    uiState = uiState,
                                    onPause = viewModel::pauseCountdown,
                                    onResume = viewModel::resumeCountdown,
                                    onAddFiveMinutes = viewModel::addFiveMinutes,
                                    onCancel = viewModel::cancelCountdown,
                                    onTestRing = { runWithNotificationPermission(viewModel::testAlarmRing) },
                                    onDemoFiveSecCountdown = {
                                        runWithNotificationPermission {
                                            viewModel.startCountdown(overrideSecondsForDemo = 5L)
                                        }
                                    },
                                    onGoToEstimate = { handleTabClick(ROUTE_ESTIMATE) },
                                    onTourInteraction = {
                                        if (showInteractiveTour) tourController.markInteracted()
                                    }
                                )
                            }
                            composable(ROUTE_SETTINGS) {
                                SettingsScreen(
                                    uiState = uiState,
                                    onUpdateProfile = viewModel::updateUserProfile,
                                    onSelectThemeMode = viewModel::updateThemeMode,
                                    onSelectLanguage = viewModel::updateLanguage,
                                    onSelectFontChoice = viewModel::updateFontChoice,
                                    onUpdateFontScale = viewModel::updateFontScale,
                                    onChangeScooterClick = { navController.navigate(ROUTE_CATALOG) },
                                    onSelectRingtone = viewModel::selectRingtone,
                                    onToggleRingtonePreview = viewModel::toggleRingtonePreview,
                                    onStopRingtonePreview = viewModel::stopRingtonePreview,
                                    onToggleSilentAlarmMode = viewModel::updateSilentAlarmMode,
                                    onToggleBgm = viewModel::updateBgmEnabled,
                                    onSelectBgmTrack = viewModel::selectBgmTrack,
                                    onSelectCustomBgm = viewModel::selectCustomBgm,
                                    onImportCustomBgm = viewModel::importCustomBgm,
                                    onDeleteCustomBgm = viewModel::deleteCustomBgm,
                                    onUpdateBgmVolume = viewModel::updateBgmVolume,
                                    onSelectCustomVoice = viewModel::selectCustomVoiceAlarm,
                                    onStartVoiceRecording = viewModel::startVoiceRecording,
                                    onStopVoiceRecording = viewModel::stopAndSaveVoiceRecording,
                                    onCancelVoiceRecording = viewModel::cancelVoiceRecording,
                                    onDeleteCustomVoice = viewModel::deleteCustomVoiceRecording,
                                    onToggleCustomVoicePreview = viewModel::toggleCustomVoicePreview,
                                    onClearVoiceError = viewModel::clearVoiceRecorderError,
                                    onLogout = viewModel::logout,
                                    onReplayInteractiveTour = {
                                        tourController.resetToStart()
                                        navigateToTab(ROUTE_ESTIMATE)
                                        viewModel.replayInteractiveTour()
                                    },
                                    activeTourStep = activeTourStep,
                                    onTourInteraction = {
                                        if (showInteractiveTour) tourController.markInteracted()
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (showInteractiveTour) {
                GameTourOverlay(
                    controller = tourController,
                    steps = defaultGameTourSteps,
                    isTemporarilyHidden = !splashDismissed ||
                        uiState.isAlarmRinging ||
                        currentRoute == ROUTE_CATALOG,
                    isAudioSuppressed = !splashDismissed || uiState.isAlarmRinging,
                    onStepNavigate = { targetRoute ->
                        if (currentRoute != targetRoute) {
                            navigateToTab(targetRoute)
                        }
                    },
                    onFinishTour = viewModel::completeInteractiveTour
                )
            }

            if (uiState.isAlarmRinging) {
                AlarmRingingOverlay(
                    scooterName = uiState.timerScooterName.ifBlank { uiState.selectedScooter.displayName(uiState.language) },
                    targetPercent = uiState.timerTargetPercent,
                    isSilentMode = uiState.silentAlarmMode,
                    onStopAlarm = viewModel::dismissAlarm
                )
            }
        }
    }
}

@Composable
private fun BottomNavBar(
    currentRoute: String,
    uiState: ChargingUiState,
    onNavigate: (String) -> Unit
) {
    val s = appStrings
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        appDestinations.forEach { dest ->
            val label = dest.labelSelector(s)
            val selected = currentRoute == dest.route
            val showActiveDot = dest.route == ROUTE_TIMER &&
                (uiState.timerPhase == TimerPhase.RUNNING || uiState.timerPhase == TimerPhase.PAUSED)

            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(dest.route) },
                icon = {
                    BadgedBox(
                        badge = {
                            if (showActiveDot) {
                                Badge()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = label
                        )
                    }
                },
                label = { Text(label) },
                modifier = Modifier
                    .tourTarget(dest.tourTargetId)
                    .testTag(dest.testTag)
            )
        }
    }
}

@Composable
private fun SideNavRail(
    currentRoute: String,
    uiState: ChargingUiState,
    onNavigate: (String) -> Unit
) {
    val s = appStrings
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        appDestinations.forEach { dest ->
            val label = dest.labelSelector(s)
            val selected = currentRoute == dest.route
            val showActiveDot = dest.route == ROUTE_TIMER &&
                (uiState.timerPhase == TimerPhase.RUNNING || uiState.timerPhase == TimerPhase.PAUSED)

            NavigationRailItem(
                selected = selected,
                onClick = { onNavigate(dest.route) },
                icon = {
                    BadgedBox(
                        badge = {
                            if (showActiveDot) {
                                Badge()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = label
                        )
                    }
                },
                label = { Text(label) },
                modifier = Modifier
                    .tourTarget(dest.tourTargetId)
                    .testTag(dest.testTag)
            )
        }
    }
}
