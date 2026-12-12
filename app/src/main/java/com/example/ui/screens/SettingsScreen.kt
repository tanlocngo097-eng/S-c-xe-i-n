package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ElectricScooter
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.alarm.VoiceRecorderManager
import com.example.data.AlarmRingtone
import com.example.data.AppFontChoice
import com.example.data.AppLanguage
import com.example.data.AppThemeMode
import com.example.data.BackgroundMusicTrack
import com.example.data.ChargingEstimator
import com.example.data.ChargingHabit
import com.example.data.UsageIntensity
import com.example.ui.ChargingUiState
import com.example.ui.components.GameTourStepSpec
import com.example.ui.components.TourTargetId
import com.example.ui.components.tourTarget
import com.example.ui.i18n.appStrings
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: ChargingUiState,
    onUpdateProfile: (
        userName: String,
        batteryAgeYears: Float,
        usageIntensity: UsageIntensity,
        chargingHabit: ChargingHabit
    ) -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectFontChoice: (AppFontChoice) -> Unit,
    onUpdateFontScale: (Float) -> Unit,
    onChangeScooterClick: () -> Unit,
    onSelectRingtone: (AlarmRingtone) -> Unit,
    onToggleRingtonePreview: (AlarmRingtone) -> Unit,
    onStopRingtonePreview: () -> Unit,
    onToggleSilentAlarmMode: (Boolean) -> Unit,
    onToggleBgm: (Boolean) -> Unit = {},
    onSelectBgmTrack: (BackgroundMusicTrack) -> Unit = {},
    onSelectCustomBgm: () -> Unit = {},
    onImportCustomBgm: (android.net.Uri) -> Unit = {},
    onDeleteCustomBgm: () -> Unit = {},
    onUpdateBgmVolume: (Float) -> Unit = {},
    onSelectCustomVoice: () -> Unit,
    onStartVoiceRecording: () -> Unit,
    onStopVoiceRecording: () -> Unit,
    onCancelVoiceRecording: () -> Unit,
    onDeleteCustomVoice: () -> Unit,
    onToggleCustomVoicePreview: () -> Unit,
    onClearVoiceError: () -> Unit,
    onLogout: () -> Unit,
    onReplayInteractiveTour: () -> Unit = {},
    activeTourStep: GameTourStepSpec? = null,
    onTourInteraction: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val s = appStrings
    val context = LocalContext.current
    var showNameDialog by remember { mutableStateOf(false) }
    var showBatteryHealthSheet by remember { mutableStateOf(false) }
    var showRingtoneSheet by remember { mutableStateOf(false) }
    var showLogoutConfirmDialog by remember { mutableStateOf(false) }
    var micPermissionDenied by remember { mutableStateOf(false) }
    var isTextFontExpanded by rememberSaveable { mutableStateOf(false) }
    var isBgmExpanded by rememberSaveable { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(activeTourStep) {
        val scrollIdx = activeTourStep?.scrollIndex
        if (activeTourStep != null && activeTourStep.requiredRoute == "settings" && scrollIdx != null) {
            listState.animateScrollToItem(scrollIdx)
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            micPermissionDenied = false
            onStartVoiceRecording()
        } else {
            micPermissionDenied = true
        }
    }

    val bgmMediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportCustomBgm(uri)
            onTourInteraction()
        }
    }

    fun launchBgmMediaPicker() {
        bgmMediaPickerLauncher.launch(arrayOf("audio/*", "video/*"))
    }

    fun requestMicAndRecord() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            micPermissionDenied = false
            onStartVoiceRecording()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            onStopRingtonePreview()
            onCancelVoiceRecording()
        }
    }

    val soundRowSubtitle = when {
        uiState.silentAlarmMode -> s.settingsRingtoneSilentSub
        uiState.isCustomVoiceSelected && uiState.hasCustomVoiceRecording ->
            s.settingsVoiceRowSub(uiState.customVoiceDurationSeconds)
        else -> "${uiState.selectedRingtone.title(s.language)} · ${uiState.selectedRingtone.desc(s.language)}"
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = s.navSettings,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // 1. Clean Segmented Theme Selector
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .tourTarget(TourTargetId.SETTINGS_APPEARANCE)
                ) {
                    Text(
                        text = s.settingsAppearanceSection,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        AppThemeMode.entries.forEachIndexed { index, mode ->
                            SegmentedButton(
                                selected = uiState.themeMode == mode,
                                onClick = {
                                    onSelectThemeMode(mode)
                                    onTourInteraction()
                                },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = AppThemeMode.entries.size
                                ),
                                modifier = Modifier.testTag("theme_mode_${mode.id}")
                            ) {
                                Text(mode.label(s.language))
                            }
                        }
                    }
                }
            }

            // 2. Language Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = s.settingsLanguageSection,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        AppLanguage.entries.forEachIndexed { index, lang ->
                            SegmentedButton(
                                selected = uiState.language == lang,
                                onClick = { onSelectLanguage(lang) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = AppLanguage.entries.size
                                ),
                                modifier = Modifier.testTag("settings_language_${lang.id}")
                            ) {
                                Text(lang.title)
                            }
                        }
                    }
                }
            }

            // 3. Text Size & Font Style (ONLY inside Settings, collapsible to save space)
            item {
                val scalePercent = (uiState.fontScale * 100f).roundToInt()
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.large)
                        .tourTarget(TourTargetId.SETTINGS_TEXT_FONT)
                        .testTag("settings_text_font_card")
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    isTextFontExpanded = !isTextFontExpanded
                                    onTourInteraction()
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("settings_text_font_toggle"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FormatSize,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.settingsTextFontSection,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "$scalePercent% · ${s.fontChoiceLabel(uiState.fontChoice)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = if (isTextFontExpanded) {
                                    Icons.Filled.KeyboardArrowUp
                                } else {
                                    Icons.Filled.KeyboardArrowDown
                                },
                                contentDescription = if (isTextFontExpanded) {
                                    s.collapseDetails
                                } else {
                                    s.expandDetails
                                },
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        AnimatedVisibility(
                            visible = isTextFontExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = s.settingsTextSizeLabel,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "$scalePercent%",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (kotlin.math.abs(uiState.fontScale - 1.0f) >= 0.02f) {
                                            TextButton(
                                                onClick = { onUpdateFontScale(1.0f) },
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                modifier = Modifier.testTag("reset_font_scale_button")
                                            ) {
                                                Text(
                                                    text = s.settingsResetSizeAction,
                                                    style = MaterialTheme.typography.labelMedium
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "A",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Slider(
                                        value = uiState.fontScale,
                                        onValueChange = { raw ->
                                            val snapped = ((raw * 20f).roundToInt() / 20f).coerceIn(0.85f, 1.30f)
                                            onUpdateFontScale(snapped)
                                        },
                                        valueRange = 0.85f..1.30f,
                                        steps = 8,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("settings_font_scale_slider")
                                    )
                                    Text(
                                        text = "A",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Surface(
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = s.settingsTextPreviewSample,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    )
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                Text(
                                    text = s.settingsFontChoiceLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AppFontChoice.entries.forEach { choice ->
                                        FilterChip(
                                            selected = uiState.fontChoice == choice,
                                            onClick = { onSelectFontChoice(choice) },
                                            label = { Text(s.fontChoiceLabel(choice)) },
                                            modifier = Modifier.testTag("settings_font_${choice.id}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Vehicle & Battery Profile
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = s.settingsVehicleSection,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .tourTarget(TourTargetId.SETTINGS_VEHICLE_PROFILE)
                    ) {
                        Column {
                            SettingsListRow(
                                icon = Icons.Filled.Person,
                                title = s.settingsNameTitle,
                                subtitle = uiState.userName.ifBlank { s.settingsNameEmptySubtitle },
                                testTag = "settings_name_row",
                                onClick = {
                                    onTourInteraction()
                                    showNameDialog = true
                                }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            SettingsListRow(
                                icon = Icons.Filled.ElectricScooter,
                                title = s.settingsScooterTitle,
                                subtitle = uiState.selectedScooter.displayName(s.language),
                                testTag = "settings_scooter_row",
                                onClick = {
                                    onTourInteraction()
                                    onChangeScooterClick()
                                }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            SettingsListRow(
                                icon = Icons.Filled.BatteryChargingFull,
                                title = s.settingsBatteryHealthTitle,
                                subtitle = s.settingsBatteryHealthSubtitle(
                                    ChargingEstimator.formatYears(uiState.batteryAgeYears, s.language),
                                    uiState.batteryHealth.sohPercent,
                                    uiState.batteryHealth.effectiveCapacityWh
                                ),
                                testTag = "settings_battery_health_row",
                                onClick = {
                                    onTourInteraction()
                                    showBatteryHealthSheet = true
                                }
                            )
                        }
                    }
                }
            }

            // 5. Background Music (Collapsible card matching Text Size & Font)
            item {
                val activeBgmLabel = if (uiState.isCustomBgmSelected && uiState.hasCustomBgm) {
                    uiState.customBgmName.ifBlank { s.settingsBgmCustomTitle }
                } else {
                    uiState.selectedBgmTrack.title(s.language)
                }
                val bgmHeaderSubtitle = if (uiState.bgmEnabled) {
                    "${s.settingsBgmOnPrefix} · $activeBgmLabel"
                } else {
                    s.settingsBgmOffSummary
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = s.settingsBgmSection,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.large)
                            .tourTarget(TourTargetId.SETTINGS_BGM_ROW)
                            .testTag("settings_bgm_card")
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        isBgmExpanded = !isBgmExpanded
                                        onTourInteraction()
                                    }
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                                    .testTag("settings_bgm_collapse_toggle"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.GraphicEq,
                                    contentDescription = null,
                                    tint = if (uiState.bgmEnabled) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(22.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = s.settingsBgmCardTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = bgmHeaderSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = if (isBgmExpanded) {
                                        Icons.Filled.KeyboardArrowUp
                                    } else {
                                        Icons.Filled.KeyboardArrowDown
                                    },
                                    contentDescription = if (isBgmExpanded) {
                                        s.collapseDetails
                                    } else {
                                        s.expandDetails
                                    },
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            AnimatedVisibility(
                                visible = isBgmExpanded,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant
                                    )

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onToggleBgm(!uiState.bgmEnabled)
                                                onTourInteraction()
                                            }
                                            .padding(horizontal = 16.dp, vertical = 12.dp)
                                            .testTag("settings_bgm_row"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.MusicNote,
                                            contentDescription = null,
                                            tint = if (uiState.bgmEnabled) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = s.settingsBgmToggleTitle,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = s.settingsBgmToggleSub,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Switch(
                                            checked = uiState.bgmEnabled,
                                            onCheckedChange = { enabled ->
                                                onToggleBgm(enabled)
                                                onTourInteraction()
                                            },
                                            modifier = Modifier.testTag("settings_bgm_switch")
                                        )
                                    }

                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant
                                    )

                            // Built-in Trap 142 BPM track (Cyber Volt)
                            BackgroundMusicTrack.entries.forEach { track ->
                                val isTrackSelected = !uiState.isCustomBgmSelected && uiState.selectedBgmTrack == track
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onSelectBgmTrack(track)
                                            onTourInteraction()
                                        }
                                        .padding(horizontal = 16.dp, vertical = 11.dp)
                                        .testTag("bgm_track_${track.id}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isTrackSelected) {
                                            Icons.Filled.CheckCircle
                                        } else {
                                            Icons.Filled.RadioButtonUnchecked
                                        },
                                        contentDescription = null,
                                        tint = if (isTrackSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = track.title(s.language),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = if (isTrackSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isTrackSelected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                        Text(
                                            text = track.desc(s.language),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Filled.MusicNote,
                                        contentDescription = null,
                                        tint = if (isTrackSelected && uiState.bgmEnabled) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                        },
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                            )

                            // Custom uploaded audio or video track
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(
                                        if (uiState.hasCustomBgm && !uiState.isImportingCustomBgm) {
                                            Modifier.clickable {
                                                onSelectCustomBgm()
                                                onTourInteraction()
                                            }
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                                    .testTag("bgm_custom_upload_section"),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (uiState.isImportingCustomBgm) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            strokeWidth = 2.5.dp
                                        )
                                        Text(
                                            text = s.settingsBgmCustomImporting,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                } else if (uiState.hasCustomBgm) {
                                    val isCustomSelected = uiState.isCustomBgmSelected
                                    val durMin = uiState.customBgmDurationSeconds / 60
                                    val durSec = uiState.customBgmDurationSeconds % 60
                                    val durationFormatted = String.format(
                                        java.util.Locale.US,
                                        "%02d:%02d",
                                        durMin,
                                        durSec
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isCustomSelected) {
                                                Icons.Filled.CheckCircle
                                            } else {
                                                Icons.Filled.RadioButtonUnchecked
                                            },
                                            contentDescription = null,
                                            tint = if (isCustomSelected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = uiState.customBgmName.ifBlank { s.settingsBgmCustomTitle },
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = if (isCustomSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isCustomSelected) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                },
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = s.settingsBgmCustomSavedSub(durationFormatted),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Filled.MusicNote,
                                            contentDescription = null,
                                            tint = if (isCustomSelected && uiState.bgmEnabled) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                            },
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedButton(
                                            onClick = ::launchBgmMediaPicker,
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(40.dp)
                                                .testTag("bgm_change_custom_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.UploadFile,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(s.settingsBgmCustomChangeAction)
                                        }

                                        TextButton(
                                            onClick = {
                                                onDeleteCustomBgm()
                                                onTourInteraction()
                                            },
                                            colors = ButtonDefaults.textButtonColors(
                                                contentColor = MaterialTheme.colorScheme.error
                                            ),
                                            modifier = Modifier
                                                .height(40.dp)
                                                .testTag("bgm_delete_custom_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Delete,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(s.deleteAction)
                                        }
                                    }
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.UploadFile,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = s.settingsBgmCustomTitle,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = s.settingsBgmCustomEmptySub,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = ::launchBgmMediaPicker,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp)
                                            .testTag("bgm_upload_custom_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.UploadFile,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(s.settingsBgmCustomUploadCta)
                                    }
                                }

                                val customErr = uiState.customBgmError
                                if (!customErr.isNullOrBlank()) {
                                    Text(
                                        text = customErr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = s.settingsBgmVolumeLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${(uiState.bgmVolume * 100f).roundToInt()}%",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Slider(
                                    value = uiState.bgmVolume,
                                    onValueChange = { vol ->
                                        onUpdateBgmVolume(vol)
                                        onTourInteraction()
                                    },
                                    valueRange = 0.05f..1.0f,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("settings_bgm_volume_slider")
                                )
                            }
                        }
                    }
                        }
                    }
                }
            }

            // 6. Sound, Silent Mode & Custom Voice Alarm
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = s.settingsSoundSection,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .tourTarget(TourTargetId.SETTINGS_SOUND_SECTION)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onToggleSilentAlarmMode(!uiState.silentAlarmMode)
                                        onTourInteraction()
                                    }
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                                    .testTag("settings_silent_alarm_row"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = if (uiState.silentAlarmMode) {
                                        Icons.Filled.Vibration
                                    } else {
                                        Icons.Filled.NotificationsOff
                                    },
                                    contentDescription = null,
                                    tint = if (uiState.silentAlarmMode) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(22.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = s.settingsSilentTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = s.settingsSilentSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = uiState.silentAlarmMode,
                                    onCheckedChange = { enabled ->
                                        onToggleSilentAlarmMode(enabled)
                                        onTourInteraction()
                                    },
                                    modifier = Modifier.testTag("settings_silent_alarm_switch")
                                )
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )

                            SettingsListRow(
                                icon = if (uiState.isCustomVoiceSelected && uiState.hasCustomVoiceRecording) {
                                    Icons.Filled.Mic
                                } else {
                                    Icons.Filled.MusicNote
                                },
                                title = s.settingsRingtoneSection,
                                subtitle = soundRowSubtitle,
                                testTag = "settings_ringtone_row",
                                onClick = {
                                    onTourInteraction()
                                    showRingtoneSheet = true
                                }
                            )
                        }
                    }
                }
            }

            // 6. Account & Logout
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = s.settingsAccountSection,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .tourTarget(TourTargetId.SETTINGS_LOGOUT_ROW)
                    ) {
                        SettingsListRow(
                            icon = Icons.AutoMirrored.Filled.Logout,
                            title = s.logoutAction,
                            subtitle = s.logoutSubtitle,
                            iconTint = MaterialTheme.colorScheme.error,
                            titleColor = MaterialTheme.colorScheme.error,
                            testTag = "settings_logout_row",
                            onClick = { showLogoutConfirmDialog = true }
                        )
                    }
                }
            }

            // 7. Replay Interactive Tour
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SettingsListRow(
                        icon = Icons.Filled.Explore,
                        title = s.settingsReplayTourTitle,
                        subtitle = s.settingsReplayTourSub,
                        testTag = "settings_replay_tour_row",
                        onClick = onReplayInteractiveTour
                    )
                }
            }
        }
    }

    if (showNameDialog) {
        EditNameDialog(
            initialName = uiState.userName,
            onDismiss = { showNameDialog = false },
            onSave = { newName ->
                onUpdateProfile(
                    newName,
                    uiState.batteryAgeYears,
                    uiState.usageIntensity,
                    uiState.chargingHabit
                )
                showNameDialog = false
            }
        )
    }

    if (showLogoutConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmDialog = false },
            title = { Text(s.logoutDialogTitle) },
            text = { Text(s.logoutDialogBody) },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirmDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.testTag("confirm_logout_button")
                ) {
                    Text(s.logoutAction)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showLogoutConfirmDialog = false }) {
                    Text(s.cancelAction)
                }
            }
        )
    }

    if (showBatteryHealthSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showBatteryHealthSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = s.batteryHealthSheetTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.onboardingYearsUsedLabel,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = ChargingEstimator.formatYears(uiState.batteryAgeYears, s.language),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Slider(
                    value = uiState.batteryAgeYears,
                    onValueChange = { raw ->
                        val stepped = ((raw * 2f).roundToInt() / 2f).coerceIn(0f, 6f)
                        onUpdateProfile(
                            uiState.userName,
                            stepped,
                            uiState.usageIntensity,
                            uiState.chargingHabit
                        )
                    },
                    valueRange = 0f..6f,
                    steps = 11,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_years_slider")
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(0f, 1f, 2f, 3f, 4f, 5f).forEach { yr ->
                        FilterChip(
                            selected = uiState.batteryAgeYears == yr,
                            onClick = {
                                onUpdateProfile(
                                    uiState.userName,
                                    yr,
                                    uiState.usageIntensity,
                                    uiState.chargingHabit
                                )
                            },
                            label = {
                                Text(
                                    if (yr == 0f) s.batteryHealthNewChip
                                    else s.onboardingYearChip(yr.toInt())
                                )
                            }
                        )
                    }
                }

                Text(
                    text = s.onboardingUsageLabel,
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    UsageIntensity.entries.forEach { intensity ->
                        FilterChip(
                            selected = uiState.usageIntensity == intensity,
                            onClick = {
                                onUpdateProfile(
                                    uiState.userName,
                                    uiState.batteryAgeYears,
                                    intensity,
                                    uiState.chargingHabit
                                )
                            },
                            label = { Text(intensity.label(s.language)) }
                        )
                    }
                }

                Text(
                    text = s.onboardingHabitLabel,
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ChargingHabit.entries.forEach { habit ->
                        FilterChip(
                            selected = uiState.chargingHabit == habit,
                            onClick = {
                                onUpdateProfile(
                                    uiState.userName,
                                    uiState.batteryAgeYears,
                                    uiState.usageIntensity,
                                    habit
                                )
                            },
                            label = { Text(habit.label(s.language)) }
                        )
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = s.onboardingSohTitle(uiState.selectedScooter.chemistry.shortName(s.language)),
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "${uiState.batteryHealth.sohPercent}%",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { uiState.batteryHealth.sohPercent / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Text(
                            text = s.onboardingDegradationNote(
                                uiState.batteryHealth.degradationPercent,
                                uiState.batteryHealth.effectiveCapacityWh
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (uiState.batteryHealth.estimatedCycles > 0) {
                            Text(
                                text = s.batteryHealthCyclesSummary(
                                    uiState.batteryHealth.estimatedCycles,
                                    uiState.batteryHealth.calendarFadePercent,
                                    uiState.batteryHealth.cycleFadePercent
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showRingtoneSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = {
                onStopRingtonePreview()
                onCancelVoiceRecording()
                onClearVoiceError()
                showRingtoneSheet = false
            },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = s.settingsRingtoneSection,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = s.settingsRingtoneHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                VoiceAlarmRecorderCard(
                    uiState = uiState,
                    micPermissionDenied = micPermissionDenied,
                    onSelectCustomVoice = onSelectCustomVoice,
                    onStartRecording = ::requestMicAndRecord,
                    onStopRecording = onStopVoiceRecording,
                    onCancelRecording = onCancelVoiceRecording,
                    onDeleteRecording = onDeleteCustomVoice,
                    onTogglePreview = onToggleCustomVoicePreview
                )

                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = s.systemRingtonesLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                AlarmRingtone.entries.forEach { ringtone ->
                    val isSelected = !uiState.isCustomVoiceSelected && uiState.selectedRingtone == ringtone
                    val isPreviewing = uiState.previewingRingtoneId == ringtone.id

                    Surface(
                        onClick = { onSelectRingtone(ringtone) },
                        shape = MaterialTheme.shapes.medium,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                        border = if (isSelected) {
                            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                        } else {
                            null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ringtone_item_${ringtone.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (isSelected) {
                                    Icons.Filled.CheckCircle
                                } else {
                                    Icons.Filled.RadioButtonUnchecked
                                },
                                contentDescription = null,
                                tint = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ringtone.title(s.language),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                                Text(
                                    text = ringtone.desc(s.language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            FilledTonalIconButton(
                                onClick = { onToggleRingtonePreview(ringtone) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("preview_ringtone_${ringtone.id}")
                            ) {
                                Icon(
                                    imageVector = if (isPreviewing) {
                                        Icons.Filled.Stop
                                    } else {
                                        Icons.Filled.PlayArrow
                                    },
                                    contentDescription = if (isPreviewing) {
                                        s.ringtoneStopPreview
                                    } else {
                                        s.ringtonePreview
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceAlarmRecorderCard(
    uiState: ChargingUiState,
    micPermissionDenied: Boolean,
    onSelectCustomVoice: () -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onCancelRecording: () -> Unit,
    onDeleteRecording: () -> Unit,
    onTogglePreview: () -> Unit
) {
    val s = appStrings
    val isSelected = uiState.isCustomVoiceSelected && uiState.hasCustomVoiceRecording
    val isPreviewing = uiState.previewingRingtoneId == AlarmRingtone.CUSTOM_VOICE_ID

    Surface(
        shape = MaterialTheme.shapes.large,
        color = when {
            uiState.isRecordingVoice -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
            isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
            else -> MaterialTheme.colorScheme.surfaceContainerHigh
        },
        border = when {
            uiState.isRecordingVoice -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.error)
            isSelected -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
            else -> null
        },
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .then(
                if (!uiState.isRecordingVoice && uiState.hasCustomVoiceRecording) {
                    Modifier.clickable(onClick = onSelectCustomVoice)
                } else {
                    Modifier
                }
            )
            .testTag("custom_voice_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (uiState.isRecordingVoice) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.GraphicEq,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.voiceRecordingProgress(
                                uiState.recordingVoiceSeconds,
                                VoiceRecorderManager.MAX_DURATION_SECONDS
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = s.voiceRecordingHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = {
                        (uiState.recordingVoiceSeconds.toFloat() /
                            VoiceRecorderManager.MAX_DURATION_SECONDS.toFloat()).coerceIn(0f, 1f)
                    },
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancelRecording,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cancel_voice_recording_button")
                    ) {
                        Text(s.cancelAction)
                    }
                    Button(
                        onClick = onStopRecording,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stop_save_voice_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Stop,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.voiceStopAndSave)
                    }
                }
            } else if (uiState.hasCustomVoiceRecording) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (isSelected) {
                            Icons.Filled.CheckCircle
                        } else {
                            Icons.Filled.RadioButtonUnchecked
                        },
                        contentDescription = null,
                        tint = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.voiceAlarmTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = s.voiceSavedSub(uiState.customVoiceDurationSeconds),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    FilledTonalIconButton(
                        onClick = onTogglePreview,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("preview_custom_voice")
                    ) {
                        Icon(
                            imageVector = if (isPreviewing) {
                                Icons.Filled.Stop
                            } else {
                                Icons.Filled.PlayArrow
                            },
                            contentDescription = if (isPreviewing) {
                                s.ringtoneStopPreview
                            } else {
                                s.ringtonePreview
                            }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onStartRecording,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("rerecord_voice_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.voiceRerecord)
                    }
                    TextButton(
                        onClick = onDeleteRecording,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier.testTag("delete_voice_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(s.deleteAction)
                    }
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.voiceRecordCtaTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = s.voiceRecordCtaSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Button(
                    onClick = onStartRecording,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("record_voice_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(s.voiceStartRecording)
                }
            }

            if (micPermissionDenied) {
                Text(
                    text = s.voiceMicDeniedError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            } else if (uiState.voiceRecorderError != null) {
                Text(
                    text = uiState.voiceRecorderError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun SettingsListRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = titleColor,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EditNameDialog(
    initialName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val s = appStrings
    var name by remember { mutableStateOf(initialName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.onboardingNameLabel) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text(s.onboardingNameHint) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_name_input")
            )
        },
        confirmButton = {
            Button(onClick = { onSave(name.trim()) }) {
                Text(s.saveShortAction)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text(s.cancelAction)
            }
        }
    )
}
