package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.audio.VoiceProcessorState
import com.example.data.QuranCatalog
import com.example.localization.LocalAppStrings
import com.example.model.AppLanguage
import com.example.model.AyahTafsir
import com.example.model.AyahText
import com.example.model.AyahTranslation
import com.example.model.EchoPreset
import com.example.model.EchoSettings
import com.example.model.SurahMetadata
import com.example.ui.components.DownloadCounter
import com.example.ui.components.VolumeBoostControlCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.QuranBorderLight
import com.example.ui.theme.QuranCardLight
import com.example.ui.theme.QuranElevatedLight
import com.example.ui.theme.QuranGoldLight
import com.example.ui.theme.QuranInkLight
import com.example.ui.theme.QuranMutedLight
import com.example.ui.theme.QuranPaperDark
import com.example.ui.theme.QuranPaperLight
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
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EchoStudioScreen(
    appLanguage: AppLanguage,
    echoSettings: EchoSettings,
    processorState: VoiceProcessorState,
    selectedSurah: SurahMetadata,
    surahAyahs: List<AyahText>,
    surahTranslations: List<AyahTranslation>,
    isLoadingTranslation: Boolean,
    showTranslation: Boolean,
    surahTafsirs: List<AyahTafsir>,
    isLoadingTafsir: Boolean,
    tafsirError: String?,
    isLoadingSurah: Boolean,
    surahLoadError: String?,
    quranFontSize: Float,
    isReaderDarkMode: Boolean = true,
    liveDownloadCount: Int = 4_050_280,
    volumeBoostPercent: Int = 100,
    offlineSurahCount: Int = QuranCatalog.preloadedSurahTexts.size,
    isDownloadingAllQuran: Boolean = false,
    quranOfflineStatusMessage: String? = null,
    isSurahOfflineReady: (Int) -> Boolean = { QuranCatalog.preloadedSurahTexts.containsKey(it) },
    onDownloadAllQuranOffline: () -> Unit = {},
    onToggleReaderDarkMode: () -> Unit = {},
    onChangeVolumeBoost: (Int) -> Unit = {},
    onToggleEcho: () -> Unit,
    onToggleRecording: () -> Unit,
    onTogglePlaySavedRecording: () -> Unit,
    onSelectPreset: (EchoPreset) -> Unit,
    onUpdateSettings: ((EchoSettings) -> EchoSettings) -> Unit,
    onSelectSurah: (Int) -> Unit,
    onOpenTafsir: () -> Unit,
    onToggleTranslation: () -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onChangeFontSize: (Float) -> Unit,
    onShareApp: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    var showSurahPicker by remember { mutableStateOf(false) }
    var showTafsirSheet by remember { mutableStateOf(false) }
    var showAdvancedSliders by remember { mutableStateOf(false) }
    var showVolumeBoostPanel by remember { mutableStateOf(false) }
    var micPermissionDeniedMessage by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val micGranted = results[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (micGranted) {
            micPermissionDeniedMessage = false
            pendingAction?.invoke()
        } else {
            micPermissionDeniedMessage = true
        }
        pendingAction = null
    }

    fun runWithMicPermission(action: () -> Unit) {
        val micGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        val notifGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

        if (micGranted && notifGranted) {
            micPermissionDeniedMessage = false
            action()
        } else if (micGranted) {
            // Start Echo immediately while optionally requesting notification permission for background controls
            micPermissionDeniedMessage = false
            action()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissionsLauncher.launch(arrayOf(Manifest.permission.POST_NOTIFICATIONS))
            }
        } else {
            pendingAction = action
            val toRequest = buildList {
                add(Manifest.permission.RECORD_AUDIO)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notifGranted) {
                    add(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            permissionsLauncher.launch(toRequest.toTypedArray())
        }
    }

    val isEchoRunning = processorState.isMonitoring && !processorState.isRecording

    val readerPaperBg by animateColorAsState(
        targetValue = if (isReaderDarkMode) QuranPaperDark else QuranPaperLight,
        animationSpec = tween(260),
        label = "reader_paper_bg"
    )
    val readerBorderColor by animateColorAsState(
        targetValue = if (isReaderDarkMode) SanctuaryGold.copy(alpha = 0.5f) else QuranBorderLight,
        animationSpec = tween(260),
        label = "reader_border"
    )
    val readerChipBg by animateColorAsState(
        targetValue = if (isReaderDarkMode) SanctuaryElevated else QuranElevatedLight,
        animationSpec = tween(260),
        label = "reader_chip_bg"
    )
    val readerAccentColor by animateColorAsState(
        targetValue = if (isReaderDarkMode) SanctuaryGoldBright else QuranGoldLight,
        animationSpec = tween(260),
        label = "reader_accent"
    )
    val readerInkColor by animateColorAsState(
        targetValue = if (isReaderDarkMode) SanctuaryIvory else QuranInkLight,
        animationSpec = tween(260),
        label = "reader_ink"
    )
    val readerMutedColor by animateColorAsState(
        targetValue = if (isReaderDarkMode) SanctuarySage else QuranMutedLight,
        animationSpec = tween(260),
        label = "reader_muted"
    )
    val readerAyahCardBg by animateColorAsState(
        targetValue = if (isReaderDarkMode) SanctuaryCard.copy(alpha = 0.65f) else QuranCardLight,
        animationSpec = tween(260),
        label = "reader_ayah_card_bg"
    )
    val readerAyahCardBorder by animateColorAsState(
        targetValue = if (isReaderDarkMode) SanctuaryBorder else QuranBorderLight,
        animationSpec = tween(260),
        label = "reader_ayah_card_border"
    )
    val readerDividerColor by animateColorAsState(
        targetValue = if (isReaderDarkMode) SanctuaryGold.copy(alpha = 0.25f) else QuranBorderLight,
        animationSpec = tween(260),
        label = "reader_divider"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp)
    ) {
        // Scrollable Mushaf Quran Reader Area
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DownloadCounter(baseCount = liveDownloadCount)

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = readerPaperBg,
                border = BorderStroke(1.2.dp, readerBorderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quran_reader_surface")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showSurahPicker = true }
                                .background(readerChipBg)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("select_surah_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = "اختر السورة",
                                tint = readerAccentColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = "سورة ${selectedSurah.arabicName}",
                                fontFamily = AmiriFontFamily,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                color = readerAccentColor
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = readerMutedColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = readerAccentColor.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, readerAccentColor.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .clickable {
                                        onOpenTafsir()
                                        showTafsirSheet = true
                                    }
                                    .testTag("open_tafsir_button")
                            ) {
                                Text(
                                    text = strings.tafsirButton,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = readerAccentColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                            IconButton(
                                onClick = { onChangeFontSize(-2f) },
                                modifier = Modifier.testTag("font_decrease_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TextDecrease,
                                    contentDescription = "تصغير الخط",
                                    tint = readerMutedColor
                                )
                            }
                            IconButton(
                                onClick = { onChangeFontSize(2f) },
                                modifier = Modifier.testTag("font_increase_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TextIncrease,
                                    contentDescription = "تكبير الخط",
                                    tint = readerAccentColor
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${selectedSurah.revelationType} • ${QuranCatalog.toArabicDigits(selectedSurah.ayahCount)} آيات • فهرس ١١٤ سورة بالرسم العثماني",
                        style = MaterialTheme.typography.labelMedium,
                        color = readerMutedColor
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = !isReaderDarkMode,
                            onClick = onToggleReaderDarkMode,
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isReaderDarkMode) {
                                        Icons.Rounded.LightMode
                                    } else {
                                        Icons.Rounded.DarkMode
                                    },
                                    contentDescription = if (isReaderDarkMode) {
                                        "التبديل إلى الوضع المضيء"
                                    } else {
                                        "التبديل إلى الوضع الداكن"
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = if (isReaderDarkMode) "الوضع المضيء" else "الوضع الداكن",
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = QuranGoldLight,
                                selectedLabelColor = QuranPaperLight,
                                selectedLeadingIconColor = QuranPaperLight,
                                containerColor = readerChipBg,
                                labelColor = readerAccentColor,
                                iconColor = readerAccentColor
                            ),
                            modifier = Modifier.testTag("toggle_reader_theme_button")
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
                                containerColor = readerChipBg,
                                labelColor = readerAccentColor,
                                iconColor = readerAccentColor
                            ),
                            modifier = Modifier.testTag("toggle_echo_volume_boost_chip")
                        )

                        FilterChip(
                            selected = false,
                            onClick = onOpenLanguagePicker,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Language,
                                    contentDescription = strings.chooseLanguage,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = "${appLanguage.nativeName} (${appLanguage.code.uppercase()})",
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = readerChipBg,
                                labelColor = readerAccentColor,
                                iconColor = readerAccentColor
                            ),
                            modifier = Modifier.testTag("reader_language_chip")
                        )

                        FilterChip(
                            selected = false,
                            onClick = onShareApp,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = strings.shareApp,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = strings.shareApp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = SanctuaryEmerald.copy(alpha = 0.75f),
                                labelColor = SanctuaryGoldBright,
                                iconColor = SanctuaryGoldBright
                            ),
                            modifier = Modifier.testTag("reader_share_app_chip")
                        )

                        FilterChip(
                            selected = offlineSurahCount >= 114,
                            onClick = onDownloadAllQuranOffline,
                            leadingIcon = {
                                if (isDownloadingAllQuran) {
                                    CircularProgressIndicator(
                                        color = SanctuaryGoldBright,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(15.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (offlineSurahCount >= 114) {
                                            Icons.Rounded.CloudDone
                                        } else {
                                            Icons.Rounded.CloudDownload
                                        },
                                        contentDescription = "تنزيل المصحف بدون نت",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = when {
                                        isDownloadingAllQuran -> "جاري تنزيل المصحف..."
                                        offlineSurahCount >= 114 -> "المصحف بدون نت ✓"
                                        else -> "تنزيل بدون نت ($offlineSurahCount/١١٤)"
                                    },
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
                            modifier = Modifier.testTag("download_all_quran_offline_chip")
                        )

                        if (appLanguage != AppLanguage.AR) {
                            FilterChip(
                                selected = showTranslation,
                                onClick = onToggleTranslation,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Translate,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (showTranslation) strings.translationToggleOn else strings.translationToggleOff,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SanctuaryGold,
                                    selectedLabelColor = SanctuaryDeep,
                                    selectedLeadingIconColor = SanctuaryDeep,
                                    containerColor = SanctuaryElevated,
                                    labelColor = SanctuaryIvory,
                                    iconColor = SanctuaryGoldBright
                                ),
                                modifier = Modifier.testTag("toggle_translation_chip")
                            )
                        }
                    }

                    AnimatedVisibility(visible = showVolumeBoostPanel) {
                        Column {
                            Spacer(modifier = Modifier.height(8.dp))
                            VolumeBoostControlCard(
                                volumeBoostPercent = volumeBoostPercent,
                                onChangeVolumeBoost = onChangeVolumeBoost
                            )
                        }
                    }

                    if (!quranOfflineStatusMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = quranOfflineStatusMessage,
                            style = MaterialTheme.typography.labelMedium,
                            color = readerAccentColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = readerDividerColor)
                    Spacer(modifier = Modifier.height(12.dp))

                    if (selectedSurah.number != 1 && selectedSurah.number != 9) {
                        Text(
                            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                            fontFamily = AmiriFontFamily,
                            fontSize = (quranFontSize - 1f).sp,
                            color = readerAccentColor,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        )
                    }

                    when {
                        isLoadingSurah -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = readerAccentColor)
                            }
                        }
                        surahLoadError != null -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = surahLoadError,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SanctuaryAmber,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                TextButton(onClick = { onSelectSurah(selectedSurah.number) }) {
                                    Text("إعادة المحاولة", color = readerAccentColor)
                                }
                            }
                        }
                        else -> {
                            if (appLanguage != AppLanguage.AR && showTranslation) {
                                val translationMap = remember(surahTranslations) {
                                    surahTranslations.associateBy { it.numberInSurah }
                                }
                                if (isLoadingTranslation && surahTranslations.isEmpty()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(bottom = 10.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            color = readerAccentColor,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${appLanguage.nativeName}...",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = readerAccentColor
                                        )
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    surahAyahs.forEach { ayah ->
                                        val translated = translationMap[ayah.numberInSurah]?.translatedText
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = readerAyahCardBg,
                                            border = BorderStroke(1.dp, readerAyahCardBorder),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = "${ayah.text} ﴿${QuranCatalog.toArabicDigits(ayah.numberInSurah)}﴾",
                                                    fontFamily = AmiriFontFamily,
                                                    fontSize = quranFontSize.sp,
                                                    lineHeight = (quranFontSize * 1.65f).sp,
                                                    color = readerInkColor,
                                                    textAlign = TextAlign.Right,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                if (!translated.isNullOrBlank()) {
                                                    HorizontalDivider(color = readerDividerColor)
                                                    Text(
                                                        text = "${ayah.numberInSurah}. $translated",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        lineHeight = 22.sp,
                                                        color = readerAccentColor,
                                                        textAlign = if (appLanguage.isRtl) TextAlign.Right else TextAlign.Left,
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                val combinedAyahText = buildAnnotatedString {
                                    surahAyahs.forEach { ayah ->
                                        append(ayah.text)
                                        append(" ")
                                        withStyle(
                                            SpanStyle(
                                                color = readerAccentColor,
                                                fontWeight = FontWeight.Bold
                                            )
                                        ) {
                                            append("﴿${QuranCatalog.toArabicDigits(ayah.numberInSurah)}﴾ ")
                                        }
                                    }
                                }
                                Text(
                                    text = combinedAyahText,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = quranFontSize.sp,
                                    lineHeight = (quranFontSize * 1.78f).sp,
                                    color = readerInkColor,
                                    textAlign = TextAlign.Justify
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sticky Bottom Live Echo & Reverb API Control Panel
        Surface(
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = SanctuaryCard,
            border = BorderStroke(
                1.2.dp,
                if (processorState.isMonitoring) SanctuaryGold else SanctuaryBorder
            ),
            shadowElevation = 14.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Primary Action Row: Live Echo + Record with Echo + Play Saved Recording + Waveform
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (processorState.isMonitoring) onToggleEcho() else runWithMicPermission(onToggleEcho)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isEchoRunning) SanctuaryError else SanctuaryGold,
                            contentColor = SanctuaryDeep
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("toggle_echo_button")
                    ) {
                        Icon(
                            imageVector = if (isEchoRunning) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = if (isEchoRunning) strings.stopEcho else strings.startEcho,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(
                            text = if (isEchoRunning) strings.stopEcho else strings.startEcho,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            if (processorState.isRecording) onToggleRecording() else runWithMicPermission(onToggleRecording)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (processorState.isRecording) SanctuaryError else SanctuaryGold.copy(alpha = 0.7f)
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (processorState.isRecording) SanctuaryError.copy(alpha = 0.2f) else SanctuaryElevated,
                            contentColor = if (processorState.isRecording) SanctuaryError else SanctuaryGoldBright
                        ),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("toggle_record_echo_button")
                    ) {
                        Icon(
                            imageVector = if (processorState.isRecording) Icons.Rounded.Stop else Icons.Rounded.FiberManualRecord,
                            contentDescription = if (processorState.isRecording) strings.stopRecording else strings.recordEcho,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(
                            text = if (processorState.isRecording) strings.stopRecording else strings.recordEcho,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (processorState.hasSavedRecording) {
                        IconButton(
                            onClick = onTogglePlaySavedRecording,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (processorState.isPlayingRecording) SanctuaryGold else SanctuaryElevated
                                )
                                .testTag("play_saved_echo_button")
                        ) {
                            Icon(
                                imageVector = if (processorState.isPlayingRecording) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = if (processorState.isPlayingRecording) "إيقاف التسجيل" else "سماع التسجيل",
                                tint = if (processorState.isPlayingRecording) SanctuaryDeep else SanctuaryGoldBright
                            )
                        }
                    }

                    VoiceWaveformVisualizer(
                        voiceLevel = processorState.voiceLevel,
                        isRunning = processorState.isMonitoring,
                        modifier = Modifier
                            .weight(0.75f)
                            .height(34.dp)
                    )

                    IconButton(
                        onClick = { showAdvancedSliders = !showAdvancedSliders },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(SanctuaryElevated)
                            .testTag("toggle_advanced_echo_button")
                    ) {
                        Icon(
                            imageVector = if (showAdvancedSliders) Icons.Rounded.ExpandMore else Icons.Rounded.Tune,
                            contentDescription = "مؤثرات إضافية",
                            tint = SanctuaryGoldBright
                        )
                    }
                }

                // Required Sliders: Echo Intensity + Voice Clarity + Mic Volume/Gain
                EffectSliderRow(
                    label = strings.echoIntensityLabel,
                    valueText = "${(echoSettings.echoIntensity * 100).roundToInt()}%",
                    value = echoSettings.echoIntensity,
                    valueRange = 0f..1f,
                    testTag = "slider_echo_intensity",
                    onValueChange = { v ->
                        onUpdateSettings { it.copy(echoIntensity = v, reverbMix = (0.2f + 0.7f * v)) }
                    }
                )

                EffectSliderRow(
                    label = strings.voiceClarityLabel,
                    valueText = "${(echoSettings.clarity * 100).roundToInt()}%",
                    value = echoSettings.clarity,
                    valueRange = 0f..1f,
                    testTag = "slider_clarity",
                    onValueChange = { v ->
                        onUpdateSettings { it.copy(clarity = v) }
                    }
                )

                EffectSliderRow(
                    label = strings.micGainLabel,
                    valueText = String.format(java.util.Locale.US, "%.1fx", echoSettings.micGain),
                    value = echoSettings.micGain,
                    valueRange = 0.5f..2.5f,
                    testTag = "slider_gain",
                    onValueChange = { v ->
                        onUpdateSettings { it.copy(micGain = v) }
                    }
                )

                // Expandable extra presets & delay/warmth sliders
                AnimatedVisibility(visible = showAdvancedSliders) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EchoPreset.entries.forEach { preset ->
                                val selected = echoSettings.activePreset == preset
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectPreset(preset) },
                                    label = { Text(preset.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SanctuaryGold,
                                        selectedLabelColor = SanctuaryDeep,
                                        containerColor = SanctuaryElevated,
                                        labelColor = SanctuaryIvory
                                    ),
                                    modifier = Modifier.testTag("preset_${preset.name.lowercase()}")
                                )
                            }
                        }

                        EffectSliderRow(
                            label = "زمن تأخير الصدى (Delay)",
                            valueText = "${echoSettings.delayMs} مللي ثانية",
                            value = echoSettings.delayMs.toFloat(),
                            valueRange = 50f..700f,
                            testTag = "slider_delay",
                            onValueChange = { v ->
                                onUpdateSettings { it.copy(delayMs = v.roundToInt()) }
                            }
                        )
                    }
                }

                if (processorState.isMonitoring || processorState.isPlayingRecording) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SanctuaryGold.copy(alpha = 0.16f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("echo_background_active_badge")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = SanctuaryGoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "صدى الصوت يعمل بالخلفية ✓ — يمكنك تغيير النمط وشدة الصدى من شريط الإشعارات",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = SanctuaryGoldBright
                        )
                    }
                }

                // Required Headphone Recommendation Notice
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SanctuaryEmerald.copy(alpha = 0.45f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Headphones,
                        contentDescription = null,
                        tint = SanctuaryGoldBright,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = strings.headphonesNotice,
                        style = MaterialTheme.typography.labelMedium,
                        color = SanctuaryIvory
                    )
                }

                if (micPermissionDeniedMessage) {
                    Text(
                        text = "يرجى السماح بإذن الميكروفون (RECORD_AUDIO) لتشغيل الصدى المباشر",
                        style = MaterialTheme.typography.labelMedium,
                        color = SanctuaryAmber
                    )
                }
                if (!processorState.errorMessage.isNullOrBlank()) {
                    Text(
                        text = processorState.errorMessage,
                        style = MaterialTheme.typography.labelMedium,
                        color = SanctuaryError
                    )
                }
            }
        }
    }

    if (showSurahPicker) {
        ModalBottomSheet(
            onDismissRequest = { showSurahPicker = false },
            containerColor = SanctuaryCard,
            contentColor = SanctuaryIvory
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "فهرس سور القرآن ($offlineSurahCount/١١٤ بدون نت)",
                    style = MaterialTheme.typography.titleMedium,
                    color = SanctuaryGoldBright,
                    fontWeight = FontWeight.Bold
                )
                if (offlineSurahCount < 114) {
                    TextButton(onClick = onDownloadAllQuranOffline) {
                        Text(
                            text = if (isDownloadingAllQuran) "جاري التنزيل..." else "تنزيل الكل بدون نت",
                            color = SanctuaryGoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(440.dp)
            ) {
                items(QuranCatalog.surahs, key = { it.number }) { surah ->
                    val isOfflineReady = isSurahOfflineReady(surah.number)
                    val isSelected = surah.number == selectedSurah.number
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) SanctuaryEmerald else SanctuaryElevated,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) SanctuaryGold else SanctuaryBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectSurah(surah.number)
                                showSurahPicker = false
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(SanctuaryGold.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = QuranCatalog.toArabicDigits(surah.number),
                                        color = SanctuaryGoldBright,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.size(12.dp))
                                Column {
                                    Text(
                                        text = "سورة ${surah.arabicName}",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 19.sp,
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
                            if (isOfflineReady) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = SanctuaryGold.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "متوفرة بدون نت",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SanctuaryGoldBright,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTafsirSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTafsirSheet = false },
            containerColor = SanctuaryCard,
            contentColor = SanctuaryIvory
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${strings.tafsirButton} - ${selectedSurah.arabicName}",
                    style = MaterialTheme.typography.titleLarge,
                    color = SanctuaryGoldBright
                )
                TextButton(onClick = { showTafsirSheet = false }) {
                    Text(strings.closeLabel, color = SanctuarySage)
                }
            }
            HorizontalDivider(color = SanctuaryBorder)

            when {
                isLoadingTafsir -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = SanctuaryGold)
                    }
                }
                tafsirError != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = tafsirError,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SanctuaryAmber,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        TextButton(onClick = onOpenTafsir) {
                            Text("إعادة المحاولة", color = SanctuaryGoldBright)
                        }
                    }
                }
                else -> {
                    val tafsirMap = remember(surahTafsirs) {
                        surahTafsirs.associateBy { it.numberInSurah }
                    }
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.height(460.dp)
                    ) {
                        items(surahAyahs, key = { it.numberInSurah }) { ayah ->
                            val tafsir = tafsirMap[ayah.numberInSurah]
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SanctuaryElevated,
                                border = BorderStroke(1.dp, SanctuaryBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "${ayah.text} ﴿${QuranCatalog.toArabicDigits(ayah.numberInSurah)}﴾",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 19.sp,
                                        lineHeight = 32.sp,
                                        color = SanctuaryGoldBright
                                    )
                                    HorizontalDivider(color = SanctuaryBorder)
                                    Text(
                                        text = tafsir?.tafsirText
                                            ?: "التفسير الميسر لهذه الآية غير متوفر حالياً.",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 17.sp,
                                        lineHeight = 28.sp,
                                        color = SanctuaryIvory
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EffectSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    testTag: String,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = SanctuaryIvory
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                color = SanctuaryGoldBright,
                fontWeight = FontWeight.Bold
            )
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = SanctuaryGoldBright,
                activeTrackColor = SanctuaryGold,
                inactiveTrackColor = SanctuaryBorder
            ),
            modifier = Modifier
                .height(26.dp)
                .testTag(testTag)
        )
    }
}

@Composable
private fun VoiceWaveformVisualizer(
    voiceLevel: Float,
    isRunning: Boolean,
    modifier: Modifier = Modifier
) {
    val animatedLevel by animateFloatAsState(
        targetValue = if (isRunning) voiceLevel.coerceIn(0.08f, 1f) else 0.06f,
        animationSpec = spring(stiffness = 500f),
        label = "voice_level"
    )

    Canvas(modifier = modifier) {
        val barCount = 14
        val spacing = size.width / (barCount * 1.9f)
        val barWidth = (size.width - spacing * (barCount - 1)) / barCount
        val centerY = size.height / 2f

        for (i in 0 until barCount) {
            val waveEnvelope = 0.45f + 0.55f * kotlin.math.abs(sin(i * 0.5f))
            val barHeight = (size.height * animatedLevel * waveEnvelope)
                .coerceIn(3.dp.toPx(), size.height)
            val x = i * (barWidth + spacing)
            val color: Color = if (isRunning) {
                if (i % 2 == 0) SanctuaryGoldBright else SanctuaryGold
            } else {
                SanctuaryBorder
            }
            drawRoundRect(
                color = color,
                topLeft = Offset(x, centerY - barHeight / 2f),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}
