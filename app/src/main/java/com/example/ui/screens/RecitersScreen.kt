package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.audio.ReciterPlaybackState
import com.example.data.OfflineAudioState
import com.example.data.QuranCatalog
import com.example.localization.LocalAppStrings
import com.example.model.Reciter
import com.example.model.SurahMetadata
import com.example.ui.components.VolumeBoostControlCard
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
import java.util.Locale

@Composable
fun RecitersScreen(
    playbackState: ReciterPlaybackState,
    offlineAudioState: OfflineAudioState = OfflineAudioState(),
    volumeBoostPercent: Int = 100,
    onChangeVolumeBoost: (Int) -> Unit = {},
    onSelectReciter: (Reciter) -> Unit,
    onPlaySurah: (SurahMetadata) -> Unit,
    onDownloadSurah: (Reciter, SurahMetadata) -> Unit = { _, _ -> },
    onDownloadShortSurahs: (Reciter) -> Unit = {},
    onDeleteSurahDownload: (String, Int) -> Unit = { _, _ -> },
    onTogglePlayPause: () -> Unit,
    onNextSurah: () -> Unit,
    onPrevSurah: () -> Unit,
    onSeekTo: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    var searchQuery by remember { mutableStateOf("") }
    var showOfflineOnly by remember { mutableStateOf(false) }
    var showVolumeBoostPanel by remember { mutableStateOf(false) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    fun ensureNotificationPermissionForControls() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val selectedReciter = playbackState.selectedReciter
    val reciterDownloadedCount = remember(offlineAudioState.downloadedKeys, selectedReciter.id) {
        val prefix = "${selectedReciter.id}_"
        offlineAudioState.downloadedKeys.count { it.startsWith(prefix) }
    }

    val filteredSurahs = remember(searchQuery, showOfflineOnly, offlineAudioState.downloadedKeys, selectedReciter.id) {
        val base = if (showOfflineOnly) {
            QuranCatalog.surahs.filter { surah ->
                offlineAudioState.downloadedKeys.contains("${selectedReciter.id}_${surah.number}")
            }
        } else {
            QuranCatalog.surahs
        }
        if (searchQuery.isBlank()) {
            base
        } else {
            val q = searchQuery.trim()
            base.filter {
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
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Horizontal row of reciters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuranCatalog.reciters.forEach { reciter ->
                    val selected = reciter.id == selectedReciter.id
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

            Spacer(modifier = Modifier.height(10.dp))

            // Offline Download & Background Controls Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = showOfflineOnly,
                    onClick = { showOfflineOnly = !showOfflineOnly },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.OfflinePin,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "بدون نت ($reciterDownloadedCount)",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SanctuaryGold,
                        selectedLabelColor = SanctuaryDeep,
                        selectedLeadingIconColor = SanctuaryDeep,
                        containerColor = SanctuaryCard,
                        labelColor = SanctuaryGoldBright,
                        iconColor = SanctuaryGoldBright
                    ),
                    modifier = Modifier.testTag("filter_offline_reciters_chip")
                )

                FilterChip(
                    selected = offlineAudioState.isBatchDownloading,
                    onClick = { onDownloadShortSurahs(selectedReciter) },
                    leadingIcon = {
                        if (offlineAudioState.isBatchDownloading) {
                            CircularProgressIndicator(
                                color = SanctuaryDeep,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(15.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.CloudDownload,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    },
                    label = {
                        Text(
                            text = if (offlineAudioState.isBatchDownloading) {
                                "جاري حفظ السور..."
                            } else {
                                "تنزيل قصار السور والكهف بدون نت"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SanctuaryGold,
                        selectedLabelColor = SanctuaryDeep,
                        containerColor = SanctuaryEmerald.copy(alpha = 0.75f),
                        labelColor = SanctuaryGoldBright,
                        iconColor = SanctuaryGoldBright
                    ),
                    modifier = Modifier.testTag("download_short_surahs_chip")
                )

                FilterChip(
                    selected = showVolumeBoostPanel || volumeBoostPercent > 100,
                    onClick = { showVolumeBoostPanel = !showVolumeBoostPanel },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "رفع الصوت",
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "رفع الصوت (${volumeBoostPercent}٪)",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SanctuaryGold,
                        selectedLabelColor = SanctuaryDeep,
                        selectedLeadingIconColor = SanctuaryDeep,
                        containerColor = SanctuaryEmerald.copy(alpha = 0.75f),
                        labelColor = SanctuaryGoldBright,
                        iconColor = SanctuaryGoldBright
                    ),
                    modifier = Modifier.testTag("toggle_reciter_volume_boost_chip")
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = SanctuaryElevated,
                    border = BorderStroke(1.dp, SanctuaryBorder)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = SanctuaryGoldBright,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(
                            text = "يعمل بالخلفية + الإشعارات",
                            style = MaterialTheme.typography.labelMedium,
                            color = SanctuaryIvory
                        )
                    }
                }
            }

            AnimatedVisibility(visible = showVolumeBoostPanel) {
                VolumeBoostControlCard(
                    volumeBoostPercent = volumeBoostPercent,
                    onChangeVolumeBoost = onChangeVolumeBoost,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            if (!offlineAudioState.batchStatusMessage.isNullOrBlank()) {
                Text(
                    text = offlineAudioState.batchStatusMessage,
                    style = MaterialTheme.typography.labelMedium,
                    color = SanctuaryGoldBright,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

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

            if (filteredSurahs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (showOfflineOnly) {
                            "لا توجد سور محمّلة بدون نت لهذا القارئ بعد. اضغط أيقونة التنزيل بجانب السورة لحفظها."
                        } else {
                            "لم يتم العثور على سورة مطابقة للبحث."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = SanctuarySage
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = if (playbackState.currentSurah != null) 145.dp else 20.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredSurahs, key = { it.number }) { surah ->
                    val isPlayingThis = playbackState.currentSurah?.number == surah.number
                    val audioKey = "${selectedReciter.id}_${surah.number}"
                    val isDownloaded = offlineAudioState.downloadedKeys.contains(audioKey)
                    val downloadProgress = offlineAudioState.downloadingKeys[audioKey]

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isPlayingThis) SanctuaryEmerald else SanctuaryCard,
                        border = BorderStroke(
                            1.dp,
                            if (isPlayingThis) SanctuaryGold else SanctuaryBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                ensureNotificationPermissionForControls()
                                onPlaySurah(surah)
                            }
                            .testTag("surah_play_${surah.number}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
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
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "${surah.revelationType} • ${QuranCatalog.toArabicDigits(surah.ayahCount)} آية",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = SanctuarySage
                                        )
                                        if (isDownloaded) {
                                            Text(
                                                text = "• بدون نت ✓",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = SanctuaryGoldBright,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        if (isDownloaded) {
                                            onDeleteSurahDownload(selectedReciter.id, surah.number)
                                        } else if (downloadProgress == null) {
                                            onDownloadSurah(selectedReciter, surah)
                                        }
                                    },
                                    modifier = Modifier
                                        .size(44.dp)
                                        .testTag("download_surah_${surah.number}")
                                ) {
                                    when {
                                        downloadProgress != null -> {
                                            CircularProgressIndicator(
                                                progress = { downloadProgress },
                                                color = SanctuaryGoldBright,
                                                strokeWidth = 2.5.dp,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        isDownloaded -> {
                                            Icon(
                                                imageVector = Icons.Rounded.CloudDone,
                                                contentDescription = "محفوظة بدون نت",
                                                tint = SanctuaryGoldBright
                                            )
                                        }
                                        else -> {
                                            Icon(
                                                imageVector = Icons.Rounded.CloudDownload,
                                                contentDescription = "تنزيل للاستماع بدون نت",
                                                tint = SanctuarySage
                                            )
                                        }
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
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
                                text = "سورة ${currentSurah.arabicName} • ${selectedReciter.name}",
                                style = MaterialTheme.typography.titleMedium,
                                color = SanctuaryGoldBright,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val modeTag = if (playbackState.isPlayingOffline) "بدون نت ✓ • بالخلفية" else "بالخلفية + الإشعارات"
                            val subtitle = when {
                                playbackState.errorMessage != null -> playbackState.errorMessage
                                playbackState.isBuffering -> "جاري تحميل التلاوة..."
                                else -> "$modeTag • ${formatMs(playbackState.positionMs)} / ${formatMs(playbackState.durationMs)}"
                            }
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (playbackState.errorMessage != null) SanctuaryError else SanctuarySage
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { showVolumeBoostPanel = !showVolumeBoostPanel },
                                modifier = Modifier.testTag("player_volume_boost_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "رفع صوت التلاوة",
                                    tint = if (volumeBoostPercent > 100 || showVolumeBoostPanel) {
                                        SanctuaryGoldBright
                                    } else {
                                        SanctuaryIvory
                                    }
                                )
                            }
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
                                onClick = {
                                    ensureNotificationPermissionForControls()
                                    onTogglePlayPause()
                                },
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
