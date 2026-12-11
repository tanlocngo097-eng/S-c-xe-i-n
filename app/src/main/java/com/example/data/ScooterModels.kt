package com.example.data

import androidx.annotation.RawRes
import androidx.annotation.StringRes
import com.example.R

enum class AppLanguage(
    val id: String,
    val title: String,
    val subtitle: String
) {
    VI("vi", "Tiếng Việt", "Giao diện & hướng dẫn bằng tiếng Việt"),
    EN("en", "English", "Full English interface & guide");

    companion object {
        fun fromId(id: String?): AppLanguage = entries.find { it.id == id } ?: VI
    }
}

enum class AppFontChoice(val id: String) {
    AUTO("auto"),
    BE_VIETNAM_PRO("be_vietnam_pro"),
    PLUS_JAKARTA_SANS("plus_jakarta_sans"),
    NUNITO("nunito"),
    SYSTEM("system");

    companion object {
        fun fromId(id: String?): AppFontChoice = entries.find { it.id == id } ?: AUTO
    }
}

enum class AppThemeMode(val id: String, val labelVi: String, val labelEn: String) {
    LIGHT("light", "Sáng", "Light"),
    DARK("dark", "Tối", "Dark"),
    SYSTEM("system", "Hệ thống", "System");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else labelVi

    companion object {
        fun fromId(id: String?): AppThemeMode = entries.find { it.id == id } ?: LIGHT
    }
}

enum class UsageIntensity(
    val id: String,
    val labelVi: String,
    val labelEn: String,
    val descVi: String,
    val descEn: String,
    val estimatedCyclesPerYear: Double
) {
    LIGHT("light", "Đi ít", "Light", "< 15 km/ngày (~90 chu kỳ/năm)", "< 15 km/day (~90 cycles/yr)", 90.0),
    MODERATE("moderate", "Trung bình", "Moderate", "15–35 km/ngày (~200 chu kỳ/năm)", "15–35 km/day (~200 cycles/yr)", 200.0),
    HEAVY("heavy", "Đi nhiều / Dịch vụ", "Heavy / Daily Ride", "> 35 km/ngày (~400 chu kỳ/năm)", "> 35 km/day (~400 cycles/yr)", 400.0);

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else labelVi

    companion object {
        fun fromId(id: String?): UsageIntensity = entries.find { it.id == id } ?: MODERATE
    }
}

enum class ChargingHabit(
    val id: String,
    val labelVi: String,
    val labelEn: String,
    val descVi: String,
    val descEn: String,
    val cycleStressFactor: Double
) {
    OPTIMAL_80("optimal", "Rút ở 80–90%", "Unplug at 80–90%", "Ít làm nóng pin, bền nhất", "Lower heat, best longevity", 0.78),
    FULL_100("full", "Thường sạc 100%", "Usually charge to 100%", "Mức tiêu chuẩn hằng ngày", "Standard daily charging", 1.0),
    DEEP_OVERNIGHT("overnight", "Hay cạn pin / Qua đêm", "Deep drain / Overnight", "Gây áp lực cao hơn lên cell", "Higher cell stress", 1.32);

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) labelEn else labelVi

    companion object {
        fun fromId(id: String?): ChargingHabit = entries.find { it.id == id } ?: FULL_100
    }
}

enum class BatteryChemistry(
    val shortLabel: String,
    val shortLabelEn: String,
    val fullLabel: String,
    val fullLabelEn: String,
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
        shortLabelEn = "LFP Battery",
        fullLabel = "Lithium Sắt Phốt-phát (LFP)",
        fullLabelEn = "Lithium Iron Phosphate (LFP)",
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
        shortLabelEn = "Lithium-ion",
        fullLabel = "Pin Lithium-ion (NMC)",
        fullLabelEn = "Lithium-ion (NMC)",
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
        shortLabelEn = "Lead-Acid",
        fullLabel = "Ắc quy Chì / Graphene",
        fullLabelEn = "Lead-Acid / Graphene",
        chargingEfficiency = 0.82,
        taper80to90Factor = 0.55,
        taper90to100Factor = 0.30,
        calendarKFactor = 4.5,
        cyclesTo80Soh = 380.0,
        minSohPercent = 50,
        tipStringRes = R.string.battery_tip_lead_acid
    );

    fun shortName(lang: AppLanguage): String = if (lang == AppLanguage.EN) shortLabelEn else shortLabel
}

enum class EvBrand(val displayName: String, val displayNameEn: String = displayName) {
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
    MINI_ASSIST_EBIKE("Xe đạp điện Mini / Trợ lực", "Mini / Assist E-Bike"),
    SELEX_NUEN("Selex / NUEN / Hãng mới", "Selex / NUEN / Other Brands"),
    UNIVERSAL_STANDARD("Chuẩn ắc quy / pin phổ thông", "Universal Battery / Pack"),
    OTHER("Khác / Tùy chỉnh", "Other / Custom");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.EN) displayNameEn else displayName
}

