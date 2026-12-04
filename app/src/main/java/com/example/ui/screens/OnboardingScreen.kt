package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ElectricScooter
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChargingEstimator
import com.example.data.ChargingHabit
import com.example.data.ElectricScooter
import com.example.data.EvBrand
import com.example.data.UsageIntensity
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    scooters: List<ElectricScooter>,
    initialScooter: ElectricScooter,
    onComplete: (
        userName: String,
        scooterId: String,
        batteryAgeYears: Float,
        usageIntensity: UsageIntensity,
        chargingHabit: ChargingHabit
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var userName by remember { mutableStateOf("") }
    var selectedBrand by remember { mutableStateOf<EvBrand?>(null) }
    var studentOnly by remember { mutableStateOf(false) }
    var ebikeOnly by remember { mutableStateOf(false) }
    var selectedScooter by remember { mutableStateOf(initialScooter) }
    var batteryAgeYears by remember { mutableFloatStateOf(0f) }
    var usageIntensity by remember { mutableStateOf(UsageIntensity.MODERATE) }
    var chargingHabit by remember { mutableStateOf(ChargingHabit.FULL_100) }

    val filteredScooters = remember(scooters, selectedBrand, studentOnly, ebikeOnly) {
        scooters.filter { scooter ->
            val brandOk = selectedBrand == null || scooter.brand == selectedBrand
            val studentOk = !studentOnly || scooter.isStudent16Plus
            val ebikeOk = !ebikeOnly || scooter.isEbike
            brandOk && studentOk && ebikeOk
        }
    }

    val healthInfo = remember(selectedScooter, batteryAgeYears, usageIntensity, chargingHabit) {
        ChargingEstimator.estimateBatteryHealth(
            nominalCapacityWh = selectedScooter.batteryCapacityWh,
            chemistry = selectedScooter.chemistry,
            yearsUsed = batteryAgeYears,
            usageIntensity = usageIntensity,
            chargingHabit = chargingHabit
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_ev_hero_1796377279703),
                            contentDescription = stringResource(R.string.onboarding_welcome_title),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0x990A1722), Color(0xE60A1722))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Text(
                                text = stringResource(R.string.onboarding_welcome_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.onboarding_welcome_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFE2E8F0)
                            )
                        }
                    }
                }
            }

            // 1. User Name
            item {
                OutlinedCard(
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(R.string.onboarding_name_label),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedTextField(
                            value = userName,
                            onValueChange = { userName = it },
                            placeholder = { Text(stringResource(R.string.onboarding_name_hint)) },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_name_input")
                        )
                    }
                }
            }

            // 2. Scooter Ownership
            item {
                OutlinedCard(
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ElectricScooter,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(R.string.onboarding_scooter_label),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedBrand == null && !studentOnly && !ebikeOnly,
                                    onClick = {
                                        studentOnly = false
                                        ebikeOnly = false
                                        selectedBrand = null
                                    },
                                    label = { Text(stringResource(R.string.brand_all)) }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = ebikeOnly,
                                    onClick = { ebikeOnly = !ebikeOnly },
                                    label = { Text("Xe đạp điện") }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = studentOnly,
                                    onClick = { studentOnly = !studentOnly },
                                    label = { Text("Học sinh 16+") }
                                )
                            }
                            items(EvBrand.entries) { brand ->
                                if (brand != EvBrand.OTHER) {
                                    FilterChip(
                                        selected = selectedBrand == brand,
                                        onClick = {
                                            selectedBrand = if (selectedBrand == brand) null else brand
                                        },
                                        label = { Text(brand.displayName) }
                                    )
                                }
                            }
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(filteredScooters, key = { it.id }) { scooter ->
                                val isSelected = scooter.id == selectedScooter.id
                                Surface(
                                    onClick = { selectedScooter = scooter },
                                    shape = MaterialTheme.shapes.medium,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outline
                                        }
                                    ),
                                    modifier = Modifier
                                        .width(210.dp)
                                        .testTag("onboarding_scooter_${scooter.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = scooter.brand.displayName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = scooter.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 2
                                        )
                                        Text(
                                            text = "${scooter.batteryCapacityWh}Wh · ${scooter.defaultChargerWatts}W",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Battery Age, Usage Intensity, Habit & SoH Estimate
            item {
                OutlinedCard(
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.BatteryChargingFull,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(R.string.onboarding_years_label),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Thời gian đã sử dụng",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = ChargingEstimator.formatYearsVi(batteryAgeYears),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Slider(
                            value = batteryAgeYears,
                            onValueChange = { raw ->
                                batteryAgeYears = ((raw * 2f).roundToInt() / 2f).coerceIn(0f, 6f)
                            },
                            valueRange = 0f..6f,
                            steps = 11,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_years_slider")
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(0f, 1f, 2f, 3f, 4f).forEach { yr ->
                                FilterChip(
                                    selected = batteryAgeYears == yr,
                                    onClick = { batteryAgeYears = yr },
                                    label = { Text(if (yr == 0f) "Mới mua" else "${yr.toInt()} năm") }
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
                            UsageIntensity.entries.forEach { item ->
                                FilterChip(
                                    selected = usageIntensity == item,
                                    onClick = { usageIntensity = item },
                                    label = { Text(item.labelVi) }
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
                                    selected = chargingHabit == habit,
                                    onClick = { chargingHabit = habit },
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
                                        text = "Sức khỏe pin (${selectedScooter.chemistry.shortLabel})",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Text(
                                        text = "${healthInfo.sohPercent}%",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { healthInfo.sohPercent / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                                Text(
                                    text = stringResource(
                                        R.string.battery_degradation_note,
                                        healthInfo.degradationPercent,
                                        healthInfo.effectiveCapacityWh
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (healthInfo.estimatedCycles > 0) {
                                    Text(
                                        text = String.format(
                                            Locale.US,
                                            "~%d chu kỳ · Lão hóa thời gian: -%.1f%% · Chu kỳ sạc: -%.1f%%",
                                            healthInfo.estimatedCycles,
                                            healthInfo.calendarFadePercent,
                                            healthInfo.cycleFadePercent
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        val finalName = userName.trim().ifEmpty { "Bạn" }
                        onComplete(
                            finalName,
                            selectedScooter.id,
                            batteryAgeYears,
                            usageIntensity,
                            chargingHabit
                        )
                    },
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("onboarding_complete_button")
                ) {
                    Text(
                        text = stringResource(R.string.onboarding_finish_button),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
