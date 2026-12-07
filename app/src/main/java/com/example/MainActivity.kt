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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.AppThemeMode
import com.example.data.TimerPhase
import com.example.ui.ChargingUiState
import com.example.ui.ChargingViewModel
import com.example.ui.components.AlarmRingingOverlay
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.appStrings
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.EstimateScreen
import com.example.ui.screens.LanguageSelectionScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TimerScreen
import com.example.ui.screens.TutorialGuideScreen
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
    val testTag: String
)

private val appDestinations = listOf(
    NavDestination(
        route = ROUTE_ESTIMATE,
        labelSelector = { it.navEstimate },
        selectedIcon = Icons.Filled.BatteryChargingFull,
        unselectedIcon = Icons.Outlined.BatteryChargingFull,
        testTag = "nav_estimate"
    ),
    NavDestination(
        route = ROUTE_TIMER,
        labelSelector = { it.navTimer },
        selectedIcon = Icons.Filled.Timer,
        unselectedIcon = Icons.Outlined.Timer,
        testTag = "nav_timer"
    ),
    NavDestination(
        route = ROUTE_SETTINGS,
        labelSelector = { it.navSettings },
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings"
    )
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
    SPLASH,
    LANGUAGE,
    TUTORIAL,
    ONBOARDING,
    MAIN
}

@Composable
fun SacXeDienApp(
    viewModel: ChargingViewModel,
    uiState: ChargingUiState
) {
    var minSplashElapsed by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!minSplashElapsed) {
            delay(3000L)
            minSplashElapsed = true
        }
    }

    val stage = when {
        !uiState.isLoaded -> AppRootStage.SPLASH
        !minSplashElapsed && !uiState.isAlarmRinging -> AppRootStage.SPLASH
        !uiState.onboardingCompleted && !uiState.languageSelected -> AppRootStage.LANGUAGE
        !uiState.onboardingCompleted && !uiState.tutorialCompleted -> AppRootStage.TUTORIAL
        !uiState.onboardingCompleted -> AppRootStage.ONBOARDING
        else -> AppRootStage.MAIN
    }

    Crossfade(
        targetState = stage,
        animationSpec = tween(durationMillis = 280),
        label = "app_root_transition"
    ) { currentStage ->
        when (currentStage) {
            AppRootStage.SPLASH -> SplashScreen()
            AppRootStage.LANGUAGE -> LanguageSelectionScreen(
                selectedLanguage = uiState.language,
                onSelectPreviewLanguage = viewModel::updateLanguage,
                onConfirmLanguage = viewModel::selectInitialLanguage
            )
            AppRootStage.TUTORIAL -> TutorialGuideScreen(
                onFinishGuide = viewModel::completeTutorial
            )
            AppRootStage.ONBOARDING -> OnboardingScreen(
                scooters = uiState.allScooters,
                initialScooter = uiState.selectedScooter,
                onComplete = viewModel::completeOnboarding
            )
            AppRootStage.MAIN -> MainAppShell(viewModel = viewModel, uiState = uiState)
        }
    }
}

@Composable
private fun MainAppShell(
    viewModel: ChargingViewModel,
    uiState: ChargingUiState
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_ESTIMATE
    val context = LocalContext.current

    var pendingNotificationAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        pendingNotificationAction?.invoke()
        pendingNotificationAction = null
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
            navController.navigate(ROUTE_TIMER) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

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
                            onNavigate = ::navigateToTab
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
                            onNavigate = ::navigateToTab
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
                                onOpenActiveTimerClick = { navigateToTab(ROUTE_TIMER) }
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
                                onGoToEstimate = { navigateToTab(ROUTE_ESTIMATE) }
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
                                onSelectCustomVoice = viewModel::selectCustomVoiceAlarm,
                                onStartVoiceRecording = viewModel::startVoiceRecording,
                                onStopVoiceRecording = viewModel::stopAndSaveVoiceRecording,
                                onCancelVoiceRecording = viewModel::cancelVoiceRecording,
                                onDeleteCustomVoice = viewModel::deleteCustomVoiceRecording,
                                onToggleCustomVoicePreview = viewModel::toggleCustomVoicePreview,
                                onClearVoiceError = viewModel::clearVoiceRecorderError,
                                onLogout = viewModel::logout
                            )
                        }
                    }
                }
            }
        }

        if (uiState.isAlarmRinging) {
            AlarmRingingOverlay(
                scooterName = uiState.timerScooterName.ifBlank { uiState.selectedScooter.name },
                targetPercent = uiState.timerTargetPercent,
                isSilentMode = uiState.silentAlarmMode,
                onStopAlarm = viewModel::dismissAlarm
            )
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
                modifier = Modifier.testTag(dest.testTag)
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
                modifier = Modifier.testTag(dest.testTag)
            )
        }
    }
}
