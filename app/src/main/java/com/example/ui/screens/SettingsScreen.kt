package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ElectricScooter
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalIconButton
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
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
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
    modifier: Modifier = Modifier
) {
    var showNameDialog by remember { mutableStateOf(false) }
    var showBatteryHealthSheet by remember { mutableStateOf(false) }
    var showRingtoneSheet by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            onStopRingtonePreview()
        }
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

            // 3. Nhạc chuông báo rút sạc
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
                        SettingsListRow(
                            icon = Icons.Filled.MusicNote,
                            title = stringResource(R.string.settings_ringtone_section),
                            subtitle = "${uiState.selectedRingtone.titleVi} · ${uiState.selectedRingtone.descVi}",
                            testTag = "settings_ringtone_row",
                            onClick = { showRingtoneSheet = true }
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
                showRingtoneSheet = false
            },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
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

                AlarmRingtone.entries.forEach { ringtone ->
                    val isSelected = uiState.selectedRingtone == ringtone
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
private fun SettingsListRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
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
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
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
