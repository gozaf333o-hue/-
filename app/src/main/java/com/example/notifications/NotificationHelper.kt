package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.QuranCatalog
import com.example.model.ReminderContentType
import com.example.model.ReminderItem
import java.util.Calendar

object NotificationHelper {

    const val CHANNEL_AYAH_HADITH = "channel_ayah_hadith"
    const val CHANNEL_ADHAN = "channel_adhan"
    const val CHANNEL_BACKGROUND_AUDIO = "channel_background_audio"

    const val ACTION_AYAH_HADITH_ALARM = "com.example.ACTION_AYAH_HADITH_ALARM"
    const val ACTION_ADHAN_ALARM = "com.example.ACTION_ADHAN_ALARM"
    const val ACTION_PRE_ADHAN_ALARM = "com.example.ACTION_PRE_ADHAN_ALARM"
    const val ACTION_DUHA_ALARM = "com.example.ACTION_DUHA_ALARM"
    const val ACTION_QIYAM_ALARM = "com.example.ACTION_QIYAM_ALARM"

    const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    const val EXTRA_TRIGGER_ADHAN = "extra_trigger_adhan"
    const val EXTRA_MINUTES_BEFORE = "extra_minutes_before"
    const val EXTRA_OPEN_TAB = "extra_open_tab"

    private const val REQUEST_CODE_PERIODIC = 4001
    private const val REQUEST_CODE_ADHAN = 4002
    private const val REQUEST_CODE_DUHA = 4003
    private const val REQUEST_CODE_QIYAM = 4004
    private const val REQUEST_CODE_PRE_ADHAN = 4005

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val ayahChannel = NotificationChannel(
                CHANNEL_AYAH_HADITH,
                context.getString(R.string.notif_channel_ayah_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notif_channel_ayah_desc)
            }

            val adhanChannel = NotificationChannel(
                CHANNEL_ADHAN,
                context.getString(R.string.notif_channel_adhan_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notif_channel_adhan_desc)
            }

            val bgAudioChannel = NotificationChannel(
                CHANNEL_BACKGROUND_AUDIO,
                "تشغيل القرآن وصدى الصوت بالخلفية",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "إشعار مستمر للتحكم بتلاوة القرآن الكريم وضبط صدى الصوت من شريط الإشعارات"
                setShowBadge(false)
            }

