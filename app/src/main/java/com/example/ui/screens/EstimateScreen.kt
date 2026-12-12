package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ElectricScooter
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BatteryChemistry
import com.example.data.ChargingEstimator
import com.example.data.ElectricScooter
import com.example.data.TimerPhase
import com.example.ui.ChargingUiState
import com.example.ui.components.CustomChargerPowerDialog
import com.example.ui.components.GameTourStepSpec
import com.example.ui.components.TourTargetId
import com.example.ui.components.tourTarget
import com.example.ui.i18n.appStrings
import com.example.ui.theme.bannerStyle
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EstimateScreen(
    uiState: ChargingUiState,
    onChangeScooterClick: () -> Unit,
    onSelectBatteryPack: (String) -> Unit,
    onSelectChargerWatts: (Int) -> Unit,
    onResetDefaultCharger: () -> Unit,
    onStartPercentChange: (Int) -> Unit,
    onTargetPercentChange: (Int) -> Unit,
    onStartCountdownClick: () -> Unit,
    onOpenActiveTimerClick: () -> Unit,
    activeTourStep: GameTourStepSpec? = null,
    onTourInteraction: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val s = appStrings
    var showChargerDialog by remember { mutableStateOf(false) }
    var editingPercentField by remember { mutableStateOf<PercentEditTarget?>(null) }
    val listState = rememberLazyListState()

    LaunchedEffect(activeTourStep) {
        val scrollIdx = activeTourStep?.scrollIndex
        if (activeTourStep != null && activeTourStep.requiredRoute == "estimate" && scrollIdx != null) {
            listState.animateScrollToItem(scrollIdx)
        }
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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                BrandHeroBannerCard(
                    userName = uiState.userName,
                    scooter = uiState.selectedScooter,
                    hasActiveTimer = uiState.timerPhase == TimerPhase.RUNNING ||
                        uiState.timerPhase == TimerPhase.PAUSED,
                    remainingSeconds = uiState.remainingSeconds,
                    onOpenActiveTimerClick = onOpenActiveTimerClick
                )
            }

            item {
                CompactScooterChargerCard(
                    uiState = uiState,
                    onChangeScooterClick = onChangeScooterClick,
                    onSelectBatteryPack = { packId ->
                        onSelectBatteryPack(packId)
                        onTourInteraction()
                    },
                    onSelectChargerWatts = { watts ->
                        onSelectChargerWatts(watts)
                        onTourInteraction()
                    },
                    onOpenCustomCharger = { showChargerDialog = true },
                    modifier = Modifier.tourTarget(TourTargetId.ESTIMATE_SCOOTER_CARD)
                )
            }

            item {
                StreamlinedBatteryRangeCard(
                    startPercent = uiState.startPercent,
                    targetPercent = uiState.targetPercent,
                    onStartPercentChange = { pct ->
                        onStartPercentChange(pct)
                        onTourInteraction()
                    },
                    onTargetPercentChange = { pct ->
                        onTargetPercentChange(pct)
                        onTourInteraction()
                    },
                    onEditStartClick = { editingPercentField = PercentEditTarget.START },
                    onEditTargetClick = { editingPercentField = PercentEditTarget.TARGET },
                    modifier = Modifier.tourTarget(TourTargetId.ESTIMATE_BATTERY_RANGE)
                )
            }

            item {
                HeroEstimateActionCard(
                    uiState = uiState,
                    onStartCountdownClick = onStartCountdownClick,
                    modifier = Modifier.tourTarget(TourTargetId.ESTIMATE_HERO_ACTION)
                )
            }

            item {
                ChargingDetailsAndTipsCard(uiState = uiState)
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }

    if (showChargerDialog) {
        CustomChargerPowerDialog(
            currentWatts = uiState.activeChargerWatts,
            defaultWatts = uiState.selectedScooter.defaultChargerWatts,
            onDismiss = { showChargerDialog = false },
            onConfirm = onSelectChargerWatts,
            onResetDefault = onResetDefaultCharger
        )
    }

    val activeEdit = editingPercentField
    if (activeEdit != null) {
        PercentInputDialog(
            title = if (activeEdit == PercentEditTarget.START) {
                s.currentBatteryLabel
            } else {
                s.targetBatteryLabel
            },
            initialValue = if (activeEdit == PercentEditTarget.START) {
                uiState.startPercent
            } else {
                uiState.targetPercent
            },
            minAllowed = if (activeEdit == PercentEditTarget.START) 0 else 1,
            maxAllowed = if (activeEdit == PercentEditTarget.START) 99 else 100,
            onDismiss = { editingPercentField = null },
            onConfirm = { newVal ->
                if (activeEdit == PercentEditTarget.START) {
                    onStartPercentChange(newVal)
                } else {
                    onTargetPercentChange(newVal)
                }
                editingPercentField = null
            }
        )
    }
}

