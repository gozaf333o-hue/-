package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.PreferencesRepository
import com.example.data.QuranCatalog
import com.example.util.PrayerTimeCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = PreferencesRepository(context)
                val reminderSettings = prefs.reminderSettingsFlow.first()
                if (reminderSettings.enabled) {
                    NotificationHelper.scheduleNextAyahHadithAlarm(
                        context,
                        reminderSettings.intervalMinutes
                    )
                }

                val worship = prefs.worshipRemindersFlow.first()
                if (worship.duhaEnabled) {
                    NotificationHelper.scheduleDailyWorshipAlarm(
                        context,
                        isDuha = true,
                        hour = worship.duhaHour,
                        minute = worship.duhaMinute
                    )
                }
                if (worship.qiyamEnabled) {
                    NotificationHelper.scheduleDailyWorshipAlarm(
                        context,
                        isDuha = false,
                        hour = worship.qiyamHour,
                        minute = worship.qiyamMinute
                    )
                }

                val adhanEnabled = prefs.adhanMasterEnabledFlow.first()
                if (adhanEnabled) {
                    val city = prefs.activeCityCoordinateFlow.first()
                    val enabledPrayers = prefs.enabledPrayersFlow.first()
                    val preAdhan = prefs.preAdhanSettingsFlow.first()
                    val prayers = PrayerTimeCalculator.calculatePrayersForToday(city, enabledPrayers)
                    val nextPrayer = prayers.firstOrNull { it.isNext && it.alarmEnabled }
                    if (nextPrayer != null) {
                        NotificationHelper.scheduleAdhanAlarm(
                            context,
                            nextPrayer.epochMillis,
                            nextPrayer.arabicName
                        )
                        if (preAdhan.enabled) {
                            NotificationHelper.schedulePreAdhanAlarm(
                                context,
                                nextPrayer.epochMillis,
                                nextPrayer.arabicName,
                                preAdhan.minutesBefore
                            )
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
