package com.example.alarm

import android.content.Context
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File

object CustomBgmManager {

    private const val CUSTOM_BGM_FILE_NAME = "custom_bgm_media"
    private const val TEMP_BGM_FILE_NAME = "custom_bgm_media_tmp"
    private const val MAX_FILE_BYTES = 200L * 1024L * 1024L

    sealed interface ImportResult {
        data class Success(val displayName: String, val durationSeconds: Int) : ImportResult
        data class Error(val message: String) : ImportResult
    }

    private val _hasCustomMedia = MutableStateFlow(false)
    val hasCustomMedia: StateFlow<Boolean> = _hasCustomMedia.asStateFlow()

    private val _savedDurationSeconds = MutableStateFlow(0)
    val savedDurationSeconds: StateFlow<Int> = _savedDurationSeconds.asStateFlow()

    private val _fileVersion = MutableStateFlow(0L)
    val fileVersion: StateFlow<Long> = _fileVersion.asStateFlow()

    fun getCustomFile(context: Context): File {
        return File(context.applicationContext.filesDir, CUSTOM_BGM_FILE_NAME)
    }

    fun getCustomFileIfExists(context: Context): File? {
        val file = getCustomFile(context)
        return if (file.exists() && file.length() > 0L) file else null
    }

    fun refreshSavedStatus(context: Context) {
        val file = getCustomFileIfExists(context)
        _hasCustomMedia.value = file != null
        _savedDurationSeconds.value = if (file != null) readDurationSeconds(file) else 0
        if (file != null && _fileVersion.value == 0L) {
            _fileVersion.value = file.lastModified().coerceAtLeast(1L)
        }
    }

    suspend fun importFromUri(
        context: Context,
        uri: Uri,
        language: AppLanguage
    ): ImportResult = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val tempFile = File(appContext.filesDir, TEMP_BGM_FILE_NAME)
        val finalFile = getCustomFile(appContext)
        if (tempFile.exists()) tempFile.delete()

        val displayName = resolveDisplayName(appContext, uri, language)

        try {
            val input = appContext.contentResolver.openInputStream(uri)
                ?: return@withContext ImportResult.Error(
                    if (language == AppLanguage.EN) "Cannot open the selected file."
                    else "Không thể mở tệp đã chọn."
                )

            var totalBytes = 0L
            input.use { ins ->
                tempFile.outputStream().use { outs ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = ins.read(buffer)
                        if (read <= 0) break
                        totalBytes += read
                        if (totalBytes > MAX_FILE_BYTES) {
                            tempFile.delete()
                            return@withContext ImportResult.Error(
                                if (language == AppLanguage.EN) "File is too large (max 200 MB)."
                                else "Tệp quá lớn (tối đa 200 MB)."
                            )
                        }
                        outs.write(buffer, 0, read)
                    }
                }
            }

            if (totalBytes <= 0L || !tempFile.exists()) {
                tempFile.delete()
                return@withContext ImportResult.Error(
                    if (language == AppLanguage.EN) "Selected file is empty."
                    else "Tệp đã chọn bị trống."
                )
            }

            // Check if a video file has an audio track
            val hasAudioCheck = checkHasAudioAndPlayable(tempFile)
            if (hasAudioCheck == AudioCheckStatus.VIDEO_NO_AUDIO) {
                tempFile.delete()
                return@withContext ImportResult.Error(
                    if (language == AppLanguage.EN) "This video has no audio track."
                    else "Video này không có âm thanh."
                )
            }
            if (hasAudioCheck == AudioCheckStatus.UNPLAYABLE) {
                tempFile.delete()
                return@withContext ImportResult.Error(
                    if (language == AppLanguage.EN) "Unsupported audio/video format."
                    else "Định dạng âm thanh hoặc video không được hỗ trợ."
                )
            }

            val moved = if (finalFile.exists()) {
                finalFile.delete() && tempFile.renameTo(finalFile)
            } else {
                tempFile.renameTo(finalFile)
            }
            if (!moved) {
                tempFile.copyTo(finalFile, overwrite = true)
                tempFile.delete()
            }

            val durationSec = readDurationSeconds(finalFile)
            _hasCustomMedia.value = true
            _savedDurationSeconds.value = durationSec
            _fileVersion.value = System.currentTimeMillis()
            ImportResult.Success(displayName = displayName, durationSeconds = durationSec)
        } catch (_: Throwable) {
            tempFile.delete()
            ImportResult.Error(
                if (language == AppLanguage.EN) "Failed to import media file."
                else "Không thể tải tệp lên. Vui lòng thử tệp khác."
            )
        }
    }

    fun deleteCustomBgm(context: Context) {
        val file = getCustomFile(context)
        if (file.exists()) {
            file.delete()
        }
        _hasCustomMedia.value = false
        _savedDurationSeconds.value = 0
        _fileVersion.value = 0L
    }

    private enum class AudioCheckStatus {
        OK,
        VIDEO_NO_AUDIO,
        UNPLAYABLE
    }

    private fun checkHasAudioAndPlayable(file: File): AudioCheckStatus {
        val retriever = MediaMetadataRetriever()
        var hasVideo = false
        var hasAudio = false
        runCatching {
            retriever.setDataSource(file.absolutePath)
            hasVideo = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO)
                .equals("yes", ignoreCase = true)
            hasAudio = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO)
                .equals("yes", ignoreCase = true)
        }
        runCatching { retriever.release() }

        if (hasVideo && !hasAudio) {
            return AudioCheckStatus.VIDEO_NO_AUDIO
        }

        val playerOk = runCatching {
            val mp = MediaPlayer()
            mp.setDataSource(file.absolutePath)
            mp.prepare()
            mp.release()
            true
        }.getOrDefault(false)

        return if (playerOk) AudioCheckStatus.OK else AudioCheckStatus.UNPLAYABLE
    }

    private fun readDurationSeconds(file: File): Int {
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

    private fun resolveDisplayName(context: Context, uri: Uri, language: AppLanguage): String {
        val queried = runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else {
                    null
                }
            }
        }.getOrNull()

        return queried?.takeIf { it.isNotBlank() }
            ?: uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
            ?: if (language == AppLanguage.EN) "Custom Music" else "Nhạc của bạn"
    }
}
