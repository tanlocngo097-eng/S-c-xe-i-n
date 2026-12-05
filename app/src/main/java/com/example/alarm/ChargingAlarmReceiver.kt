package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.AlarmRingtone
import com.example.data.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ChargingAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val scooterName = intent.getStringExtra(ChargingAlarmScheduler.EXTRA_SCOOTER_NAME)
            ?: "Xe máy điện"
        val targetPercent = intent.getIntExtra(ChargingAlarmScheduler.EXTRA_TARGET_PERCENT, 80)
        val ringtoneId = intent.getStringExtra(ChargingAlarmScheduler.EXTRA_RINGTONE_ID)
        val useCustomVoice = ringtoneId == AlarmRingtone.CUSTOM_VOICE_ID
        val ringtone = AlarmRingtone.fromId(ringtoneId)

        AlarmPlayer.startAlarm(context, ringtone, useCustomVoice = useCustomVoice)
        AlarmPlayer.postAlarmNotification(context, scooterName, targetPercent)

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                PreferencesRepository(context.applicationContext).saveTimerRinging()
            }
            pendingResult.finish()
        }
    }
}
