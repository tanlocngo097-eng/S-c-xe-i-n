package com.example.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.MainActivity
import com.example.data.AlarmRingtone
import com.example.data.AppLanguage

object ChargingAlarmScheduler {

    private const val REQUEST_CODE_ALARM = 2001

    const val EXTRA_SCOOTER_NAME = "extra_scooter_name"
    const val EXTRA_TARGET_PERCENT = "extra_target_percent"
    const val EXTRA_RINGTONE_ID = "extra_ringtone_id"
    const val EXTRA_SILENT_MODE = "extra_silent_mode"
    const val EXTRA_LANGUAGE_ID = "extra_language_id"

    fun scheduleAlarm(
        context: Context,
        triggerAtMillis: Long,
        scooterName: String,
        targetPercent: Int,
        ringtoneId: String = AlarmRingtone.DIGITAL_BEEP.id,
        silentMode: Boolean = false,
        language: AppLanguage = AppLanguage.VI
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val alarmIntent = Intent(context, ChargingAlarmReceiver::class.java).apply {
            putExtra(EXTRA_SCOOTER_NAME, scooterName)
            putExtra(EXTRA_TARGET_PERCENT, targetPercent)
            putExtra(EXTRA_RINGTONE_ID, ringtoneId)
            putExtra(EXTRA_SILENT_MODE, silentMode)
            putExtra(EXTRA_LANGUAGE_ID, language.id)
        }
        val alarmPendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_ALARM,
            alarmIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val showAppIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE_ALARM + 1,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        runCatching {
            val clockInfo = AlarmManager.AlarmClockInfo(triggerAtMillis, showAppIntent)
            alarmManager.setAlarmClock(clockInfo, alarmPendingIntent)
        }.onFailure {
            runCatching {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    alarmPendingIntent
                )
            }
        }
    }

    fun cancelAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ChargingAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_ALARM,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}
