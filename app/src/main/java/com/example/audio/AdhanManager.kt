package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.audiofx.LoudnessEnhancer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.QuranCatalog
import com.example.model.AdhanPlaybackPhase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

class AdhanManager(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private val _phase = MutableStateFlow(AdhanPlaybackPhase.IDLE)
    val phase: StateFlow<AdhanPlaybackPhase> = _phase.asStateFlow()

    private val _currentHadith = MutableStateFlow(QuranCatalog.adhanPreHadiths.first())
    val currentHadith: StateFlow<String> = _currentHadith.asStateFlow()

    private val _prayerName = MutableStateFlow<String?>(null)
    val prayerName: StateFlow<String?> = _prayerName.asStateFlow()

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var adhanPlayer: MediaPlayer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var sequenceJob: Job? = null
    private var fallbackChimeTrack: AudioTrack? = null
    private var volumeBoostPercent: Int = AppVolumeBoostController.DEFAULT_BOOST_PERCENT

    fun setVolumeBoostPercent(percent: Int) {
        volumeBoostPercent = AppVolumeBoostController.clampPercent(percent)
        loudnessEnhancer = AppVolumeBoostController.applyToMediaPlayer(
            player = adhanPlayer,
            existingEnhancer = loudnessEnhancer,
            percent = volumeBoostPercent
        )
    }

    private val adhanStreamUrls = listOf(
        "https://www.islamcan.com/audio/adhan/azan1.mp3",
        "https://cdn.aladhan.com/audio/adhans/a1.mp3"
    )

    init {
        initTts()
    }

    private fun initTts() {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val arSaudi = Locale("ar", "SA")
                val res = tts?.setLanguage(arSaudi)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    val resGen = tts?.setLanguage(Locale("ar"))
                    ttsReady = resGen != TextToSpeech.LANG_MISSING_DATA &&
                        resGen != TextToSpeech.LANG_NOT_SUPPORTED
                } else {
                    ttsReady = true
                }
                tts?.setSpeechRate(0.92f)
            } else {
                ttsReady = false
            }
        }
    }

    /**
     * Plays the Prophetic Hadith first, and immediately upon completion begins the Adhan.
     */
    fun startHadithThenAdhan(prayerArabicName: String? = null) {
        stop()
        val hadith = QuranCatalog.adhanPreHadiths.random()
        _currentHadith.value = hadith
        _prayerName.value = prayerArabicName
        _phase.value = AdhanPlaybackPhase.SPEAKING_HADITH

        sequenceJob = scope.launch(Dispatchers.Main) {
            if (ttsReady && tts != null) {
                var completed = false
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {
                        completed = true
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        completed = true
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        completed = true
                    }
                })
                tts?.speak(hadith, TextToSpeech.QUEUE_FLUSH, null, "adhan_hadith_utterance")

                // Wait up to 14 seconds for the Hadith speech to complete
                var waited = 0
                while (!completed && waited < 14000 && _phase.value == AdhanPlaybackPhase.SPEAKING_HADITH) {
                    delay(250)
                    waited += 250
                }
            } else {
                // Visual reading pause + gentle acoustic chime when device lacks Arabic TTS voice
                playGentleSanctuaryChime()
                delay(4200)
            }

            if (_phase.value == AdhanPlaybackPhase.SPEAKING_HADITH) {
                beginAdhanPlayback()
            }
        }
    }

    /**
     * Announces the 2- or 3-minute Pre-Adhan Wudu readiness reminder.
     */
    fun speakPreAdhanWuduReminder(prayerArabicName: String, minutesBefore: Int) {
        stop()
        val timeWord = if (minutesBefore <= 2) "دقيقتين" else "ثلاث دقائق"
        val promptText = "حان الآن وقت الاستعداد لدخول الأذان، هل أنت على وضوء؟ بعد $timeWord يتم أذان $prayerArabicName."
        _currentHadith.value = promptText
        _prayerName.value = prayerArabicName
        _phase.value = AdhanPlaybackPhase.PRE_ADHAN_WUDU

        sequenceJob = scope.launch(Dispatchers.Main) {
            if (ttsReady && tts != null) {
                var completed = false
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {
                        completed = true
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        completed = true
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        completed = true
                    }
                })
                tts?.speak(promptText, TextToSpeech.QUEUE_FLUSH, null, "pre_adhan_wudu_utterance")

                var waited = 0
                while (!completed && waited < 9000 && _phase.value == AdhanPlaybackPhase.PRE_ADHAN_WUDU) {
                    delay(250)
                    waited += 250
                }
            } else {
                playGentleSanctuaryChime()
                delay(3500)
            }
            if (_phase.value == AdhanPlaybackPhase.PRE_ADHAN_WUDU) {
                _phase.value = AdhanPlaybackPhase.IDLE
            }
        }
    }

    private fun beginAdhanPlayback() {
        _phase.value = AdhanPlaybackPhase.PLAYING_ADHAN
        tryPlayUrl(0)
    }

    private fun tryPlayUrl(index: Int) {
        if (_phase.value != AdhanPlaybackPhase.PLAYING_ADHAN) return
        if (index >= adhanStreamUrls.size) {
            // Offline fallback: play serene Hijaz-maqam harmonic Adhan chime cadence
            scope.launch(Dispatchers.IO) {
                playOfflineAdhanCadence()
                _phase.value = AdhanPlaybackPhase.IDLE
            }
            return
        }

        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(adhanStreamUrls[index])
                setOnPreparedListener { mp ->
                    if (_phase.value == AdhanPlaybackPhase.PLAYING_ADHAN) {
                        loudnessEnhancer = AppVolumeBoostController.applyToMediaPlayer(
                            player = mp,
                            existingEnhancer = loudnessEnhancer,
                            percent = volumeBoostPercent
                        )
                        mp.start()
                    } else {
                        mp.release()
                    }
                }
                setOnCompletionListener {
                    _phase.value = AdhanPlaybackPhase.IDLE
                }
                setOnErrorListener { _, _, _ ->
                    tryPlayUrl(index + 1)
                    true
                }
                prepareAsync()
            }
            adhanPlayer = player
        } catch (_: Exception) {
            tryPlayUrl(index + 1)
        }
    }

    private suspend fun playGentleSanctuaryChime() {
        scope.launch(Dispatchers.IO) {
            synthesizeToneSequence(
                notesHz = listOf(440.0, 554.37, 659.25),
                durationsMs = listOf(350, 350, 600),
                volume = 0.25f
            )
        }
    }

    private fun playOfflineAdhanCadence() {
        // Serene Hijaz-inspired chime notes ("Allahu Akbar" cadence) when offline
        synthesizeToneSequence(
            notesHz = listOf(293.66, 311.13, 392.00, 440.00, 392.00, 311.13, 293.66),
            durationsMs = listOf(700, 600, 800, 1100, 700, 700, 1200),
            volume = 0.35f
        )
    }

    private fun synthesizeToneSequence(
        notesHz: List<Double>,
        durationsMs: List<Int>,
        volume: Float
    ) {
        val sampleRate = 22050
        val totalSamples = durationsMs.sumOf { (it * sampleRate) / 1000 }
        val pcm = ShortArray(totalSamples)
        var offset = 0

        for (nIdx in notesHz.indices) {
            val freq = notesHz[nIdx]
            val count = (durationsMs[nIdx] * sampleRate) / 1000
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val fadeIn = (i / (sampleRate * 0.05)).coerceIn(0.0, 1.0)
                val fadeOut = ((count - i) / (sampleRate * 0.12)).coerceIn(0.0, 1.0)
                val env = fadeIn * fadeOut
                val wave = (sin(2.0 * PI * freq * t) + 0.3 * sin(4.0 * PI * freq * t)) * 0.7
                pcm[offset++] = (wave * env * volume * 32767.0).toInt().toShort()
            }
        }

        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
        }.getOrNull() ?: return

        if (track.state != AudioTrack.STATE_INITIALIZED) {
            runCatching { track.release() }
            return
        }

        fallbackChimeTrack = track
        runCatching {
            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = durationsMs.sum().toLong()
            Thread.sleep(sleepMs)
        }
        runCatching {
            track.stop()
            track.release()
        }
        fallbackChimeTrack = null
    }

    fun stop() {
        sequenceJob?.cancel()
        sequenceJob = null
        runCatching { tts?.stop() }
        AppVolumeBoostController.releaseEnhancer(loudnessEnhancer)
        loudnessEnhancer = null
        runCatching { adhanPlayer?.stop() }
        runCatching { adhanPlayer?.release() }
        adhanPlayer = null
        runCatching { fallbackChimeTrack?.stop() }
        runCatching { fallbackChimeTrack?.release() }
        fallbackChimeTrack = null
        _phase.value = AdhanPlaybackPhase.IDLE
    }

    fun release() {
        stop()
        runCatching { tts?.shutdown() }
        tts = null
    }
}
