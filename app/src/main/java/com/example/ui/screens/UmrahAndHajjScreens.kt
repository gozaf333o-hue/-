package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ManasikCatalog
import com.example.data.QuranCatalog
import com.example.localization.LocalAppStrings
import com.example.model.HajjDayGuide
import com.example.model.HajjNusukType
import com.example.model.ManasikDua
import com.example.model.ManasikStep
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.SanctuaryBorder
import com.example.ui.theme.SanctuaryCard
import com.example.ui.theme.SanctuaryDeep
import com.example.ui.theme.SanctuaryElevated
import com.example.ui.theme.SanctuaryEmerald
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.SanctuaryGoldBright
import com.example.ui.theme.SanctuaryGoldContainer
import com.example.ui.theme.SanctuaryIvory
import com.example.ui.theme.SanctuarySage

@Composable
fun UmrahSection(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    var completedStepIds by rememberSaveable { mutableStateOf(setOf<String>()) }
    var showMawaqit by rememberSaveable { mutableStateOf(false) }

    val totalSteps = ManasikCatalog.umrahSteps.size
    val completedCount = completedStepIds.size
    val progress by animateFloatAsState(
        targetValue = if (totalSteps == 0) 0f else completedCount.toFloat() / totalSteps,
        label = "umrah_progress"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("umrah_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Header Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = SanctuaryEmerald,
                border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                listOf(SanctuaryEmerald, SanctuaryCard)
                            )
                        )
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "صفة العمرة الكاملة خطوة بخطوة",
                        fontFamily = AmiriFontFamily,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = SanctuaryGoldBright
                    )
                    Text(
                        text = ManasikCatalog.UMRAH_HADITH,
                        fontFamily = AmiriFontFamily,
                        fontSize = 18.sp,
                        lineHeight = 28.sp,
                        color = SanctuaryIvory
                    )
                    HorizontalDivider(color = SanctuaryGold.copy(alpha = 0.25f))
                    Text(
                        text = "أركان العمرة الثلاثة:",
                        style = MaterialTheme.typography.labelMedium,
                        color = SanctuaryGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    ManasikCatalog.umrahPillars.forEach { pillar ->
                        Text(
                            text = pillar,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SanctuaryIvory
                        )
                    }
                    Text(
                        text = "واجبا العمرة:",
                        style = MaterialTheme.typography.labelMedium,
                        color = SanctuaryGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    ManasikCatalog.umrahWajibs.forEach { wajib ->
                        Text(
                            text = wajib,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SanctuarySage
                        )
                    }
                }
            }
        }

        // Interactive Tawaf & Sa'i 7-Round Counter
        item {
            TawafAndSaiCounterCard(initialModeIsTawaf = true)
        }

        // Checklist Progress Bar
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SanctuaryCard,
                border = BorderStroke(1.dp, SanctuaryBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "متابعة مناسك العمرة (اضغط على الخطوة لإتمامها)",
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${QuranCatalog.toArabicDigits(completedCount)} / ${QuranCatalog.toArabicDigits(totalSteps)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        color = SanctuaryGoldBright,
                        trackColor = SanctuaryElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }
        }

        // Collapsible Mawaqit Guide
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SanctuaryCard,
                border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showMawaqit = !showMawaqit }
                    .testTag("umrah_mawaqit_toggle")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Place,
                                contentDescription = null,
                                tint = SanctuaryGoldBright
                            )
                            Text(
                                text = "المواقيت المكانية الخمسة للإحرام",
                                fontFamily = AmiriFontFamily,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = SanctuaryGoldBright
                            )
                        }
                        Icon(
                            imageVector = if (showMawaqit) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (showMawaqit) "إخفاء المواقيت" else "عرض المواقيت",
                            tint = SanctuaryGoldBright
                        )
                    }

                    AnimatedVisibility(visible = showMawaqit) {
                        Column(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ManasikCatalog.mawaqitList.forEach { meeqat ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SanctuaryElevated,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = meeqat.name,
                                            fontWeight = FontWeight.Bold,
                                            color = SanctuaryGoldBright,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            text = meeqat.forWhom,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SanctuaryIvory
                                        )
                                        Text(
                                            text = meeqat.distanceNote,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SanctuarySage
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Step-by-Step Umrah Rituals
        items(ManasikCatalog.umrahSteps, key = { it.id }) { step ->
            val isCompleted = step.id in completedStepIds
            ManasikStepCard(
                step = step,
                isCompleted = isCompleted,
                onToggleComplete = {
                    completedStepIds = if (isCompleted) {
                        completedStepIds - step.id
                    } else {
                        completedStepIds + step.id
                    }
                }
            )
        }

        // Authentic Umrah Duas Header
        item {
            Text(
                text = "الأدعية والأذكار المأثورة في العمرة",
                fontFamily = AmiriFontFamily,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = SanctuaryGoldBright,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        items(ManasikCatalog.umrahDuas, key = { it.id }) { dua ->
            ManasikDuaCard(
                dua = dua,
                copyLabel = strings.copyBenefit,
                onCopy = {
                    copyDuaToClipboard(context, dua.title, dua.arabicText, strings.copiedToast)
                }
            )
        }
    }
}

@Composable
fun HajjSection(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    var selectedNusuk by rememberSaveable { mutableStateOf(HajjNusukType.TAMATTU) }
    var completedDayIds by rememberSaveable { mutableStateOf(setOf<String>()) }

    val totalDays = ManasikCatalog.hajjDays.size
    val completedCount = completedDayIds.size
    val progress by animateFloatAsState(
        targetValue = if (totalDays == 0) 0f else completedCount.toFloat() / totalDays,
        label = "hajj_progress"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("hajj_screen_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Header Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = SanctuaryEmerald,
                border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                listOf(SanctuaryEmerald, SanctuaryCard)
                            )
                        )
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "صفة الحج وأركانه وواجباته",
                        fontFamily = AmiriFontFamily,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = SanctuaryGoldBright
                    )
                    Text(
                        text = "قال رسول الله ﷺ: «مَنْ حَجَّ لِلَّهِ فَلَمْ يَرْفُثْ وَلَمْ يَفْسُقْ رَجَعَ كَيَوْمِ وَلَدَتْهُ أُمُّهُ» (متفق عليه)",
                        fontFamily = AmiriFontFamily,
                        fontSize = 18.sp,
                        lineHeight = 28.sp,
                        color = SanctuaryIvory
                    )
                    HorizontalDivider(color = SanctuaryGold.copy(alpha = 0.25f))
                    Text(
                        text = "أركان الحج الأربعة (لا يصح الحج بدونها):",
                        style = MaterialTheme.typography.labelMedium,
                        color = SanctuaryGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    ManasikCatalog.hajjPillars.forEach { pillar ->
                        Text(
                            text = pillar,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SanctuaryIvory
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "واجبات الحج السبعة (تُجبر بدم إذا تُركت):",
                        style = MaterialTheme.typography.labelMedium,
                        color = SanctuaryGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    ManasikCatalog.hajjWajibs.forEach { wajib ->
                        Text(
                            text = wajib,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SanctuarySage
                        )
                    }
                }
            }
        }

        // Interactive Nusuk Type Selector (Tamattu / Qiran / Ifrad)
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SanctuaryCard,
                border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "أنساك الحج الثلاثة (اختر النسك لمعرفة صفته):",
                        fontFamily = AmiriFontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = SanctuaryGoldBright
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HajjNusukType.entries.forEach { nusuk ->
                            val isSelected = nusuk == selectedNusuk
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedNusuk = nusuk },
                                label = { Text(nusuk.title, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SanctuaryGold,
                                    selectedLabelColor = SanctuaryDeep,
                                    containerColor = SanctuaryElevated,
                                    labelColor = SanctuaryIvory
                                ),
                                modifier = Modifier.testTag("hajj_nusuk_${nusuk.name.lowercase()}")
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SanctuaryElevated,
                        border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SanctuaryGoldContainer
                            ) {
                                Text(
                                    text = selectedNusuk.badge,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SanctuaryGoldBright,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "صيغة التلبية عند الإحرام:",
                                style = MaterialTheme.typography.labelMedium,
                                color = SanctuaryGoldBright,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = selectedNusuk.ihramWording,
                                fontFamily = AmiriFontFamily,
                                fontSize = 18.sp,
                                color = SanctuaryIvory
                            )
                            Text(
                                text = selectedNusuk.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SanctuaryIvory
                            )
                            HorizontalDivider(color = SanctuaryBorder)
                            Text(
                                text = "حكم الهدي: ${selectedNusuk.hadyRuling}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SanctuarySage
                            )
                        }
                    }
                }
            }
        }

        // Interactive Tawaf & Sa'i Counter for Hajj (Tawaf Al-Ifadah / Wada'a)
        item {
            TawafAndSaiCounterCard(initialModeIsTawaf = true)
        }

        // Hajj Progress Indicator
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SanctuaryCard,
                border = BorderStroke(1.dp, SanctuaryBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "أيام الحج خطوة بخطوة (اضغط على اليوم لإتمامه)",
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${QuranCatalog.toArabicDigits(completedCount)} / ${QuranCatalog.toArabicDigits(totalDays)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        color = SanctuaryGoldBright,
                        trackColor = SanctuaryElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }
        }

        // Day-by-Day Hajj Timeline Cards
        items(ManasikCatalog.hajjDays, key = { it.id }) { dayGuide ->
            val isCompleted = dayGuide.id in completedDayIds
            HajjDayCard(
                dayGuide = dayGuide,
                isCompleted = isCompleted,
                onToggleComplete = {
                    completedDayIds = if (isCompleted) {
                        completedDayIds - dayGuide.id
                    } else {
                        completedDayIds + dayGuide.id
                    }
                }
            )
        }

        // Authentic Hajj Duas & Takbirat
        item {
            Text(
                text = "أذكار وأدعية الحج ويوم عرفة وأيام التشريق",
                fontFamily = AmiriFontFamily,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = SanctuaryGoldBright,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        items(ManasikCatalog.hajjDuas, key = { it.id }) { dua ->
            ManasikDuaCard(
                dua = dua,
                copyLabel = strings.copyBenefit,
                onCopy = {
                    copyDuaToClipboard(context, dua.title, dua.arabicText, strings.copiedToast)
                }
            )
        }
    }
}

