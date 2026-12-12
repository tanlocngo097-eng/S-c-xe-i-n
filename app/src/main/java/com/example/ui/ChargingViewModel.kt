package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.alarm.AlarmPlayer
import com.example.alarm.ChargingAlarmScheduler
import com.example.alarm.CustomBgmManager
import com.example.alarm.VoiceRecorderManager
import com.example.data.AlarmRingtone
import com.example.data.AppFontChoice
import com.example.data.AppLanguage
import com.example.data.AppThemeMode
import com.example.data.BackgroundMusicTrack
import com.example.data.BatteryChemistry
import com.example.data.BatteryHealthInfo
import com.example.data.BatteryPackOption
import com.example.data.ChargingEstimate
import com.example.data.ChargingEstimator
import com.example.data.ChargingHabit
import com.example.data.ElectricScooter
import com.example.data.EvBrand
import com.example.data.PersistedAppState
import com.example.data.PreferencesRepository
import com.example.data.TimerPhase
import com.example.data.UsageIntensity
import com.example.data.VietnamScooterCatalog
import com.example.ui.i18n.stringsFor
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ChargingUiState(
    val isLoaded: Boolean = false,
    val languageSelected: Boolean = false,
    val language: AppLanguage = AppLanguage.VI,
    val fontChoice: AppFontChoice = AppFontChoice.AUTO,
    val fontScale: Float = 1.0f,
    val tutorialCompleted: Boolean = false,
    val onboardingCompleted: Boolean = true,
    val interactiveTourCompleted: Boolean = true,
    val userName: String = "",
    val batteryAgeYears: Float = 0f,
    val usageIntensity: UsageIntensity = UsageIntensity.MODERATE,
    val chargingHabit: ChargingHabit = ChargingHabit.FULL_100,
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val batteryHealth: BatteryHealthInfo = ChargingEstimator.estimateBatteryHealth(
        nominalCapacityWh = VietnamScooterCatalog.defaultScooter.batteryCapacityWh,
        chemistry = VietnamScooterCatalog.defaultScooter.chemistry,
        yearsUsed = 0f
    ),
    val selectedRingtone: AlarmRingtone = AlarmRingtone.DIGITAL_BEEP,
    val silentAlarmMode: Boolean = false,
    val bgmEnabled: Boolean = false,
    val selectedBgmTrack: BackgroundMusicTrack = BackgroundMusicTrack.CYBER_VOLT,
    val isCustomBgmSelected: Boolean = false,
    val hasCustomBgm: Boolean = false,
    val customBgmName: String = "",
    val customBgmDurationSeconds: Int = 0,
    val customBgmVersion: Long = 0L,
    val isImportingCustomBgm: Boolean = false,
    val customBgmError: String? = null,
    val bgmVolume: Float = 0.40f,
    val isCustomVoiceSelected: Boolean = false,
    val hasCustomVoiceRecording: Boolean = false,
    val customVoiceDurationSeconds: Int = 0,
    val isRecordingVoice: Boolean = false,
    val recordingVoiceSeconds: Int = 0,
    val voiceRecorderError: String? = null,
    val previewingRingtoneId: String? = null,
    val allScooters: List<ElectricScooter> = VietnamScooterCatalog.builtInScooters,
    val selectedScooter: ElectricScooter = VietnamScooterCatalog.defaultScooter,
    val selectedBatteryPackId: String = "main",
    val activePackOption: BatteryPackOption? = null,
    val activeNominalCapacityWh: Int = VietnamScooterCatalog.defaultScooter.batteryCapacityWh,
    val activeChargerWatts: Int = VietnamScooterCatalog.defaultScooter.defaultChargerWatts,
    val isCustomChargerOverride: Boolean = false,
    val startPercent: Int = 20,
    val targetPercent: Int = 85,
    val estimate: ChargingEstimate = ChargingEstimator.estimate(
        capacityWh = VietnamScooterCatalog.defaultScooter.batteryCapacityWh,
        chargerWatts = VietnamScooterCatalog.defaultScooter.defaultChargerWatts,
        chemistry = VietnamScooterCatalog.defaultScooter.chemistry,
        startPercent = 20,
        targetPercent = 85
    ),
    val estimatedFinishEpochMs: Long = System.currentTimeMillis(),
    val timerPhase: TimerPhase = TimerPhase.IDLE,
    val remainingSeconds: Long = 0L,
    val totalDurationSeconds: Long = 0L,
    val timerEndEpochMs: Long = 0L,
    val timerScooterName: String = "",
    val timerStartPercent: Int = 20,
    val timerTargetPercent: Int = 85,
    val isAlarmRinging: Boolean = false,
    val searchQuery: String = "",
    val selectedBrandFilter: EvBrand? = null
) {
    val timerProgressFraction: Float
        get() {
            if (totalDurationSeconds <= 0L) return 0f
            val elapsed = (totalDurationSeconds - remainingSeconds).coerceAtLeast(0L)
            return (elapsed.toFloat() / totalDurationSeconds.toFloat()).coerceIn(0f, 1f)
        }

    val liveEstimatedPercent: Int
        get() = ChargingEstimator.estimateLivePercent(
            startPercent = timerStartPercent,
            targetPercent = timerTargetPercent,
            progressFraction = timerProgressFraction
        )

    fun activeAlarmSoundTitle(lang: AppLanguage = language): String = when {
        silentAlarmMode -> stringsFor(lang).silentAlertShortLabel
        isCustomVoiceSelected && hasCustomVoiceRecording -> stringsFor(lang).voiceAlarmTitle
        else -> selectedRingtone.title(lang)
    }

    val activeAlarmSoundTitleVi: String
        get() = activeAlarmSoundTitle(language)

    val activeAlarmSoundId: String
        get() = if (isCustomVoiceSelected && hasCustomVoiceRecording) {
            AlarmRingtone.CUSTOM_VOICE_ID
        } else {
            selectedRingtone.id
        }
}

