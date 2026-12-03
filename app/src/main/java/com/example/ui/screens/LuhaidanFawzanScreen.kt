package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.APP_DOWNLOAD_URL
import com.example.audio.ScholarAudioState
import com.example.data.LuhaidanFawzanCatalog
import com.example.localization.LocalAppStrings
import com.example.model.LuhaidanFawzanEntry
import com.example.model.LuhaidanFawzanScholar
import com.example.model.ScholarLessonTopic
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.SanctuaryBorder
import com.example.ui.theme.SanctuaryCard
import com.example.ui.theme.SanctuaryDeep
import com.example.ui.theme.SanctuaryElevated
import com.example.ui.theme.SanctuaryEmerald
import com.example.ui.theme.SanctuaryError
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.SanctuaryGoldBright
import com.example.ui.theme.SanctuaryIvory
import com.example.ui.theme.SanctuarySage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LuhaidanFawzanScreen(
    scholarAudioState: ScholarAudioState,
    onToggleAudio: (LuhaidanFawzanEntry) -> Unit,
    onStopAudio: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    var selectedScholar by remember { mutableStateOf(LuhaidanFawzanScholar.AL_LUHAIDAN) }
    var selectedTopic by remember { mutableStateOf(ScholarLessonTopic.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    val scholarAllEntries = remember(selectedScholar) {
        LuhaidanFawzanCatalog.entries.filter { it.scholar == selectedScholar }
    }

    val filteredEntries = remember(scholarAllEntries, selectedTopic, searchQuery) {
        val q = searchQuery.trim()
        scholarAllEntries.filter { entry ->
            val topicMatch = selectedTopic == ScholarLessonTopic.ALL || entry.topic == selectedTopic
            val searchMatch = q.isBlank() ||
                entry.title.contains(q) ||
                entry.questionOrTopic.contains(q) ||
                entry.contentText.contains(q) ||
                entry.categoryBadge.contains(q) ||
                entry.reference.contains(q)
            topicMatch && searchMatch
        }
    }

    val currentPlayingEntry = remember(scholarAudioState.entryId) {
        LuhaidanFawzanCatalog.entries.find { it.id == scholarAudioState.entryId }
    }

    fun playAdjacentEntry(step: Int) {
        val list = if (filteredEntries.isNotEmpty()) filteredEntries else scholarAllEntries
        if (list.isEmpty()) return
        val currentIdx = list.indexOfFirst { it.id == scholarAudioState.entryId }
        val nextIdx = if (currentIdx == -1) 0 else (currentIdx + step + list.size) % list.size
        onToggleAudio(list[nextIdx])
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Standalone Section Header
        Surface(
            color = SanctuaryEmerald,
            border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("luhaidan_fawzan_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.backLabel,
                        tint = SanctuaryGoldBright
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                    contentDescription = null,
                    tint = SanctuaryGoldBright,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = strings.luhaidanFawzanTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = SanctuaryGoldBright,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Two Separate Tabs for the Two Scholars
        val selectedTabIndex = LuhaidanFawzanScholar.entries.indexOf(selectedScholar)
        SecondaryTabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = SanctuaryCard,
            contentColor = SanctuaryGoldBright
        ) {
            LuhaidanFawzanScholar.entries.forEachIndexed { index, scholar ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedScholar = scholar },
                    text = {
                        Text(
                            text = scholar.tabTitle,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    },
                    selectedContentColor = SanctuaryGoldBright,
                    unselectedContentColor = SanctuarySage,
                    modifier = Modifier.testTag("scholar_tab_${scholar.name.lowercase()}")
                )
            }
        }

        // Top Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(strings.searchPlaceholder) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "بحث في الفتاوى والدروس",
                    tint = SanctuaryGold
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SanctuaryGold,
                unfocusedBorderColor = SanctuaryBorder,
                focusedTextColor = SanctuaryIvory,
                unfocusedTextColor = SanctuaryIvory,
                focusedContainerColor = SanctuaryCard,
                unfocusedContainerColor = SanctuaryCard
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("luhaidan_fawzan_search_input")
        )

        // Topic Filter Chips (العقيدة، الصلاة، الصيام، المعاملات، الأذكار والآداب)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ScholarLessonTopic.entries.forEach { topic ->
                val selected = selectedTopic == topic
                FilterChip(
                    selected = selected,
                    onClick = { selectedTopic = topic },
                    label = { Text(topic.label, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SanctuaryGold,
                        selectedLabelColor = SanctuaryDeep,
                        containerColor = SanctuaryCard,
                        labelColor = SanctuaryIvory
                    ),
                    modifier = Modifier.testTag("lf_topic_${topic.name.lowercase()}")
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Scrollable Content: Scholar Bio + Filtered Fatwas/Lessons
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            // Scholar Short Biography Card
            item(key = "bio_${selectedScholar.name}") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SanctuaryEmerald.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = selectedScholar.bioTitle,
                            fontFamily = AmiriFontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = SanctuaryGoldBright
                        )
                        Text(
                            text = selectedScholar.bioText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SanctuaryIvory,
                            lineHeight = 23.sp
                        )
                    }
                }
            }

            if (filteredEntries.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SanctuaryCard,
                        border = BorderStroke(1.dp, SanctuaryBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "لا توجد فتاوى أو دروس مطابقة لعبارة البحث في هذا الموضوع.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = SanctuarySage,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            } else {
                items(filteredEntries, key = { it.id }) { entry ->
                    val isPlaying = scholarAudioState.entryId == entry.id && scholarAudioState.isPlaying
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = SanctuaryCard,
                        border = BorderStroke(
                            1.dp,
                            if (isPlaying) SanctuaryGold else SanctuaryBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = SanctuaryGold.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "${entry.categoryBadge} • ${entry.topic.label}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SanctuaryGoldBright,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = entry.audioDurationLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SanctuarySage
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = entry.title,
                                fontFamily = AmiriFontFamily,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                color = SanctuaryGoldBright
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = entry.questionOrTopic,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SanctuarySage,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = SanctuaryBorder)
                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = entry.contentText,
                                fontFamily = AmiriFontFamily,
                                fontSize = 18.sp,
                                lineHeight = 30.sp,
                                color = SanctuaryIvory
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = entry.reference,
                                style = MaterialTheme.typography.labelMedium,
                                color = SanctuarySage
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Play Audio Button
                            Button(
                                onClick = { onToggleAudio(entry) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isPlaying) SanctuaryError else SanctuaryElevated,
                                    contentColor = if (isPlaying) SanctuaryDeep else SanctuaryGoldBright
                                ),
                                border = if (isPlaying) null else BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("play_lf_${entry.id}")
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlaying) "إيقاف المقطع الصوتي" else "تشغيل المقطع الصوتي"
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = if (isPlaying) "إيقاف المقطع الصوتي" else "تشغيل المقطع الصوتي: ${entry.audioTitle}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Copy Benefit + Share via WhatsApp Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { copyBenefitToClipboard(context, entry, strings.copiedToast) },
                                    border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.55f)),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("copy_lf_${entry.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = strings.copyBenefit,
                                        tint = SanctuaryGoldBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(
                                        text = strings.copyBenefit,
                                        color = SanctuaryGoldBright,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                OutlinedButton(
                                    onClick = { shareEntryViaWhatsApp(context, entry) },
                                    border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.55f)),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("whatsapp_lf_${entry.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = strings.shareWhatsApp,
                                        tint = SanctuaryGoldBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(
                                        text = strings.shareWhatsApp,
                                        color = SanctuaryGoldBright,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Built-in Integrated Audio Player Bar for Both Scholars
        Surface(
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            color = SanctuaryCard,
            border = BorderStroke(
                1.2.dp,
                if (scholarAudioState.isPlaying) SanctuaryGold else SanctuaryBorder
            ),
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            val activeClip = currentPlayingEntry ?: filteredEntries.firstOrNull() ?: scholarAllEntries.first()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (scholarAudioState.isPlaying) SanctuaryGold else SanctuaryElevated
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = if (scholarAudioState.isPlaying) SanctuaryDeep else SanctuaryGoldBright
                    )
                }

                Spacer(modifier = Modifier.size(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (scholarAudioState.title.isNotBlank()) {
                            scholarAudioState.title
                        } else {
                            activeClip.audioTitle
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = SanctuaryGoldBright,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (scholarAudioState.entryId != null) {
                            "${scholarAudioState.scholarLabel} • ${scholarAudioState.statusMessage}"
                        } else {
                            "مشغل الصوتيات المدمج • ${selectedScholar.shortName}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = SanctuarySage,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = { playAdjacentEntry(-1) },
                    modifier = Modifier.testTag("lf_player_prev")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "المقطع السابق",
                        tint = SanctuaryIvory
                    )
                }

                IconButton(
                    onClick = {
                        if (scholarAudioState.isPlaying) {
                            onStopAudio()
                        } else {
                            onToggleAudio(activeClip)
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(SanctuaryGold)
                        .testTag("lf_player_play_stop")
                ) {
                    Icon(
                        imageVector = if (scholarAudioState.isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = if (scholarAudioState.isPlaying) "إيقاف الصوت" else "تشغيل الصوت",
                        tint = SanctuaryDeep
                    )
                }

                IconButton(
                    onClick = { playAdjacentEntry(1) },
                    modifier = Modifier.testTag("lf_player_next")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "المقطع التالي",
                        tint = SanctuaryIvory
                    )
                }
            }
        }
    }
}

private fun formatBenefitShareText(entry: LuhaidanFawzanEntry): String {
    return buildString {
        appendLine(entry.title)
        appendLine("— ${entry.scholar.shortName}")
        appendLine()
        appendLine(entry.contentText)
        appendLine()
        appendLine("المصدر: ${entry.reference}")
        appendLine("من تطبيق صدى القرآن:")
        append(APP_DOWNLOAD_URL)
    }
}

private fun copyBenefitToClipboard(
    context: Context,
    entry: LuhaidanFawzanEntry,
    copiedMessage: String
) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("فائدة علمية", formatBenefitShareText(entry)))
    Toast.makeText(context, copiedMessage, Toast.LENGTH_SHORT).show()
}

private fun shareEntryViaWhatsApp(context: Context, entry: LuhaidanFawzanEntry) {
    val text = formatBenefitShareText(entry)
    val whatsappIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        setPackage("com.whatsapp")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    val launchedWhatsApp = runCatching {
        context.startActivity(whatsappIntent)
        true
    }.getOrDefault(false)

    if (!launchedWhatsApp) {
        val chooser = Intent.createChooser(
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            },
            "مشاركة الفائدة"
        )
        runCatching { context.startActivity(chooser) }.onFailure {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("فائدة علمية", text))
            Toast.makeText(context, "تم نسخ الفائدة ورابط البرنامج في الحافظة", Toast.LENGTH_SHORT).show()
        }
    }
}
