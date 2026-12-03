package com.example.audio

import android.annotation.SuppressLint
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.media.audiofx.AcousticEchoCanceler
import android.media.audiofx.EnvironmentalReverb
import android.media.audiofx.LoudnessEnhancer
import android.media.audiofx.NoiseSuppressor
import android.media.audiofx.PresetReverb
import android.os.Process
import com.example.model.EchoPreset
import com.example.model.EchoSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import kotlin.concurrent.thread
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.math.tanh

/**
 * Pure Kotlin real-time DSP processor:
 * - Mic Gain & Smooth Noise Gate
 * - Warmth (low-pass shelf) & Clarity (high-boost articulation)
 * - Circular Echo Delay Line (up to 1000ms) with feedback
 * - 4-Tap Schroeder Comb Reverb scaled by echoIntensity
 * - Soft-clipping limiter to prevent digital clipping
 */
class EchoDspProcessor(sampleRate: Int = 44100) {
    private val maxDelaySamples = sampleRate // 1000 ms
    private val delayBuffer = FloatArray(maxDelaySamples)
    private var delayWriteIndex = 0

    // 4 prime-length reverb comb delay buffers (approx 29.7ms, 37.1ms, 41.1ms, 43.7ms)
    private val comb1 = FloatArray((sampleRate * 0.0297f).toInt().coerceAtLeast(16))
    private val comb2 = FloatArray((sampleRate * 0.0371f).toInt().coerceAtLeast(16))
    private val comb3 = FloatArray((sampleRate * 0.0411f).toInt().coerceAtLeast(16))
    private val comb4 = FloatArray((sampleRate * 0.0437f).toInt().coerceAtLeast(16))
    private var c1Idx = 0
    private var c2Idx = 0
    private var c3Idx = 0
    private var c4Idx = 0

    private var lowPassState = 0f
    private var prevSample = 0f
    private var gateEnvelope = 0f
    private val sr = sampleRate

    fun processBuffer(
        input: ShortArray,
        output: ShortArray,
        length: Int,
        settings: EchoSettings
    ): Float {
        val intensity = settings.echoIntensity.coerceIn(0f, 1f)
        val delaySamples = ((settings.delayMs / 1000f) * sr)
            .toInt()
            .coerceIn(1, maxDelaySamples - 1)
        val feedback = (settings.feedback * (0.35f + 0.65f * intensity)).coerceIn(0f, 0.85f)
        val reverbMix = (settings.reverbMix * intensity).coerceIn(0f, 0.9f)
        val warmth = settings.warmth.coerceIn(0f, 1f)
        val clarity = settings.clarity.coerceIn(0f, 1f)
        val gain = settings.micGain.coerceIn(0.4f, 3.0f)
        val gateThreshold = settings.noiseGate.coerceIn(0f, 0.15f)

        var sumSquares = 0.0

        for (i in 0 until length) {
            val raw = (input[i] / 32768f) * gain
            val absRaw = abs(raw)

            // Smooth noise gate
            val targetGate = if (absRaw >= gateThreshold) 1f else 0.08f
            val alpha = if (targetGate > gateEnvelope) 0.15f else 0.004f
            gateEnvelope += alpha * (targetGate - gateEnvelope)
            val gated = raw * gateEnvelope

            // Tone shaping: Warmth (low-pass) + Clarity (high-pass emphasis)
            lowPassState += 0.12f * (gated - lowPassState)
            val highFreq = gated - prevSample
            prevSample = gated
            val toned = gated + (lowPassState * warmth * 0.55f) + (highFreq * clarity * 0.45f)

            // Circular Echo Delay
            var readIdx = delayWriteIndex - delaySamples
            if (readIdx < 0) readIdx += maxDelaySamples
            val delayed = delayBuffer[readIdx]
            delayBuffer[delayWriteIndex] = (toned + delayed * feedback).coerceIn(-1.5f, 1.5f)
            delayWriteIndex = (delayWriteIndex + 1) % maxDelaySamples

            // 4-Tap Comb Reverb for Haram acoustic spaciousness
            val r1 = comb1[c1Idx]
            comb1[c1Idx] = toned + r1 * (0.72f * reverbMix + 0.1f)
            c1Idx = (c1Idx + 1) % comb1.size

            val r2 = comb2[c2Idx]
            comb2[c2Idx] = toned + r2 * (0.70f * reverbMix + 0.1f)
            c2Idx = (c2Idx + 1) % comb2.size

            val r3 = comb3[c3Idx]
            comb3[c3Idx] = toned + r3 * (0.68f * reverbMix + 0.1f)
            c3Idx = (c3Idx + 1) % comb3.size

            val r4 = comb4[c4Idx]
            comb4[c4Idx] = toned + r4 * (0.66f * reverbMix + 0.1f)
            c4Idx = (c4Idx + 1) % comb4.size

            val reverbSignal = (r1 + r2 + r3 + r4) * 0.25f

            val wetEcho = delayed * (0.85f * intensity)
            val mixed = toned * 0.85f + wetEcho + reverbSignal * reverbMix * 0.85f
            val limited = tanh(mixed.toDouble()).toFloat()

            sumSquares += (limited * limited).toDouble()
            output[i] = (limited * 32767f).toInt().coerceIn(-32768, 32767).toShort()
        }

        val rms = if (length > 0) sqrt(sumSquares / length).toFloat() else 0f
        return (rms * 3.5f).coerceIn(0f, 1f)
    }

