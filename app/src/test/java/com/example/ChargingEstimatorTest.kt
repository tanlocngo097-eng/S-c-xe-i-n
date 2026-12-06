package com.example

import com.example.data.AlarmRingtone
import com.example.data.BatteryChemistry
import com.example.data.ChargingEstimator
import com.example.data.ChargingHabit
import com.example.data.UsageIntensity
import com.example.data.VietnamScooterCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChargingEstimatorTest {

    @Test
    fun catalogHasComprehensiveVietnameseScootersIncludingStudent16Plus() {
        val scooters = VietnamScooterCatalog.builtInScooters
        assertTrue(scooters.size >= 80)
        assertTrue(scooters.any { it.name.contains("VinFast Evo", ignoreCase = true) })
        assertTrue(scooters.any { it.name.contains("Evo Grand Lite", ignoreCase = true) && it.isStudent16Plus })
        assertTrue(scooters.any { it.name.contains("VinFast Feliz", ignoreCase = true) })
        assertTrue(scooters.any { it.name.contains("VinFast Flazz", ignoreCase = true) })
        assertTrue(scooters.any { it.name.contains("Tempest", ignoreCase = true) })
        assertTrue(scooters.any { it.name.contains("Espero", ignoreCase = true) })
        assertTrue(scooters.any { it.name.contains("Tailg", ignoreCase = true) })
        assertTrue(scooters.any { it.name.contains("JVC", ignoreCase = true) })
        assertTrue(scooters.any { it.name.contains("Asama", ignoreCase = true) && it.isEbike })
        assertTrue(scooters.any { it.name.contains("Anbico", ignoreCase = true) })
        assertTrue(scooters.any { it.name.contains("Before All", ignoreCase = true) })
        assertTrue(scooters.any { it.name.contains("Nijia", ignoreCase = true) && it.isEbike })
        assertTrue(scooters.any { it.name.contains("Lihaze", ignoreCase = true) && it.isEbike })
        assertTrue(scooters.any { it.name.contains("Himo", ignoreCase = true) && it.isEbike })
        assertTrue(scooters.any { it.name.contains("Selex", ignoreCase = true) })
        assertTrue(scooters.any { it.name.contains("4 bình nhỏ 48V", ignoreCase = true) && it.defaultChargerWatts == 100 })
        assertTrue(scooters.count { it.isStudent16Plus } >= 40)
        assertTrue(scooters.count { it.isEbike } >= 25)
        assertTrue(scooters.all { it.batteryCapacityWh > 0 && it.defaultChargerWatts > 0 })
        assertTrue(
            scooters.all {
                val fastWatts = it.optionalFastChargerWatts
                fastWatts == null || fastWatts > it.defaultChargerWatts
            }
        )
    }

    @Test
    fun estimateUsesExactEnergyDividedByChargerPowerFormula() {
        val evo200 = VietnamScooterCatalog.builtInScooters.first { it.id == "vf_evo200" }
        // 20% of 3500 Wh = 700 Wh; 700 / 400 W = 1.75 hours = 6300 seconds (1 giờ 45 phút)
        val twentyPercent = ChargingEstimator.estimate(
            capacityWh = evo200.batteryCapacityWh,
            chargerWatts = evo200.defaultChargerWatts,
            chemistry = evo200.chemistry,
            startPercent = 60,
            targetPercent = 80
        )
        assertEquals(6300L, twentyPercent.totalSeconds)
        assertEquals("1 giờ 45 phút", ChargingEstimator.formatDurationVi(twentyPercent.totalSeconds))
        assertFalse(twentyPercent.includesTaperPhase)
        assertFalse(twentyPercent.includesPreChargePhase)
        assertEquals(0L, twentyPercent.preChargeExtraSeconds)

        // Starting at 20% uses the exact same optimal-region formula with zero pre-charge overhead
        val fromTwenty = ChargingEstimator.estimate(
            capacityWh = evo200.batteryCapacityWh,
            chargerWatts = evo200.defaultChargerWatts,
            chemistry = evo200.chemistry,
            startPercent = 20,
            targetPercent = 40
        )
        assertEquals(6300L, fromTwenty.totalSeconds)
        assertFalse(fromTwenty.includesPreChargePhase)
        assertEquals(0L, fromTwenty.preChargeExtraSeconds)

        // Same 20% delta from 80% -> 100% keeps exact energy/power formula and flags BMS note
        val lastTwentyPercent = ChargingEstimator.estimate(
            capacityWh = evo200.batteryCapacityWh,
            chargerWatts = evo200.defaultChargerWatts,
            chemistry = evo200.chemistry,
            startPercent = 80,
            targetPercent = 100
        )
        assertEquals(6300L, lastTwentyPercent.totalSeconds)
        assertTrue(lastTwentyPercent.includesTaperPhase)
        assertFalse(lastTwentyPercent.includesPreChargePhase)
    }

    @Test
    fun estimateAppliesRealisticBmsSlowdownBelowTwentyPercent() {
        // Popular 2000Wh / 400W LFP scooter (~3.0 min per 1% in optimal zone)
        val optimal20 = ChargingEstimator.estimate(
            capacityWh = 2000,
            chargerWatts = 400,
            chemistry = BatteryChemistry.LFP,
            startPercent = 20,
            targetPercent = 40
        )
        val lowZeroTo20 = ChargingEstimator.estimate(
            capacityWh = 2000,
            chargerWatts = 400,
            chemistry = BatteryChemistry.LFP,
            startPercent = 0,
            targetPercent = 20
        )
        val firstFivePercent = ChargingEstimator.estimate(
            capacityWh = 2000,
            chargerWatts = 400,
            chemistry = BatteryChemistry.LFP,
            startPercent = 0,
            targetPercent = 5
        )
        assertEquals(3600L, optimal20.totalSeconds) // 60 min in 20%..40%
        assertTrue(lowZeroTo20.includesPreChargePhase)
        assertTrue(lowZeroTo20.preChargeExtraSeconds > 0L)
        // Average slowdown across 0%..20% falls cleanly in ~1.3x - 2.0x range
        val ratio = lowZeroTo20.totalSeconds.toDouble() / optimal20.totalSeconds.toDouble()
        assertTrue(ratio in 1.35..1.85)
        // First 5% (0%..5%) takes ~25-30 minutes (~1500-1800 seconds)
        assertTrue(firstFivePercent.totalSeconds in 1500L..1850L)

        // Lead-acid below 20% is 30%-50% slower due to sulfation & heating
        val leadOptimal = ChargingEstimator.estimate(
            capacityWh = 1200,
            chargerWatts = 180,
            chemistry = BatteryChemistry.LEAD_ACID,
            startPercent = 20,
            targetPercent = 40
        )
        val leadLow = ChargingEstimator.estimate(
            capacityWh = 1200,
            chargerWatts = 180,
            chemistry = BatteryChemistry.LEAD_ACID,
            startPercent = 0,
            targetPercent = 20
        )
        val leadRatio = leadLow.totalSeconds.toDouble() / leadOptimal.totalSeconds.toDouble()
        assertTrue(leadRatio in 1.30..1.50)
    }

    @Test
    fun dualBatteryScootersSpecifySingleOrSimultaneousCharging() {
        val scooters = VietnamScooterCatalog.builtInScooters
        val evoGrandLite2Pin = scooters.first { it.id == "vf_evo_grand_lite_2pin" }
        val dualConfig = evoGrandLite2Pin.dualBatteryConfig!!
        assertFalse(dualConfig.chargesSimultaneously)
        assertEquals(2, dualConfig.packs.size)
        assertEquals(1200, dualConfig.packs[0].capacityWh)
        assertEquals(2400, dualConfig.packs[1].capacityWh)

        val hondaCuvE = scooters.first { it.id == "hd_cuv_e" }
        assertTrue(hondaCuvE.dualBatteryConfig!!.chargesSimultaneously)
    }

    @Test
    fun scientificBatteryHealthReflectsChemistryUsageAndHabit() {
        val lfpNew = ChargingEstimator.estimateBatteryHealth(3500, BatteryChemistry.LFP, 0f)
        assertEquals(100, lfpNew.sohPercent)
        assertEquals(3500, lfpNew.effectiveCapacityWh)

        val lfpHeavyOvernight = ChargingEstimator.estimateBatteryHealth(
            nominalCapacityWh = 3500,
            chemistry = BatteryChemistry.LFP,
            yearsUsed = 3f,
            usageIntensity = UsageIntensity.HEAVY,
            chargingHabit = ChargingHabit.DEEP_OVERNIGHT
        )
        val lfpLightOptimal = ChargingEstimator.estimateBatteryHealth(
            nominalCapacityWh = 3500,
            chemistry = BatteryChemistry.LFP,
            yearsUsed = 3f,
            usageIntensity = UsageIntensity.LIGHT,
            chargingHabit = ChargingHabit.OPTIMAL_80
        )
        val leadAcid3Years = ChargingEstimator.estimateBatteryHealth(
            nominalCapacityWh = 1260,
            chemistry = BatteryChemistry.LEAD_ACID,
            yearsUsed = 3f
        )

        assertTrue(lfpLightOptimal.sohPercent > lfpHeavyOvernight.sohPercent)
        assertTrue(lfpHeavyOvernight.sohPercent > leadAcid3Years.sohPercent)
    }

    @Test
    fun fiveAlarmRingtonesExistWithValidIds() {
        assertEquals(5, AlarmRingtone.entries.size)
        assertEquals(AlarmRingtone.VOLT_PULSE, AlarmRingtone.fromId("volt"))
        assertEquals(AlarmRingtone.DIGITAL_BEEP, AlarmRingtone.fromId("unknown_id"))
    }

    @Test
    fun estimateInvalidRangeReturnsZero() {
        val result = ChargingEstimator.estimate(
            capacityWh = 3500,
            chargerWatts = 400,
            chemistry = BatteryChemistry.LFP,
            startPercent = 80,
            targetPercent = 80
        )
        assertEquals(0L, result.totalSeconds)
        assertEquals(0.0, result.energyDrawnKwh, 0.0001)
    }

    @Test
    fun formattersProduceExpectedVietnameseAndClockOutput() {
        assertEquals("02:05:09", ChargingEstimator.formatCountdownClock(2 * 3600 + 5 * 60 + 9))
        assertEquals("2 giờ 5 phút", ChargingEstimator.formatDurationVi(2 * 3600 + 5 * 60))
        assertEquals("45 phút", ChargingEstimator.formatDurationVi(45 * 60))
    }
}
