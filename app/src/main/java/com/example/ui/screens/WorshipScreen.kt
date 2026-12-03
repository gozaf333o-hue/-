package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IslamicEncyclopediaCatalog
import com.example.data.QuranCatalog
import com.example.localization.LocalAppStrings
import com.example.model.KhatmahState
import com.example.model.TasbeehState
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
fun WorshipScreen(
    tasbeehState: TasbeehState,
    khatmahState: KhatmahState,
    onTapTasbeeh: () -> Unit,
    onResetTasbeeh: () -> Unit,
    onSelectPhrase: (Int) -> Unit,
    onSetTasbeehTarget: (Int) -> Unit,
    onAddKhatmahPages: (Int) -> Unit,
    onSetDailyGoal: (Int) -> Unit,
    onResetKhatmah: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val strings = LocalAppStrings.current
    val phrases = IslamicEncyclopediaCatalog.tasbeehPhrases
    val currentPhrase = phrases.getOrElse(tasbeehState.selectedPhraseIndex) { phrases.first() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Digital Tasbeeh (التسبيح الإلكتروني)
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SanctuaryCard,
            border = BorderStroke(1.2.dp, SanctuaryGold.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = SanctuaryGoldBright
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = strings.tasbeehTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(
                        onClick = onResetTasbeeh,
                        modifier = Modifier.testTag("tasbeeh_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "تصفير العداد الحالي",
                            tint = SanctuarySage
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Phrase Selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    phrases.forEachIndexed { idx, phrase ->
                        val selected = idx == tasbeehState.selectedPhraseIndex
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectPhrase(idx) },
                            label = {
                                Text(
                                    text = phrase,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 15.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SanctuaryGold,
                                selectedLabelColor = SanctuaryDeep,
                                containerColor = SanctuaryElevated,
                                labelColor = SanctuaryIvory
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = currentPhrase,
                    fontFamily = AmiriFontFamily,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = SanctuaryIvory,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Giant Tactile Tasbeeh Button
                Box(
                    modifier = Modifier
                        .size(146.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(SanctuaryEmerald, SanctuaryDeep)
                            )
                        )
                        .border(3.dp, SanctuaryGold, CircleShape)
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTapTasbeeh()
                        }
                        .testTag("tasbeeh_tap_circle"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = QuranCatalog.toArabicDigits(tasbeehState.currentCount),
                            fontFamily = AmiriFontFamily,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Bold,
                            color = SanctuaryGoldBright
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = SanctuarySage,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(
                                text = if (tasbeehState.targetCount > 0) {
                                    "من ${QuranCatalog.toArabicDigits(tasbeehState.targetCount)}"
                                } else {
                                    "مفتوح"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = SanctuarySage
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Target Chips + Total Counter
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(33 to "٣٣", 99 to "٩٩", 100 to "١٠٠", 0 to "مفتوح").forEach { (target, label) ->
                            FilterChip(
                                selected = tasbeehState.targetCount == target,
                                onClick = { onSetTasbeehTarget(target) },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SanctuaryGold,
                                    selectedLabelColor = SanctuaryDeep,
                                    containerColor = SanctuaryElevated,
                                    labelColor = SanctuaryIvory
                                )
                            )
                        }
                    }
                    Text(
                        text = "المجموع: ${QuranCatalog.toArabicDigits(tasbeehState.totalCount)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = SanctuaryGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 2. Quran Khatmah & Daily Pages Read (ختم القرآن وكم صفحة قرأت اليوم)
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SanctuaryCard,
            border = BorderStroke(1.dp, SanctuaryBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Book,
                            contentDescription = null,
                            tint = SanctuaryGoldBright
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = strings.khatmahTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SanctuaryGold.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "الختمات: ${QuranCatalog.toArabicDigits(khatmahState.completedKhatmahs)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }

                // Today's pages summary
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SanctuaryEmerald.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = strings.pagesTodayQuestion,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SanctuarySage
                            )
                            Text(
                                text = "${QuranCatalog.toArabicDigits(khatmahState.pagesReadToday)}",
                                fontFamily = AmiriFontFamily,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = SanctuaryGoldBright
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${strings.dailyGoalLabel}: ${QuranCatalog.toArabicDigits(khatmahState.dailyGoalPages)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SanctuaryIvory
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onSetDailyGoal(khatmahState.dailyGoalPages - 2) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = "تقليل الورد اليومي",
                                        tint = SanctuarySage
                                    )
                                }
                                IconButton(
                                    onClick = { onSetDailyGoal(khatmahState.dailyGoalPages + 2) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "زيادة الورد اليومي",
                                        tint = SanctuaryGoldBright
                                    )
                                }
                            }
                        }
                    }
                }

                // Overall 604-page Mushaf progress
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "التقدم في الختمة الحالية",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SanctuaryIvory
                        )
                        val pct = (khatmahState.progressFraction * 100).toInt()
                        Text(
                            text = "${QuranCatalog.toArabicDigits(khatmahState.totalPagesRead)} / ${QuranCatalog.toArabicDigits(KhatmahState.TOTAL_MUSHAF_PAGES)} صفحة ($pct%)",
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { khatmahState.progressFraction },
                        color = SanctuaryGold,
                        trackColor = SanctuaryBorder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }

                // Quick Add Pages Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(1 to "+١ صفحة", 5 to "+٥ صفحات", 10 to "+١٠", 20 to "+جزء (٢٠)").forEach { (delta, label) ->
                        Button(
                            onClick = { onAddKhatmahPages(delta) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SanctuaryElevated,
                                contentColor = SanctuaryGoldBright
                            ),
                            border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("add_pages_$delta")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onAddKhatmahPages(-1) },
                        border = BorderStroke(1.dp, SanctuaryBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("تراجع (-١)", color = SanctuarySage)
                    }
                    OutlinedButton(
                        onClick = onResetKhatmah,
                        border = BorderStroke(1.dp, SanctuaryBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("بدء ختمة جديدة", color = SanctuaryGoldBright)
                    }
                }
            }
        }

        // 3. Situational Duas (ماذا يقول عند الريح، المطر، رؤية شيء جميل...)
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SanctuaryCard,
            border = BorderStroke(1.dp, SanctuaryBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = null,
                        tint = SanctuaryGoldBright
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = strings.situationalDuasTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = SanctuaryGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                }

                IslamicEncyclopediaCatalog.situationalDuas.forEachIndexed { idx, dua ->
                    if (idx > 0) HorizontalDivider(color = SanctuaryBorder)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = dua.occasionTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = dua.duaText,
                            fontFamily = AmiriFontFamily,
                            fontSize = 19.sp,
                            lineHeight = 30.sp,
                            color = SanctuaryIvory
                        )
                        Text(
                            text = dua.source,
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuarySage
                        )
                    }
                }
            }
        }

        // 4. Times When Allah Responds to Dua (أوقات استجابة الدعاء)
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SanctuaryCard,
            border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("answered_dua_times_card")
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = SanctuaryGoldBright
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "أوقات وأحوال استجابة الدعاء",
                        style = MaterialTheme.typography.titleMedium,
                        color = SanctuaryGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                }

                IslamicEncyclopediaCatalog.answeredDuaTimes.forEachIndexed { idx, entry ->
                    if (idx > 0) HorizontalDivider(color = SanctuaryBorder)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = entry.occasionTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = entry.duaText,
                            fontFamily = AmiriFontFamily,
                            fontSize = 18.sp,
                            lineHeight = 29.sp,
                            color = SanctuaryIvory
                        )
                        Text(
                            text = entry.source,
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuarySage
                        )
                    }
                }

                HorizontalDivider(color = SanctuaryBorder)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SanctuaryEmerald.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "هل الله يسمعك عندما تكلمه؟ وكيف تناجيه؟",
                            style = MaterialTheme.typography.titleSmall,
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "نعم، الله هو السميع القريب المجيب ﴿وَنَحْنُ أَقْرَبُ إِلَيْهِ مِنْ حَبْلِ الْوَرِيدِ﴾ يسمع همس قلبك ودعاءك بغير واسطة. وتناجيه بالصلاة والسجود («إذا قام أحدكم يصلي فإنما يناجي ربه»)، والدعاء الصادق، وتلاوة القرآن الكريم.",
                            fontFamily = AmiriFontFamily,
                            fontSize = 18.sp,
                            lineHeight = 28.sp,
                            color = SanctuaryIvory
                        )
                    }
                }
            }
        }
    }
}