    fun reset() {
        delayBuffer.fill(0f)
        comb1.fill(0f)
        comb2.fill(0f)
        comb3.fill(0f)
        comb4.fill(0f)
        lowPassState = 0f
        prevSample = 0f
        gateEnvelope = 0f
        delayWriteIndex = 0
    }
}

class QuranEchoEngine : VoiceReverbApi {

    private val _processorState = MutableStateFlow(VoiceProcessorState())
    override val processorState: StateFlow<VoiceProcessorState> = _processorState.asStateFlow()

    private val _effectSettings = MutableStateFlow(EchoSettings())
    override val effectSettings: StateFlow<EchoSettings> = _effectSettings.asStateFlow()

    // Convenience flows preserved for bindings
    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _voiceLevel = MutableStateFlow(0f)
    val voiceLevel: StateFlow<Float> = _voiceLevel.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    @Volatile
    private var currentSettings = EchoSettings()

    @Volatile
    private var activeThread: Thread? = null

    @Volatile
    private var shouldRun = false

    @Volatile
    private var presetReverb: PresetReverb? = null

    @Volatile
    private var envReverb: EnvironmentalReverb? = null

    @Volatile
    private var recordingFile: File? = null

    @Volatile
    private var wavStream: BufferedOutputStream? = null

    @Volatile
    private var recordedBytesCount: Int = 0

    private var recordingPlayer: MediaPlayer? = null

    @Volatile
    private var volumeBoostPercent: Int = AppVolumeBoostController.DEFAULT_BOOST_PERCENT

    @Volatile
    private var recordingEnhancer: LoudnessEnhancer? = null

    @Volatile
    private var monitorEnhancer: LoudnessEnhancer? = null

    fun setVolumeBoostPercent(percent: Int) {
        volumeBoostPercent = AppVolumeBoostController.clampPercent(percent)
        recordingEnhancer = AppVolumeBoostController.applyToMediaPlayer(
            player = recordingPlayer,
            existingEnhancer = recordingEnhancer,
            percent = volumeBoostPercent
        )
        runCatching {
            val gainMb = AppVolumeBoostController.computeBoostMillibels(volumeBoostPercent)
            monitorEnhancer?.let {
                if (gainMb > 0) {
                    it.setTargetGain(gainMb)
                    it.enabled = true
                } else {
                    it.enabled = false
                }
            }
        }
    }

    override fun updateSettings(settings: EchoSettings) {
        currentSettings = settings
        _effectSettings.value = settings
        applyHardwareReverbSettings(settings)
    }

    override fun setEchoLevel(level: Float) {
        val clamped = level.coerceIn(0f, 1f)
        updateSettings(
            currentSettings.copy(
                echoIntensity = clamped,
                reverbMix = (0.2f + 0.7f * clamped).coerceIn(0f, 0.9f),
                activePreset = EchoPreset.MANUAL
            )
        )
    }

    override fun setVoiceClarity(clarity: Float) {
        updateSettings(
            currentSettings.copy(
                clarity = clarity.coerceIn(0f, 1f),
                activePreset = EchoPreset.MANUAL
            )
        )
    }

    override fun setReverbMix(reverbMix: Float) {
        updateSettings(
            currentSettings.copy(
                reverbMix = reverbMix.coerceIn(0f, 0.9f),
                activePreset = EchoPreset.MANUAL
            )
        )
    }

    override fun setMicGain(gain: Float) {
        updateSettings(
            currentSettings.copy(
                micGain = gain.coerceIn(0.4f, 2.8f),
                activePreset = EchoPreset.MANUAL
            )
        )
    }

