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
    private var loadedTrackId: String? = null
    private var desiredEnabled: Boolean = false
    private var desiredTrack: BackgroundMusicTrack = BackgroundMusicTrack.NEON_PULSE
    private var desiredVolume: Float = 0.42f
    private var isAppForeground: Boolean = true
    private var isSuppressed: Boolean = false
    private var isDuckedForVoice: Boolean = false

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    @Synchronized
    fun syncState(
        context: Context,
        enabled: Boolean,
        track: BackgroundMusicTrack,
        volume: Float,
        suppressed: Boolean
    ) {
        val appContext = context.applicationContext
        val trackChanged = loadedTrackId != track.id
        desiredEnabled = enabled
        desiredTrack = track
        desiredVolume = volume.coerceIn(0f, 1f)
        isSuppressed = suppressed

        if (!desiredEnabled || !isAppForeground || isSuppressed) {
            pauseInternal()
            return
        }

        if (trackChanged || player == null) {
            startTrackInternal(appContext, track)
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
            if (player == null || loadedTrackId != desiredTrack.id) {
                startTrackInternal(appContext, desiredTrack)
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
        loadedTrackId = null
        _isPlaying.value = false
    }

    private fun startTrackInternal(context: Context, track: BackgroundMusicTrack) {
        stopAndRelease()
        runCatching {
            val afd = context.resources.openRawResourceFd(track.rawResId)
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                isLooping = true
                prepare()
                val vol = effectiveVolume()
                setVolume(vol, vol)
                start()
            }
            player = mp
            loadedTrackId = track.id
            _isPlaying.value = true
        }.onFailure {
            stopAndRelease()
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
