package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.data.QuranCatalog
import com.example.model.Reciter
import com.example.model.SurahMetadata
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ReciterPlaybackState(
    val selectedReciter: Reciter = QuranCatalog.reciters.first(),
    val currentSurah: SurahMetadata? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val errorMessage: String? = null
)

class ReciterPlayerManager(private val scope: CoroutineScope) {

    private val _state = MutableStateFlow(ReciterPlaybackState())
    val state: StateFlow<ReciterPlaybackState> = _state.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    fun selectReciter(reciter: Reciter) {
        val currentSurah = _state.value.currentSurah
        val wasPlaying = _state.value.isPlaying || _state.value.isBuffering
        _state.value = _state.value.copy(selectedReciter = reciter, errorMessage = null)
        if (currentSurah != null && wasPlaying) {
            playSurah(reciter, currentSurah)
        }
    }

    fun playSurah(reciter: Reciter, surah: SurahMetadata) {
        releasePlayer()
        val url = reciter.audioUrlForSurah(surah.number)
        _state.value = _state.value.copy(
            selectedReciter = reciter,
            currentSurah = surah,
            isBuffering = true,
            isPlaying = false,
            positionMs = 0,
            durationMs = 0,
            errorMessage = null
        )

        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { mp ->
                    mp.start()
                    _state.value = _state.value.copy(
                        isBuffering = false,
                        isPlaying = true,
                        durationMs = mp.duration.coerceAtLeast(0),
                        errorMessage = null
                    )
                    startProgressTicker()
                }
                setOnCompletionListener {
                    _state.value = _state.value.copy(isPlaying = false, positionMs = 0)
                    playNextSurah()
                }
                setOnErrorListener { _, _, _ ->
                    _state.value = _state.value.copy(
                        isBuffering = false,
                        isPlaying = false,
                        errorMessage = "تعذر تحميل التلاوة. تحقق من الاتصال بالإنترنت."
                    )
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (e: Exception) {
            _state.value = _state.value.copy(
                isBuffering = false,
                isPlaying = false,
                errorMessage = "خطأ في تشغيل الصوت: ${e.localizedMessage ?: ""}"
            )
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: run {
            val s = _state.value
            val surah = s.currentSurah ?: QuranCatalog.surahs.first()
            playSurah(s.selectedReciter, surah)
            return
        }
        if (_state.value.isBuffering) return
        if (mp.isPlaying) {
            mp.pause()
            _state.value = _state.value.copy(isPlaying = false)
        } else {
            mp.start()
            _state.value = _state.value.copy(isPlaying = true)
            startProgressTicker()
        }
    }

    fun seekTo(positionMs: Int) {
        runCatching {
            mediaPlayer?.seekTo(positionMs)
            _state.value = _state.value.copy(positionMs = positionMs)
        }
    }

    fun playNextSurah() {
        val current = _state.value.currentSurah ?: return
        val nextNumber = if (current.number < 114) current.number + 1 else 1
        val nextSurah = QuranCatalog.surahs.first { it.number == nextNumber }
        playSurah(_state.value.selectedReciter, nextSurah)
    }

    fun playPreviousSurah() {
        val current = _state.value.currentSurah ?: return
        val prevNumber = if (current.number > 1) current.number - 1 else 114
        val prevSurah = QuranCatalog.surahs.first { it.number == prevNumber }
        playSurah(_state.value.selectedReciter, prevSurah)
    }

    fun stop() {
        releasePlayer()
        _state.value = _state.value.copy(
            isPlaying = false,
            isBuffering = false,
            positionMs = 0,
            durationMs = 0
        )
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch(Dispatchers.Main) {
            while (_state.value.isPlaying) {
                val mp = mediaPlayer
                if (mp != null && runCatching { mp.isPlaying }.getOrDefault(false)) {
                    _state.value = _state.value.copy(
                        positionMs = mp.currentPosition,
                        durationMs = mp.duration.coerceAtLeast(0)
                    )
                }
                delay(500)
            }
        }
    }

    private fun releasePlayer() {
        progressJob?.cancel()
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }
}