    override fun applyPreset(preset: EchoPreset) {
        updateSettings(EchoSettings.forPreset(preset))
    }

    private fun applyHardwareReverbSettings(settings: EchoSettings) {
        val intensity = settings.echoIntensity.coerceIn(0f, 1f)
        runCatching {
            envReverb?.apply {
                reverbLevel = (-1000 + (intensity * 1000).toInt()).toShort()
                decayTime = (400 + (intensity * 2600).toInt()).coerceIn(200, 4000)
                roomLevel = (-1200 + (intensity * 1000).toInt()).toShort()
                enabled = intensity > 0.05f
            }
        }
        runCatching {
            presetReverb?.apply {
                preset = when {
                    intensity < 0.25f -> PresetReverb.PRESET_SMALLROOM
                    intensity < 0.55f -> PresetReverb.PRESET_MEDIUMHALL
                    else -> PresetReverb.PRESET_LARGEHALL
                }
                enabled = intensity > 0.05f
            }
        }
    }

    override fun startLiveMonitoring() {
        startInternal(outputFile = null)
    }

    override fun stopLiveMonitoring() {
        stop()
    }

    override fun startRecording(outputFile: File) {
        stopPlayback()
        if (shouldRun) {
            // Attach WAV writer to running stream or restart cleanly into recording
            stop()
        }
        startInternal(outputFile = outputFile)
    }

    override fun stopRecording() {
        stop()
    }

