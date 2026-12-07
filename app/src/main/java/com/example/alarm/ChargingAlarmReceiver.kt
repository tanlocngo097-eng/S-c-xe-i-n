package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.AlarmRingtone
import com.example.data.AppLanguage
import com.example.data.PreferencesRepository
import com.example.ui.i18n.stringsFor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ChargingAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val language = AppLanguage.fromId(
            intent.getStringExtra(ChargingAlarmScheduler.EXTRA_LANGUAGE_ID)
        )
        val scooterName = intent.getStringExtra(ChargingAlarmScheduler.EXTRA_SCOOTER_NAME)
            ?: stringsFor(language).defaultScooterFallback
        val targetPercent = intent.getIntExtra(ChargingAlarmScheduler.EXTRA_TARGET_PERCENT, 80)
        val ringtoneId = intent.getStringExtra(ChargingAlarmScheduler.EXTRA_RINGTONE_ID)
        val silentMode = intent.getBooleanExtra(ChargingAlarmScheduler.EXTRA_SILENT_MODE, false)
        val useCustomVoice = ringtoneId == AlarmRingtone.CUSTOM_VOICE_ID
        val ringtone = AlarmRingtone.fromId(ringtoneId)

        AlarmPlayer.startAlarm(
            context = context,
            ringtone = ringtone,
            useCustomVoice = useCustomVoice,
            silentMode = silentMode
        )
        AlarmPlayer.postAlarmNotification(
            context = context,
            scooterName = scooterName,
            targetPercent = targetPercent,
            silentMode = silentMode,
            language = language
        )

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                PreferencesRepository(context.applicationContext).saveTimerRinging()
            }
            pendingResult.finish()
        }
    }
}
