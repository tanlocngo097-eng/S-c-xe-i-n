package com.example.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.math.sqrt

data class BatteryHealthInfo(
    val sohPercent: Int,
    val degradationPercent: Int,
    val effectiveCapacityWh: Int,
    val yearsUsed: Float,
    val estimatedCycles: Int,
    val calendarFadePercent: Double,
    val cycleFadePercent: Double
)

data class ChargingEstimate(
    val totalSeconds: Long,
    val energyDrawnKwh: Double,
    val estimatedCostVnd: Int,
    val includesTaperPhase: Boolean,
    val taperSeconds: Long
)

object ChargingEstimator {

    private const val ELECTRICITY_RATE_VND_PER_KWH = 2500.0

    /**
     * Two-component Electrochemical Battery Degradation Model (Calendar + Cycle Aging),
     * calibrated for Vietnam's tropical ambient temperature (~28–32°C):
     * - Lithium (LFP / NMC): SEI calendar growth ~ k_cal * sqrt(years) + cycle fade
     * - Lead-Acid / Graphene: Sulfation & grid corrosion ~ 4.5*years + 1.8*years^2 + cycle fade
     */
    fun estimateBatteryHealth(
        nominalCapacityWh: Int,
        chemistry: BatteryChemistry,
        yearsUsed: Float,
        usageIntensity: UsageIntensity = UsageIntensity.MODERATE,
        chargingHabit: ChargingHabit = ChargingHabit.FULL_100
    ): BatteryHealthInfo {
        val safeYears = yearsUsed.coerceIn(0f, 10f).toDouble()

        val calendarFade = if (chemistry == BatteryChemistry.LEAD_ACID) {
            chemistry.calendarKFactor * safeYears + 1.8 * safeYears * safeYears
        } else {
            chemistry.calendarKFactor * sqrt(safeYears)
        }

        val estimatedCycles = (safeYears * usageIntensity.estimatedCyclesPerYear).roundToInt()
        val cycleFade = if (safeYears <= 0.0) {
            0.0
        } else {
            (estimatedCycles * chargingHabit.cycleStressFactor / chemistry.cyclesTo80Soh) * 20.0
        }

        val totalFade = (calendarFade + cycleFade).coerceAtLeast(0.0)
        val soh = (100.0 - totalFade)
            .roundToInt()
            .coerceIn(chemistry.minSohPercent, 100)
        val effectiveWh = (nominalCapacityWh * (soh / 100.0)).roundToInt().coerceAtLeast(100)

        return BatteryHealthInfo(
            sohPercent = soh,
            degradationPercent = 100 - soh,
            effectiveCapacityWh = effectiveWh,
            yearsUsed = yearsUsed.coerceIn(0f, 10f),
            estimatedCycles = estimatedCycles,
            calendarFadePercent = calendarFade,
            cycleFadePercent = cycleFade
        )
    }

    fun estimate(
        capacityWh: Int,
        chargerWatts: Int,
        chemistry: BatteryChemistry,
        startPercent: Int,
        targetPercent: Int
    ): ChargingEstimate {
        if (targetPercent <= startPercent || capacityWh <= 0 || chargerWatts <= 0) {
            return ChargingEstimate(
                totalSeconds = 0L,
                energyDrawnKwh = 0.0,
                estimatedCostVnd = 0,
                includesTaperPhase = false,
                taperSeconds = 0L
            )
        }

        val clampedStart = startPercent.coerceIn(0, 99)
        val clampedTarget = targetPercent.coerceIn(clampedStart + 1, 100)
        val deltaPercent = clampedTarget - clampedStart

        // Thời gian (giờ) = (Phần trăm nạp thêm × Dung lượng pin hiệu dụng Wh) / Công suất bộ sạc (W)
        val addedBatteryWh = (deltaPercent / 100.0) * capacityWh
        val totalHours = addedBatteryWh / chargerWatts.toDouble()
        val totalSeconds = (totalHours * 3600.0).roundToLong().coerceAtLeast(60L)

        val batteryEnergyStoredKwh = addedBatteryWh / 1000.0
        val gridEnergyKwh = batteryEnergyStoredKwh / chemistry.chargingEfficiency
        val estimatedCost = (gridEnergyKwh * ELECTRICITY_RATE_VND_PER_KWH).roundToInt()

        return ChargingEstimate(
            totalSeconds = totalSeconds,
            energyDrawnKwh = gridEnergyKwh,
            estimatedCostVnd = estimatedCost,
            includesTaperPhase = clampedTarget > 80,
            taperSeconds = 0L
        )
    }

    fun estimateLivePercent(
        startPercent: Int,
        targetPercent: Int,
        progressFraction: Float
    ): Int {
        val clamped = progressFraction.coerceIn(0f, 1f)
        return (startPercent + (targetPercent - startPercent) * clamped).roundToInt()
            .coerceIn(startPercent, targetPercent)
    }

    fun formatDurationVi(totalSeconds: Long): String {
        if (totalSeconds <= 0L) return "0 phút"
        val totalMinutes = ((totalSeconds + 30) / 60).coerceAtLeast(1)
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return when {
            hours > 0 && minutes > 0 -> "$hours giờ $minutes phút"
            hours > 0 -> "$hours giờ"
            else -> "$minutes phút"
        }
    }

    fun formatCountdownClock(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val hours = safe / 3600
        val minutes = (safe % 3600) / 60
        val seconds = safe % 60
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }

    fun formatClockTime(epochMillis: Long): String {
        val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
        return formatter.format(Date(epochMillis))
    }

    fun formatNumber(amount: Int): String {
        return String.format(Locale("vi", "VN"), "%,d", amount).replace(',', '.')
    }

    fun formatVnd(amount: Int): String {
        return "${formatNumber(amount)} đ"
    }

    fun formatYearsVi(years: Float): String {
        return if (years == 0f) {
            "Mới (< 1 năm)"
        } else if (years % 1f == 0f) {
            "${years.toInt()} năm"
        } else {
            String.format(Locale("vi", "VN"), "%.1f năm", years)
        }
    }
}
