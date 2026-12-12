package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sac_xe_dien_prefs")

enum class TimerPhase {
    IDLE,
    RUNNING,
    PAUSED,
    RINGING
}

data class PersistedAppState(
    val languageSelected: Boolean = false,
    val language: AppLanguage = AppLanguage.VI,
    val fontChoice: AppFontChoice = AppFontChoice.AUTO,
    val fontScale: Float = 1.0f,
    val tutorialCompleted: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val interactiveTourCompleted: Boolean = false,
    val userName: String = "",
    val batteryAgeYears: Float = 0f,
    val usageIntensity: UsageIntensity = UsageIntensity.MODERATE,
    val chargingHabit: ChargingHabit = ChargingHabit.FULL_100,
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val selectedRingtoneId: String = AlarmRingtone.DIGITAL_BEEP.id,
    val silentAlarmMode: Boolean = false,
    val bgmEnabled: Boolean = true,
    val selectedBgmTrackId: String = BackgroundMusicTrack.CYBER_VOLT.id,
    val customBgmName: String = "",
    val bgmVolume: Float = 0.40f,
    val selectedScooterId: String = VietnamScooterCatalog.defaultScooter.id,
    val selectedBatteryPackId: String = "main",
    val customChargerWatts: Int = 0, // 0 means use scooter default
    val startPercent: Int = 20,
    val targetPercent: Int = 85,
    val customScooters: List<ElectricScooter> = emptyList(),
    val timerPhase: TimerPhase = TimerPhase.IDLE,
    val timerEndEpochMs: Long = 0L,
    val timerPausedRemainingSec: Long = 0L,
    val timerTotalDurationSec: Long = 0L,
    val timerScooterName: String = "",
    val timerStartPercent: Int = 20,
    val timerTargetPercent: Int = 85
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE_SELECTED = booleanPreferencesKey("language_selected")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val FONT_CHOICE = stringPreferencesKey("font_choice")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val TUTORIAL_COMPLETED = booleanPreferencesKey("tutorial_completed")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val INTERACTIVE_TOUR_COMPLETED = booleanPreferencesKey("interactive_tour_completed")
        val USER_NAME = stringPreferencesKey("user_name")
        val BATTERY_AGE_YEARS = floatPreferencesKey("battery_age_years")
        val USAGE_INTENSITY = stringPreferencesKey("usage_intensity")
        val CHARGING_HABIT = stringPreferencesKey("charging_habit")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SELECTED_RINGTONE_ID = stringPreferencesKey("selected_ringtone_id")
        val SILENT_ALARM_MODE = booleanPreferencesKey("silent_alarm_mode")
        val BGM_ENABLED = booleanPreferencesKey("bgm_enabled")
        val BGM_TRACK_ID = stringPreferencesKey("bgm_track_id")
        val CUSTOM_BGM_NAME = stringPreferencesKey("custom_bgm_name")
        val BGM_VOLUME = floatPreferencesKey("bgm_volume")

        val SELECTED_SCOOTER_ID = stringPreferencesKey("selected_scooter_id")
        val SELECTED_BATTERY_PACK_ID = stringPreferencesKey("selected_battery_pack_id")
        val CUSTOM_CHARGER_WATTS = intPreferencesKey("custom_charger_watts")
        val START_PERCENT = intPreferencesKey("start_percent")
        val TARGET_PERCENT = intPreferencesKey("target_percent")
        val CUSTOM_SCOOTERS = stringPreferencesKey("custom_scooters_v1")

        val TIMER_PHASE = stringPreferencesKey("timer_phase")
        val TIMER_END_EPOCH_MS = longPreferencesKey("timer_end_epoch_ms")
        val TIMER_PAUSED_REMAINING_SEC = longPreferencesKey("timer_paused_remaining_sec")
        val TIMER_TOTAL_DURATION_SEC = longPreferencesKey("timer_total_duration_sec")
        val TIMER_SCOOTER_NAME = stringPreferencesKey("timer_scooter_name")
        val TIMER_START_PCT = intPreferencesKey("timer_start_pct")
        val TIMER_TARGET_PCT = intPreferencesKey("timer_target_pct")
    }

    val stateFlow: Flow<PersistedAppState> = context.dataStore.data.map { prefs ->
        val phaseName = prefs[Keys.TIMER_PHASE] ?: TimerPhase.IDLE.name
        val phase = runCatching { TimerPhase.valueOf(phaseName) }.getOrDefault(TimerPhase.IDLE)
        PersistedAppState(
            languageSelected = prefs[Keys.LANGUAGE_SELECTED] ?: false,
            language = AppLanguage.fromId(prefs[Keys.APP_LANGUAGE]),
            fontChoice = AppFontChoice.fromId(prefs[Keys.FONT_CHOICE]),
            fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.30f),
            tutorialCompleted = prefs[Keys.TUTORIAL_COMPLETED] ?: false,
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            interactiveTourCompleted = prefs[Keys.INTERACTIVE_TOUR_COMPLETED] ?: false,
            userName = prefs[Keys.USER_NAME].orEmpty(),
            batteryAgeYears = prefs[Keys.BATTERY_AGE_YEARS] ?: 0f,
            usageIntensity = UsageIntensity.fromId(prefs[Keys.USAGE_INTENSITY]),
            chargingHabit = ChargingHabit.fromId(prefs[Keys.CHARGING_HABIT]),
            themeMode = AppThemeMode.fromId(prefs[Keys.THEME_MODE]),
            selectedRingtoneId = prefs[Keys.SELECTED_RINGTONE_ID] ?: AlarmRingtone.DIGITAL_BEEP.id,
            silentAlarmMode = prefs[Keys.SILENT_ALARM_MODE] ?: false,
            bgmEnabled = prefs[Keys.BGM_ENABLED] ?: true,
            selectedBgmTrackId = prefs[Keys.BGM_TRACK_ID] ?: BackgroundMusicTrack.CYBER_VOLT.id,
            customBgmName = prefs[Keys.CUSTOM_BGM_NAME].orEmpty(),
            bgmVolume = (prefs[Keys.BGM_VOLUME] ?: 0.40f).coerceIn(0f, 1f),
            selectedScooterId = prefs[Keys.SELECTED_SCOOTER_ID] ?: VietnamScooterCatalog.defaultScooter.id,
            selectedBatteryPackId = prefs[Keys.SELECTED_BATTERY_PACK_ID] ?: "main",
            customChargerWatts = prefs[Keys.CUSTOM_CHARGER_WATTS] ?: 0,
            startPercent = prefs[Keys.START_PERCENT] ?: 20,
            targetPercent = prefs[Keys.TARGET_PERCENT] ?: 85,
            customScooters = decodeCustomScooters(prefs[Keys.CUSTOM_SCOOTERS].orEmpty()),
            timerPhase = phase,
            timerEndEpochMs = prefs[Keys.TIMER_END_EPOCH_MS] ?: 0L,
            timerPausedRemainingSec = prefs[Keys.TIMER_PAUSED_REMAINING_SEC] ?: 0L,
            timerTotalDurationSec = prefs[Keys.TIMER_TOTAL_DURATION_SEC] ?: 0L,
            timerScooterName = prefs[Keys.TIMER_SCOOTER_NAME].orEmpty(),
            timerStartPercent = prefs[Keys.TIMER_START_PCT] ?: 20,
            timerTargetPercent = prefs[Keys.TIMER_TARGET_PCT] ?: 85
        )
    }

    suspend fun readLanguage(): AppLanguage {
        val prefs = context.dataStore.data.first()
        return AppLanguage.fromId(prefs[Keys.APP_LANGUAGE])
    }

    suspend fun selectInitialLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = language.id
            prefs[Keys.LANGUAGE_SELECTED] = true
        }
    }

    suspend fun updateLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = language.id
        }
    }

    suspend fun updateFontChoice(choice: AppFontChoice) {
        context.dataStore.edit { prefs ->
            prefs[Keys.FONT_CHOICE] = choice.id
        }
    }

    suspend fun updateFontScale(scale: Float) {
        context.dataStore.edit { prefs ->
            prefs[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.30f)
        }
    }

    suspend fun completeTutorial() {
        context.dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_SELECTED] = true
            prefs[Keys.TUTORIAL_COMPLETED] = true
        }
    }

    suspend fun completeInteractiveTour() {
        context.dataStore.edit { prefs ->
            prefs[Keys.INTERACTIVE_TOUR_COMPLETED] = true
        }
    }

    suspend fun resetInteractiveTour() {
        context.dataStore.edit { prefs ->
            prefs[Keys.INTERACTIVE_TOUR_COMPLETED] = false
        }
    }

    suspend fun completeOnboarding(
        userName: String,
        scooterId: String,
        batteryAgeYears: Float,
        usageIntensity: UsageIntensity,
        chargingHabit: ChargingHabit
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TUTORIAL_COMPLETED] = true
            prefs[Keys.ONBOARDING_COMPLETED] = true
            prefs[Keys.INTERACTIVE_TOUR_COMPLETED] = false
            prefs[Keys.USER_NAME] = userName.trim()
            prefs[Keys.SELECTED_SCOOTER_ID] = scooterId
            prefs[Keys.SELECTED_BATTERY_PACK_ID] = "main"
            prefs[Keys.CUSTOM_CHARGER_WATTS] = 0
            prefs[Keys.BATTERY_AGE_YEARS] = batteryAgeYears.coerceIn(0f, 10f)
            prefs[Keys.USAGE_INTENSITY] = usageIntensity.id
            prefs[Keys.CHARGING_HABIT] = chargingHabit.id
        }
    }

    suspend fun updateUserProfile(
        userName: String,
        batteryAgeYears: Float,
        usageIntensity: UsageIntensity,
        chargingHabit: ChargingHabit
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = userName.trim()
            prefs[Keys.BATTERY_AGE_YEARS] = batteryAgeYears.coerceIn(0f, 10f)
            prefs[Keys.USAGE_INTENSITY] = usageIntensity.id
            prefs[Keys.CHARGING_HABIT] = chargingHabit.id
        }
    }

    suspend fun updateThemeMode(themeMode: AppThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = themeMode.id
        }
    }

    suspend fun updateRingtone(ringtoneId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SELECTED_RINGTONE_ID] = ringtoneId
        }
    }

    suspend fun updateSilentAlarmMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SILENT_ALARM_MODE] = enabled
        }
    }

    suspend fun updateBgmEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BGM_ENABLED] = enabled
        }
    }

    suspend fun updateBgmTrack(trackId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BGM_TRACK_ID] = trackId
        }
    }

    suspend fun updateCustomBgmName(name: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CUSTOM_BGM_NAME] = name
        }
    }

    suspend fun updateBgmVolume(volume: Float) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BGM_VOLUME] = volume.coerceIn(0f, 1f)
        }
    }

    suspend fun updateSelection(scooterId: String, customChargerWatts: Int) {
        context.dataStore.edit { prefs ->
            val previousScooterId = prefs[Keys.SELECTED_SCOOTER_ID]
            prefs[Keys.SELECTED_SCOOTER_ID] = scooterId
            prefs[Keys.CUSTOM_CHARGER_WATTS] = customChargerWatts
            if (previousScooterId != scooterId) {
                prefs[Keys.SELECTED_BATTERY_PACK_ID] = "main"
            }
        }
    }

    suspend fun updateSelectedBatteryPack(packId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SELECTED_BATTERY_PACK_ID] = packId
        }
    }

    suspend fun updateBatteryRange(startPercent: Int, targetPercent: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.START_PERCENT] = startPercent
            prefs[Keys.TARGET_PERCENT] = targetPercent
        }
    }

    suspend fun saveCustomScooters(scooters: List<ElectricScooter>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CUSTOM_SCOOTERS] = encodeCustomScooters(scooters)
        }
    }

    suspend fun saveTimerRunning(
        endEpochMs: Long,
        totalDurationSec: Long,
        scooterName: String,
        startPercent: Int,
        targetPercent: Int
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TIMER_PHASE] = TimerPhase.RUNNING.name
            prefs[Keys.TIMER_END_EPOCH_MS] = endEpochMs
            prefs[Keys.TIMER_PAUSED_REMAINING_SEC] = 0L
            prefs[Keys.TIMER_TOTAL_DURATION_SEC] = totalDurationSec
            prefs[Keys.TIMER_SCOOTER_NAME] = scooterName
            prefs[Keys.TIMER_START_PCT] = startPercent
            prefs[Keys.TIMER_TARGET_PCT] = targetPercent
        }
    }

    suspend fun saveTimerPaused(remainingSec: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TIMER_PHASE] = TimerPhase.PAUSED.name
            prefs[Keys.TIMER_PAUSED_REMAINING_SEC] = remainingSec
        }
    }

    suspend fun saveTimerResumed(newEndEpochMs: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TIMER_PHASE] = TimerPhase.RUNNING.name
            prefs[Keys.TIMER_END_EPOCH_MS] = newEndEpochMs
            prefs[Keys.TIMER_PAUSED_REMAINING_SEC] = 0L
        }
    }

    suspend fun saveTimerRinging() {
        context.dataStore.edit { prefs ->
            prefs[Keys.TIMER_PHASE] = TimerPhase.RINGING.name
            prefs[Keys.TIMER_PAUSED_REMAINING_SEC] = 0L
        }
    }

    suspend fun clearTimer() {
        context.dataStore.edit { prefs ->
            prefs[Keys.TIMER_PHASE] = TimerPhase.IDLE.name
            prefs[Keys.TIMER_END_EPOCH_MS] = 0L
            prefs[Keys.TIMER_PAUSED_REMAINING_SEC] = 0L
            prefs[Keys.TIMER_TOTAL_DURATION_SEC] = 0L
        }
    }

    suspend fun logout() {
        context.dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_SELECTED] = false
            prefs[Keys.TUTORIAL_COMPLETED] = false
            prefs[Keys.ONBOARDING_COMPLETED] = false
            prefs[Keys.INTERACTIVE_TOUR_COMPLETED] = false
            prefs[Keys.USER_NAME] = ""
            prefs[Keys.BATTERY_AGE_YEARS] = 0f
            prefs[Keys.USAGE_INTENSITY] = UsageIntensity.MODERATE.id
            prefs[Keys.CHARGING_HABIT] = ChargingHabit.FULL_100.id
            prefs[Keys.TIMER_PHASE] = TimerPhase.IDLE.name
            prefs[Keys.TIMER_END_EPOCH_MS] = 0L
            prefs[Keys.TIMER_PAUSED_REMAINING_SEC] = 0L
            prefs[Keys.TIMER_TOTAL_DURATION_SEC] = 0L
        }
    }

    private fun encodeCustomScooters(scooters: List<ElectricScooter>): String {
        return scooters.joinToString("\n") { s ->
            val safeName = s.name.replace("|", " ").replace("\n", " ")
            "${s.id}|$safeName|${s.batteryCapacityWh}|${s.defaultChargerWatts}|${s.chemistry.name}"
        }
    }

    private fun decodeCustomScooters(raw: String): List<ElectricScooter> {
        if (raw.isBlank()) return emptyList()
        return raw.lines().mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size < 5) return@mapNotNull null
            val capacity = parts[2].toIntOrNull() ?: return@mapNotNull null
            val watts = parts[3].toIntOrNull() ?: return@mapNotNull null
            val chemistry = runCatching { BatteryChemistry.valueOf(parts[4]) }
                .getOrDefault(BatteryChemistry.LITHIUM_ION)
            ElectricScooter(
                id = parts[0],
                brand = EvBrand.OTHER,
                name = parts[1],
                batteryCapacityWh = capacity,
                voltageSpec = "Tùy chỉnh · ${capacity}Wh",
                chemistry = chemistry,
                defaultChargerWatts = watts,
                isCustom = true
            )
        }
    }
}
