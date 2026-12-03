package com.example.audio

import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.audiofx.LoudnessEnhancer
import kotlin.math.roundToInt

/**
 * Provides genuine per-player loudness amplification (via Android LoudnessEnhancer AudioEffect
 * up to 200% perceived loudness + scalar MediaPlayer gain below 100%) and direct system media
 * stream volume controls (STREAM_MUSIC) without requiring elevated permissions.
 */
object AppVolumeBoostController {

    const val MIN_BOOST_PERCENT = 50
    const val DEFAULT_BOOST_PERCENT = 100
    const val MAX_BOOST_PERCENT = 200

    fun clampPercent(percent: Int): Int {
        return percent.coerceIn(MIN_BOOST_PERCENT, MAX_BOOST_PERCENT)
    }

    /**
     * Converts 50..200% into MediaPlayer scalar volume (0.5f..1.0f).
     * Amplification above 100% is handled via LoudnessEnhancer millibel gain.
     */
    fun computeScalarVolume(percent: Int): Float {
        val clamped = clampPercent(percent)
        return (clamped / 100f).coerceIn(0.3f, 1.0f)
    }

    /**
     * Converts 101..200% into LoudnessEnhancer target gain in millibels (up to +1500 mB).
     */
    fun computeBoostMillibels(percent: Int): Int {
        val clamped = clampPercent(percent)
        if (clamped <= 100) return 0
        return ((clamped - 100) * 15).coerceIn(0, 1500)
    }

    fun applyToMediaPlayer(
        player: MediaPlayer?,
        existingEnhancer: LoudnessEnhancer?,
        percent: Int
    ): LoudnessEnhancer? {
        if (player == null) {
            releaseEnhancer(existingEnhancer)
            return null
        }
        val scalar = computeScalarVolume(percent)
        runCatching { player.setVolume(scalar, scalar) }

        val targetGainMb = computeBoostMillibels(percent)
        if (targetGainMb <= 0) {
            runCatching { existingEnhancer?.enabled = false }
            return existingEnhancer
        }

        val enhancer = existingEnhancer ?: runCatching {
            val sessionId = player.audioSessionId
            if (sessionId != AudioManager.ERROR) {
                LoudnessEnhancer(sessionId)
            } else {
                null
            }
        }.getOrNull()

        if (enhancer != null) {
            runCatching {
                enhancer.setTargetGain(targetGainMb)
                enhancer.enabled = true
            }
        }
        return enhancer
    }

    fun createOrUpdateEnhancerForSession(
        audioSessionId: Int,
        existingEnhancer: LoudnessEnhancer?,
        percent: Int
    ): LoudnessEnhancer? {
        val targetGainMb = computeBoostMillibels(percent)
        if (targetGainMb <= 0) {
            runCatching { existingEnhancer?.enabled = false }
            return existingEnhancer
        }
        val enhancer = existingEnhancer ?: runCatching {
            if (audioSessionId != AudioManager.ERROR) LoudnessEnhancer(audioSessionId) else null
        }.getOrNull()
        if (enhancer != null) {
            runCatching {
                enhancer.setTargetGain(targetGainMb)
                enhancer.enabled = true
            }
        }
        return enhancer
    }

    fun releaseEnhancer(enhancer: LoudnessEnhancer?) {
        runCatching { enhancer?.enabled = false }
        runCatching { enhancer?.release() }
    }

    fun getSystemMediaVolumePercent(context: Context): Int {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return 70
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val cur = am.getStreamVolume(AudioManager.STREAM_MUSIC).coerceIn(0, max)
        return ((cur.toFloat() / max.toFloat()) * 100f).roundToInt()
    }

    fun raiseSystemMediaVolume(context: Context): Int {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return 70
        runCatching {
            am.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                AudioManager.ADJUST_RAISE,
                AudioManager.FLAG_SHOW_UI
            )
        }
        return getSystemMediaVolumePercent(context)
    }

    fun lowerSystemMediaVolume(context: Context): Int {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return 70
        runCatching {
            am.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                AudioManager.ADJUST_LOWER,
                AudioManager.FLAG_SHOW_UI
            )
        }
        return getSystemMediaVolumePercent(context)
    }

    fun maximizeSystemMediaVolume(context: Context): Int {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return 100
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        runCatching {
            am.setStreamVolume(AudioManager.STREAM_MUSIC, max, AudioManager.FLAG_SHOW_UI)
        }
        return getSystemMediaVolumePercent(context)
    }
}
