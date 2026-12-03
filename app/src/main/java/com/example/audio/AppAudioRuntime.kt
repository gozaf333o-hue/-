package com.example.audio

import android.content.Context
import com.example.data.OfflineQuranAudioStore
import com.example.data.PreferencesRepository
import com.example.data.QuranTextRepository
import com.example.model.EchoPreset
import com.example.model.EchoSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.File

/**
 * Process-wide singleton audio runtime so Quran playback, Offline storage, and Voice Echo
 * continue seamlessly in the background via QuranBackgroundService even when UI leaves the screen.
 */
object AppAudioRuntime {

    private var initialized = false
    private lateinit var appContext: Context

    val runtimeScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    lateinit var prefsRepo: PreferencesRepository
        private set
    lateinit var offlineAudioStore: OfflineQuranAudioStore
        private set
    lateinit var quranTextRepo: QuranTextRepository
        private set
    lateinit var reciterPlayer: ReciterPlayerManager
        private set

    val echoEngine: QuranEchoEngine = QuranEchoEngine()

    val recordedEchoFile: File
        get() = File(appContext.filesDir, "recitation_with_echo.wav")

    @Synchronized
    fun init(context: Context) {
        if (initialized) return
        initialized = true
        appContext = context.applicationContext
        prefsRepo = PreferencesRepository(appContext)
        offlineAudioStore = OfflineQuranAudioStore(appContext, runtimeScope)
        quranTextRepo = QuranTextRepository(appContext)
        reciterPlayer = ReciterPlayerManager(runtimeScope, offlineAudioStore)

        // Keep echo DSP engine synced with persisted settings even from background notification controls
        runtimeScope.launch {
            prefsRepo.echoSettingsFlow.collect { settings ->
                echoEngine.updateSettings(settings)
            }
        }

        // Sync Foreground Service & live notifications when Reciter state changes meaningfully
        runtimeScope.launch {
            reciterPlayer.state
                .map { Triple(it.currentSurah?.number, it.isPlaying, it.isBuffering) }
                .distinctUntilChanged()
                .collect {
                    QuranBackgroundService.syncServiceState(appContext)
                }
        }

        // Periodic refresh for playback position text inside ongoing notification
        runtimeScope.launch {
            reciterPlayer.state
                .map { it.positionMs / 5000 }
                .distinctUntilChanged()
                .collect {
                    if (reciterPlayer.state.value.isPlaying) {
                        QuranBackgroundService.refreshNotificationsOnly(appContext)
                    }
                }
        }

        // Sync Foreground Service when Echo monitoring/recording/playback starts or stops
        runtimeScope.launch {
            echoEngine.processorState
                .map { Triple(it.isMonitoring, it.isRecording, it.isPlayingRecording) }
                .distinctUntilChanged()
                .collect {
                    QuranBackgroundService.syncServiceState(appContext)
                }
        }

        // Refresh Echo notification readout whenever preset/intensity/clarity/gain updates
        runtimeScope.launch {
            echoEngine.effectSettings.collect {
                    val ps = echoEngine.processorState.value
                    if (ps.isMonitoring || ps.isPlayingRecording) {
                        QuranBackgroundService.refreshNotificationsOnly(appContext)
                    }
                }
        }
    }

    fun cycleEchoPresetFromNotification() {
        val current = echoEngine.effectSettings.value.activePreset
        val presets = listOf(
            EchoPreset.HARAM_HALL,
            EchoPreset.CALM_CAVE,
            EchoPreset.STUDIO_CLEAR
        )
        val idx = presets.indexOf(current)
        val nextPreset = presets[(idx + 1) % presets.size]
        val nextSettings = EchoSettings.forPreset(nextPreset)
        echoEngine.updateSettings(nextSettings)
        runtimeScope.launch {
            prefsRepo.saveEchoSettings(nextSettings)
        }
        QuranBackgroundService.refreshNotificationsOnly(appContext)
    }

    fun cycleEchoIntensityFromNotification() {
        val current = echoEngine.effectSettings.value
        val steps = listOf(0.35f, 0.55f, 0.75f, 0.92f)
        val nextIntensity = steps.firstOrNull { it > current.echoIntensity + 0.08f } ?: steps.first()
        val updated = current.copy(
            echoIntensity = nextIntensity,
            reverbMix = (0.20f + 0.70f * nextIntensity).coerceIn(0f, 0.9f),
            activePreset = EchoPreset.MANUAL
        )
        echoEngine.updateSettings(updated)
        runtimeScope.launch {
            prefsRepo.saveEchoSettings(updated)
        }
        QuranBackgroundService.refreshNotificationsOnly(appContext)
    }

    fun stopEchoFromNotification() {
        echoEngine.stop()
        echoEngine.stopPlayback()
        QuranBackgroundService.syncServiceState(appContext)
    }

    fun toggleQuranFromNotification() {
        reciterPlayer.togglePlayPause()
        QuranBackgroundService.syncServiceState(appContext)
    }

    fun nextSurahFromNotification() {
        reciterPlayer.playNextSurah()
        QuranBackgroundService.syncServiceState(appContext)
    }

    fun prevSurahFromNotification() {
        reciterPlayer.playPreviousSurah()
        QuranBackgroundService.syncServiceState(appContext)
    }

    fun stopQuranFromNotification() {
        reciterPlayer.stop()
        QuranBackgroundService.syncServiceState(appContext)
    }
}
