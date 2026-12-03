package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.audiofx.LoudnessEnhancer
import com.example.data.OfflineQuranAudioStore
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
    val isPlayingOffline: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val errorMessage: String? = null
)

class ReciterPlayerManager(
    private val scope: CoroutineScope,
    private val offlineAudioStore: OfflineQuranAudioStore? = null
) {

    private val _state = MutableStateFlow(ReciterPlaybackState())
    val state: StateFlow<ReciterPlaybackState> = _state.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var progressJob: Job? = null
    private var volumeBoostPercent: Int = AppVolumeBoostController.DEFAULT_BOOST_PERCENT

    fun setVolumeBoostPercent(percent: Int) {
        volumeBoostPercent = AppVolumeBoostController.clampPercent(percent)
        loudnessEnhancer = AppVolumeBoostController.applyToMediaPlayer(
            player = mediaPlayer,
            existingEnhancer = loudnessEnhancer,
            percent = volumeBoostPercent
        )
    }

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
        val localFile = offlineAudioStore?.getLocalFileIfReady(reciter.id, surah.number)
        if (localFile != null) {
            startMediaPlayer(
                reciter = reciter,
                surah = surah,
                dataSource = localFile.absolutePath,
                isOffline = true,
                allowOfflineFallback = false
            )
            return
        }

        // Stream online and silently cache for future offline playback
        val remoteUrl = reciter.audioUrlForSurah(surah.number)
        startMediaPlayer(
            reciter = reciter,
            surah = surah,
            dataSource = remoteUrl,
            isOffline = false,
            allowOfflineFallback = true
        )
        offlineAudioStore?.autoCacheInBackground(reciter, surah)
    }

    private fun startMediaPlayer(
        reciter: Reciter,
        surah: SurahMetadata,
        dataSource: String,
        isOffline: Boolean,
        allowOfflineFallback: Boolean
    ) {
        _state.value = _state.value.copy(
            selectedReciter = reciter,
            currentSurah = surah,
            isBuffering = !isOffline,
            isPlaying = false,
            isPlayingOffline = isOffline,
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
                setDataSource(dataSource)
                setOnPreparedListener { mp ->
                    loudnessEnhancer = AppVolumeBoostController.applyToMediaPlayer(
                        player = mp,
                        existingEnhancer = loudnessEnhancer,
                        percent = volumeBoostPercent
                    )
                    mp.start()
                    _state.value = _state.value.copy(
                        isBuffering = false,
                        isPlaying = true,
                        isPlayingOffline = isOffline,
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
                    if (allowOfflineFallback) {
                        val fallback = offlineAudioStore?.findAnyOfflineReciterForSurah(surah.number)
                        if (fallback != null) {
                            releasePlayer()
                            startMediaPlayer(
                                reciter = fallback.first,
                                surah = surah,
                                dataSource = fallback.second.absolutePath,
                                isOffline = true,
                                allowOfflineFallback = false
                            )
                            return@setOnErrorListener true
                        }
                    }
                    _state.value = _state.value.copy(
                        isBuffering = false,
                        isPlaying = false,
                        isPlayingOffline = false,
                        errorMessage = "لا يوجد اتصال بالإنترنت ولم يتم تنزيل السورة بعد. قم بتنزيل السور للاستماع بدون نت."
                    )
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (e: Exception) {
            if (allowOfflineFallback) {
                val fallback = offlineAudioStore?.findAnyOfflineReciterForSurah(surah.number)
                if (fallback != null) {
                    startMediaPlayer(
                        reciter = fallback.first,
                        surah = surah,
                        dataSource = fallback.second.absolutePath,
                        isOffline = true,
                        allowOfflineFallback = false
                    )
                    return
                }
            }
            _state.value = _state.value.copy(
                isBuffering = false,
                isPlaying = false,
                isPlayingOffline = false,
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
        val currentlyPlaying = runCatching { mp.isPlaying }.getOrDefault(false)
        if (currentlyPlaying) {
            runCatching { mp.pause() }
            _state.value = _state.value.copy(isPlaying = false)
        } else {
            val started = runCatching { mp.start(); true }.getOrDefault(false)
            if (started) {
                _state.value = _state.value.copy(isPlaying = true)
                startProgressTicker()
            } else {
                val s = _state.value
                val surah = s.currentSurah ?: QuranCatalog.surahs.first()
                playSurah(s.selectedReciter, surah)
            }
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
        val nextSurah = QuranCatalog.surahs.firstOrNull { it.number == nextNumber } ?: QuranCatalog.surahs.first()
        playSurah(_state.value.selectedReciter, nextSurah)
    }

    fun playPreviousSurah() {
        val current = _state.value.currentSurah ?: return
        val prevNumber = if (current.number > 1) current.number - 1 else 114
        val prevSurah = QuranCatalog.surahs.firstOrNull { it.number == prevNumber } ?: QuranCatalog.surahs.first()
        playSurah(_state.value.selectedReciter, prevSurah)
    }

    fun stop() {
        releasePlayer()
        _state.value = _state.value.copy(
            currentSurah = null,
            isPlaying = false,
            isBuffering = false,
            isPlayingOffline = false,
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
                delay(1000)
            }
        }
    }

    private fun releasePlayer() {
        progressJob?.cancel()
        AppVolumeBoostController.releaseEnhancer(loudnessEnhancer)
        loudnessEnhancer = null
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }
}
