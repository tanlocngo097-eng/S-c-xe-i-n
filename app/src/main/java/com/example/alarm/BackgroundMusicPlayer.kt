package com.example.alarm

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.data.BackgroundMusicTrack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object BackgroundMusicPlayer {

    private var player: MediaPlayer? = null
    private var loadedTrackKey: String? = null
    private var desiredEnabled: Boolean = false
    private var desiredTrack: BackgroundMusicTrack = BackgroundMusicTrack.CYBER_VOLT
    private var desiredUseCustomMedia: Boolean = false
    private var desiredCustomVersion: Long = 0L
    private var desiredVolume: Float = 0.42f
    private var isAppForeground: Boolean = true
    private var isSuppressed: Boolean = false
    private var isDuckedForVoice: Boolean = false

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private fun computeDesiredKey(): String {
        return if (desiredUseCustomMedia) {
            "${BackgroundMusicTrack.CUSTOM_BGM_ID}:$desiredCustomVersion"
        } else {
            desiredTrack.id
        }
    }

    @Synchronized
    fun syncState(
        context: Context,
        enabled: Boolean,
        track: BackgroundMusicTrack,
        useCustomMedia: Boolean,
        customMediaVersion: Long,
        volume: Float,
        suppressed: Boolean
    ) {
        val appContext = context.applicationContext
        desiredEnabled = enabled
        desiredTrack = track
        desiredUseCustomMedia = useCustomMedia && CustomBgmManager.getCustomFileIfExists(appContext) != null
        desiredCustomVersion = customMediaVersion
        desiredVolume = volume.coerceIn(0f, 1f)
        isSuppressed = suppressed

        val desiredKey = computeDesiredKey()
        val trackChanged = loadedTrackKey != desiredKey

        if (!desiredEnabled || !isAppForeground || isSuppressed) {
            pauseInternal()
            return
        }

        if (trackChanged || player == null) {
            startTrackInternal(appContext)
        } else {
            applyVolumeInternal()
            runCatching {
                player?.let { mp ->
                    if (!mp.isPlaying) {
                        mp.start()
                    }
                    _isPlaying.value = mp.isPlaying
                }
            }
        }
    }

    @Synchronized
    fun setAppForeground(context: Context, foreground: Boolean) {
        isAppForeground = foreground
        if (!foreground) {
            pauseInternal()
        } else if (desiredEnabled && !isSuppressed) {
            val appContext = context.applicationContext
            val desiredKey = computeDesiredKey()
            if (player == null || loadedTrackKey != desiredKey) {
                startTrackInternal(appContext)
            } else {
                applyVolumeInternal()
                runCatching {
                    player?.let { mp ->
                        if (!mp.isPlaying) {
                            mp.start()
                        }
                        _isPlaying.value = mp.isPlaying
                    }
                }
            }
        }
    }

    @Synchronized
    fun setDuckedForVoice(ducked: Boolean) {
        if (isDuckedForVoice == ducked) return
        isDuckedForVoice = ducked
        applyVolumeInternal()
    }

    @Synchronized
    fun stopAndRelease() {
        runCatching {
            player?.let { mp ->
                mp.setOnCompletionListener(null)
                if (mp.isPlaying) {
                    mp.stop()
                }
                mp.release()
            }
        }
        player = null
        loadedTrackKey = null
        _isPlaying.value = false
    }

    private fun startTrackInternal(context: Context) {
        stopAndRelease()
        val customFile = if (desiredUseCustomMedia) CustomBgmManager.getCustomFileIfExists(context) else null
        val keyToRecord = if (customFile != null) {
            "${BackgroundMusicTrack.CUSTOM_BGM_ID}:$desiredCustomVersion"
        } else {
            desiredTrack.id
        }

        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                if (customFile != null) {
                    setDataSource(customFile.absolutePath)
                } else {
                    val afd = context.resources.openRawResourceFd(desiredTrack.rawResId)
                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    afd.close()
                }
                isLooping = true
                prepare()
                val vol = effectiveVolume()
                setVolume(vol, vol)
                start()
            }
            player = mp
            loadedTrackKey = keyToRecord
            _isPlaying.value = true
        }.onFailure {
            stopAndRelease()
            // Fallback to built-in track if custom file failed unexpectedly
            if (customFile != null) {
                desiredUseCustomMedia = false
                startTrackInternal(context)
            }
        }
    }

    private fun pauseInternal() {
        runCatching {
            player?.let { mp ->
                if (mp.isPlaying) {
                    mp.pause()
                }
            }
        }
        _isPlaying.value = false
    }

    private fun applyVolumeInternal() {
        val vol = effectiveVolume()
        runCatching {
            player?.setVolume(vol, vol)
        }
    }

    private fun effectiveVolume(): Float {
        val base = desiredVolume.coerceIn(0f, 1f)
        return if (isDuckedForVoice) (base * 0.22f) else base
    }
}
