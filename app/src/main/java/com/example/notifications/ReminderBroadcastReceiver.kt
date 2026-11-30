package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.PreferencesRepository
import com.example.data.QuranCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReminderBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = PreferencesRepository(context)
                when (intent.action) {
                    NotificationHelper.ACTION_AYAH_HADITH_ALARM -> {
                        val settings = prefs.getReminderSettingsSnapshot()
                        if (settings.enabled) {
                            val idx = prefs.getAndIncrementReminderIndex()
                            val item = NotificationHelper.pickReminderItem(settings.contentType, idx)
                            NotificationHelper.showAyahHadithNotification(context, item)
                            val nextEpoch = NotificationHelper.scheduleNextAyahHadithAlarm(
                                context,
                                settings.intervalMinutes
                            )
                            prefs.saveNextReminderEpoch(nextEpoch)
                        }
                    }

                    NotificationHelper.ACTION_DUHA_ALARM -> {
                        val worship = prefs.worshipRemindersFlow.first()
                        if (worship.duhaEnabled) {
                            NotificationHelper.showWorshipNotification(context, isDuha = true)
                            NotificationHelper.scheduleDailyWorshipAlarm(
                                context,
                                isDuha = true,
                                hour = worship.duhaHour,
                                minute = worship.duhaMinute
                            )
                        }
                    }

                    NotificationHelper.ACTION_QIYAM_ALARM -> {
                        val worship = prefs.worshipRemindersFlow.first()
                        if (worship.qiyamEnabled) {
                            NotificationHelper.showWorshipNotification(context, isDuha = false)
                            NotificationHelper.scheduleDailyWorshipAlarm(
                                context,
                                isDuha = false,
                                hour = worship.qiyamHour,
                                minute = worship.qiyamMinute
                            )
                        }
                    }

                    NotificationHelper.ACTION_PRE_ADHAN_ALARM -> {
                        val prayerName = intent.getStringExtra(NotificationHelper.EXTRA_PRAYER_NAME) ?: "الصلاة"
                        val minutesBefore = intent.getIntExtra(NotificationHelper.EXTRA_MINUTES_BEFORE, 2)
                        NotificationHelper.showPreAdhanWuduNotification(context, prayerName, minutesBefore)
                    }

                    NotificationHelper.ACTION_ADHAN_ALARM -> {
                        val prayerName = intent.getStringExtra(NotificationHelper.EXTRA_PRAYER_NAME) ?: "الصلاة"
                        val hadith = QuranCatalog.adhanPreHadiths.random()
                        NotificationHelper.showAdhanNotification(context, prayerName, hadith)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
