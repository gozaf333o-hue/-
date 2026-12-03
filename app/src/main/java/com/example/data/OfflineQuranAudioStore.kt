package com.example.data

import android.content.Context
import com.example.model.Reciter
import com.example.model.SurahMetadata
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

data class OfflineAudioState(
    val downloadedKeys: Set<String> = emptySet(),
    val downloadingKeys: Map<String, Float> = emptyMap(),
    val isBatchDownloading: Boolean = false,
    val batchStatusMessage: String? = null
)

class OfflineQuranAudioStore(
    context: Context,
    private val scope: CoroutineScope
) {
    private val rootDir = File(context.applicationContext.filesDir, "offline_recitations").apply {
        mkdirs()
    }

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .build()
    }

    private val _state = MutableStateFlow(OfflineAudioState(downloadedKeys = scanDownloadedKeys()))
    val state: StateFlow<OfflineAudioState> = _state.asStateFlow()

    fun keyFor(reciterId: String, surahNumber: Int): String = "${reciterId}_$surahNumber"

    fun getLocalFileIfReady(reciterId: String, surahNumber: Int): File? {
        val file = fileFor(reciterId, surahNumber)
        return if (file.exists() && file.length() > 2048L) file else null
    }

    fun findAnyOfflineReciterForSurah(surahNumber: Int): Pair<Reciter, File>? {
        for (reciter in QuranCatalog.reciters) {
            val local = getLocalFileIfReady(reciter.id, surahNumber)
            if (local != null) return reciter to local
        }
        return null
    }

    fun downloadedCountForReciter(reciterId: String): Int {
        val prefix = "${reciterId}_"
        return _state.value.downloadedKeys.count { it.startsWith(prefix) }
    }

    fun downloadSurah(reciter: Reciter, surah: SurahMetadata) {
        val key = keyFor(reciter.id, surah.number)
        if (getLocalFileIfReady(reciter.id, surah.number) != null) return
        if (_state.value.downloadingKeys.containsKey(key)) return

        scope.launch(Dispatchers.IO) {
            downloadSingleInternal(reciter, surah)
        }
    }

    fun autoCacheInBackground(reciter: Reciter, surah: SurahMetadata) {
        val key = keyFor(reciter.id, surah.number)
        if (getLocalFileIfReady(reciter.id, surah.number) != null) return
        if (_state.value.downloadingKeys.containsKey(key)) return

        scope.launch(Dispatchers.IO) {
            downloadSingleInternal(reciter, surah)
        }
    }

    fun downloadShortSurahsForReciter(reciter: Reciter) {
        if (_state.value.isBatchDownloading) return
        val targets = listOf(1, 36, 55, 56, 67, 18) + (78..114).toList()
        downloadSurahList(reciter, targets.distinct())
    }

    fun downloadSurahList(reciter: Reciter, surahNumbers: List<Int>) {
        if (_state.value.isBatchDownloading) return
        scope.launch(Dispatchers.IO) {
            _state.value = _state.value.copy(
                isBatchDownloading = true,
                batchStatusMessage = "جاري تنزيل السور للعمل بدون نت (0/${surahNumbers.size})..."
            )
            var done = 0
            for (num in surahNumbers) {
                val surah = QuranCatalog.surahs.firstOrNull { it.number == num } ?: continue
                if (getLocalFileIfReady(reciter.id, num) == null) {
                    downloadSingleInternal(reciter, surah)
                }
                done += 1
                _state.value = _state.value.copy(
                    batchStatusMessage = "جاري تنزيل السور للعمل بدون نت ($done/${surahNumbers.size})..."
                )
            }
            _state.value = _state.value.copy(
                isBatchDownloading = false,
                batchStatusMessage = "تم حفظ $done سورة للقارئ ${reciter.name} بدون نت"
            )
        }
    }

    fun deleteSurahDownload(reciterId: String, surahNumber: Int) {
        val file = fileFor(reciterId, surahNumber)
        if (file.exists()) {
            file.delete()
        }
        val key = keyFor(reciterId, surahNumber)
        _state.value = _state.value.copy(
            downloadedKeys = _state.value.downloadedKeys - key
        )
    }

    private fun downloadSingleInternal(reciter: Reciter, surah: SurahMetadata): Boolean {
        val key = keyFor(reciter.id, surah.number)
        updateDownloading(key, 0.05f)
        val targetFile = fileFor(reciter.id, surah.number)
        val tempFile = File(targetFile.parentFile, "${targetFile.name}.part")

        return try {
            targetFile.parentFile?.mkdirs()
            val request = Request.Builder().url(reciter.audioUrlForSurah(surah.number)).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    removeDownloading(key)
                    return false
                }
                val body = response.body ?: run {
                    removeDownloading(key)
                    return false
                }
                val contentLength = body.contentLength()
                var totalRead = 0L
                val buffer = ByteArray(16 * 1024)
                body.byteStream().use { input ->
                    FileOutputStream(tempFile).use { output ->
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            totalRead += read
                            if (contentLength > 0) {
                                val progress = (totalRead.toFloat() / contentLength.toFloat()).coerceIn(0.05f, 0.99f)
                                updateDownloading(key, progress)
                            }
                        }
                        output.flush()
                    }
                }
                if (tempFile.length() > 2048L) {
                    if (targetFile.exists()) targetFile.delete()
                    tempFile.renameTo(targetFile)
                    _state.value = _state.value.copy(
                        downloadedKeys = _state.value.downloadedKeys + key,
                        downloadingKeys = _state.value.downloadingKeys - key
                    )
                    true
                } else {
                    tempFile.delete()
                    removeDownloading(key)
                    false
                }
            }
        } catch (_: Exception) {
            runCatching { tempFile.delete() }
            removeDownloading(key)
            false
        }
    }

    private fun updateDownloading(key: String, progress: Float) {
        val map = _state.value.downloadingKeys.toMutableMap()
        map[key] = progress
        _state.value = _state.value.copy(downloadingKeys = map)
    }

    private fun removeDownloading(key: String) {
        val map = _state.value.downloadingKeys.toMutableMap()
        map.remove(key)
        _state.value = _state.value.copy(downloadingKeys = map)
    }

    private fun fileFor(reciterId: String, surahNumber: Int): File {
        val safeReciter = reciterId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        return File(File(rootDir, safeReciter), "$surahNumber.mp3")
    }

    private fun scanDownloadedKeys(): Set<String> {
        val result = mutableSetOf<String>()
        rootDir.listFiles()?.forEach { reciterDir ->
            if (reciterDir.isDirectory) {
                reciterDir.listFiles()?.forEach { mp3 ->
                    if (mp3.isFile && mp3.name.endsWith(".mp3") && mp3.length() > 2048L) {
                        val surahNum = mp3.name.removeSuffix(".mp3").toIntOrNull()
                        if (surahNum != null) {
                            result.add(keyFor(reciterDir.name, surahNum))
                        }
                    }
                }
            }
        }
        return result
    }
}
