package com.example.alarm

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.annotation.RawRes
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object TourVoicePlayer {

    // Maps 1-to-1 with tour indices:
    // 0 = Intro, 1..13 = Steps 1..13, 14 = Outro
    private val tourAudioResources: List<Int> = listOf(
        R.raw.tour_intro,
        R.raw.tour_step_01,
        R.raw.tour_step_02,
        R.raw.tour_step_03,
        R.raw.tour_step_04,
        R.raw.tour_step_05,
        R.raw.tour_step_06,
        R.raw.tour_step_07,
        R.raw.tour_step_08,
        R.raw.tour_step_09,
        R.raw.tour_step_10,
        R.raw.tour_step_11,
        R.raw.tour_step_12,
        R.raw.tour_step_13,
        R.raw.tour_outro
    )

    private var player: MediaPlayer? = null
    private var playSessionToken: Long = 0L

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    @Synchronized
    fun playIndex(
        context: Context,
        tourIndex: Int
    ) {
        val rawResId = tourAudioResources.getOrNull(tourIndex) ?: run {
            stop()
            return
        }
        val appContext = context.applicationContext
        val token = ++playSessionToken
        startRawInternal(
            context = appContext,
            rawResId = rawResId,
            token = token
        )
    }

    @Synchronized
    fun stop() {
        playSessionToken++
        releasePlayerInternal()
        _isPlaying.value = false
        BackgroundMusicPlayer.setDuckedForVoice(false)
    }

    private fun startRawInternal(
        context: Context,
        @RawRes rawResId: Int,
        token: Long
    ) {
        releasePlayerInternal()
        runCatching {
            val afd = context.resources.openRawResourceFd(rawResId)
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                prepare()
                setVolume(1.0f, 1.0f)
                setOnCompletionListener {
                    finishPlayback(token)
                }
                setOnErrorListener { _, _, _ ->
                    finishPlayback(token)
                    true
                }
                start()
            }
            player = mp
            _isPlaying.value = true
            BackgroundMusicPlayer.setDuckedForVoice(true)
        }.onFailure {
            finishPlayback(token)
        }
    }

    @Synchronized
    private fun finishPlayback(token: Long) {
        if (playSessionToken != token) return
        releasePlayerInternal()
        _isPlaying.value = false
        BackgroundMusicPlayer.setDuckedForVoice(false)
    }

    private fun releasePlayerInternal() {
        runCatching {
            player?.let { mp ->
                mp.setOnCompletionListener(null)
                mp.setOnErrorListener(null)
                if (mp.isPlaying) {
                    mp.stop()
                }
                mp.release()
            }
        }
        player = null
    }
}
