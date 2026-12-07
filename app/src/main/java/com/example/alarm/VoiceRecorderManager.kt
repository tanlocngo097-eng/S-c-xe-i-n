package com.example.alarm

import android.content.Context
import android.media.MediaMetadataRetriever
import android.media.MediaRecorder
import android.os.Build
import android.os.SystemClock
import com.example.data.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

object VoiceRecorderManager {

    private const val VOICE_FILE_NAME = "custom_voice_alarm.m4a"
    private const val TEMP_VOICE_FILE_NAME = "custom_voice_alarm_tmp.m4a"
    const val MAX_DURATION_SECONDS = 30

    private var recorder: MediaRecorder? = null
    private var recordingStartElapsedMs: Long = 0L

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _recordingSeconds = MutableStateFlow(0)
    val recordingSeconds: StateFlow<Int> = _recordingSeconds.asStateFlow()

    private val _hasRecording = MutableStateFlow(false)
    val hasRecording: StateFlow<Boolean> = _hasRecording.asStateFlow()

    private val _savedDurationSeconds = MutableStateFlow(0)
    val savedDurationSeconds: StateFlow<Int> = _savedDurationSeconds.asStateFlow()

    private val _recorderError = MutableStateFlow<String?>(null)
    val recorderError: StateFlow<String?> = _recorderError.asStateFlow()

    fun getVoiceFile(context: Context): File {
        return File(context.applicationContext.filesDir, VOICE_FILE_NAME)
    }

    fun getVoiceFileIfExists(context: Context): File? {
        val file = getVoiceFile(context)
        return if (file.exists() && file.length() > 0L) file else null
    }

    fun refreshSavedStatus(context: Context) {
        val file = getVoiceFileIfExists(context)
        _hasRecording.value = file != null
        _savedDurationSeconds.value = if (file != null) readAudioDurationSeconds(file) else 0
    }

    @Suppress("DEPRECATION")
    @Synchronized
    fun startRecording(context: Context, language: AppLanguage = AppLanguage.VI): Boolean {
        if (_isRecording.value) return false
        val appContext = context.applicationContext
        AlarmPlayer.stopPreview()
        _recorderError.value = null

        val tempFile = File(appContext.filesDir, TEMP_VOICE_FILE_NAME)
        if (tempFile.exists()) {
            tempFile.delete()
        }

        return runCatching {
            val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(appContext)
            } else {
                MediaRecorder()
            }
            mediaRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(44_100)
                setAudioEncodingBitRate(96_000)
                setMaxDuration(MAX_DURATION_SECONDS * 1_000)
                setOutputFile(tempFile.absolutePath)
                setOnInfoListener { _, what, _ ->
                    if (what == MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED) {
                        stopRecording(appContext)
                    }
                }
                prepare()
                start()
            }
            recorder = mediaRecorder
            recordingStartElapsedMs = SystemClock.elapsedRealtime()
            _recordingSeconds.value = 0
            _isRecording.value = true
            true
        }.getOrElse { err ->
            runCatching { recorder?.release() }
            recorder = null
            tempFile.delete()
            _isRecording.value = false
            _recordingSeconds.value = 0
            _recorderError.value = if (language == AppLanguage.EN) {
                "Unable to start microphone (${err.localizedMessage ?: "device error"})."
            } else {
                "Không thể bật micro để ghi âm (${err.localizedMessage ?: "lỗi thiết bị"})."
            }
            false
        }
    }

    @Synchronized
    fun updateElapsedSeconds(context: Context, language: AppLanguage = AppLanguage.VI) {
        if (!_isRecording.value) return
        val elapsedSec = ((SystemClock.elapsedRealtime() - recordingStartElapsedMs) / 1000L)
            .toInt()
            .coerceAtLeast(0)
        _recordingSeconds.value = elapsedSec.coerceAtMost(MAX_DURATION_SECONDS)
        if (elapsedSec >= MAX_DURATION_SECONDS) {
            stopRecording(context, language)
        }
    }

    @Synchronized
    fun stopRecording(context: Context, language: AppLanguage = AppLanguage.VI): Boolean {
        if (!_isRecording.value) return false
        val appContext = context.applicationContext
        val tempFile = File(appContext.filesDir, TEMP_VOICE_FILE_NAME)
        val finalFile = getVoiceFile(appContext)
        val elapsedMs = SystemClock.elapsedRealtime() - recordingStartElapsedMs

        _isRecording.value = false
        val stoppedOk = runCatching {
            recorder?.stop()
            true
        }.getOrDefault(false)

        runCatching { recorder?.release() }
        recorder = null
        _recordingSeconds.value = 0

        if (!stoppedOk || elapsedMs < 500L || !tempFile.exists() || tempFile.length() == 0L) {
            tempFile.delete()
            _recorderError.value = if (language == AppLanguage.EN) {
                "Recording is too short. Please speak for at least 1 second."
            } else {
                "Đoạn ghi âm quá ngắn. Hãy giữ nói ít nhất 1 giây."
            }
            refreshSavedStatus(appContext)
            return false
        }

        val moved = if (finalFile.exists()) {
            finalFile.delete() && tempFile.renameTo(finalFile)
        } else {
            tempFile.renameTo(finalFile)
        }

        if (!moved) {
            runCatching {
                tempFile.copyTo(finalFile, overwrite = true)
                tempFile.delete()
            }
        }

        refreshSavedStatus(appContext)
        if (_hasRecording.value) {
            _recorderError.value = null
            return true
        }

        _recorderError.value = if (language == AppLanguage.EN) {
            "Couldn't save recording. Please try again."
        } else {
            "Không thể lưu đoạn ghi âm. Vui lòng thử lại."
        }
        return false
    }

    @Synchronized
    fun cancelRecordingIfActive(context: Context) {
        if (!_isRecording.value) return
        val appContext = context.applicationContext
        _isRecording.value = false
        _recordingSeconds.value = 0
        runCatching { recorder?.stop() }
        runCatching { recorder?.release() }
        recorder = null
        File(appContext.filesDir, TEMP_VOICE_FILE_NAME).delete()
    }

    @Synchronized
    fun deleteRecording(context: Context) {
        val appContext = context.applicationContext
        cancelRecordingIfActive(appContext)
        AlarmPlayer.stopPreview()
        getVoiceFile(appContext).delete()
        _recorderError.value = null
        refreshSavedStatus(appContext)
    }

    fun clearError() {
        _recorderError.value = null
    }

    private fun readAudioDurationSeconds(file: File): Int {
        return runCatching {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(file.absolutePath)
            val durationMs = retriever
                .extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
            retriever.release()
            ((durationMs + 500L) / 1000L).toInt().coerceAtLeast(1)
        }.getOrDefault(1)
    }
}
