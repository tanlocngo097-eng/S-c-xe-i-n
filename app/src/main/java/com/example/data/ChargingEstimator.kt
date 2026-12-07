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
    val taperSeconds: Long,
    val includesPreChargePhase: Boolean = false,
    val preChargeExtraSeconds: Long = 0L
)

object ChargingEstimator {

    private const val ELECTRICITY_RATE_VND_PER_KWH = 2500.0
    private const val PRE_CHARGE_THRESHOLD_PERCENT = 20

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

    /**
     * Hệ số làm chậm do BMS kích dòng (Pre-charge) & ổn định nhiệt khi pin dưới 20%:
     * - Dưới 5%: kích dòng nhỏ nhất (~1.9x - 2.1x thời gian với Lithium/LFP)
     * - 5% - 10%: nâng áp dần (~1.65x - 1.75x)
     * - 10% - 15%: ổn định nhiệt & cân bằng áp cell (~1.40x - 1.45x)
     * - 15% - 20%: mở dần dòng sạc tối đa (~1.20x - 1.25x)
     * - Ắc quy chì: sunfat hóa & nóng bình dưới 20% làm chậm ~30%-50%
     * - Từ 20% trở lên: giữ nguyên công thức tiêu chuẩn (1.0x)
     */
    private fun lowBatterySlowdownFactor(
        percentSlot: Int,
        chargerWatts: Int,
        chemistry: BatteryChemistry
    ): Double {
        if (percentSlot >= PRE_CHARGE_THRESHOLD_PERCENT) return 1.0

        if (chemistry == BatteryChemistry.LEAD_ACID) {
            return when {
                percentSlot < 5 -> 1.50
                percentSlot < 10 -> 1.45
                percentSlot < 15 -> 1.35
                else -> 1.25
            }
        }

        val isFastCharger = chargerWatts >= 900
        return when {
            percentSlot < 5 -> if (isFastCharger) 2.10 else 1.90
            percentSlot < 10 -> if (isFastCharger) 1.75 else 1.65
            percentSlot < 15 -> if (isFastCharger) 1.45 else 1.40
            else -> if (isFastCharger) 1.25 else 1.20
        }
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
                taperSeconds = 0L,
                includesPreChargePhase = false,
                preChargeExtraSeconds = 0L
            )
        }

        val clampedStart = startPercent.coerceIn(0, 99)
        val clampedTarget = targetPercent.coerceIn(clampedStart + 1, 100)
        val deltaPercent = clampedTarget - clampedStart

        // Công thức gốc vùng tối ưu (>= 20%): Thời gian (giờ) = (Phần trăm nạp × Dung lượng Wh) ÷ Công suất (W)
        val addedBatteryWh = (deltaPercent / 100.0) * capacityWh
        val baseTotalSeconds = (addedBatteryWh / chargerWatts.toDouble()) * 3600.0

        val weightedTotalSeconds = if (clampedStart >= PRE_CHARGE_THRESHOLD_PERCENT) {
            baseTotalSeconds
        } else {
            val baseSecPerPercent = ((0.01 * capacityWh) / chargerWatts.toDouble()) * 3600.0
            var accumulated = 0.0
            for (p in clampedStart until clampedTarget) {
                accumulated += baseSecPerPercent * lowBatterySlowdownFactor(p, chargerWatts, chemistry)
            }
            accumulated
        }

        val totalSeconds = weightedTotalSeconds.roundToLong().coerceAtLeast(60L)
        val extraPreChargeSeconds = (weightedTotalSeconds - baseTotalSeconds)
            .roundToLong()
            .coerceAtLeast(0L)

        val batteryEnergyStoredKwh = addedBatteryWh / 1000.0
        val gridEnergyKwh = batteryEnergyStoredKwh / chemistry.chargingEfficiency
        val estimatedCost = (gridEnergyKwh * ELECTRICITY_RATE_VND_PER_KWH).roundToInt()

        return ChargingEstimate(
            totalSeconds = totalSeconds,
            energyDrawnKwh = gridEnergyKwh,
            estimatedCostVnd = estimatedCost,
            includesTaperPhase = clampedTarget > 80,
            taperSeconds = 0L,
            includesPreChargePhase = clampedStart < PRE_CHARGE_THRESHOLD_PERCENT && extraPreChargeSeconds > 0L,
            preChargeExtraSeconds = extraPreChargeSeconds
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

    fun formatDuration(totalSeconds: Long, language: AppLanguage = AppLanguage.VI): String {
        if (totalSeconds <= 0L) {
            return if (language == AppLanguage.EN) "0 min" else "0 phút"
        }
        val totalMinutes = ((totalSeconds + 30) / 60).coerceAtLeast(1)
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return if (language == AppLanguage.EN) {
            when {
                hours > 0 && minutes > 0 -> "${hours}h ${minutes}m"
                hours > 0 -> "${hours}h"
                else -> "${minutes}m"
            }
        } else {
            when {
                hours > 0 && minutes > 0 -> "$hours giờ $minutes phút"
                hours > 0 -> "$hours giờ"
                else -> "$minutes phút"
            }
        }
    }

    fun formatDurationVi(totalSeconds: Long): String = formatDuration(totalSeconds, AppLanguage.VI)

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

    fun formatNumber(amount: Int, language: AppLanguage = AppLanguage.VI): String {
        return if (language == AppLanguage.EN) {
            String.format(Locale.US, "%,d", amount)
        } else {
            String.format(Locale("vi", "VN"), "%,d", amount).replace(',', '.')
        }
    }

    fun formatVnd(amount: Int, language: AppLanguage = AppLanguage.VI): String {
        return if (language == AppLanguage.EN) {
            "${formatNumber(amount, language)} VND"
        } else {
            "${formatNumber(amount, language)} đ"
        }
    }

    fun formatYears(years: Float, language: AppLanguage = AppLanguage.VI): String {
        return if (language == AppLanguage.EN) {
            when {
                years == 0f -> "New (< 1 yr)"
                years == 1f -> "1 yr"
                years % 1f == 0f -> "${years.toInt()} yrs"
                else -> String.format(Locale.US, "%.1f yrs", years)
            }
        } else {
            when {
                years == 0f -> "Mới (< 1 năm)"
                years % 1f == 0f -> "${years.toInt()} năm"
                else -> String.format(Locale("vi", "VN"), "%.1f năm", years)
            }
        }
    }

    fun formatYearsVi(years: Float): String = formatYears(years, AppLanguage.VI)
}
