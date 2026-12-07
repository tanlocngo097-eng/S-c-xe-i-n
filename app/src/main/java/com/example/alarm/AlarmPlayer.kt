package com.example.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AlarmRingtone
import com.example.data.AppLanguage
import com.example.ui.i18n.stringsFor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object AlarmPlayer {

    const val CHANNEL_ID = "ev_charge_alarm_channel_v2"
    private const val LEGACY_CHANNEL_ID = "ev_charge_alarm_channel"
    const val ONGOING_CHANNEL_ID = "ev_charge_ongoing_channel"
    const val NOTIFICATION_ID = 1001
    const val ONGOING_NOTIFICATION_ID = 1002

    private var mediaPlayer: MediaPlayer? = null
    private var previewPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null

    private val _isRinging = MutableStateFlow(false)
    val isRinging: StateFlow<Boolean> = _isRinging.asStateFlow()

    private val _previewingRingtoneId = MutableStateFlow<String?>(null)
    val previewingRingtoneId: StateFlow<String?> = _previewingRingtoneId.asStateFlow()

    @Synchronized
    fun startAlarm(
        context: Context,
        ringtone: AlarmRingtone = AlarmRingtone.DIGITAL_BEEP,
        useCustomVoice: Boolean = false,
        silentMode: Boolean = false
    ) {
        val appContext = context.applicationContext
        stopPreview()
        if (_isRinging.value && (silentMode || mediaPlayer?.isPlaying == true)) return

        _isRinging.value = true
        if (!silentMode) {
            startSound(appContext, ringtone, useCustomVoice)
        } else {
            runCatching {
                mediaPlayer?.let { player ->
                    player.setOnCompletionListener(null)
                    if (player.isPlaying) {
                        player.stop()
                    }
                    player.release()
                }
            }
            mediaPlayer = null
        }
        startVibration(appContext)
    }

    @Synchronized
    fun stopAlarm(context: Context) {
        val appContext = context.applicationContext
        _isRinging.value = false

        runCatching {
            mediaPlayer?.let { player ->
                player.setOnCompletionListener(null)
                if (player.isPlaying) {
                    player.stop()
                }
                player.release()
            }
        }
        mediaPlayer = null

        runCatching {
            vibrator?.cancel()
        }
        vibrator = null

        val notificationManager =
            appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        notificationManager?.cancel(NOTIFICATION_ID)
        notificationManager?.cancel(ONGOING_NOTIFICATION_ID)
    }

    @Synchronized
    fun togglePreview(context: Context, ringtone: AlarmRingtone) {
        if (_previewingRingtoneId.value == ringtone.id) {
            stopPreview()
            return
        }
        stopPreview()

        val appContext = context.applicationContext
        runCatching {
            val afd = appContext.resources.openRawResourceFd(ringtone.rawResId)
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setVolume(1.0f, 1.0f)
                isLooping = false
                setOnCompletionListener {
                    stopPreview()
                }
                prepare()
                start()
            }
            previewPlayer = player
            _previewingRingtoneId.value = ringtone.id
        }.onFailure {
            _previewingRingtoneId.value = null
        }
    }

    @Synchronized
    fun toggleCustomVoicePreview(context: Context) {
        if (_previewingRingtoneId.value == AlarmRingtone.CUSTOM_VOICE_ID) {
            stopPreview()
            return
        }
        stopPreview()

        val appContext = context.applicationContext
        val voiceFile = VoiceRecorderManager.getVoiceFileIfExists(appContext) ?: return
        runCatching {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(voiceFile.absolutePath)
                setVolume(1.0f, 1.0f)
                isLooping = false
                setOnCompletionListener {
                    stopPreview()
                }
                prepare()
                start()
            }
            previewPlayer = player
            _previewingRingtoneId.value = AlarmRingtone.CUSTOM_VOICE_ID
        }.onFailure {
            _previewingRingtoneId.value = null
        }
    }

    @Synchronized
    fun stopPreview() {
        runCatching {
            previewPlayer?.let { player ->
                player.setOnCompletionListener(null)
                if (player.isPlaying) {
                    player.stop()
                }
                player.release()
            }
        }
        previewPlayer = null
        _previewingRingtoneId.value = null
    }

    private fun startSound(context: Context, ringtone: AlarmRingtone, useCustomVoice: Boolean) {
        val playedCustomVoice = if (useCustomVoice) {
            val voiceFile = VoiceRecorderManager.getVoiceFileIfExists(context)
            if (voiceFile != null) {
                runCatching {
                    mediaPlayer?.release()
                    val player = MediaPlayer().apply {
                        setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                .build()
                        )
                        setDataSource(voiceFile.absolutePath)
                        setVolume(1.0f, 1.0f)
                        isLooping = true
                        setOnCompletionListener { mp ->
                            if (_isRinging.value) {
                                runCatching {
                                    mp.seekTo(0)
                                    mp.start()
                                }
                            }
                        }
                        prepare()
                        start()
                    }
                    mediaPlayer = player
                    true
                }.getOrDefault(false)
            } else {
                false
            }
        } else {
            false
        }

        if (playedCustomVoice) return

        val playedRaw = runCatching {
            mediaPlayer?.release()
            val afd = context.resources.openRawResourceFd(ringtone.rawResId)
            val player = MediaPlayer().apply {
                // Use USAGE_MEDIA so audio routes reliably on both devices and streaming emulators
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setVolume(1.0f, 1.0f)
                isLooping = true
                setOnCompletionListener { mp ->
                    if (_isRinging.value) {
                        runCatching {
                            mp.seekTo(0)
                            mp.start()
                        }
                    }
                }
                prepare()
                start()
            }
            mediaPlayer = player
            true
        }.getOrDefault(false)

        if (!playedRaw) {
            runCatching {
                mediaPlayer?.release()
                val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                if (alarmUri != null) {
                    val player = MediaPlayer().apply {
                        setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .build()
                        )
                        setDataSource(context, alarmUri)
                        setVolume(1.0f, 1.0f)
                        isLooping = true
                        prepare()
                        start()
                    }
                    mediaPlayer = player
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun startVibration(context: Context) {
        runCatching {
            val vib = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager =
                    context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            vibrator = vib
            val pattern = longArrayOf(0L, 600L, 400L, 600L, 800L)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib?.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                vib?.vibrate(pattern, 0)
            }
        }
    }

    fun areNotificationsPermitted(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }
        return androidx.core.app.NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun ensureNotificationChannel(context: Context, language: AppLanguage = AppLanguage.VI) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    ?: return
            val s = stringsFor(language)
            runCatching { manager.deleteNotificationChannel(LEGACY_CHANNEL_ID) }

            val existingAlarmChannel = manager.getNotificationChannel(CHANNEL_ID)
            if (existingAlarmChannel == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    s.notifChannelName,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = s.notifChannelDesc
                    lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
                    enableLights(true)
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0L, 350L, 200L, 350L)
                    setSound(null, null)
                }
                manager.createNotificationChannel(channel)
            } else {
                existingAlarmChannel.name = s.notifChannelName
                existingAlarmChannel.description = s.notifChannelDesc
                manager.createNotificationChannel(existingAlarmChannel)
            }

            val existingOngoingChannel = manager.getNotificationChannel(ONGOING_CHANNEL_ID)
            if (existingOngoingChannel == null) {
                val ongoingChannel = NotificationChannel(
                    ONGOING_CHANNEL_ID,
                    s.notifOngoingChannelName,
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = s.notifOngoingChannelDesc
                    setSound(null, null)
                    enableVibration(false)
                }
                manager.createNotificationChannel(ongoingChannel)
            } else {
                existingOngoingChannel.name = s.notifOngoingChannelName
                existingOngoingChannel.description = s.notifOngoingChannelDesc
                manager.createNotificationChannel(existingOngoingChannel)
            }
        }
    }

    fun postOngoingChargingNotification(
        context: Context,
        scooterName: String,
        startPercent: Int,
        targetPercent: Int,
        finishClock: String,
        language: AppLanguage = AppLanguage.VI
    ) {
        val appContext = context.applicationContext
        if (!areNotificationsPermitted(appContext)) return
        ensureNotificationChannel(appContext, language)
        val s = stringsFor(language)

        val openAppIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            appContext,
            12,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(appContext, ONGOING_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_ev_charge)
            .setColor(0xFF009160.toInt())
            .setContentTitle(s.notifOngoingTitle(scooterName, startPercent, targetPercent))
            .setContentText(s.notifOngoingText(finishClock))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(openPendingIntent)
            .build()

        val manager =
            appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        runCatching {
            manager?.notify(ONGOING_NOTIFICATION_ID, notification)
        }.onFailure { err ->
            android.util.Log.e("AlarmPlayer", "Failed to post ongoing notification", err)
        }
    }

    fun cancelOngoingChargingNotification(context: Context) {
        val appContext = context.applicationContext
        val manager =
            appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        manager?.cancel(ONGOING_NOTIFICATION_ID)
    }

    fun postAlarmNotification(
        context: Context,
        scooterName: String,
        targetPercent: Int,
        silentMode: Boolean = false,
        language: AppLanguage = AppLanguage.VI
    ) {
        val appContext = context.applicationContext
        ensureNotificationChannel(appContext, language)
        cancelOngoingChargingNotification(appContext)
        val s = stringsFor(language)

        val openAppIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            appContext,
            10,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(appContext, AlarmStopReceiver::class.java)
        val stopPendingIntent = PendingIntent.getBroadcast(
            appContext,
            11,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = s.notifAlarmTitle(scooterName, targetPercent)
        val body = if (silentMode) s.notifAlarmBodySilent else s.notifAlarmBody
        val stopLabel = if (silentMode) s.notifActionStopSilent else s.notifActionStop

        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_ev_charge)
            .setColor(0xFF009160.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setTicker(title)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setVibrate(longArrayOf(0L, 350L, 200L, 350L))
            .setDefaults(NotificationCompat.DEFAULT_LIGHTS)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(openPendingIntent)
            .setFullScreenIntent(openPendingIntent, true)
            .addAction(
                0,
                stopLabel,
                stopPendingIntent
            )
            .build()

        val manager =
            appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        runCatching {
            manager?.notify(NOTIFICATION_ID, notification)
        }.onFailure { err ->
            android.util.Log.e("AlarmPlayer", "Failed to post alarm notification", err)
        }
    }
}