            nm.createNotificationChannel(ayahChannel)
            nm.createNotificationChannel(adhanChannel)
            nm.createNotificationChannel(bgAudioChannel)
        }
    }

    fun pickReminderItem(type: ReminderContentType, index: Int): ReminderItem {
        val ayahs = QuranCatalog.ayahsForNotifications
        val hadiths = QuranCatalog.hadithsForNotifications
        val benefits = QuranCatalog.scholarBenefitsForNotifications
        return when (type) {
            ReminderContentType.AYAH -> ayahs[index % ayahs.size]
            ReminderContentType.HADITH -> hadiths[index % hadiths.size]
            ReminderContentType.SCHOLAR_BENEFIT -> benefits[index % benefits.size]
            ReminderContentType.BOTH -> {
                when (index % 3) {
                    0 -> ayahs[(index / 3) % ayahs.size]
                    1 -> hadiths[(index / 3) % hadiths.size]
                    else -> benefits[(index / 3) % benefits.size]
                }
            }
        }
    }

    private fun safeNotify(context: Context, notificationId: Int, notification: android.app.Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (_: SecurityException) {
            // Permission revoked concurrently
        }
    }

    fun showAyahHadithNotification(context: Context, item: ReminderItem) {
        if (!hasNotificationPermission(context)) return
        createChannels(context)

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val tapPending = PendingIntent.getActivity(
            context,
            100,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_AYAH_HADITH)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("${item.title} • ${item.source}")
            .setContentText(item.body)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("${item.body}\n\n— ${item.source}")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(tapPending)
            .setAutoCancel(true)
            .build()

        safeNotify(
            context,
            (System.currentTimeMillis() % 10000).toInt() + 1000,
            notification
        )
    }

    fun showWorshipNotification(context: Context, isDuha: Boolean) {
        if (!hasNotificationPermission(context)) return
        createChannels(context)

        val title = if (isDuha) "تذكير بصلاة الضحى (صلاة الأوابين)" else "تذكير بقيام الليل والوتر"
        val body = if (isDuha) {
            "قال رسول الله ﷺ: «يُصبح على كل سُلامى من أحدكم صدقة... ويجزئ من ذلك ركعتان يركعهما من الضحى» (رواه مسلم)."
        } else {
            "قال رسول الله ﷺ: «أفضل الصلاة بعد الفريضة صلاة الليل» — ركعتان في جوف الليل ودعاء مستجاب بإذن الله."
        }

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val tapPending = PendingIntent.getActivity(
            context,
            if (isDuha) 102 else 103,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ADHAN)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(tapPending)
            .setAutoCancel(true)
            .build()

        safeNotify(context, if (isDuha) 5601 else 5602, notification)
    }

    fun showAdhanNotification(context: Context, prayerName: String, hadith: String) {
        if (!hasNotificationPermission(context)) return
        createChannels(context)

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TRIGGER_ADHAN, prayerName)
        }
        val tapPending = PendingIntent.getActivity(
            context,
            101,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ADHAN)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("حان الآن موعد أذان $prayerName")
            .setContentText(hadith)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("$hadith\n\nاضغط للاستماع إلى الحديث ثم الأذان")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(tapPending)
            .setAutoCancel(true)
            .build()

        safeNotify(context, 5500, notification)
    }

    fun showPreAdhanWuduNotification(context: Context, prayerName: String, minutesBefore: Int) {
        if (!hasNotificationPermission(context)) return
        createChannels(context)

        val timeText = if (minutesBefore <= 2) "دقيقتين" else "ثلاث دقائق"
        val title = "قرب دخول وقت أذان $prayerName — هل أنت على وضوء؟"
        val body = "حان الآن وقت الاستعداد لدخول الأذان، هل أنت على وضوء؟ بعد $timeText يتم أذان $prayerName."

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val tapPending = PendingIntent.getActivity(
            context,
            104,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ADHAN)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(tapPending)
            .setAutoCancel(true)
            .build()

        safeNotify(context, 5501, notification)
    }

    fun scheduleNextAyahHadithAlarm(context: Context, intervalMinutes: Int): Long {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return 0L
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            action = ACTION_AYAH_HADITH_ALARM
        }
        val pending = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_PERIODIC,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val triggerAt = System.currentTimeMillis() + intervalMinutes.coerceAtLeast(1) * 60_000L
        runCatching { alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending) }
        return triggerAt
    }

    fun cancelAyahHadithAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            action = ACTION_AYAH_HADITH_ALARM
        }
        val pending = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_PERIODIC,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching { alarmManager.cancel(pending) }
    }

    fun scheduleDailyWorshipAlarm(context: Context, isDuha: Boolean, hour: Int, minute: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val action = if (isDuha) ACTION_DUHA_ALARM else ACTION_QIYAM_ALARM
        val requestCode = if (isDuha) REQUEST_CODE_DUHA else REQUEST_CODE_QIYAM
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            this.action = action
        }
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        runCatching { alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pending) }
    }

    fun cancelDailyWorshipAlarm(context: Context, isDuha: Boolean) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val action = if (isDuha) ACTION_DUHA_ALARM else ACTION_QIYAM_ALARM
        val requestCode = if (isDuha) REQUEST_CODE_DUHA else REQUEST_CODE_QIYAM
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            this.action = action
        }
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching { alarmManager.cancel(pending) }
    }

    fun scheduleAdhanAlarm(context: Context, epochMillis: Long, prayerName: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            action = ACTION_ADHAN_ALARM
            putExtra(EXTRA_PRAYER_NAME, prayerName)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_ADHAN,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching { alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, epochMillis, pending) }
    }

    fun cancelAdhanAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            action = ACTION_ADHAN_ALARM
        }
        val pending = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_ADHAN,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching { alarmManager.cancel(pending) }
    }

    fun schedulePreAdhanAlarm(
        context: Context,
        adhanEpochMillis: Long,
        prayerName: String,
        minutesBefore: Int
    ) {
        val triggerAt = adhanEpochMillis - minutesBefore.coerceIn(2, 3) * 60_000L
        if (triggerAt <= System.currentTimeMillis()) {
            cancelPreAdhanAlarm(context)
            return
        }
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            action = ACTION_PRE_ADHAN_ALARM
            putExtra(EXTRA_PRAYER_NAME, prayerName)
            putExtra(EXTRA_MINUTES_BEFORE, minutesBefore)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_PRE_ADHAN,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching { alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending) }
    }

    fun cancelPreAdhanAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            action = ACTION_PRE_ADHAN_ALARM
        }
        val pending = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_PRE_ADHAN,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching { alarmManager.cancel(pending) }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }
}