@Composable
private fun TawafAndSaiCounterCard(initialModeIsTawaf: Boolean) {
    var isTawafMode by rememberSaveable { mutableStateOf(initialModeIsTawaf) }
    var tawafRounds by rememberSaveable { mutableIntStateOf(0) }
    var saiRounds by rememberSaveable { mutableIntStateOf(0) }

    val activeRound = if (isTawafMode) tawafRounds else saiRounds
    val setActiveRound: (Int) -> Unit = { value ->
        val clamped = value.coerceIn(0, 7)
        if (isTawafMode) tawafRounds = clamped else saiRounds = clamped
    }

    val directionHint = when {
        isTawafMode && activeRound == 0 -> "ابدأ من محاذاة الحجر الأسود واجعل الكعبة عن يسارك"
        isTawafMode && activeRound in 1..6 -> "الشوط ${QuranCatalog.toArabicDigits(activeRound)} من ٧ — استحبَّ الدعاء بين الركن اليماني والحجر الأسود"
        isTawafMode -> "اكتمل الطواف (٧ أشواط) بحمد الله • صلِّ ركعتين خلف المقام"
        activeRound == 0 -> "ابدأ من الصفا متجهاً إلى المروة"
        activeRound == 7 -> "اكتمل السعي (٧ أشواط) بحمد الله عند المروة"
        activeRound % 2 == 1 -> "الشوط ${QuranCatalog.toArabicDigits(activeRound)} (ذهاب): من الصفا ← إلى المروة"
        else -> "الشوط ${QuranCatalog.toArabicDigits(activeRound)} (إياب): من المروة ← إلى الصفا"
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = SanctuaryCard,
        border = BorderStroke(1.2.dp, SanctuaryGold.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tawaf_sai_counter_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "عداد الأشواط الذكي (٧ أشواط)",
                    fontFamily = AmiriFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = SanctuaryGoldBright
                )
                IconButton(
                    onClick = { setActiveRound(0) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("counter_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "تصفير عداد الأشواط",
                        tint = SanctuarySage
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = isTawafMode,
                    onClick = { isTawafMode = true },
                    label = { Text("الطواف بالكعبة (${QuranCatalog.toArabicDigits(tawafRounds)}/٧)", fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SanctuaryGold,
                        selectedLabelColor = SanctuaryDeep,
                        containerColor = SanctuaryElevated,
                        labelColor = SanctuaryIvory
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("counter_mode_tawaf")
                )
                FilterChip(
                    selected = !isTawafMode,
                    onClick = { isTawafMode = false },
                    label = { Text("السعي الصفا والمروة (${QuranCatalog.toArabicDigits(saiRounds)}/٧)", fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SanctuaryGold,
                        selectedLabelColor = SanctuaryDeep,
                        containerColor = SanctuaryElevated,
                        labelColor = SanctuaryIvory
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("counter_mode_sai")
                )
            }

            // 7 Round Circles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                (1..7).forEach { roundIndex ->
                    val reached = roundIndex <= activeRound
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                if (reached) SanctuaryGold else SanctuaryElevated
                            )
                            .clickable { setActiveRound(roundIndex) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = QuranCatalog.toArabicDigits(roundIndex),
                            fontWeight = FontWeight.Bold,
                            color = if (reached) SanctuaryDeep else SanctuarySage,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SanctuaryEmerald.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = directionHint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SanctuaryGoldBright,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { setActiveRound(activeRound - 1) },
                    enabled = activeRound > 0,
                    border = BorderStroke(1.dp, SanctuaryBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SanctuaryIvory),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("counter_decrement_button")
                ) {
                    Icon(imageVector = Icons.Rounded.Remove, contentDescription = "إنقاص شوط")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("تراجع")
                }

                Button(
                    onClick = { setActiveRound(activeRound + 1) },
                    enabled = activeRound < 7,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SanctuaryGold,
                        contentColor = SanctuaryDeep
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("counter_increment_button")
                ) {
                    Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (activeRound < 7) {
                            "إتمام الشوط ${QuranCatalog.toArabicDigits(activeRound + 1)}"
                        } else {
                            "تمت الأشواط السبعة"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ManasikStepCard(
    step: ManasikStep,
    isCompleted: Boolean,
    onToggleComplete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isCompleted) SanctuaryEmerald.copy(alpha = 0.45f) else SanctuaryCard,
        border = BorderStroke(
            width = 1.dp,
            color = if (isCompleted) SanctuaryGold else SanctuaryGold.copy(alpha = 0.35f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleComplete() }
            .testTag("manasik_step_${step.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(SanctuaryGold.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = QuranCatalog.toArabicDigits(step.orderNumber),
                        color = SanctuaryGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = step.title,
                        fontFamily = AmiriFontFamily,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = SanctuaryGoldBright
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SanctuaryGoldContainer
                    ) {
                        Text(
                            text = step.badge,
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuaryGoldBright,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                        )
                    }
                }

                Icon(
                    imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (isCompleted) "مكتمل" else "غير مكتمل",
                    tint = if (isCompleted) SanctuaryGoldBright else SanctuarySage,
                    modifier = Modifier.size(26.dp)
                )
            }

            Text(
                text = step.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = SanctuarySage
            )

            HorizontalDivider(color = SanctuaryBorder)

            step.details.forEach { detail ->
                Text(
                    text = "• $detail",
                    fontFamily = AmiriFontFamily,
                    fontSize = 18.sp,
                    lineHeight = 29.sp,
                    color = SanctuaryIvory
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SanctuaryEmerald.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = step.duaOrDhikr,
                    fontFamily = AmiriFontFamily,
                    fontSize = 18.sp,
                    lineHeight = 28.sp,
                    color = SanctuaryGoldBright,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Text(
                text = step.sourceNote,
                style = MaterialTheme.typography.labelMedium,
                color = SanctuarySage
            )
        }
    }
}

@Composable
private fun HajjDayCard(
    dayGuide: HajjDayGuide,
    isCompleted: Boolean,
    onToggleComplete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isCompleted) SanctuaryEmerald.copy(alpha = 0.45f) else SanctuaryCard,
        border = BorderStroke(
            width = 1.dp,
            color = if (isCompleted) SanctuaryGold else SanctuaryGold.copy(alpha = 0.35f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleComplete() }
            .testTag("hajj_day_${dayGuide.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SanctuaryGoldContainer
                ) {
                    Text(
                        text = dayGuide.dateLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = SanctuaryGoldBright,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                Text(
                    text = dayGuide.title,
                    fontFamily = AmiriFontFamily,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = SanctuaryGoldBright,
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (isCompleted) "مكتمل" else "غير مكتمل",
                    tint = if (isCompleted) SanctuaryGoldBright else SanctuarySage,
                    modifier = Modifier.size(26.dp)
                )
            }

            Text(
                text = dayGuide.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = SanctuarySage
            )

            HorizontalDivider(color = SanctuaryBorder)

            dayGuide.steps.forEach { stepText ->
                Text(
                    text = "• $stepText",
                    fontFamily = AmiriFontFamily,
                    fontSize = 18.sp,
                    lineHeight = 29.sp,
                    color = SanctuaryIvory
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SanctuaryEmerald.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = dayGuide.keyDua,
                    fontFamily = AmiriFontFamily,
                    fontSize = 18.sp,
                    lineHeight = 28.sp,
                    color = SanctuaryGoldBright,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Text(
                text = dayGuide.rulingNote,
                style = MaterialTheme.typography.labelMedium,
                color = SanctuarySage
            )
        }
    }
}

@Composable
private fun ManasikDuaCard(
    dua: ManasikDua,
    copyLabel: String,
    onCopy: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SanctuaryCard,
        border = BorderStroke(1.dp, SanctuaryBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dua.title,
                    fontFamily = AmiriFontFamily,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = SanctuaryGoldBright,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = copyLabel,
                        tint = SanctuaryGoldBright
                    )
                }
            }
            Text(
                text = dua.arabicText,
                fontFamily = AmiriFontFamily,
                fontSize = 19.sp,
                lineHeight = 31.sp,
                color = SanctuaryIvory
            )
            HorizontalDivider(color = SanctuaryBorder)
            Text(
                text = "${dua.occasion} • (${dua.source})",
                style = MaterialTheme.typography.labelMedium,
                color = SanctuarySage
            )
        }
    }
}

private fun copyDuaToClipboard(
    context: Context,
    title: String,
    text: String,
    toastMessage: String
) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(title, "$title\n$text"))
    Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
}
