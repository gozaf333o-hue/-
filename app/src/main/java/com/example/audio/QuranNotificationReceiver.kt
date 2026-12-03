package com.example.audio

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class QuranNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        AppAudioRuntime.init(context.applicationContext)

        when (action) {
            ACTION_QURAN_TOGGLE -> AppAudioRuntime.toggleQuranFromNotification()
            ACTION_QURAN_NEXT -> AppAudioRuntime.nextSurahFromNotification()
            ACTION_QURAN_PREV -> AppAudioRuntime.prevSurahFromNotification()
            ACTION_QURAN_STOP -> AppAudioRuntime.stopQuranFromNotification()

            ACTION_ECHO_NEXT_PRESET -> AppAudioRuntime.cycleEchoPresetFromNotification()
            ACTION_ECHO_STEP_INTENSITY -> AppAudioRuntime.cycleEchoIntensityFromNotification()
            ACTION_ECHO_STOP -> AppAudioRuntime.stopEchoFromNotification()
        }
    }

    companion object {
        const val ACTION_QURAN_TOGGLE = "com.example.audio.ACTION_QURAN_TOGGLE"
        const val ACTION_QURAN_NEXT = "com.example.audio.ACTION_QURAN_NEXT"
        const val ACTION_QURAN_PREV = "com.example.audio.ACTION_QURAN_PREV"
        const val ACTION_QURAN_STOP = "com.example.audio.ACTION_QURAN_STOP"

        const val ACTION_ECHO_NEXT_PRESET = "com.example.audio.ACTION_ECHO_NEXT_PRESET"
        const val ACTION_ECHO_STEP_INTENSITY = "com.example.audio.ACTION_ECHO_STEP_INTENSITY"
        const val ACTION_ECHO_STOP = "com.example.audio.ACTION_ECHO_STOP"
    }
}
