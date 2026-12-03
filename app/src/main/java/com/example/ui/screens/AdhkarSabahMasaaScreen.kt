package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdhkarSabahMasaaCatalog
import com.example.data.QuranCatalog
import com.example.model.DhikrTimeFilter
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.SanctuaryBorder
import com.example.ui.theme.SanctuaryCard
import com.example.ui.theme.SanctuaryDeep
import com.example.ui.theme.SanctuaryElevated
import com.example.ui.theme.SanctuaryEmerald
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.SanctuaryGoldBright
import com.example.ui.theme.SanctuaryIvory
import com.example.ui.theme.SanctuarySage

@Composable
fun AdhkarSabahMasaaScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var selectedPeriod by remember { mutableStateOf(DhikrTimeFilter.MORNING) }
    val morningProgress = remember { mutableStateMapOf<String, Int>() }
    val eveningProgress = remember { mutableStateMapOf<String, Int>() }

    val activeMap = if (selectedPeriod == DhikrTimeFilter.MORNING) morningProgress else eveningProgress
    val itemsList = AdhkarSabahMasaaCatalog.entries
    val completedCount = itemsList.count { (activeMap[it.id] ?: 0) >= it.repeatCount }
    val progressFraction = if (itemsList.isNotEmpty()) {
        completedCount.toFloat() / itemsList.size.toFloat()
    } else {
        0f
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("adhkar_sabah_masaa_screen")
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SanctuaryEmerald,
                border = BorderStroke(1.2.dp, SanctuaryGold.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "أذكار الصباح والمساء (حصن المسلم)",
                                fontFamily = AmiriFontFamily,
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Bold,
                                color = SanctuaryGoldBright
                            )
                            Text(
                                text = "اضغط على أي بطاقة لعدّ التكرار تلقائياً حتى الاكتمال",
                                style = MaterialTheme.typography.labelMedium,
                                color = SanctuaryIvory
                            )
                        }
                        IconButton(
                            onClick = { activeMap.clear() },
                            modifier = Modifier.testTag("reset_adhkar_counters_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "تصفير جميع عدادات الأذكار",
                                tint = SanctuaryGoldBright
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DhikrTimeFilter.entries.forEach { period ->
                            val selected = selectedPeriod == period
                            val icon = if (period == DhikrTimeFilter.MORNING) {
                                Icons.Rounded.WbSunny
                            } else {
                                Icons.Rounded.DarkMode
                            }
                            FilterChip(
                                selected = selected,
                                onClick = { selectedPeriod = period },
                                leadingIcon = {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(period.label, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SanctuaryGold,
                                    selectedLabelColor = SanctuaryDeep,
                                    selectedLeadingIconColor = SanctuaryDeep,
                                    containerColor = SanctuaryCard,
                                    labelColor = SanctuaryIvory,
                                    iconColor = SanctuaryGoldBright
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("adhkar_period_${period.name.lowercase()}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "نسبة الإنجاز (${selectedPeriod.label})",
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuaryIvory
                        )
                        Text(
                            text = "${QuranCatalog.toArabicDigits(completedCount)} / ${QuranCatalog.toArabicDigits(itemsList.size)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = SanctuaryGoldBright
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        color = SanctuaryGoldBright,
                        trackColor = SanctuaryDeep.copy(alpha = 0.5f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }
            }
        }

        items(itemsList, key = { it.id }) { dhikr ->
            val currentTap = activeMap[dhikr.id] ?: 0
            val isCompleted = currentTap >= dhikr.repeatCount
            val displayText = if (selectedPeriod == DhikrTimeFilter.MORNING) {
                dhikr.morningText
            } else {
                dhikr.eveningText
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isCompleted) SanctuaryEmerald.copy(alpha = 0.65f) else SanctuaryCard,
                border = BorderStroke(
                    1.2.dp,
                    if (isCompleted) SanctuaryGoldBright else SanctuaryBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (currentTap < dhikr.repeatCount) {
                            activeMap[dhikr.id] = currentTap + 1
                        }
                    }
                    .testTag("adhkar_card_${dhikr.id}")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = dhikr.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isCompleted) SanctuaryGold else SanctuaryElevated
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.TouchApp,
                                    contentDescription = null,
                                    tint = if (isCompleted) SanctuaryDeep else SanctuaryGoldBright,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.size(4.dp))
                                Text(
                                    text = if (isCompleted) {
                                        "مكتمل ✓"
                                    } else {
                                        "${QuranCatalog.toArabicDigits(currentTap)} / ${QuranCatalog.toArabicDigits(dhikr.repeatCount)}"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCompleted) SanctuaryDeep else SanctuaryGoldBright
                                )
                            }
                        }
                    }

                    Text(
                        text = displayText,
                        fontFamily = AmiriFontFamily,
                        fontSize = 20.sp,
                        lineHeight = 33.sp,
                        color = SanctuaryIvory
                    )

                    HorizontalDivider(color = SanctuaryBorder)

                    Text(
                        text = "الفضل: ${dhikr.virtueNote}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SanctuaryGoldBright
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = dhikr.source,
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuarySage,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText(dhikr.title, displayText))
                                Toast.makeText(context, "تم نسخ الذكر", Toast.LENGTH_SHORT).show()
                            },
                            border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.55f)),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "نسخ الذكر",
                                tint = SanctuaryGoldBright,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("نسخ", color = SanctuaryGoldBright, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}
