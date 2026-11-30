package com.example.audio

import com.example.model.EchoPreset
import com.example.model.EchoSettings
import kotlinx.coroutines.flow.StateFlow
import java.io.File

/**
 * Real-time Voice Reverb, Echo, and Clarity Processing API for Quran recitation.
 * Supports live monitoring (Mic -> DSP/Reverb -> Speaker/Headphones) as well as
 * recording and playing back processed recitations with manual parameter control.
 */
data class VoiceProcessorState(
    val isMonitoring: Boolean = false,
    val isRecording: Boolean = false,
    val isPlayingRecording: Boolean = false,
    val hasSavedRecording: Boolean = false,
    val voiceLevel: Float = 0f,
    val sampleRateHz: Int = 44100,
    val hardwareReverbAttached: Boolean = false,
    val errorMessage: String? = null
)

interface VoiceReverbApi {
    val processorState: StateFlow<VoiceProcessorState>
    val effectSettings: StateFlow<EchoSettings>

    fun startLiveMonitoring()
    fun stopLiveMonitoring()

    fun startRecording(outputFile: File)
    fun stopRecording()

    fun playRecording(file: File)
    fun stopPlayback()

    fun setEchoLevel(level: Float)
    fun setVoiceClarity(clarity: Float)
    fun setReverbMix(reverbMix: Float)
    fun setMicGain(gain: Float)
    fun applyPreset(preset: EchoPreset)
    fun updateSettings(settings: EchoSettings)
    fun release()
}
