package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuranCreationAndEthicsCatalog
import com.example.model.QuranReflectionTopic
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
fun QuranCreationEthicsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var selectedTopic by remember { mutableStateOf(QuranReflectionTopic.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(selectedTopic, searchQuery) {
        val q = searchQuery.trim()
        QuranCreationAndEthicsCatalog.entries.filter { entry ->
            val topicOk = selectedTopic == QuranReflectionTopic.ALL || entry.topic == selectedTopic
            val queryOk = q.isBlank() ||
                entry.title.contains(q) ||
                entry.badge.contains(q) ||
                entry.quranEvidence.contains(q) ||
                entry.explanation.contains(q) ||
                entry.practicalLesson.contains(q)
            topicOk && queryOk
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Topic Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuranReflectionTopic.entries.forEach { topic ->
                val icon = when (topic) {
                    QuranReflectionTopic.ALL -> Icons.Rounded.AutoAwesome
                    QuranReflectionTopic.VIRTUES -> Icons.Rounded.VolunteerActivism
                    QuranReflectionTopic.LOVE_FEAR -> Icons.Rounded.Favorite
                    QuranReflectionTopic.FORBIDDEN -> Icons.Rounded.Shield
                    QuranReflectionTopic.ANIMALS -> Icons.Rounded.Pets
                    QuranReflectionTopic.CREATION -> Icons.Rounded.Public
                }
                FilterChip(
                    selected = selectedTopic == topic,
                    onClick = { selectedTopic = topic },
                    leadingIcon = {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(topic.label, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SanctuaryGold,
                        selectedLabelColor = SanctuaryDeep,
                        selectedLeadingIconColor = SanctuaryDeep,
                        containerColor = SanctuaryElevated,
                        labelColor = SanctuaryIvory,
                        iconColor = SanctuaryGoldBright
                    ),
                    modifier = Modifier.testTag("reflection_topic_${topic.name.lowercase()}")
                )
            }
        }

        // Search Input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("ابحث (الوفاء، الصدقة، القطط، الكلب، الطيور، الحب، الكذب، الانتحار، الكون...)") },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = "بحث في الأخلاق والخلق", tint = SanctuaryGold)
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
                .padding(horizontal = 14.dp, vertical = 4.dp)
                .testTag("quran_ethics_search_input")
        )

        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SanctuaryEmerald,
                    border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "قبسات من القرآن: الأخلاق، الرحمة بالمخلوقات، وعظمة الخلق",
                            fontFamily = AmiriFontFamily,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = SanctuaryGoldBright
                        )
                        Text(
                            text = "ما ذكره الله عن الوفاء والطيبة والصدقة والمحبة والخوف منه، وما يحبه من عباده، وتحريم الكذب والخيانة والتفرقة والشماتة، وذكر الدواب والكلب والطيور وألفة القطط للطيبين، وبديع خلق الكون والإنسان.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SanctuaryIvory
                        )
                    }
                }
            }

            items(filtered, key = { it.id }) { entry ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SanctuaryCard,
                    border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SanctuaryGold.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = entry.badge,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = SanctuaryGoldBright,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }

                        Text(
                            text = entry.title,
                            fontFamily = AmiriFontFamily,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = SanctuaryGoldBright
                        )

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SanctuaryEmerald.copy(alpha = 0.72f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = entry.quranEvidence,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 18.sp,
                                    lineHeight = 30.sp,
                                    color = SanctuaryIvory
                                )
                                Text(
                                    text = entry.quranReference,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SanctuaryGoldBright
                                )
                            }
                        }

                        HorizontalDivider(color = SanctuaryBorder)

                        Text(
                            text = entry.explanation,
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 24.sp,
                            color = SanctuaryIvory
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SanctuaryElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "الثمرة والعمل: ${entry.practicalLesson}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SanctuaryGoldBright,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(10.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val shareText = buildString {
                                        appendLine(entry.title)
                                        appendLine(entry.quranEvidence)
                                        appendLine(entry.explanation)
                                        appendLine("تطبيق صدى القرآن — صدقة جارية")
                                    }
                                    clipboard.setText(AnnotatedString(shareText))
                                    Toast.makeText(context, "تم نسخ الفائدة بنجاح", Toast.LENGTH_SHORT).show()
                                },
                                border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.5f))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "نسخ الفائدة",
                                    tint = SanctuaryGoldBright,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "نسخ الفائدة", color = SanctuaryGoldBright)
                            }
                        }
                    }
                }
            }
        }
    }
}