    override fun playRecording(file: File) {
        if (!file.exists() || file.length() <= 44L) {
            _errorMessage.value = "لا يوجد تسجيل محفوظ بعد"
            return
        }
        stop()
        stopPlayback()
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(file.absolutePath)
                setOnPreparedListener { mp ->
                    recordingEnhancer = AppVolumeBoostController.applyToMediaPlayer(
                        player = mp,
                        existingEnhancer = recordingEnhancer,
                        percent = volumeBoostPercent
                    )
                    mp.start()
                    _processorState.value = _processorState.value.copy(
                        isPlayingRecording = true,
                        errorMessage = null
                    )
                }
                setOnCompletionListener {
                    _processorState.value = _processorState.value.copy(isPlayingRecording = false)
                }
                setOnErrorListener { _, _, _ ->
                    _processorState.value = _processorState.value.copy(
                        isPlayingRecording = false,
                        errorMessage = "تعذر تشغيل التسجيل الصوتي"
                    )
                    true
                }
                prepareAsync()
            }
            recordingPlayer = mp
        } catch (e: Exception) {
            _processorState.value = _processorState.value.copy(
                isPlayingRecording = false,
                errorMessage = "خطأ في تشغيل التسجيل: ${e.localizedMessage ?: ""}"
            )
        }
    }

    override fun stopPlayback() {
        AppVolumeBoostController.releaseEnhancer(recordingEnhancer)
        recordingEnhancer = null
        runCatching { recordingPlayer?.stop() }
        runCatching { recordingPlayer?.release() }
        recordingPlayer = null
        _processorState.value = _processorState.value.copy(isPlayingRecording = false)
    }

    @SuppressLint("MissingPermission")
    private fun startInternal(outputFile: File?) {
        if (shouldRun) return
        _errorMessage.value = null
        stopPlayback()

        val sampleRate = 44100
        val minRecBuf = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val minPlayBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        if (minRecBuf <= 0 || minPlayBuf <= 0) {
            val msg = "تعذر تهيئة بطاقة الصوت على هذا الجهاز"
            _errorMessage.value = msg
            _processorState.value = _processorState.value.copy(errorMessage = msg)
            return
        }

        val frameSize = 1024
        val recordBufBytes = maxOf(minRecBuf, frameSize * 4)
        val trackBufBytes = maxOf(minPlayBuf, frameSize * 4)

        val audioRecord: AudioRecord
        val audioTrack: AudioTrack
        try {
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                recordBufBytes
            )
            if (audioRecord.state != AudioRecord.STATE_INITIALIZED) {
                val msg = "تعذر تشغيل الميكروفون. تأكد من منح الإذن."
                _errorMessage.value = msg
                _processorState.value = _processorState.value.copy(errorMessage = msg)
                audioRecord.release()
                return
            }

            audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(trackBufBytes)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            if (audioTrack.state != AudioTrack.STATE_INITIALIZED) {
                val msg = "تعذر تهيئة مخرج الصوت"
                _errorMessage.value = msg
                _processorState.value = _processorState.value.copy(errorMessage = msg)
                audioRecord.release()
                audioTrack.release()
                return
            }
        } catch (se: SecurityException) {
            val msg = "يرجى منح إذن الميكروفون للاستماع لصدى تلاوتك"
            _errorMessage.value = msg
            _processorState.value = _processorState.value.copy(errorMessage = msg)
            return
        } catch (e: Exception) {
            val msg = "تعذر بدء محرك الصدى: ${e.localizedMessage ?: "خطأ غير معروف"}"
            _errorMessage.value = msg
            _processorState.value = _processorState.value.copy(errorMessage = msg)
            return
        }

        envReverb = runCatching {
            EnvironmentalReverb(0, audioTrack.audioSessionId).apply { enabled = true }
        }.getOrNull()

        presetReverb = runCatching {
            PresetReverb(0, audioTrack.audioSessionId).apply {
                preset = PresetReverb.PRESET_LARGEHALL
                enabled = true
            }
        }.getOrNull()

        val hardwareAttached = runCatching {
            val auxId = envReverb?.id ?: presetReverb?.id
            if (auxId != null) {
                audioTrack.attachAuxEffect(auxId)
                audioTrack.setAuxEffectSendLevel(0.65f)
                true
            } else {
                false
            }
        }.getOrDefault(false)

        applyHardwareReverbSettings(currentSettings)
        monitorEnhancer = AppVolumeBoostController.createOrUpdateEnhancerForSession(
            audioSessionId = audioTrack.audioSessionId,
            existingEnhancer = monitorEnhancer,
            percent = volumeBoostPercent
        )

        val aec = if (AcousticEchoCanceler.isAvailable()) {
            runCatching {
                AcousticEchoCanceler.create(audioRecord.audioSessionId)?.apply { enabled = true }
            }.getOrNull()
        } else null

        val ns = if (NoiseSuppressor.isAvailable()) {
            runCatching {
                NoiseSuppressor.create(audioRecord.audioSessionId)?.apply { enabled = true }
            }.getOrNull()
        } else null

        // Prepare WAV recording stream if requested
        if (outputFile != null) {
            runCatching {
                outputFile.parentFile?.mkdirs()
                val bos = BufferedOutputStream(FileOutputStream(outputFile))
                bos.write(ByteArray(44)) // Placeholder WAV header
                wavStream = bos
                recordingFile = outputFile
                recordedBytesCount = 0
            }
        } else {
            wavStream = null
            recordingFile = null
            recordedBytesCount = 0
        }

        shouldRun = true
        _isRunning.value = true
        _processorState.value = _processorState.value.copy(
            isMonitoring = true,
            isRecording = outputFile != null,
            sampleRateHz = sampleRate,
            hardwareReverbAttached = hardwareAttached,
            errorMessage = null
        )

        val processor = EchoDspProcessor(sampleRate)

        activeThread = thread(start = true, name = "QuranEchoAudioThread") {
            Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO)
            val inputBuffer = ShortArray(frameSize)
            val outputBuffer = ShortArray(frameSize)
            val pcmByteBuffer = ByteArray(frameSize * 2)

            try {
                audioRecord.startRecording()
                audioTrack.play()

                var consecutiveReadErrors = 0
                while (shouldRun) {
                    val readCount = audioRecord.read(inputBuffer, 0, frameSize)
                    if (readCount > 0) {
                        consecutiveReadErrors = 0
                        val level = processor.processBuffer(
                            input = inputBuffer,
                            output = outputBuffer,
                            length = readCount,
                            settings = currentSettings
                        )
                        _voiceLevel.value = level
                        _processorState.value = _processorState.value.copy(voiceLevel = level)
                        audioTrack.write(outputBuffer, 0, readCount)

                        val stream = wavStream
                        if (stream != null) {
                            for (i in 0 until readCount) {
                                val s = outputBuffer[i].toInt()
                                pcmByteBuffer[i * 2] = (s and 0xFF).toByte()
                                pcmByteBuffer[i * 2 + 1] = ((s ushr 8) and 0xFF).toByte()
                            }
                            stream.write(pcmByteBuffer, 0, readCount * 2)
                            recordedBytesCount += readCount * 2
                        }
                    } else if (readCount < 0) {
                        consecutiveReadErrors++
                        if (consecutiveReadErrors >= 20) {
                            val msg = "تعذر قراءة الصوت من الميكروفون"
                            _errorMessage.value = msg
                            _processorState.value = _processorState.value.copy(errorMessage = msg)
                            break
                        }
                        runCatching { Thread.sleep(15) }
                    }
                }
            } catch (e: Exception) {
                val msg = "توقف البث الصوتي: ${e.localizedMessage ?: ""}"
                _errorMessage.value = msg
                _processorState.value = _processorState.value.copy(errorMessage = msg)
            } finally {
                shouldRun = false
                _isRunning.value = false
                _voiceLevel.value = 0f

                val savedFile = finalizeWavRecording(sampleRate)
                _processorState.value = _processorState.value.copy(
                    isMonitoring = false,
                    isRecording = false,
                    voiceLevel = 0f,
                    hasSavedRecording = savedFile != null || _processorState.value.hasSavedRecording
                )

                processor.reset()
                runCatching { aec?.release() }
                runCatching { ns?.release() }
                runCatching { envReverb?.release() }
                runCatching { presetReverb?.release() }
                AppVolumeBoostController.releaseEnhancer(monitorEnhancer)
                monitorEnhancer = null
                envReverb = null
                presetReverb = null
                runCatching {
                    audioRecord.stop()
                    audioRecord.release()
                }
                runCatching {
                    audioTrack.stop()
                    audioTrack.release()
                }
            }
        }
    }

    private fun finalizeWavRecording(sampleRate: Int): File? {
        val stream = wavStream ?: return null
        val file = recordingFile ?: return null
        val totalAudioBytes = recordedBytesCount
        wavStream = null
        recordingFile = null
        recordedBytesCount = 0

        return runCatching {
            stream.flush()
            stream.close()
            if (totalAudioBytes > 0) {
                writeWavHeader(file, totalAudioBytes, sampleRate, 1, 16)
                file
            } else {
                file.delete()
                null
            }
        }.getOrNull()
    }

    private fun writeWavHeader(
        file: File,
        totalAudioLen: Int,
        sampleRate: Int,
        channels: Int,
        bitsPerSample: Int
    ) {
        val totalDataLen = totalAudioLen + 36
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val header = ByteArray(44)

        header[0] = 'R'.code.toByte()
        header[1] = 'I'.code.toByte()
        header[2] = 'F'.code.toByte()
        header[3] = 'F'.code.toByte()
        header[4] = (totalDataLen and 0xff).toByte()
        header[5] = ((totalDataLen shr 8) and 0xff).toByte()
        header[6] = ((totalDataLen shr 16) and 0xff).toByte()
        header[7] = ((totalDataLen shr 24) and 0xff).toByte()
        header[8] = 'W'.code.toByte()
        header[9] = 'A'.code.toByte()
        header[10] = 'V'.code.toByte()
        header[11] = 'E'.code.toByte()
        header[12] = 'f'.code.toByte()
        header[13] = 'm'.code.toByte()
        header[14] = 't'.code.toByte()
        header[15] = ' '.code.toByte()
        header[16] = 16
        header[17] = 0
        header[18] = 0
        header[19] = 0
        header[20] = 1
        header[21] = 0
        header[22] = channels.toByte()
        header[23] = 0
        header[24] = (sampleRate and 0xff).toByte()
        header[25] = ((sampleRate shr 8) and 0xff).toByte()
        header[26] = ((sampleRate shr 16) and 0xff).toByte()
        header[27] = ((sampleRate shr 24) and 0xff).toByte()
        header[28] = (byteRate and 0xff).toByte()
        header[29] = ((byteRate shr 8) and 0xff).toByte()
        header[30] = ((byteRate shr 16) and 0xff).toByte()
        header[31] = ((byteRate shr 24) and 0xff).toByte()
        header[32] = (channels * bitsPerSample / 8).toByte()
        header[33] = 0
        header[34] = bitsPerSample.toByte()
        header[35] = 0
        header[36] = 'd'.code.toByte()
        header[37] = 'a'.code.toByte()
        header[38] = 't'.code.toByte()
        header[39] = 'a'.code.toByte()
        header[40] = (totalAudioLen and 0xff).toByte()
        header[41] = ((totalAudioLen shr 8) and 0xff).toByte()
        header[42] = ((totalAudioLen shr 16) and 0xff).toByte()
        header[43] = ((totalAudioLen shr 24) and 0xff).toByte()

        RandomAccessFile(file, "rw").use { raf ->
            raf.seek(0)
            raf.write(header)
        }
    }

    fun start() = startLiveMonitoring()

    fun stop() {
        shouldRun = false
        _isRunning.value = false
        _voiceLevel.value = 0f
        activeThread = null
    }

    override fun release() {
        stop()
        stopPlayback()
    }
}