private data class AudioAndVoiceState(
    val isRinging: Boolean,
    val previewId: String?,
    val isRecording: Boolean,
    val recordingSec: Int,
    val hasRecording: Boolean,
    val savedDurationSec: Int,
    val recorderError: String?
)

private data class CustomBgmStatus(
    val hasCustom: Boolean,
    val durationSec: Int,
    val version: Long,
    val isImporting: Boolean,
    val error: String?
)

class ChargingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PreferencesRepository(application)
    private val appContext get() = getApplication<Application>()

    private val currentTimeMillisFlow = MutableStateFlow(System.currentTimeMillis())
    private val searchQueryFlow = MutableStateFlow("")
    private val brandFilterFlow = MutableStateFlow<EvBrand?>(null)
    private val isImportingBgmFlow = MutableStateFlow(false)
    private val customBgmErrorFlow = MutableStateFlow<String?>(null)

    @Volatile
    private var latestPersistedState: PersistedAppState = PersistedAppState()

    private val filterFlow = combine(searchQueryFlow, brandFilterFlow) { query, brand ->
        query to brand
    }

    private val voiceRecordingFlow = combine(
        VoiceRecorderManager.isRecording,
        VoiceRecorderManager.recordingSeconds,
        VoiceRecorderManager.hasRecording,
        VoiceRecorderManager.savedDurationSeconds,
        VoiceRecorderManager.recorderError
    ) { isRec, recSec, hasRec, savedSec, err ->
        AudioAndVoiceState(
            isRinging = false,
            previewId = null,
            isRecording = isRec,
            recordingSec = recSec,
            hasRecording = hasRec,
            savedDurationSec = savedSec,
            recorderError = err
        )
    }

    private val audioFlow = combine(
        AlarmPlayer.isRinging,
        AlarmPlayer.previewingRingtoneId,
        voiceRecordingFlow
    ) { ringing, previewId, voice ->
        voice.copy(isRinging = ringing, previewId = previewId)
    }

    private val customBgmFlow = combine(
        CustomBgmManager.hasCustomMedia,
        CustomBgmManager.savedDurationSeconds,
        CustomBgmManager.fileVersion,
        isImportingBgmFlow,
        customBgmErrorFlow
    ) { hasCustom, durationSec, version, importing, err ->
        CustomBgmStatus(
            hasCustom = hasCustom,
            durationSec = durationSec,
            version = version,
            isImporting = importing,
            error = err
        )
    }

    val uiState: StateFlow<ChargingUiState> = combine(
        repository.stateFlow.onEach { latestPersistedState = it },
        audioFlow,
        customBgmFlow,
        currentTimeMillisFlow,
        filterFlow
    ) { persisted, audioVoice, customBgm, nowMs, (query, brandFilter) ->
        buildUiState(persisted, audioVoice, customBgm, nowMs, query, brandFilter)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ChargingUiState(isLoaded = false)
    )

    init {
        AlarmPlayer.ensureNotificationChannel(appContext)
        VoiceRecorderManager.refreshSavedStatus(appContext)
        CustomBgmManager.refreshSavedStatus(appContext)
        startTickerLoop()
    }

    private fun startTickerLoop() {
        viewModelScope.launch {
            while (true) {
                val now = System.currentTimeMillis()
                val persisted = latestPersistedState
                currentTimeMillisFlow.value = now
                VoiceRecorderManager.updateElapsedSeconds(appContext, persisted.language)

                if (persisted.timerPhase == TimerPhase.RUNNING &&
                    persisted.timerEndEpochMs > 0L &&
                    now >= persisted.timerEndEpochMs
                ) {
                    val allScooters = persisted.customScooters + VietnamScooterCatalog.builtInScooters
                    val selected = allScooters.find { it.id == persisted.selectedScooterId }
                        ?: VietnamScooterCatalog.defaultScooter
                    val scooterName = persisted.timerScooterName.ifBlank { selected.displayName(persisted.language) }
                    val ringtone = AlarmRingtone.fromId(persisted.selectedRingtoneId)
                    val useCustomVoice = persisted.selectedRingtoneId == AlarmRingtone.CUSTOM_VOICE_ID
                    triggerAlarmCompletion(
                        scooterName = scooterName,
                        targetPercent = persisted.timerTargetPercent,
                        ringtone = ringtone,
                        useCustomVoice = useCustomVoice,
                        silentMode = persisted.silentAlarmMode,
                        language = persisted.language
                    )
                }
                delay(400L)
            }
        }
    }

    private fun buildUiState(
        persisted: PersistedAppState,
        audioVoice: AudioAndVoiceState,
        customBgm: CustomBgmStatus,
        nowMs: Long,
        query: String,
        brandFilter: EvBrand?
    ): ChargingUiState {
        val allScooters = persisted.customScooters + VietnamScooterCatalog.builtInScooters
        val selected = allScooters.find { it.id == persisted.selectedScooterId }
            ?: VietnamScooterCatalog.defaultScooter

        val isOverride = persisted.customChargerWatts > 0 &&
            persisted.customChargerWatts != selected.defaultChargerWatts
        val activeWatts = if (persisted.customChargerWatts > 0) {
            persisted.customChargerWatts
        } else {
            selected.defaultChargerWatts
        }

        val dualConfig = selected.dualBatteryConfig
        val activePackOption = if (dualConfig != null && !dualConfig.chargesSimultaneously) {
            dualConfig.packs.find { it.id == persisted.selectedBatteryPackId }
                ?: dualConfig.packs.firstOrNull()
        } else {
            null
        }
        val activeNominalCapacityWh = activePackOption?.capacityWh ?: selected.batteryCapacityWh

        val batteryHealth = ChargingEstimator.estimateBatteryHealth(
            nominalCapacityWh = activeNominalCapacityWh,
            chemistry = selected.chemistry,
            yearsUsed = persisted.batteryAgeYears,
            usageIntensity = persisted.usageIntensity,
            chargingHabit = persisted.chargingHabit
        )

        val startPct = persisted.startPercent.coerceIn(0, 99)
        val targetPct = persisted.targetPercent.coerceIn(0, 100)

        val estimate = ChargingEstimator.estimate(
            capacityWh = batteryHealth.effectiveCapacityWh,
            chargerWatts = activeWatts,
            chemistry = selected.chemistry,
            startPercent = startPct,
            targetPercent = targetPct
        )

        val effectivePhase = when {
            audioVoice.isRinging || persisted.timerPhase == TimerPhase.RINGING -> TimerPhase.RINGING
            persisted.timerPhase == TimerPhase.RUNNING &&
                persisted.timerEndEpochMs > 0L &&
                nowMs >= persisted.timerEndEpochMs -> TimerPhase.RINGING
            else -> persisted.timerPhase
        }

        val remainingSec = when (effectivePhase) {
            TimerPhase.RUNNING -> ((persisted.timerEndEpochMs - nowMs + 999L) / 1000L).coerceAtLeast(0L)
            TimerPhase.PAUSED -> persisted.timerPausedRemainingSec.coerceAtLeast(0L)
            TimerPhase.RINGING, TimerPhase.IDLE -> 0L
        }

        val ringtone = AlarmRingtone.fromId(persisted.selectedRingtoneId)
        val isCustomVoiceSelected = persisted.selectedRingtoneId == AlarmRingtone.CUSTOM_VOICE_ID &&
            audioVoice.hasRecording
        val isCustomBgmSelected = persisted.selectedBgmTrackId == BackgroundMusicTrack.CUSTOM_BGM_ID &&
            customBgm.hasCustom

        return ChargingUiState(
            isLoaded = true,
            languageSelected = persisted.languageSelected,
            language = persisted.language,
            fontChoice = persisted.fontChoice,
            fontScale = persisted.fontScale,
            tutorialCompleted = persisted.tutorialCompleted,
            onboardingCompleted = persisted.onboardingCompleted,
            interactiveTourCompleted = persisted.interactiveTourCompleted,
            userName = persisted.userName,
            batteryAgeYears = persisted.batteryAgeYears,
            usageIntensity = persisted.usageIntensity,
            chargingHabit = persisted.chargingHabit,
            themeMode = persisted.themeMode,
            batteryHealth = batteryHealth,
            selectedRingtone = ringtone,
            silentAlarmMode = persisted.silentAlarmMode,
            bgmEnabled = persisted.bgmEnabled,
            selectedBgmTrack = BackgroundMusicTrack.fromId(persisted.selectedBgmTrackId),
            isCustomBgmSelected = isCustomBgmSelected,
            hasCustomBgm = customBgm.hasCustom,
            customBgmName = persisted.customBgmName,
            customBgmDurationSeconds = customBgm.durationSec,
            customBgmVersion = customBgm.version,
            isImportingCustomBgm = customBgm.isImporting,
            customBgmError = customBgm.error,
            bgmVolume = persisted.bgmVolume,
            isCustomVoiceSelected = isCustomVoiceSelected,
            hasCustomVoiceRecording = audioVoice.hasRecording,
            customVoiceDurationSeconds = audioVoice.savedDurationSec,
            isRecordingVoice = audioVoice.isRecording,
            recordingVoiceSeconds = audioVoice.recordingSec,
            voiceRecorderError = audioVoice.recorderError,
            previewingRingtoneId = audioVoice.previewId,
            allScooters = allScooters,
            selectedScooter = selected,
            selectedBatteryPackId = activePackOption?.id ?: persisted.selectedBatteryPackId,
            activePackOption = activePackOption,
            activeNominalCapacityWh = activeNominalCapacityWh,
            activeChargerWatts = activeWatts,
            isCustomChargerOverride = isOverride,
            startPercent = startPct,
            targetPercent = targetPct,
            estimate = estimate,
            estimatedFinishEpochMs = nowMs + estimate.totalSeconds * 1000L,
            timerPhase = effectivePhase,
            remainingSeconds = remainingSec,
            totalDurationSeconds = persisted.timerTotalDurationSec,
            timerEndEpochMs = persisted.timerEndEpochMs,
            timerScooterName = persisted.timerScooterName.ifBlank { selected.displayName(persisted.language) },
            timerStartPercent = persisted.timerStartPercent,
            timerTargetPercent = persisted.timerTargetPercent,
            isAlarmRinging = effectivePhase == TimerPhase.RINGING,
            searchQuery = query,
            selectedBrandFilter = brandFilter
        )
    }

    fun selectInitialLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.selectInitialLanguage(language)
        }
        AlarmPlayer.ensureNotificationChannel(appContext, language)
    }

    fun updateLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.updateLanguage(language)
        }
        AlarmPlayer.ensureNotificationChannel(appContext, language)
    }

    fun updateFontChoice(choice: AppFontChoice) {
        viewModelScope.launch {
            repository.updateFontChoice(choice)
        }
    }

    fun updateFontScale(scale: Float) {
        viewModelScope.launch {
            repository.updateFontScale(scale)
        }
    }

    fun completeTutorial() {
        viewModelScope.launch {
            repository.completeTutorial()
        }
    }

    fun completeInteractiveTour() {
        viewModelScope.launch {
            repository.completeInteractiveTour()
        }
    }

    fun replayInteractiveTour() {
        viewModelScope.launch {
            repository.resetInteractiveTour()
        }
    }

    fun completeOnboarding(
        userName: String,
        scooterId: String,
        batteryAgeYears: Float,
        usageIntensity: UsageIntensity,
        chargingHabit: ChargingHabit
    ) {
        viewModelScope.launch {
            repository.completeOnboarding(
                userName = userName,
                scooterId = scooterId,
                batteryAgeYears = batteryAgeYears,
                usageIntensity = usageIntensity,
                chargingHabit = chargingHabit
            )
        }
    }

    fun updateUserProfile(
        userName: String,
        batteryAgeYears: Float,
        usageIntensity: UsageIntensity,
        chargingHabit: ChargingHabit
    ) {
        viewModelScope.launch {
            repository.updateUserProfile(
                userName = userName,
                batteryAgeYears = batteryAgeYears,
                usageIntensity = usageIntensity,
                chargingHabit = chargingHabit
            )
        }
    }

    fun updateThemeMode(themeMode: AppThemeMode) {
        viewModelScope.launch {
            repository.updateThemeMode(themeMode)
        }
    }

    fun selectRingtone(ringtone: AlarmRingtone) {
        viewModelScope.launch {
            repository.updateRingtone(ringtone.id)
        }
    }

    fun updateBgmEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateBgmEnabled(enabled)
        }
    }

    fun selectBgmTrack(track: BackgroundMusicTrack) {
        customBgmErrorFlow.value = null
        viewModelScope.launch {
            repository.updateBgmTrack(track.id)
            if (!latestPersistedState.bgmEnabled) {
                repository.updateBgmEnabled(true)
            }
        }
    }

    fun selectCustomBgm() {
        if (!CustomBgmManager.hasCustomMedia.value) return
        customBgmErrorFlow.value = null
        viewModelScope.launch {
            repository.updateBgmTrack(BackgroundMusicTrack.CUSTOM_BGM_ID)
            if (!latestPersistedState.bgmEnabled) {
                repository.updateBgmEnabled(true)
            }
        }
    }

    fun importCustomBgm(uri: Uri) {
        if (isImportingBgmFlow.value) return
        isImportingBgmFlow.value = true
        customBgmErrorFlow.value = null
        viewModelScope.launch {
            val result = CustomBgmManager.importFromUri(
                context = appContext,
                uri = uri,
                language = latestPersistedState.language
            )
            when (result) {
                is CustomBgmManager.ImportResult.Success -> {
                    repository.updateCustomBgmName(result.displayName)
                    repository.updateBgmTrack(BackgroundMusicTrack.CUSTOM_BGM_ID)
                    repository.updateBgmEnabled(true)
                }
                is CustomBgmManager.ImportResult.Error -> {
                    customBgmErrorFlow.value = result.message
                }
            }
            isImportingBgmFlow.value = false
        }
    }

    fun deleteCustomBgm() {
        CustomBgmManager.deleteCustomBgm(appContext)
        customBgmErrorFlow.value = null
        viewModelScope.launch {
            repository.updateCustomBgmName("")
            if (latestPersistedState.selectedBgmTrackId == BackgroundMusicTrack.CUSTOM_BGM_ID) {
                repository.updateBgmTrack(BackgroundMusicTrack.CYBER_VOLT.id)
            }
        }
    }

    fun clearCustomBgmError() {
        customBgmErrorFlow.value = null
    }

    fun updateBgmVolume(volume: Float) {
        viewModelScope.launch {
            repository.updateBgmVolume(volume)
        }
    }

    fun updateSilentAlarmMode(enabled: Boolean) {
        if (enabled) {
            AlarmPlayer.stopPreview()
        }
        viewModelScope.launch {
            repository.updateSilentAlarmMode(enabled)
        }
        val persisted = latestPersistedState
        if (persisted.timerPhase == TimerPhase.RUNNING &&
            persisted.timerEndEpochMs > System.currentTimeMillis()
        ) {
            val current = uiState.value
            val scooterName = persisted.timerScooterName.ifBlank { current.selectedScooter.displayName(current.language) }
            ChargingAlarmScheduler.scheduleAlarm(
                context = appContext,
                triggerAtMillis = persisted.timerEndEpochMs,
                scooterName = scooterName,
                targetPercent = persisted.timerTargetPercent,
                ringtoneId = current.activeAlarmSoundId,
                silentMode = enabled,
                language = current.language
            )
        }
    }

    fun selectCustomVoiceAlarm() {
        if (!VoiceRecorderManager.hasRecording.value) return
        viewModelScope.launch {
            repository.updateRingtone(AlarmRingtone.CUSTOM_VOICE_ID)
        }
    }

    fun startVoiceRecording() {
        VoiceRecorderManager.startRecording(appContext, uiState.value.language)
    }

    fun stopAndSaveVoiceRecording() {
        val saved = VoiceRecorderManager.stopRecording(appContext, uiState.value.language)
        if (saved) {
            viewModelScope.launch {
                repository.updateRingtone(AlarmRingtone.CUSTOM_VOICE_ID)
            }
        }
    }

    fun cancelVoiceRecording() {
        VoiceRecorderManager.cancelRecordingIfActive(appContext)
    }

    fun deleteCustomVoiceRecording() {
        VoiceRecorderManager.deleteRecording(appContext)
        if (latestPersistedState.selectedRingtoneId == AlarmRingtone.CUSTOM_VOICE_ID) {
            viewModelScope.launch {
                repository.updateRingtone(AlarmRingtone.DIGITAL_BEEP.id)
            }
        }
    }

    fun clearVoiceRecorderError() {
        VoiceRecorderManager.clearError()
    }

    fun toggleCustomVoicePreview() {
        AlarmPlayer.toggleCustomVoicePreview(appContext)
    }

    fun toggleRingtonePreview(ringtone: AlarmRingtone) {
        AlarmPlayer.togglePreview(appContext, ringtone)
    }

    fun stopRingtonePreview() {
        AlarmPlayer.stopPreview()
    }

    fun logout() {
        AlarmPlayer.stopAlarm(appContext)
        AlarmPlayer.stopPreview()
        VoiceRecorderManager.cancelRecordingIfActive(appContext)
        ChargingAlarmScheduler.cancelAlarm(appContext)
        viewModelScope.launch {
            repository.logout()
        }
    }

    fun selectScooter(scooter: ElectricScooter) {
        viewModelScope.launch {
            repository.updateSelection(scooter.id, 0)
        }
    }

    fun selectBatteryPack(packId: String) {
        viewModelScope.launch {
            repository.updateSelectedBatteryPack(packId)
        }
    }

    fun setChargerWatts(watts: Int) {
        val safeWatts = watts.coerceIn(50, 5000)
        viewModelScope.launch {
            repository.updateSelection(uiState.value.selectedScooter.id, safeWatts)
        }
    }

    fun resetToDefaultCharger() {
        viewModelScope.launch {
            repository.updateSelection(uiState.value.selectedScooter.id, 0)
        }
    }

    fun updateStartPercent(startPct: Int) {
        val clampedStart = startPct.coerceIn(0, 99)
        val currentTarget = uiState.value.targetPercent
        val adjustedTarget = if (currentTarget <= clampedStart) {
            (clampedStart + 1).coerceAtMost(100)
        } else {
            currentTarget
        }
        viewModelScope.launch {
            repository.updateBatteryRange(clampedStart, adjustedTarget)
        }
    }

    fun updateTargetPercent(targetPct: Int) {
        val clampedTarget = targetPct.coerceIn(1, 100)
        val currentStart = uiState.value.startPercent
        val adjustedStart = if (currentStart >= clampedTarget) {
            (clampedTarget - 1).coerceAtLeast(0)
        } else {
            currentStart
        }
        viewModelScope.launch {
            repository.updateBatteryRange(adjustedStart, clampedTarget)
        }
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun selectBrandFilter(brand: EvBrand?) {
        brandFilterFlow.value = brand
    }

    fun addCustomScooter(
        name: String,
        capacityWh: Int,
        chargerWatts: Int,
        chemistry: BatteryChemistry
    ) {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || capacityWh <= 0 || chargerWatts <= 0) return

        val newScooter = ElectricScooter(
            id = "custom_${System.currentTimeMillis()}",
            brand = EvBrand.OTHER,
            name = trimmed,
            batteryCapacityWh = capacityWh,
            voltageSpec = "Tùy chỉnh · ${capacityWh}Wh",
            chemistry = chemistry,
            defaultChargerWatts = chargerWatts,
            isCustom = true
        )

        viewModelScope.launch {
            val currentCustom = uiState.value.allScooters.filter { it.isCustom }
            repository.saveCustomScooters(listOf(newScooter) + currentCustom)
            repository.updateSelection(newScooter.id, 0)
        }
    }

    fun deleteCustomScooter(scooterId: String) {
        viewModelScope.launch {
            val updatedCustom = uiState.value.allScooters
                .filter { it.isCustom && it.id != scooterId }
            repository.saveCustomScooters(updatedCustom)
            if (uiState.value.selectedScooter.id == scooterId) {
                repository.updateSelection(VietnamScooterCatalog.defaultScooter.id, 0)
            }
        }
    }

    fun startCountdown(overrideSecondsForDemo: Long? = null) {
        val current = uiState.value
        val durationSec = overrideSecondsForDemo ?: current.estimate.totalSeconds
        if (durationSec <= 0L) return

        val now = System.currentTimeMillis()
        val endMs = now + durationSec * 1000L
        val scooterName = if (current.activePackOption != null) {
            "${current.selectedScooter.displayName(current.language)} · ${current.activePackOption.label(current.language)}"
        } else {
            current.selectedScooter.displayName(current.language)
        }

        AlarmPlayer.stopAlarm(appContext)
        AlarmPlayer.stopPreview()
        ChargingAlarmScheduler.scheduleAlarm(
            context = appContext,
            triggerAtMillis = endMs,
            scooterName = scooterName,
            targetPercent = current.targetPercent,
            ringtoneId = current.activeAlarmSoundId,
            silentMode = current.silentAlarmMode,
            language = current.language
        )
        AlarmPlayer.postOngoingChargingNotification(
            context = appContext,
            scooterName = scooterName,
            startPercent = current.startPercent,
            targetPercent = current.targetPercent,
            finishClock = ChargingEstimator.formatClockTime(endMs),
            language = current.language
        )

        viewModelScope.launch {
            repository.saveTimerRunning(
                endEpochMs = endMs,
                totalDurationSec = durationSec,
                scooterName = scooterName,
                startPercent = current.startPercent,
                targetPercent = current.targetPercent
            )
            currentTimeMillisFlow.value = now
        }
    }

    fun pauseCountdown() {
        val current = uiState.value
        if (current.timerPhase != TimerPhase.RUNNING) return

        ChargingAlarmScheduler.cancelAlarm(appContext)
        AlarmPlayer.cancelOngoingChargingNotification(appContext)
        val remaining = current.remainingSeconds.coerceAtLeast(1L)
        viewModelScope.launch {
            repository.saveTimerPaused(remaining)
        }
    }

    fun resumeCountdown() {
        val current = uiState.value
        if (current.timerPhase != TimerPhase.PAUSED) return

        val now = System.currentTimeMillis()
        val newEndMs = now + current.remainingSeconds.coerceAtLeast(1L) * 1000L
        ChargingAlarmScheduler.scheduleAlarm(
            context = appContext,
            triggerAtMillis = newEndMs,
            scooterName = current.timerScooterName,
            targetPercent = current.timerTargetPercent,
            ringtoneId = current.activeAlarmSoundId,
            silentMode = current.silentAlarmMode,
            language = current.language
        )
        AlarmPlayer.postOngoingChargingNotification(
            context = appContext,
            scooterName = current.timerScooterName,
            startPercent = current.timerStartPercent,
            targetPercent = current.timerTargetPercent,
            finishClock = ChargingEstimator.formatClockTime(newEndMs),
            language = current.language
        )
        viewModelScope.launch {
            repository.saveTimerResumed(newEndMs)
            currentTimeMillisFlow.value = now
        }
    }

    fun addFiveMinutes() {
        val current = uiState.value
        val extraSec = 300L
        when (current.timerPhase) {
            TimerPhase.RUNNING -> {
                val now = System.currentTimeMillis()
                val newEndMs = current.timerEndEpochMs + extraSec * 1000L
                val newTotal = current.totalDurationSeconds + extraSec
                ChargingAlarmScheduler.scheduleAlarm(
                    context = appContext,
                    triggerAtMillis = newEndMs,
                    scooterName = current.timerScooterName,
                    targetPercent = current.timerTargetPercent,
                    ringtoneId = current.activeAlarmSoundId,
                    silentMode = current.silentAlarmMode,
                    language = current.language
                )
                AlarmPlayer.postOngoingChargingNotification(
                    context = appContext,
                    scooterName = current.timerScooterName,
                    startPercent = current.timerStartPercent,
                    targetPercent = current.timerTargetPercent,
                    finishClock = ChargingEstimator.formatClockTime(newEndMs),
                    language = current.language
                )
                viewModelScope.launch {
                    repository.saveTimerRunning(
                        endEpochMs = newEndMs,
                        totalDurationSec = newTotal,
                        scooterName = current.timerScooterName,
                        startPercent = current.timerStartPercent,
                        targetPercent = current.timerTargetPercent
                    )
                    currentTimeMillisFlow.value = now
                }
            }
            TimerPhase.PAUSED -> {
                val newRemaining = current.remainingSeconds + extraSec
                viewModelScope.launch {
                    repository.saveTimerPaused(newRemaining)
                }
            }
            else -> Unit
        }
    }

    fun cancelCountdown() {
        AlarmPlayer.stopAlarm(appContext)
        ChargingAlarmScheduler.cancelAlarm(appContext)
        viewModelScope.launch {
            repository.clearTimer()
        }
    }

    fun testAlarmRing() {
        val current = uiState.value
        val scooterName = if (current.activePackOption != null) {
            "${current.selectedScooter.displayName(current.language)} · ${current.activePackOption.label(current.language)}"
        } else {
            current.selectedScooter.displayName(current.language)
        }
        triggerAlarmCompletion(
            scooterName = scooterName,
            targetPercent = current.targetPercent,
            ringtone = current.selectedRingtone,
            useCustomVoice = current.isCustomVoiceSelected && current.hasCustomVoiceRecording,
            silentMode = current.silentAlarmMode,
            language = current.language
        )
    }

    fun dismissAlarm() {
        AlarmPlayer.stopAlarm(appContext)
        ChargingAlarmScheduler.cancelAlarm(appContext)
        viewModelScope.launch {
            repository.clearTimer()
        }
    }

    private fun triggerAlarmCompletion(
        scooterName: String,
        targetPercent: Int,
        ringtone: AlarmRingtone,
        useCustomVoice: Boolean,
        silentMode: Boolean,
        language: AppLanguage = AppLanguage.VI
    ) {
        AlarmPlayer.startAlarm(
            context = appContext,
            ringtone = ringtone,
            useCustomVoice = useCustomVoice,
            silentMode = silentMode
        )
        AlarmPlayer.postAlarmNotification(
            context = appContext,
            scooterName = scooterName,
            targetPercent = targetPercent,
            silentMode = silentMode,
            language = language
        )
        viewModelScope.launch {
            repository.saveTimerRinging()
        }
    }
}
