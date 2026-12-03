package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.audiofx.LoudnessEnhancer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.model.LuhaidanFawzanEntry
import com.example.model.ScholarEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class ScholarAudioState(
    val entryId: String? = null,
    val title: String = "",
    val scholarLabel: String = "",
    val durationLabel: String = "",
    val isPlaying: Boolean = false,
    val statusMessage: String = "اختر مقطعاً صوتياً أو فتوى للاستماع"
)

class ScholarAudioPlayer(private val context: Context) {

    private val _playingEntryId = MutableStateFlow<String?>(null)
    val playingEntryId: StateFlow<String?> = _playingEntryId.asStateFlow()

    private val _audioState = MutableStateFlow(ScholarAudioState())
    val audioState: StateFlow<ScholarAudioState> = _audioState.asStateFlow()

    private val _ttsAvailable = MutableStateFlow(false)

    private var tts: TextToSpeech? = null
    private var mediaPlayer: MediaPlayer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var volumeBoostPercent: Int = AppVolumeBoostController.DEFAULT_BOOST_PERCENT

    fun setVolumeBoostPercent(percent: Int) {
        volumeBoostPercent = AppVolumeBoostController.clampPercent(percent)
        loudnessEnhancer = AppVolumeBoostController.applyToMediaPlayer(
            player = mediaPlayer,
            existingEnhancer = loudnessEnhancer,
            percent = volumeBoostPercent
        )
    }

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = tts?.setLanguage(Locale("ar", "SA"))
                val ok = if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    val resGen = tts?.setLanguage(Locale("ar"))
                    resGen != TextToSpeech.LANG_MISSING_DATA && resGen != TextToSpeech.LANG_NOT_SUPPORTED
                } else {
                    true
                }
                _ttsAvailable.value = ok
                tts?.setSpeechRate(0.95f)
            }
        }
    }

    fun togglePlay(entry: ScholarEntry) {
        togglePlayClip(
            id = entry.id,
            title = entry.title,
            scholarLabel = entry.scholar.label,
            durationLabel = "",
            speechText = "${entry.scholar.label}. ${entry.title}. ${entry.answerText}",
            audioUrl = entry.audioUrl
        )
    }

    fun togglePlayLuhaidanFawzan(entry: LuhaidanFawzanEntry) {
        togglePlayClip(
            id = entry.id,
            title = entry.audioTitle,
            scholarLabel = entry.scholar.shortName,
            durationLabel = entry.audioDurationLabel,
            speechText = "${entry.scholar.shortName}. ${entry.title}. ${entry.contentText}",
            audioUrl = entry.audioUrl
        )
    }

    private fun togglePlayClip(
        id: String,
        title: String,
        scholarLabel: String,
        durationLabel: String,
        speechText: String,
        audioUrl: String?
    ) {
        if (_playingEntryId.value == id) {
            stop()
            return
        }
        stop()
        _playingEntryId.value = id
        _audioState.value = ScholarAudioState(
            entryId = id,
            title = title,
            scholarLabel = scholarLabel,
            durationLabel = durationLabel,
            isPlaying = true,
            statusMessage = "جارٍ تشغيل المقطع الصوتي..."
        )

        if (!audioUrl.isNullOrBlank()) {
            try {
                val mp = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    setDataSource(audioUrl)
                    setOnPreparedListener { mp ->
                        loudnessEnhancer = AppVolumeBoostController.applyToMediaPlayer(
                            player = mp,
                            existingEnhancer = loudnessEnhancer,
                            percent = volumeBoostPercent
                        )
                        mp.start()
                    }
                    setOnCompletionListener { clearPlayback() }
                    setOnErrorListener { _, _, _ ->
                        speakClipText(id, title, scholarLabel, durationLabel, speechText)
                        true
                    }
                    prepareAsync()
                }
                mediaPlayer = mp
                return
            } catch (_: Exception) {
                // Fall back to Arabic TTS narration
            }
        }
        speakClipText(id, title, scholarLabel, durationLabel, speechText)
    }

    private fun speakClipText(
        id: String,
        title: String,
        scholarLabel: String,
        durationLabel: String,
        speechText: String
    ) {
        if (_ttsAvailable.value && tts != null) {
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) {
                    clearPlayback()
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    clearPlayback()
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    clearPlayback()
                }
            })
            _audioState.value = ScholarAudioState(
                entryId = id,
                title = title,
                scholarLabel = scholarLabel,
                durationLabel = durationLabel,
                isPlaying = true,
                statusMessage = "قراءة صوتية للدرس / الفتوى..."
            )
            tts?.speak(speechText, TextToSpeech.QUEUE_FLUSH, null, "scholar_$id")
        } else {
            _playingEntryId.value = null
            _audioState.value = ScholarAudioState(
                entryId = id,
                title = title,
                scholarLabel = scholarLabel,
                durationLabel = durationLabel,
                isPlaying = false,
                statusMessage = "محرك النطق العربي غير متوفر على هذا الجهاز؛ يمكنك قراءة النص ونسخه ومشاركته."
            )
        }
    }

    private fun clearPlayback() {
        _playingEntryId.value = null
        _audioState.value = _audioState.value.copy(
            isPlaying = false,
            statusMessage = "انتهى التشغيل"
        )
    }

    fun stop() {
        runCatching { tts?.stop() }
        AppVolumeBoostController.releaseEnhancer(loudnessEnhancer)
        loudnessEnhancer = null
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
        _playingEntryId.value = null
        if (_audioState.value.isPlaying) {
            _audioState.value = _audioState.value.copy(
                isPlaying = false,
                statusMessage = "متوقف مؤقتاً"
            )
        }
    }

    fun release() {
        stop()
        runCatching { tts?.shutdown() }
        tts = null
    }
}