enum class AlarmRingtone(
    val id: String,
    val titleVi: String,
    val titleEn: String,
    val descVi: String,
    val descEn: String,
    @param:RawRes val rawResId: Int
) {
    DIGITAL_BEEP(
        id = "digital",
        titleVi = "Chuông Điện Tử",
        titleEn = "Digital Beep",
        descVi = "Tiếng bíp 3 nhịp rõ nét, âm lượng lớn",
        descEn = "Crisp 3-pulse electronic beep with clear volume",
        rawResId = R.raw.ringtone_digital
    ),
    MORNING_CHIME(
        id = "chime",
        titleVi = "Giai Điệu Sáng",
        titleEn = "Morning Chime",
        descVi = "Nhạc chuông tươi sáng, vang rõ",
        descEn = "Bright, uplifting chime that cuts through clearly",
        rawResId = R.raw.ringtone_chime
    ),
    VOLT_PULSE(
        id = "volt",
        titleVi = "Năng Lượng Xanh",
        titleEn = "Volt Pulse",
        descVi = "Hợp âm điện tử dồn dập dễ nhận biết",
        descEn = "Energetic synth pulse that is easy to notice",
        rawResId = R.raw.ringtone_volt
    ),
    CLASSIC_BELL(
        id = "bell",
        titleVi = "Chuông Cổ Điển",
        titleEn = "Classic Bell",
        descVi = "Tiếng chuông reo liên hồi cực lớn",
        descEn = "Loud, continuous classic alarm bell",
        rawResId = R.raw.ringtone_bell
    ),
    SOFT_AMBIENT(
        id = "soft",
        titleVi = "Nhẹ Nhàng Ban Đêm",
        titleEn = "Soft Night",
        descVi = "Giai điệu êm ái nhưng lặp liên tục khi sạc tối",
        descEn = "Gentle looping chime suited for evening charging",
        rawResId = R.raw.ringtone_soft
    );

    fun title(lang: AppLanguage): String = if (lang == AppLanguage.EN) titleEn else titleVi
    fun desc(lang: AppLanguage): String = if (lang == AppLanguage.EN) descEn else descVi

    companion object {
        const val CUSTOM_VOICE_ID = "custom_voice"

        fun fromId(id: String?): AlarmRingtone {
            return entries.find { it.id == id } ?: DIGITAL_BEEP
        }
    }
}

enum class BackgroundMusicTrack(
    val id: String,
    val titleVi: String,
    val titleEn: String,
    val descVi: String,
    val descEn: String,
    @param:RawRes val rawResId: Int
) {
    NEON_PULSE(
        id = "trap_neon",
        titleVi = "Trap · Neon Pulse",
        titleEn = "Trap · Neon Pulse",
        descVi = "Nhịp Trap hiện đại 136 BPM · Bass 808 & Hi-hat cuốn hút",
        descEn = "Modern 136 BPM Trap beat · Deep 808 & crisp hats",
        rawResId = R.raw.bgm_trap_neon
    ),
    MIDNIGHT_DRIVE(
        id = "trap_midnight",
        titleVi = "Trap · Midnight Drive",
        titleEn = "Trap · Midnight Drive",
        descVi = "Trap êm dịu ban đêm 126 BPM · Thư giãn & sang trọng",
        descEn = "Chill nocturnal 126 BPM Trap · Smooth & atmospheric",
        rawResId = R.raw.bgm_trap_midnight
    ),
    CYBER_VOLT(
        id = "trap_cyber",
        titleVi = "Trap · Cyber Volt",
        titleEn = "Trap · Cyber Volt",
        descVi = "Trap năng lượng cao 142 BPM · Nhịp điện tử sắc nét",
        descEn = "High-energy 142 BPM Trap · Sharp futuristic synth",
        rawResId = R.raw.bgm_trap_cyber
    );

    fun title(lang: AppLanguage): String = if (lang == AppLanguage.EN) titleEn else titleVi
    fun desc(lang: AppLanguage): String = if (lang == AppLanguage.EN) descEn else descVi

    companion object {
        fun fromId(id: String?): BackgroundMusicTrack {
            return entries.find { it.id == id } ?: NEON_PULSE
        }
    }
}

data class BatteryPackOption(
    val id: String,
    val labelVi: String,
    val capacityWh: Int,
    val specLabel: String
) {
    fun label(lang: AppLanguage): String {
        if (lang == AppLanguage.VI) return labelVi
        return when (id) {
            "main" -> "Main battery (floor)"
            "aux" -> "Aux battery (trunk)"
            else -> labelVi
        }
    }
}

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
