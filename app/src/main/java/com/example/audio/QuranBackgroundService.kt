package com.example.audio

import android.Manifest
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.model.AppTab
import com.example.notifications.NotificationHelper
import java.util.Locale
import kotlin.math.roundToInt

class QuranBackgroundService : Service() {

    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        isServiceRunning = true
        AppAudioRuntime.init(applicationContext)
        NotificationHelper.createChannels(applicationContext)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        AppAudioRuntime.init(applicationContext)
        NotificationHelper.createChannels(applicationContext)

        if (intent?.action == ACTION_STOP_SERVICE) {
            releaseWakeLock()
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            NotificationManagerCompat.from(this).cancel(NOTIF_ID_QURAN)
            NotificationManagerCompat.from(this).cancel(NOTIF_ID_ECHO)
            stopSelf()
            return START_NOT_STICKY
        }

        val reciterState = AppAudioRuntime.reciterPlayer.state.value
        val echoState = AppAudioRuntime.echoEngine.processorState.value

        val quranActive = reciterState.currentSurah != null
        val echoActive = echoState.isMonitoring || echoState.isPlayingRecording

        if (!quranActive && !echoActive) {
            // Still call startForeground briefly if launched via startForegroundService before stopping
            val fallbackNotif = buildFallbackNotification()
            val mediaType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            } else {
                0
            }
            runCatching { ServiceCompat.startForeground(this, NOTIF_ID_QURAN, fallbackNotif, mediaType) }
            releaseWakeLock()
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        if (reciterState.isPlaying || reciterState.isBuffering || echoActive) {
            acquireWakeLock()
        } else {
            releaseWakeLock()
        }

