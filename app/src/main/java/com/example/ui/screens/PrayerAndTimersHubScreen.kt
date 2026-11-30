package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localization.LocalAppStrings
import com.example.model.AdhanPlaybackPhase
import com.example.model.CityCoordinate
import com.example.model.PrayerTimeEntry
import com.example.model.PreAdhanSettings
import com.example.model.ReminderContentType
import com.example.model.ReminderItem
import com.example.model.ReminderSettings
import com.example.model.WorshipRemindersSettings
import com.example.ui.theme.SanctuaryBorder
import com.example.ui.theme.SanctuaryCard
import com.example.ui.theme.SanctuaryDeep
import com.example.ui.theme.SanctuaryElevated
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.SanctuaryGoldBright
import com.example.ui.theme.SanctuaryIvory
import com.example.ui.theme.SanctuarySage
import java.util.Locale

@Composable
fun PrayerAndTimersHubScreen(
    activeCity: CityCoordinate,
    isDetectingLocation: Boolean,
    locationStatusMessage: String?,
    adhanMasterEnabled: Boolean,
    prayerTimes: List<PrayerTimeEntry>,
    nextPrayerCountdown: String,
    adhanPhase: AdhanPlaybackPhase,
    currentHadith: String,
    preAdhanSettings: PreAdhanSettings,
    worshipReminders: WorshipRemindersSettings,
    reminderSettings: ReminderSettings,
    remainingSeconds: Int,
    latestReminder: ReminderItem,
    recentReminders: List<ReminderItem>,
    onSelectCity: (String) -> Unit,
    onDetectGpsLocation: () -> Unit,
    onSetAdhanMasterEnabled: (Boolean) -> Unit,
    onTogglePrayerAlarm: (String) -> Unit,
    onTestHadithThenAdhan: () -> Unit,
    onStopAdhan: () -> Unit,
    onSetPreAdhanEnabled: (Boolean) -> Unit,
    onSetPreAdhanMinutes: (Int) -> Unit,
    onTestPreAdhanWuduAlert: () -> Unit,
    onSetDuhaEnabled: (Boolean) -> Unit,
    onSetDuhaTime: (Int, Int) -> Unit,
    onSetQiyamEnabled: (Boolean) -> Unit,
    onSetQiyamTime: (Int, Int) -> Unit,
    onTestWorshipNotification: (Boolean) -> Unit,
    onSetReminderEnabled: (Boolean) -> Unit,
    onSetReminderInterval: (Int) -> Unit,
    onSetReminderContentType: (ReminderContentType) -> Unit,
    onSendTestReminderNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var showPeriodicTimerTab by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        Surface(
            color = SanctuaryCard,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = !showPeriodicTimerTab,
                    onClick = { showPeriodicTimerTab = false },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Mosque,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(strings.adhanAndDuhaTab, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SanctuaryGold,
                        selectedLabelColor = SanctuaryDeep,
                        selectedLeadingIconColor = SanctuaryDeep,
                        containerColor = SanctuaryElevated,
                        labelColor = SanctuaryIvory
                    ),
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = showPeriodicTimerTab,
                    onClick = { showPeriodicTimerTab = true },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(strings.periodicTimerTab, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SanctuaryGold,
                        selectedLabelColor = SanctuaryDeep,
                        selectedLeadingIconColor = SanctuaryDeep,
                        containerColor = SanctuaryElevated,
                        labelColor = SanctuaryIvory
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (showPeriodicTimerTab) {
            RemindersScreen(
                settings = reminderSettings,
                remainingSeconds = remainingSeconds,
                latestReminder = latestReminder,
                recentReminders = recentReminders,
                onSetEnabled = onSetReminderEnabled,
                onSetInterval = onSetReminderInterval,
                onSetContentType = onSetReminderContentType,
                onSendTestNow = onSendTestReminderNow
            )
        } else {
            AdhanScreen(
                activeCity = activeCity,
                isDetectingLocation = isDetectingLocation,
                locationStatusMessage = locationStatusMessage,
                adhanMasterEnabled = adhanMasterEnabled,
                prayerTimes = prayerTimes,
                nextPrayerCountdown = nextPrayerCountdown,
                adhanPhase = adhanPhase,
                currentHadith = currentHadith,
                preAdhanSettings = preAdhanSettings,
                onSelectCity = onSelectCity,
                onDetectGpsLocation = onDetectGpsLocation,
                onSetMasterEnabled = onSetAdhanMasterEnabled,
                onTogglePrayerAlarm = onTogglePrayerAlarm,
                onTestHadithThenAdhan = onTestHadithThenAdhan,
                onStopAdhan = onStopAdhan,
                onSetPreAdhanEnabled = onSetPreAdhanEnabled,
                onSetPreAdhanMinutes = onSetPreAdhanMinutes,
                onTestPreAdhanWuduAlert = onTestPreAdhanWuduAlert,
                topContent = {
                    DuhaAndQiyamCard(
                        settings = worshipReminders,
                        onSetDuhaEnabled = onSetDuhaEnabled,
                        onSetDuhaTime = onSetDuhaTime,
                        onSetQiyamEnabled = onSetQiyamEnabled,
                        onSetQiyamTime = onSetQiyamTime,
                        onTestWorshipNotification = onTestWorshipNotification
                    )
                }
            )
        }
    }
}

@Composable
private fun DuhaAndQiyamCard(
    settings: WorshipRemindersSettings,
    onSetDuhaEnabled: (Boolean) -> Unit,
    onSetDuhaTime: (Int, Int) -> Unit,
    onSetQiyamEnabled: (Boolean) -> Unit,
    onSetQiyamTime: (Int, Int) -> Unit,
    onTestWorshipNotification: (Boolean) -> Unit
) {
    val strings = LocalAppStrings.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SanctuaryCard,
        border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Duha Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Rounded.WbTwilight,
                        contentDescription = null,
                        tint = SanctuaryGoldBright,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Column {
                        Text(
                            text = strings.duhaTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = SanctuaryIvory,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = String.format(Locale.US, "%02d:%02d ص", settings.duhaHour, settings.duhaMinute),
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuaryGoldBright
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onSetDuhaTime(settings.duhaHour - 1, settings.duhaMinute) }) {
                        Icon(Icons.Rounded.Remove, contentDescription = "تقديم ساعة الضحى", tint = SanctuarySage)
                    }
                    IconButton(onClick = { onSetDuhaTime(settings.duhaHour + 1, settings.duhaMinute) }) {
                        Icon(Icons.Rounded.Add, contentDescription = "تأخير ساعة الضحى", tint = SanctuaryGoldBright)
                    }
                    Switch(
                        checked = settings.duhaEnabled,
                        onCheckedChange = onSetDuhaEnabled,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = SanctuaryDeep,
                            checkedTrackColor = SanctuaryGold
                        ),
                        modifier = Modifier.testTag("duha_switch")
                    )
                }
            }

            HorizontalDivider(color = SanctuaryBorder)

            // Qiyam Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Rounded.NightsStay,
                        contentDescription = null,
                        tint = SanctuaryGoldBright,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Column {
                        Text(
                            text = strings.qiyamTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = SanctuaryIvory,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = String.format(Locale.US, "%02d:%02d ص", settings.qiyamHour, settings.qiyamMinute),
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuaryGoldBright
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onSetQiyamTime(settings.qiyamHour - 1, settings.qiyamMinute) }) {
                        Icon(Icons.Rounded.Remove, contentDescription = "تقديم ساعة القيام", tint = SanctuarySage)
                    }
                    IconButton(onClick = { onSetQiyamTime(settings.qiyamHour + 1, settings.qiyamMinute) }) {
                        Icon(Icons.Rounded.Add, contentDescription = "تأخير ساعة القيام", tint = SanctuaryGoldBright)
                    }
                    Switch(
                        checked = settings.qiyamEnabled,
                        onCheckedChange = onSetQiyamEnabled,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = SanctuaryDeep,
                            checkedTrackColor = SanctuaryGold
                        ),
                        modifier = Modifier.testTag("qiyam_switch")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onTestWorshipNotification(true) },
                    border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("تجربة تنبيه الضحى", color = SanctuaryGoldBright, style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = { onTestWorshipNotification(false) },
                    border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("تجربة تنبيه القيام", color = SanctuaryGoldBright, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
