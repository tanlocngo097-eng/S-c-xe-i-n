package com.example.data

import androidx.annotation.RawRes
import androidx.annotation.StringRes
import com.example.R

enum class AppThemeMode(val id: String, val labelVi: String) {
    LIGHT("light", "Sáng (Nền trắng)"),
    DARK("dark", "Tối"),
    SYSTEM("system", "Theo hệ thống");

    companion object {
        fun fromId(id: String?): AppThemeMode = entries.find { it.id == id } ?: LIGHT
    }
}

enum class UsageIntensity(
    val id: String,
    val labelVi: String,
    val descVi: String,
    val estimatedCyclesPerYear: Double
) {
    LIGHT("light", "Đi ít", "< 15 km/ngày (~90 chu kỳ/năm)", 90.0),
    MODERATE("moderate", "Trung bình", "15–35 km/ngày (~200 chu kỳ/năm)", 200.0),
    HEAVY("heavy", "Đi nhiều / Dịch vụ", "> 35 km/ngày (~400 chu kỳ/năm)", 400.0);

    companion object {
        fun fromId(id: String?): UsageIntensity = entries.find { it.id == id } ?: MODERATE
    }
}

enum class ChargingHabit(
    val id: String,
    val labelVi: String,
    val descVi: String,
    val cycleStressFactor: Double
) {
    OPTIMAL_80("optimal", "Rút ở 80–90%", "Ít làm nóng pin, bền nhất", 0.78),
    FULL_100("full", "Thường sạc 100%", "Mức tiêu chuẩn hằng ngày", 1.0),
    DEEP_OVERNIGHT("overnight", "Hay cạn pin / Qua đêm", "Gây áp lực cao hơn lên cell", 1.32);

    companion object {
        fun fromId(id: String?): ChargingHabit = entries.find { it.id == id } ?: FULL_100
    }
}

enum class BatteryChemistry(
    val shortLabel: String,
    val fullLabel: String,
    val chargingEfficiency: Double,
    val taper80to90Factor: Double,
    val taper90to100Factor: Double,
    val calendarKFactor: Double,
    val cyclesTo80Soh: Double,
    val minSohPercent: Int,
    @param:StringRes val tipStringRes: Int
) {
    LFP(
        shortLabel = "Pin LFP",
        fullLabel = "Lithium Sắt Phốt-phát (LFP)",
        chargingEfficiency = 0.90,
        taper80to90Factor = 0.72,
        taper90to100Factor = 0.42,
        calendarKFactor = 1.6,
        cyclesTo80Soh = 2500.0,
        minSohPercent = 70,
        tipStringRes = R.string.battery_tip_lfp
    ),
    LITHIUM_ION(
        shortLabel = "Lithium-ion",
        fullLabel = "Pin Lithium-ion (NMC)",
        chargingEfficiency = 0.89,
        taper80to90Factor = 0.65,
        taper90to100Factor = 0.36,
        calendarKFactor = 2.4,
        cyclesTo80Soh = 1000.0,
        minSohPercent = 65,
        tipStringRes = R.string.battery_tip_lithium
    ),
    LEAD_ACID(
        shortLabel = "Ắc quy",
        fullLabel = "Ắc quy Chì / Graphene",
        chargingEfficiency = 0.82,
        taper80to90Factor = 0.55,
        taper90to100Factor = 0.30,
        calendarKFactor = 4.5,
        cyclesTo80Soh = 380.0,
        minSohPercent = 50,
        tipStringRes = R.string.battery_tip_lead_acid
    )
}

enum class EvBrand(val displayName: String) {
    VINFAST("VinFast"),
    DAT_BIKE("Dat Bike"),
    YADEA("Yadea"),
    HONDA("Honda"),
    YAMAHA("Yamaha"),
    PEGA("Pega"),
    DIBAO_OSAKAR("Dibao / Osakar / DK"),
    ESPERO_TAILG_JVC("Espero / Tailg / JVC"),
    ANBICO_BEFORE_ALL("Anbico / Before All / Kazuki"),
    EBIKE_CLASSIC("Asama / Nijia / M133 / Hitasa"),
    MINI_ASSIST_EBIKE("Xe đạp điện Mini / Trợ lực"),
    SELEX_NUEN("Selex / NUEN / Hãng mới"),
    UNIVERSAL_STANDARD("Chuẩn ắc quy / pin phổ thông"),
    OTHER("Khác / Tùy chỉnh")
}

enum class AlarmRingtone(
    val id: String,
    val titleVi: String,
    val descVi: String,
    @param:RawRes val rawResId: Int
) {
    DIGITAL_BEEP(
        id = "digital",
        titleVi = "Chuông Điện Tử",
        descVi = "Tiếng bíp 3 nhịp rõ nét, âm lượng lớn",
        rawResId = R.raw.ringtone_digital
    ),
    MORNING_CHIME(
        id = "chime",
        titleVi = "Giai Điệu Sáng",
        descVi = "Nhạc chuông tươi sáng, vang rõ",
        rawResId = R.raw.ringtone_chime
    ),
    VOLT_PULSE(
        id = "volt",
        titleVi = "Năng Lượng Xanh",
        descVi = "Hợp âm điện tử dồn dập dễ nhận biết",
        rawResId = R.raw.ringtone_volt
    ),
    CLASSIC_BELL(
        id = "bell",
        titleVi = "Chuông Cổ Điển",
        descVi = "Tiếng chuông reo liên hồi cực lớn",
        rawResId = R.raw.ringtone_bell
    ),
    SOFT_AMBIENT(
        id = "soft",
        titleVi = "Nhẹ Nhàng Ban Đêm",
        descVi = "Giai điệu êm ái nhưng lặp liên tục khi sạc tối",
        rawResId = R.raw.ringtone_soft
    );

    companion object {
        const val CUSTOM_VOICE_ID = "custom_voice"

        fun fromId(id: String?): AlarmRingtone {
            return entries.find { it.id == id } ?: DIGITAL_BEEP
        }
    }
}

data class BatteryPackOption(
    val id: String,
    val labelVi: String,
    val capacityWh: Int,
    val specLabel: String
)

data class DualBatteryConfig(
    val packs: List<BatteryPackOption>,
    val chargesSimultaneously: Boolean,
    val noteVi: String
)

data class ElectricScooter(
    val id: String,
    val brand: EvBrand,
    val name: String,
    val batteryCapacityWh: Int,
    val voltageSpec: String,
    val chemistry: BatteryChemistry,
    val defaultChargerWatts: Int,
    val optionalFastChargerWatts: Int? = null,
    val isStudent16Plus: Boolean = false,
    val isEbike: Boolean = false,
    val isCustom: Boolean = false,
    val dualBatteryConfig: DualBatteryConfig? = null
) {
    val capacityKwh: Double get() = batteryCapacityWh / 1000.0
}
