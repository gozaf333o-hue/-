package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.ReciterPlaybackState
import com.example.data.QuranCatalog
import com.example.localization.LocalAppStrings
import com.example.model.Reciter
import com.example.model.SurahMetadata
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.SanctuaryAmber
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
import java.util.Locale

@Composable
fun RecitersScreen(
    playbackState: ReciterPlaybackState,
    onSelectReciter: (Reciter) -> Unit,
    onPlaySurah: (SurahMetadata) -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextSurah: () -> Unit,
    onPrevSurah: () -> Unit,
    onSeekTo: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var searchQuery by remember { mutableStateOf("") }
    val filteredSurahs = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            QuranCatalog.surahs
        } else {
            val q = searchQuery.trim()
            QuranCatalog.surahs.filter {
                it.arabicName.contains(q) || it.number.toString() == q
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Text(
                text = strings.recitersHeader,
                style = MaterialTheme.typography.titleLarge,
                color = SanctuaryGoldBright,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )

            // Horizontal row of all 5 requested reciters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuranCatalog.reciters.forEach { reciter ->
                    val selected = reciter.id == playbackState.selectedReciter.id
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) SanctuaryEmerald else SanctuaryCard,
                        border = BorderStroke(
                            1.5.dp,
                            if (selected) SanctuaryGold else SanctuaryBorder
                        ),
                        modifier = Modifier
                            .width(176.dp)
                            .clickable { onSelectReciter(reciter) }
                            .testTag("reciter_card_${reciter.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) SanctuaryGold else SanctuaryElevated
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RecordVoiceOver,
                                        contentDescription = reciter.name,
                                        tint = if (selected) SanctuaryDeep else SanctuaryGoldBright,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.size(10.dp))
                                Text(
                                    text = reciter.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) SanctuaryGoldBright else SanctuaryIvory,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = reciter.style,
                                style = MaterialTheme.typography.labelMedium,
                                color = SanctuarySage,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("ابحث عن السورة (مثال: الكهف، الرحمن، يس)") },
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
                    .testTag("surah_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = if (playbackState.currentSurah != null) 140.dp else 20.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredSurahs, key = { it.number }) { surah ->
                    val isPlayingThis = playbackState.currentSurah?.number == surah.number
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isPlayingThis) SanctuaryEmerald else SanctuaryCard,
                        border = BorderStroke(
                            1.dp,
                            if (isPlayingThis) SanctuaryGold else SanctuaryBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlaySurah(surah) }
                            .testTag("surah_play_${surah.number}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(SanctuaryGold.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = QuranCatalog.toArabicDigits(surah.number),
                                        color = SanctuaryGoldBright,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.size(12.dp))
                                Column {
                                    Text(
                                        text = "سورة ${surah.arabicName}",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SanctuaryIvory
                                    )
                                    Text(
                                        text = "${surah.revelationType} • ${QuranCatalog.toArabicDigits(surah.ayahCount)} آية",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SanctuarySage
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isPlayingThis) SanctuaryGold else SanctuaryElevated
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isPlayingThis && playbackState.isBuffering) {
                                    CircularProgressIndicator(
                                        color = SanctuaryDeep,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (isPlayingThis && playbackState.isPlaying) {
                                            Icons.Rounded.GraphicEq
                                        } else {
                                            Icons.Rounded.PlayArrow
                                        },
                                        contentDescription = "تشغيل سورة ${surah.arabicName}",
                                        tint = if (isPlayingThis) SanctuaryDeep else SanctuaryGoldBright
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sticky Mini Audio Player
        playbackState.currentSurah?.let { currentSurah ->
            Surface(
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                color = SanctuaryElevated,
                border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.6f)),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "سورة ${currentSurah.arabicName} • ${playbackState.selectedReciter.name}",
                                style = MaterialTheme.typography.titleMedium,
                                color = SanctuaryGoldBright,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val subtitle = when {
                                playbackState.errorMessage != null -> playbackState.errorMessage
                                playbackState.isBuffering -> "جاري تحميل التلاوة..."
                                else -> "${formatMs(playbackState.positionMs)} / ${formatMs(playbackState.durationMs)}"
                            }
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (playbackState.errorMessage != null) SanctuaryError else SanctuarySage
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onPrevSurah,
                                modifier = Modifier.testTag("player_prev_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipNext,
                                    contentDescription = "السورة السابقة",
                                    tint = SanctuaryIvory
                                )
                            }
                            IconButton(
                                onClick = onTogglePlayPause,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(SanctuaryGold)
                                    .testTag("player_play_pause_button")
                            ) {
                                if (playbackState.isBuffering) {
                                    CircularProgressIndicator(
                                        color = SanctuaryDeep,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (playbackState.isPlaying) "إيقاف مؤقت" else "تشغيل",
                                        tint = SanctuaryDeep
                                    )
                                }
                            }
                            IconButton(
                                onClick = onNextSurah,
                                modifier = Modifier.testTag("player_next_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipPrevious,
                                    contentDescription = "السورة التالية",
                                    tint = SanctuaryIvory
                                )
                            }
                        }
                    }

                    if (playbackState.durationMs > 0) {
                        Slider(
                            value = playbackState.positionMs.toFloat().coerceIn(0f, playbackState.durationMs.toFloat()),
                            onValueChange = { onSeekTo(it.toInt()) },
                            valueRange = 0f..playbackState.durationMs.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = SanctuaryGoldBright,
                                activeTrackColor = SanctuaryGold,
                                inactiveTrackColor = SanctuaryBorder
                            ),
                            modifier = Modifier.height(26.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun formatMs(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val min = totalSec / 60
    val sec = totalSec % 60
    return String.format(Locale.US, "%02d:%02d", min, sec)
}
