package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NoorAlaAlDarbCatalog
import com.example.model.ScholarEntry
import com.example.model.ScholarName
import com.example.model.ScholarTopic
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

@Composable
fun NoorAlaAlDarbScreen(
    playingEntryId: String?,
    onToggleAudio: (ScholarEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTopic by remember { mutableStateOf(ScholarTopic.ALL) }
    var selectedScholar by remember { mutableStateOf(ScholarName.ALL) }

    val filteredEntries = remember(searchQuery, selectedTopic, selectedScholar) {
        val q = searchQuery.trim()
        NoorAlaAlDarbCatalog.entries.filter { entry ->
            val topicOk = selectedTopic == ScholarTopic.ALL || entry.topic == selectedTopic
            val scholarOk = selectedScholar == ScholarName.ALL || entry.scholar == selectedScholar
            val searchOk = q.isBlank() ||
                entry.title.contains(q) ||
                entry.questionOrVerse.contains(q) ||
                entry.answerText.contains(q)
            topicOk && scholarOk && searchOk
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Header Card
        Surface(
            shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
            color = SanctuaryEmerald,
            border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SanctuaryGold.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoStories,
                            contentDescription = null,
                            tint = SanctuaryGoldBright
                        )
                    }
                    Spacer(modifier = Modifier.size(10.dp))
                    Column {
                        Text(
                            text = "نور على الدرب - ابن باز وابن عثيمين",
                            style = MaterialTheme.typography.titleMedium,
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "مختارات نصية وصوتية في الفتاوى والتفسير والأذكار رحمهما الله",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SanctuaryIvory
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("ابحث في فتاوى وتفسير وأذكار الشيخين...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "بحث",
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
                .padding(horizontal = 16.dp)
                .testTag("noor_search_input")
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Scholar Filter Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ScholarName.entries.forEach { scholar ->
                val selected = selectedScholar == scholar
                FilterChip(
                    selected = selected,
                    onClick = { selectedScholar = scholar },
                    label = { Text(scholar.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SanctuaryGold,
                        selectedLabelColor = SanctuaryDeep,
                        containerColor = SanctuaryCard,
                        labelColor = SanctuaryIvory
                    ),
                    modifier = Modifier.testTag("scholar_filter_${scholar.name.lowercase()}")
                )
            }
        }

        // Topic Filter Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ScholarTopic.entries.forEach { topic ->
                val selected = selectedTopic == topic
                FilterChip(
                    selected = selected,
                    onClick = { selectedTopic = topic },
                    label = { Text(topic.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SanctuaryEmerald,
                        selectedLabelColor = SanctuaryGoldBright,
                        containerColor = SanctuaryElevated,
                        labelColor = SanctuarySage
                    ),
                    modifier = Modifier.testTag("topic_filter_${topic.name.lowercase()}")
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (filteredEntries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "لا توجد نتائج مطابقة للبحث في القسم المحدد.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = SanctuarySage,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredEntries, key = { it.id }) { entry ->
                    val isPlaying = playingEntryId == entry.id
                    Surface(
                        shape = RoundedCornerShape(18.dp),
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
                                        text = "${entry.scholar.label} • ${entry.topic.label}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SanctuaryGoldBright,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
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
                                text = entry.questionOrVerse,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SanctuarySage,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = SanctuaryBorder)
                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = entry.answerText,
                                fontFamily = AmiriFontFamily,
                                fontSize = 18.sp,
                                lineHeight = 30.sp,
                                color = SanctuaryIvory
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = entry.reference,
                                style = MaterialTheme.typography.labelMedium,
                                color = SanctuarySage
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = { onToggleAudio(entry) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isPlaying) SanctuaryError else SanctuaryElevated,
                                    contentColor = if (isPlaying) SanctuaryDeep else SanctuaryGoldBright
                                ),
                                shape = RoundedCornerShape(12.dp),
                                border = if (isPlaying) null else BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("play_scholar_${entry.id}")
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlaying) "إيقاف القراءة الصوتية" else "استماع صوتي"
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = if (isPlaying) "إيقاف الاستماع" else "استماع صوتي للفتوى / الفائدة",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
