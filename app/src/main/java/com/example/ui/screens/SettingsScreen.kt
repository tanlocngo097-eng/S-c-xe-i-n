package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.alarm.VoiceRecorderManager
import com.example.data.AlarmRingtone
import com.example.data.AppThemeMode
import com.example.data.ChargingEstimator
import com.example.data.ChargingHabit
import com.example.data.UsageIntensity
import com.example.ui.ChargingUiState
import java.util.Locale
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
    onChangeScooterClick: () -> Unit,
    onSelectRingtone: (AlarmRingtone) -> Unit,
    onToggleRingtonePreview: (AlarmRingtone) -> Unit,
    onStopRingtonePreview: () -> Unit,
    onToggleSilentAlarmMode: (Boolean) -> Unit,
    onSelectCustomVoice: () -> Unit,
    onStartVoiceRecording: () -> Unit,
    onStopVoiceRecording: () -> Unit,
    onCancelVoiceRecording: () -> Unit,
    onDeleteCustomVoice: () -> Unit,
    onToggleCustomVoicePreview: () -> Unit,
    onClearVoiceError: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showNameDialog by remember { mutableStateOf(false) }
    var showBatteryHealthSheet by remember { mutableStateOf(false) }
    var showRingtoneSheet by remember { mutableStateOf(false) }
    var showLogoutConfirmDialog by remember { mutableStateOf(false) }
    var micPermissionDenied by remember { mutableStateOf(false) }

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
        uiState.silentAlarmMode -> "Đang tắt nhạc chuông · Vẫn có thể chọn sẵn âm báo"
        uiState.isCustomVoiceSelected && uiState.hasCustomVoiceRecording ->
            "Giọng nói của bạn (${uiState.customVoiceDurationSeconds} giây) · Tự ghi âm nhắc rút sạc"
        else -> "${uiState.selectedRingtone.titleVi} · ${uiState.selectedRingtone.descVi}"
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.nav_settings),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // 1. Clean Segmented Theme Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Giao diện hiển thị",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        AppThemeMode.entries.forEachIndexed { index, mode ->
                            val shortLabel = when (mode) {
                                AppThemeMode.LIGHT -> "Sáng"
                                AppThemeMode.DARK -> "Tối"
                                AppThemeMode.SYSTEM -> "Hệ thống"
                            }
                            SegmentedButton(
                                selected = uiState.themeMode == mode,
                                onClick = { onSelectThemeMode(mode) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = AppThemeMode.entries.size
                                ),
                                modifier = Modifier.testTag("theme_mode_${mode.id}")
                            ) {
                                Text(shortLabel)
                            }
                        }
                    }
                }
            }

            // 2. Xe & Hồ sơ pin (Grouped Clean List Rows)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Xe & Hồ sơ pin",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            SettingsListRow(
                                icon = Icons.Filled.Person,
                                title = "Tên của bạn",
                                subtitle = uiState.userName.ifBlank { "Chưa đặt tên · Nhấn để nhập" },
                                testTag = "settings_name_row",
                                onClick = { showNameDialog = true }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            SettingsListRow(
                                icon = Icons.Filled.ElectricScooter,
                                title = "Xe đang sử dụng",
                                subtitle = uiState.selectedScooter.name,
                                testTag = "settings_scooter_row",
                                onClick = onChangeScooterClick
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            SettingsListRow(
                                icon = Icons.Filled.BatteryChargingFull,
                                title = "Độ chai & Tuổi thọ pin",
                                subtitle = "${ChargingEstimator.formatYearsVi(uiState.batteryAgeYears)} · Sức khỏe ${uiState.batteryHealth.sohPercent}% (${uiState.batteryHealth.effectiveCapacityWh} Wh)",
                                testTag = "settings_battery_health_row",
                                onClick = { showBatteryHealthSheet = true }
                            )
                        }
                    }
                }
            }

            // 3. Âm thanh, Chế độ im lặng & Giọng nói báo rút sạc
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Âm thanh & Thông báo",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleSilentAlarmMode(!uiState.silentAlarmMode) }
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
                                        text = stringResource(R.string.silent_alarm_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = stringResource(R.string.silent_alarm_subtitle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = uiState.silentAlarmMode,
                                    onCheckedChange = onToggleSilentAlarmMode,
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
                                title = stringResource(R.string.settings_ringtone_section),
                                subtitle = soundRowSubtitle,
                                testTag = "settings_ringtone_row",
                                onClick = { showRingtoneSheet = true }
                            )
                        }
                    }
                }
            }

            // 4. Tài khoản & Đăng xuất
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Tài khoản & Phiên sử dụng",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SettingsListRow(
                            icon = Icons.AutoMirrored.Filled.Logout,
                            title = stringResource(R.string.logout_action),
                            subtitle = stringResource(R.string.logout_subtitle),
                            iconTint = MaterialTheme.colorScheme.error,
                            titleColor = MaterialTheme.colorScheme.error,
                            testTag = "settings_logout_row",
                            onClick = { showLogoutConfirmDialog = true }
                        )
                    }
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
            title = { Text("Đăng xuất hồ sơ?") },
            text = {
                Text(
                    "Ứng dụng sẽ đặt lại tên, hồ sơ pin và dừng đồng hồ hẹn giờ hiện tại (nếu có) để bạn quay về màn hình thiết lập người dùng mới."
                )
            },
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
                    Text(stringResource(R.string.logout_action))
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showLogoutConfirmDialog = false }) {
                    Text(stringResource(R.string.cancel_action))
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
                    text = "Hồ sơ độ chai pin",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Thời gian đã sử dụng",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = ChargingEstimator.formatYearsVi(uiState.batteryAgeYears),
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
                            label = { Text(if (yr == 0f) "Mới" else "${yr.toInt()} năm") }
                        )
                    }
                }

                Text(
                    text = "Tần suất di chuyển hằng ngày",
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
                            label = { Text(intensity.labelVi) }
                        )
                    }
                }

                Text(
                    text = "Thói quen sạc pin",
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
                            label = { Text(habit.labelVi) }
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
                                text = "Sức khỏe pin (${uiState.selectedScooter.chemistry.shortLabel})",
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
                            text = stringResource(
                                R.string.battery_degradation_note,
                                uiState.batteryHealth.degradationPercent,
                                uiState.batteryHealth.effectiveCapacityWh
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (uiState.batteryHealth.estimatedCycles > 0) {
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "~%d chu kỳ · Thời gian: -%.1f%% · Chu kỳ sạc: -%.1f%%",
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
                    text = stringResource(R.string.settings_ringtone_section),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.settings_ringtone_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Custom Voice Recording Card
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
                    text = "Nhạc chuông hệ thống",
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
                                    text = ringtone.titleVi,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                                Text(
                                    text = ringtone.descVi,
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
                                        stringResource(R.string.ringtone_stop_preview)
                                    } else {
                                        stringResource(R.string.ringtone_preview)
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
                            text = String.format(
                                Locale.US,
                                "Đang ghi âm · 00:%02d / 00:%02d",
                                uiState.recordingVoiceSeconds,
                                VoiceRecorderManager.MAX_DURATION_SECONDS
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Nói lời nhắc của bạn (VD: \"Xe đầy pin rồi, rút sạc ngay nhé!\")",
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
                        Text(stringResource(R.string.cancel_action))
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
                        Text("Dừng & Lưu")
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
                            text = stringResource(R.string.voice_alarm_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Bản ghi âm ${uiState.customVoiceDurationSeconds} giây · Phát lặp lại khi báo sạc",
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
                                stringResource(R.string.ringtone_stop_preview)
                            } else {
                                stringResource(R.string.ringtone_preview)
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
                        Text("Ghi âm lại")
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
                        Text(stringResource(R.string.delete_action))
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
                            text = "Tự ghi âm giọng nói báo sạc",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Thu âm lời nhắc của chính bạn (tối đa 30 giây) để phát khi xe sạc xong.",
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
                    Text("Bắt đầu ghi âm giọng nói")
                }
            }

            if (micPermissionDenied) {
                Text(
                    text = "Bạn cần cấp quyền Micro để ghi âm giọng nói làm chuông báo rút sạc.",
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
    var name by remember { mutableStateOf(initialName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.onboarding_name_label)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text(stringResource(R.string.onboarding_name_hint)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_name_input")
            )
        },
        confirmButton = {
            Button(onClick = { onSave(name.trim()) }) {
                Text("Lưu")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel_action))
            }
        }
    )
}