private enum class PercentEditTarget { START, TARGET }

@Composable
private fun BrandHeroBannerCard(
    userName: String,
    scooter: ElectricScooter,
    hasActiveTimer: Boolean,
    remainingSeconds: Long,
    onOpenActiveTimerClick: () -> Unit
) {
    val s = appStrings
    val style = scooter.brand.bannerStyle()
    val tagline = s.brandTagline(scooter.brand)

    Surface(
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("brand_hero_banner")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 82.dp)
        ) {
            Crossfade(
                targetState = style,
                animationSpec = tween(durationMillis = 300),
                label = "brand_banner_crossfade",
                modifier = Modifier.matchParentSize()
            ) { activeStyle ->
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = activeStyle.bannerResId),
                        contentDescription = tagline,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        activeStyle.scrimLeft,
                                        activeStyle.scrimMid,
                                        activeStyle.scrimRight
                                    )
                                )
                            )
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = style.badgeBg
                    ) {
                        Text(
                            text = tagline,
                            style = MaterialTheme.typography.labelSmall,
                            color = style.badgeText,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }

                    Text(
                        text = if (userName.isNotBlank()) {
                            s.greetingUser(userName)
                        } else {
                            s.appName
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                AnimatedVisibility(visible = hasActiveTimer) {
                    Surface(
                        onClick = onOpenActiveTimerClick,
                        shape = RoundedCornerShape(50),
                        color = style.badgeBg,
                        contentColor = style.badgeText,
                        modifier = Modifier
                            .padding(start = 10.dp)
                            .testTag("active_timer_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = ChargingEstimator.formatCountdownClock(remainingSeconds),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroEstimateActionCard(
    uiState: ChargingUiState,
    onStartCountdownClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = appStrings
    val estimate = uiState.estimate
    val isValidRange = uiState.targetPercent > uiState.startPercent
    val deltaPct = (uiState.targetPercent - uiState.startPercent).coerceAtLeast(0)

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
        modifier = modifier
            .fillMaxWidth()
            .testTag("estimate_summary_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.estimateCardTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = ChargingEstimator.formatDuration(estimate.totalSeconds, s.language),
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("estimated_duration_text")
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = s.unplugAtClock(ChargingEstimator.formatClockTime(uiState.estimatedFinishEpochMs)),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = s.estimatedCostLine(ChargingEstimator.formatVnd(estimate.estimatedCostVnd, s.language)),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = onStartCountdownClick,
                enabled = isValidRange,
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("start_charging_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Timer,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = s.startChargingTimer,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Text(
                text = s.estimateFormulaSummary(
                    deltaPct,
                    estimate.includesPreChargePhase,
                    uiState.activeAlarmSoundTitle(s.language)
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ChargingDetailsAndTipsCard(uiState: ChargingUiState) {
    val s = appStrings
    val estimate = uiState.estimate
    val deltaPct = (uiState.targetPercent - uiState.startPercent).coerceAtLeast(0)
    val capWh = uiState.batteryHealth.effectiveCapacityWh
    val chemistry = uiState.selectedScooter.chemistry
    var expanded by remember { mutableStateOf(false) }

    val careTips = remember(chemistry, s.language) {
        s.careTips(chemistry)
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("charging_details_bottom_section")
    ) {
        Surface(
            onClick = { expanded = !expanded },
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("toggle_details_button")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.detailsTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = s.detailsSubtitle(estimate.energyDrawnKwh, chemistry.shortName(s.language)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (expanded) {
                        Icons.Filled.KeyboardArrowUp
                    } else {
                        Icons.Filled.KeyboardArrowDown
                    },
                    contentDescription = if (expanded) s.collapseDetails else s.expandDetails,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = s.estCostCardTitle,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = ChargingEstimator.formatVnd(estimate.estimatedCostVnd, s.language),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.testTag("estimated_cost_value")
                                    )
                                    Text(
                                        text = s.estCostUnitLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = s.energyDrawnTitle,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = String.format(Locale.US, "+%.2f kWh", estimate.energyDrawnKwh),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = s.energyDrawnSub,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        DetailInfoRow(
                            label = s.optimalFormulaLabel,
                            value = "($deltaPct% × ${ChargingEstimator.formatNumber(capWh, s.language)} Wh) ÷ ${uiState.activeChargerWatts} W",
                            modifier = Modifier.testTag("estimate_formula_text")
                        )
                        if (estimate.includesPreChargePhase) {
                            DetailInfoRow(
                                label = s.preChargeBufferLabel,
                                value = "+${ChargingEstimator.formatDuration(estimate.preChargeExtraSeconds, s.language)}"
                            )
                        }
                        if (uiState.batteryHealth.degradationPercent > 0) {
                            DetailInfoRow(
                                label = s.batteryCalibrationLabel,
                                value = s.batteryRemainingLabel(
                                    uiState.batteryHealth.sohPercent,
                                    ChargingEstimator.formatNumber(capWh, s.language)
                                )
                            )
                        }
                        DetailInfoRow(
                            label = s.alarmSoundRowLabel,
                            value = uiState.activeAlarmSoundTitle(s.language)
                        )

                        if (estimate.includesPreChargePhase) {
                            val lowSocNote = if (chemistry == BatteryChemistry.LEAD_ACID) {
                                s.lowSocNoteLeadAcid
                            } else {
                                s.lowSocNoteLithium
                            }
                            Text(
                                text = lowSocNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (estimate.includesTaperPhase) {
                            Text(
                                text = s.taperNoticeBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lightbulb,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = s.tipsCardTitle(chemistry.shortName(s.language)),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = s.chemistryPrimaryTip(chemistry),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        )

                        careTips.forEach { tip ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(16.dp)
                                )
                                Text(
                                    text = tip,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
private fun DetailInfoRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompactScooterChargerCard(
    uiState: ChargingUiState,
    onChangeScooterClick: () -> Unit,
    onSelectBatteryPack: (String) -> Unit,
    onSelectChargerWatts: (Int) -> Unit,
    onOpenCustomCharger: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = appStrings
    val scooter = uiState.selectedScooter
    val activeCapWh = uiState.activeNominalCapacityWh

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
            .fillMaxWidth()
            .testTag("selected_scooter_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.ElectricScooter,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = scooter.displayName(s.language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val sohSuffix = if (uiState.batteryHealth.degradationPercent > 0) {
                        " · ${uiState.batteryHealth.sohPercent}% SoH"
                    } else {
                        ""
                    }
                    Text(
                        text = "${ChargingEstimator.formatNumber(activeCapWh, s.language)} Wh · ${scooter.chemistry.shortName(s.language)} · ${s.chargerChip(uiState.activeChargerWatts)}$sohSuffix",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                FilledTonalButton(
                    onClick = onChangeScooterClick,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("change_scooter_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SwapHoriz,
                        contentDescription = null,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(end = 4.dp)
                    )
                    Text(s.changeScooterAction)
                }
            }

            scooter.dualBatteryConfig?.let { dualConfig ->
                if (!dualConfig.chargesSimultaneously) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.testTag("dual_battery_section")
                    ) {
                        Text(
                            text = s.dualBatteryPrompt,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            dualConfig.packs.forEach { pack ->
                                val selected = uiState.activePackOption?.id == pack.id
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectBatteryPack(pack.id) },
                                    label = { Text("${pack.label(s.language)} · ${pack.specLabel}") },
                                    modifier = Modifier.testTag("battery_pack_${pack.id}")
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = "${s.dualBatterySimultaneousPrefix}${s.localizeDualNote(dualConfig.noteVi, dualConfig.noteEn)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("dual_battery_section")
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FilterChip(
                    selected = uiState.activeChargerWatts == scooter.defaultChargerWatts,
                    onClick = { onSelectChargerWatts(scooter.defaultChargerWatts) },
                    label = { Text(s.chargerChip(scooter.defaultChargerWatts)) }
                )
                scooter.optionalFastChargerWatts?.let { fastWatts ->
                    FilterChip(
                        selected = uiState.activeChargerWatts == fastWatts,
                        onClick = { onSelectChargerWatts(fastWatts) },
                        label = { Text(s.fastChargerChip(fastWatts)) }
                    )
                }
                FilterChip(
                    selected = uiState.isCustomChargerOverride &&
                        uiState.activeChargerWatts != scooter.optionalFastChargerWatts,
                    onClick = onOpenCustomCharger,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                    },
                    label = {
                        if (uiState.isCustomChargerOverride &&
                            uiState.activeChargerWatts != scooter.optionalFastChargerWatts
                        ) {
                            Text("${uiState.activeChargerWatts}W")
                        } else {
                            Text(s.customChip)
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StreamlinedBatteryRangeCard(
    startPercent: Int,
    targetPercent: Int,
    onStartPercentChange: (Int) -> Unit,
    onTargetPercentChange: (Int) -> Unit,
    onEditStartClick: () -> Unit,
    onEditTargetClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = appStrings
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BatteryDualSegmentBar(
                startPercent = startPercent,
                targetPercent = targetPercent
            )

            CompactPercentSliderRow(
                label = s.currentBatteryLabel,
                percent = startPercent,
                minVal = 0,
                maxVal = 99,
                accentColor = MaterialTheme.colorScheme.secondary,
                testTagPrefix = "start_percent",
                onPercentChange = onStartPercentChange,
                onTapNumericValue = onEditStartClick
            )

            CompactPercentSliderRow(
                label = s.targetBatteryLabel,
                percent = targetPercent,
                minVal = 1,
                maxVal = 100,
                accentColor = MaterialTheme.colorScheme.primary,
                testTagPrefix = "target_percent",
                onPercentChange = onTargetPercentChange,
                onTapNumericValue = onEditTargetClick
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FilterChip(
                    selected = targetPercent == 80,
                    onClick = { onTargetPercentChange(80) },
                    label = { Text(s.preset80Recommended) },
                    modifier = Modifier.testTag("preset_80_chip")
                )
                FilterChip(
                    selected = targetPercent == 90,
                    onClick = { onTargetPercentChange(90) },
                    label = { Text(s.preset90Balanced) }
                )
                FilterChip(
                    selected = targetPercent == 100,
                    onClick = { onTargetPercentChange(100) },
                    label = { Text(s.preset100Full) }
                )
            }
        }
    }
}

@Composable
private fun BatteryDualSegmentBar(
    startPercent: Int,
    targetPercent: Int
) {
    val s = appStrings
    val startFrac = (startPercent / 100f).coerceIn(0f, 1f)
    val addedFrac = ((targetPercent - startPercent).coerceAtLeast(0) / 100f).coerceIn(0f, 1f - startFrac)
    val emptyFrac = (1f - startFrac - addedFrac).coerceAtLeast(0f)

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                if (startFrac > 0f) {
                    Box(
                        modifier = Modifier
                            .weight(startFrac)
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f))
                    )
                }
                if (addedFrac > 0f) {
                    Box(
                        modifier = Modifier
                            .weight(addedFrac)
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
                if (emptyFrac > 0f) {
                    Spacer(modifier = Modifier.weight(emptyFrac))
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = s.barCurrentLabel(startPercent),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = s.barAddingLabel((targetPercent - startPercent).coerceAtLeast(0)),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = s.barTargetLabel(targetPercent),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CompactPercentSliderRow(
    label: String,
    percent: Int,
    minVal: Int,
    maxVal: Int,
    accentColor: Color,
    testTagPrefix: String,
    onPercentChange: (Int) -> Unit,
    onTapNumericValue: () -> Unit
) {
    val s = appStrings
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = { onPercentChange((percent - 1).coerceAtLeast(minVal)) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("${testTagPrefix}_minus")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = s.decreaseLabel(label),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accentColor.copy(alpha = 0.14f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onTapNumericValue)
                        .testTag("${testTagPrefix}_value")
                ) {
                    Text(
                        text = "$percent%",
                        style = MaterialTheme.typography.titleMedium,
                        color = accentColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                IconButton(
                    onClick = { onPercentChange((percent + 1).coerceAtMost(maxVal)) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("${testTagPrefix}_plus")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = s.increaseLabel(label),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Slider(
            value = percent.toFloat(),
            onValueChange = { onPercentChange(it.roundToInt()) },
            valueRange = minVal.toFloat()..maxVal.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("${testTagPrefix}_slider")
        )
    }
}

@Composable
private fun PercentInputDialog(
    title: String,
    initialValue: Int,
    minAllowed: Int,
    maxAllowed: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val s = appStrings
    var text by remember { mutableStateOf(initialValue.toString()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { input ->
                        text = input.filter { it.isDigit() }.take(3)
                        error = null
                    },
                    suffix = { Text("%") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error != null) {
                    Text(
                        text = error.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = text.toIntOrNull()
                    if (value == null || value !in minAllowed..maxAllowed) {
                        error = s.percentDialogRangeError(minAllowed, maxAllowed)
                    } else {
                        onConfirm(value)
                    }
                }
            ) {
                Text(s.confirmAction)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text(s.cancelAction)
            }
        }
    )
}