        val hasMicPerm = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        var fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
        } else {
            0
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && echoState.isMonitoring && hasMicPerm) {
            fgsType = fgsType or ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
        }

        val nm = NotificationManagerCompat.from(this)

        if (echoActive && quranActive) {
            val echoNotif = buildEchoNotification(this)
            val quranNotif = buildQuranNotification(this)
            runCatching { ServiceCompat.startForeground(this, NOTIF_ID_ECHO, echoNotif, fgsType) }
            safeNotify(this, nm, NOTIF_ID_QURAN, quranNotif)
        } else if (echoActive) {
            val echoNotif = buildEchoNotification(this)
            nm.cancel(NOTIF_ID_QURAN)
            runCatching { ServiceCompat.startForeground(this, NOTIF_ID_ECHO, echoNotif, fgsType) }
        } else {
            val quranNotif = buildQuranNotification(this)
            nm.cancel(NOTIF_ID_ECHO)
            runCatching { ServiceCompat.startForeground(this, NOTIF_ID_QURAN, quranNotif, fgsType) }
        }

        return START_STICKY
    }

    private fun buildFallbackNotification() =
        NotificationCompat.Builder(this, NotificationHelper.CHANNEL_BACKGROUND_AUDIO)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(getString(R.string.app_name))
            .setContentText("تشغيل القرآن وصدى الصوت بالخلفية")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setSilent(true)
            .build()

    private fun acquireWakeLock() {
        if (wakeLock?.isHeld == true) return
        val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "SadaQuran::BackgroundAudio").apply {
            setReferenceCounted(false)
            runCatching { acquire(4 * 60 * 60 * 1000L) }
        }
    }

    private fun releaseWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        }
        wakeLock = null
    }

    override fun onDestroy() {
        releaseWakeLock()
        isServiceRunning = false
        super.onDestroy()
    }

    companion object {
        const val NOTIF_ID_QURAN = 7701
        const val NOTIF_ID_ECHO = 7702

        const val ACTION_SYNC = "com.example.audio.ACTION_SYNC"
        const val ACTION_STOP_SERVICE = "com.example.audio.ACTION_STOP_SERVICE"

        @Volatile
        private var isServiceRunning = false

        fun syncServiceState(context: Context) {
            val appCtx = context.applicationContext
            val reciterState = AppAudioRuntime.reciterPlayer.state.value
            val echoState = AppAudioRuntime.echoEngine.processorState.value

            val quranActive = reciterState.currentSurah != null
            val echoActive = echoState.isMonitoring || echoState.isPlayingRecording

            if (quranActive || echoActive) {
                val intent = Intent(appCtx, QuranBackgroundService::class.java).apply {
                    action = ACTION_SYNC
                }
                runCatching {
                    ContextCompat.startForegroundService(appCtx, intent)
                }
            } else if (isServiceRunning) {
                val stopIntent = Intent(appCtx, QuranBackgroundService::class.java).apply {
                    action = ACTION_STOP_SERVICE
                }
                runCatching {
                    appCtx.startService(stopIntent)
                }
                NotificationManagerCompat.from(appCtx).cancel(NOTIF_ID_QURAN)
                NotificationManagerCompat.from(appCtx).cancel(NOTIF_ID_ECHO)
            } else {
                NotificationManagerCompat.from(appCtx).cancel(NOTIF_ID_QURAN)
                NotificationManagerCompat.from(appCtx).cancel(NOTIF_ID_ECHO)
            }
        }

        private fun safeNotify(
            context: Context,
            nm: NotificationManagerCompat,
            id: Int,
            notification: android.app.Notification
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
            try {
                nm.notify(id, notification)
            } catch (_: SecurityException) {
                // Permission revoked concurrently
            }
        }

        fun refreshNotificationsOnly(context: Context) {
            val appCtx = context.applicationContext
            if (!NotificationHelper.hasNotificationPermission(appCtx)) return
            NotificationHelper.createChannels(appCtx)
            val nm = NotificationManagerCompat.from(appCtx)

            val reciterState = AppAudioRuntime.reciterPlayer.state.value
            val echoState = AppAudioRuntime.echoEngine.processorState.value

            if (reciterState.currentSurah != null) {
                safeNotify(appCtx, nm, NOTIF_ID_QURAN, buildQuranNotification(appCtx))
            }
            if (echoState.isMonitoring || echoState.isPlayingRecording) {
                safeNotify(appCtx, nm, NOTIF_ID_ECHO, buildEchoNotification(appCtx))
            }
        }

        fun buildQuranNotification(context: Context): android.app.Notification {
            val state = AppAudioRuntime.reciterPlayer.state.value
            val surah = state.currentSurah
            val title = if (surah != null) {
                "سورة ${surah.arabicName} • ${state.selectedReciter.name}"
            } else {
                "القرآن الكريم بالخلفية"
            }
            val modeBadge = when {
                state.isBuffering -> "جاري التحميل..."
                state.isPlayingOffline -> "يعمل بدون نت ✓ • بالخلفية"
                state.isPlaying -> "يعمل بالخلفية"
                else -> "متوقف مؤقتاً"
            }
            val timeStr = if (state.durationMs > 0) {
                " • ${formatMs(state.positionMs)} / ${formatMs(state.durationMs)}"
            } else {
                ""
            }
            val body = "$modeBadge$timeStr"

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(NotificationHelper.EXTRA_OPEN_TAB, AppTab.RECITERS.route)
            }
            val contentPending = PendingIntent.getActivity(
                context,
                7101,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val prevPending = receiverPendingIntent(context, QuranNotificationReceiver.ACTION_QURAN_PREV, 7102)
            val togglePending = receiverPendingIntent(context, QuranNotificationReceiver.ACTION_QURAN_TOGGLE, 7103)
            val nextPending = receiverPendingIntent(context, QuranNotificationReceiver.ACTION_QURAN_NEXT, 7104)
            val stopPending = receiverPendingIntent(context, QuranNotificationReceiver.ACTION_QURAN_STOP, 7105)

            val builder = NotificationCompat.Builder(context, NotificationHelper.CHANNEL_BACKGROUND_AUDIO)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText("$body\nتحكم بالسور والتشغيل مباشرة من الإشعار."))
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setOngoing(state.isPlaying || state.isBuffering)
                .setOnlyAlertOnce(true)
                .setSilent(true)
                .setContentIntent(contentPending)
                .setDeleteIntent(stopPending)

            if (state.isPlaying || state.isBuffering) {
                builder
                    .addAction(android.R.drawable.ic_media_previous, "السابقة", prevPending)
                    .addAction(android.R.drawable.ic_media_pause, "إيقاف مؤقت", togglePending)
                    .addAction(android.R.drawable.ic_media_next, "التالية", nextPending)
            } else {
                builder
                    .addAction(android.R.drawable.ic_media_play, "تشغيل", togglePending)
                    .addAction(android.R.drawable.ic_media_next, "التالية", nextPending)
                    .addAction(android.R.drawable.ic_menu_close_clear_cancel, "إيقاف", stopPending)
            }

            return builder.build()
        }

        fun buildEchoNotification(context: Context): android.app.Notification {
            val echoState = AppAudioRuntime.echoEngine.processorState.value
            val settings = AppAudioRuntime.echoEngine.effectSettings.value
            val echoPct = (settings.echoIntensity * 100).roundToInt()
            val clarityPct = (settings.clarity * 100).roundToInt()
            val gainTxt = String.format(Locale.US, "%.1fx", settings.micGain)

            val title = when {
                echoState.isPlayingRecording -> "تشغيل تلاوتك بالصدى في الخلفية"
                echoState.isRecording -> "تسجيل التلاوة مع صدى الصوت • ${settings.activePreset.label}"
                else -> "صدى الصوت بالخلفية • ${settings.activePreset.label}"
            }
            val body = "الصدى $echoPct% • النقاء $clarityPct% • الميكروفون $gainTxt"

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(NotificationHelper.EXTRA_OPEN_TAB, AppTab.ECHO.route)
            }
            val contentPending = PendingIntent.getActivity(
                context,
                7201,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val presetPending = receiverPendingIntent(context, QuranNotificationReceiver.ACTION_ECHO_NEXT_PRESET, 7202)
            val intensityPending = receiverPendingIntent(context, QuranNotificationReceiver.ACTION_ECHO_STEP_INTENSITY, 7203)
            val stopPending = receiverPendingIntent(context, QuranNotificationReceiver.ACTION_ECHO_STOP, 7204)

            return NotificationCompat.Builder(context, NotificationHelper.CHANNEL_BACKGROUND_AUDIO)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(
                    NotificationCompat.BigTextStyle()
                        .bigText("$body\nاضبط نمط الصدى أو شدته مباشرة من أزرار الإشعار بالأسفل.")
                )
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setSilent(true)
                .setContentIntent(contentPending)
                .addAction(android.R.drawable.ic_menu_rotate, "تغيير النمط", presetPending)
                .addAction(android.R.drawable.ic_input_add, "الصدى $echoPct% +", intensityPending)
                .addAction(android.R.drawable.ic_menu_close_clear_cancel, "إيقاف الصدى", stopPending)
                .build()
        }

        private fun receiverPendingIntent(context: Context, action: String, requestCode: Int): PendingIntent {
            val intent = Intent(context, QuranNotificationReceiver::class.java).apply {
                this.action = action
            }
            return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun formatMs(ms: Int): String {
            val totalSec = (ms / 1000).coerceAtLeast(0)
            val min = totalSec / 60
            val sec = totalSec % 60
            return String.format(Locale.US, "%02d:%02d", min, sec)
        }
    }
}
