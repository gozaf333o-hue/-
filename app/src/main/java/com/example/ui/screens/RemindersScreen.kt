package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ReminderContentType
import com.example.model.ReminderItem
import com.example.model.ReminderSettings
import com.example.notifications.NotificationHelper
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.SanctuaryAmber
import com.example.ui.theme.SanctuaryBorder
import com.example.ui.theme.SanctuaryCard
import com.example.ui.theme.SanctuaryDeep
import com.example.ui.theme.SanctuaryElevated
import com.example.ui.theme.SanctuaryEmerald
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.SanctuaryGoldBright
import com.example.ui.theme.SanctuaryIvory
import com.example.ui.theme.SanctuarySage
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RemindersScreen(
    settings: ReminderSettings,
    remainingSeconds: Int,
    latestReminder: ReminderItem,
    recentReminders: List<ReminderItem>,
    onSetEnabled: (Boolean) -> Unit,
    onSetInterval: (Int) -> Unit,
    onSetContentType: (ReminderContentType) -> Unit,
    onSendTestNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var customMinutesInput by remember(settings.intervalMinutes) {
        mutableStateOf(settings.intervalMinutes.toString())
    }
    var notificationPermissionDenied by remember { mutableStateOf(false) }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            notificationPermissionDenied = false
            onSetEnabled(true)
        } else {
            notificationPermissionDenied = true
        }
    }

    fun requestAndEnable(enable: Boolean) {
        if (!enable) {
            onSetEnabled(false)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NotificationHelper.hasNotificationPermission(context)
        ) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            notificationPermissionDenied = false
            onSetEnabled(true)
        }
    }

    fun requestAndSendTest() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NotificationHelper.hasNotificationPermission(context)
        ) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onSendTestNow()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Master Toggle + Live Countdown Hero
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = SanctuaryCard,
            border = BorderStroke(1.dp, if (settings.enabled) SanctuaryGold else SanctuaryBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = SanctuaryGoldBright
                        )
                        Spacer(modifier = Modifier.size(10.dp))
                        Column {
                            Text(
                                text = "إشعارات الآيات والأحاديث والفوائد",
                                style = MaterialTheme.typography.titleMedium,
                                color = SanctuaryIvory,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (settings.enabled) {
                                    "مفعّل • كل ${settings.intervalMinutes} دقيقة"
                                } else {
                                    "متوقف حالياً"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (settings.enabled) SanctuaryGoldBright else SanctuarySage
                            )
                        }
                    }

                    Switch(
                        checked = settings.enabled,
                        onCheckedChange = { requestAndEnable(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = SanctuaryDeep,
                            checkedTrackColor = SanctuaryGold
                        ),
                        modifier = Modifier.testTag("reminder_master_switch")
                    )
                }

                if (settings.enabled) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SanctuaryEmerald.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = null,
                                    tint = SanctuaryGoldBright,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(
                                    text = "الإشعار القادم خلال:",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SanctuaryIvory
                                )
                            }
                            val m = remainingSeconds / 60
                            val s = remainingSeconds % 60
                            Text(
                                text = String.format(Locale.US, "%02d:%02d", m, s),
                                style = MaterialTheme.typography.titleMedium,
                                color = SanctuaryGoldBright,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (notificationPermissionDenied) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "يرجى السماح بإذن الإشعارات لتصلك الآيات والأحاديث تلقائياً",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SanctuaryAmber
                    )
                }
            }
        }

        // Flexible Interval Picker Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = SanctuaryCard,
            border = BorderStroke(1.dp, SanctuaryBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "ضبط مؤقت الإشعارات المرن",
                    style = MaterialTheme.typography.titleMedium,
                    color = SanctuaryGoldBright,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "اختر الفاصل الزمني (مثلاً كل دقيقتين) أو اضبطه يدوياً من ١ إلى ١٨٠ دقيقة:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SanctuarySage
                )
                Spacer(modifier = Modifier.height(12.dp))

                val presets = listOf(2 to "كل دقيقتين", 5 to "5 دقائق", 15 to "15 دقيقة", 30 to "30 دقيقة", 60 to "ساعة")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { (mins, label) ->
                        val selected = settings.intervalMinutes == mins
                        FilterChip(
                            selected = selected,
                            onClick = {
                                customMinutesInput = mins.toString()
                                onSetInterval(mins)
                            },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SanctuaryGold,
                                selectedLabelColor = SanctuaryDeep,
                                containerColor = SanctuaryElevated,
                                labelColor = SanctuaryIvory
                            ),
                            modifier = Modifier.testTag("interval_chip_$mins")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = {
                            val next = (settings.intervalMinutes - 1).coerceAtLeast(1)
                            customMinutesInput = next.toString()
                            onSetInterval(next)
                        },
                        modifier = Modifier.testTag("interval_minus_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "إنقاص دقيقة",
                            tint = SanctuaryGoldBright
                        )
                    }

                    OutlinedTextField(
                        value = customMinutesInput,
                        onValueChange = { input ->
                            customMinutesInput = input.filter { it.isDigit() }.take(3)
                        },
                        label = { Text("المدة بالدقائق") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SanctuaryGold,
                            unfocusedBorderColor = SanctuaryBorder,
                            focusedTextColor = SanctuaryIvory,
                            unfocusedTextColor = SanctuaryIvory
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("custom_interval_input")
                    )

                    IconButton(
                        onClick = {
                            val next = (settings.intervalMinutes + 1).coerceAtMost(180)
                            customMinutesInput = next.toString()
                            onSetInterval(next)
                        },
                        modifier = Modifier.testTag("interval_plus_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "زيادة دقيقة",
                            tint = SanctuaryGoldBright
                        )
                    }

                    Button(
                        onClick = {
                            val parsed = customMinutesInput.toIntOrNull() ?: 2
                            onSetInterval(parsed)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SanctuaryGold,
                            contentColor = SanctuaryDeep
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("apply_interval_button")
                    ) {
                        Text("تطبيق", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Content Type Selector
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = SanctuaryCard,
            border = BorderStroke(1.dp, SanctuaryBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "نوع المحتوى في الإشعار",
                    style = MaterialTheme.typography.titleMedium,
                    color = SanctuaryGoldBright,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReminderContentType.entries.forEach { type ->
                        val selected = settings.contentType == type
                        FilterChip(
                            selected = selected,
                            onClick = { onSetContentType(type) },
                            label = { Text(type.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SanctuaryGold,
                                selectedLabelColor = SanctuaryDeep,
                                containerColor = SanctuaryElevated,
                                labelColor = SanctuaryIvory
                            ),
                            modifier = Modifier.testTag("content_type_${type.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // Preview & Test Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = SanctuaryElevated,
            border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = latestReminder.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = SanctuaryGoldBright
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = latestReminder.body,
                    fontFamily = AmiriFontFamily,
                    fontSize = 21.sp,
                    lineHeight = 32.sp,
                    color = SanctuaryIvory,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = latestReminder.source,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SanctuarySage
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedButton(
                    onClick = { requestAndSendTest() },
                    border = BorderStroke(1.dp, SanctuaryGold),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("send_test_notification_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Send,
                        contentDescription = null,
                        tint = SanctuaryGoldBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("إرسال إشعار تجريبي الآن", color = SanctuaryGoldBright, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Sent Reminders Log
        if (recentReminders.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = SanctuaryCard,
                border = BorderStroke(1.dp, SanctuaryBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = SanctuaryGoldBright,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "سجل آخر الإشعارات المرسلة",
                            style = MaterialTheme.typography.titleMedium,
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    recentReminders.forEachIndexed { idx, item ->
                        if (idx > 0) HorizontalDivider(color = SanctuaryBorder)
                        Column {
                            Text(
                                text = "${item.title} • ${item.source}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SanctuaryGoldBright
                            )
                            Text(
                                text = item.body,
                                fontFamily = AmiriFontFamily,
                                fontSize = 17.sp,
                                color = SanctuaryIvory
                            )
                        }
                    }
                }
            }
        }
    }
}
