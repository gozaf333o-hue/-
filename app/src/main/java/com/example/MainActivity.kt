package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DoorFront
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.localization.AppStringsCatalog
import com.example.localization.LocalAppStrings
import com.example.model.AppTab
import com.example.model.EncyclopediaSection
import com.example.notifications.NotificationHelper
import com.example.ui.MainViewModel
import com.example.ui.components.AppDocumentationSheet
import com.example.ui.components.DedicationAndShareSheet
import com.example.ui.components.DoorIntroOverlay
import com.example.ui.components.LanguagePickerSheet
import com.example.ui.components.VolumeBoostControlCard
import com.example.ui.components.copyDirectAppDownloadLink
import com.example.ui.screens.EchoStudioScreen
import com.example.ui.screens.EncyclopediaHubScreen
import com.example.ui.screens.LuhaidanFawzanScreen
import com.example.ui.screens.PrayerAndTimersHubScreen
import com.example.ui.screens.RecitersScreen
import com.example.ui.screens.WorshipScreen
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ArefRuqaaFontFamily
import com.example.ui.theme.SadaQuranTheme
import com.example.ui.theme.SanctuaryBorder
import com.example.ui.theme.SanctuaryCard
import com.example.ui.theme.SanctuaryDeep
import com.example.ui.theme.SanctuaryElevated
import com.example.ui.theme.SanctuaryEmerald
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.SanctuaryGoldBright
import com.example.ui.theme.SanctuaryIvory
import com.example.ui.theme.SanctuarySage
import com.example.util.AppDeepLinkRouter
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

// الرابط الحقيقي للتطبيق للمشاركة والباركود
const val APP_DOWNLOAD_URL = AppDeepLinkRouter.REAL_APP_SHARE_URL

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        handleLaunchIntent(intent)

        setContent {
            val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
            val strings = AppStringsCatalog.forLanguage(appLanguage)
            val direction = if (appLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            SadaQuranTheme(layoutDirection = direction) {
                CompositionLocalProvider(LocalAppStrings provides strings) {
                    SadaQuranRootApp(viewModel = viewModel)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleLaunchIntent(intent)
    }

    private fun handleLaunchIntent(intent: Intent?) {
        val adhanPrayer = intent?.getStringExtra(NotificationHelper.EXTRA_TRIGGER_ADHAN)
        if (!adhanPrayer.isNullOrBlank()) {
            viewModel.openDoor()
            viewModel.selectTab(AppTab.PRAYER_REMINDERS)
            viewModel.testHadithThenAdhan(adhanPrayer)
            return
        }
        val openTabRoute = intent?.getStringExtra(NotificationHelper.EXTRA_OPEN_TAB)
        if (!openTabRoute.isNullOrBlank()) {
            val targetTab = AppTab.entries.firstOrNull { it.route == openTabRoute }
            if (targetTab != null) {
                viewModel.openDoor()
                viewModel.selectTab(targetTab)
                return
            }
        }
        if (intent?.action == Intent.ACTION_VIEW) {
            AppDeepLinkRouter.parseUri(intent.data)?.let { target ->
                viewModel.handleDeepLinkTarget(target)
            }
        }
    }
}

@Composable
private fun SadaQuranRootApp(viewModel: MainViewModel) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val drawerScope = rememberCoroutineScope()
    val showDoorIntro by viewModel.showDoorIntro.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val showLuhaidanFawzanSection by viewModel.showLuhaidanFawzanSection.collectAsStateWithLifecycle()
    val showDedicationSheet by viewModel.showDedicationSheet.collectAsStateWithLifecycle()
    val focusShareSection by viewModel.focusShareSection.collectAsStateWithLifecycle()
    val customShareUrl by viewModel.customShareUrl.collectAsStateWithLifecycle()
    val inAppBanner by viewModel.inAppReminderBanner.collectAsStateWithLifecycle()
    var showLanguagePicker by remember { mutableStateOf(false) }
    var showVolumeBoostDialog by remember { mutableStateOf(false) }
    var showAppDocumentationSheet by remember { mutableStateOf(false) }

    // Language & Echo/Quran state
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val surahTranslations by viewModel.surahTranslations.collectAsStateWithLifecycle()
    val isLoadingTranslation by viewModel.isLoadingTranslation.collectAsStateWithLifecycle()
    val showQuranTranslation by viewModel.showQuranTranslation.collectAsStateWithLifecycle()
    val echoSettings by viewModel.echoSettings.collectAsStateWithLifecycle()
    val voiceProcessorState by viewModel.voiceProcessorState.collectAsStateWithLifecycle()
    val selectedSurah by viewModel.selectedSurah.collectAsStateWithLifecycle()
    val surahAyahs by viewModel.surahAyahs.collectAsStateWithLifecycle()
    val surahTafsirs by viewModel.surahTafsirs.collectAsStateWithLifecycle()
    val isLoadingTafsir by viewModel.isLoadingTafsir.collectAsStateWithLifecycle()
    val tafsirError by viewModel.tafsirError.collectAsStateWithLifecycle()
    val isLoadingSurah by viewModel.isLoadingSurah.collectAsStateWithLifecycle()
    val surahLoadError by viewModel.surahLoadError.collectAsStateWithLifecycle()
    val quranFontSize by viewModel.quranFontSize.collectAsStateWithLifecycle()
    val quranReaderDarkMode by viewModel.quranReaderDarkMode.collectAsStateWithLifecycle()
    val appVolumeBoostPercent by viewModel.appVolumeBoostPercent.collectAsStateWithLifecycle()
    val offlineSurahCount by viewModel.offlineSurahCount.collectAsStateWithLifecycle()
    val isDownloadingAllQuran by viewModel.isDownloadingAllQuran.collectAsStateWithLifecycle()
    val quranOfflineStatusMessage by viewModel.quranOfflineStatusMessage.collectAsStateWithLifecycle()

    // Reciter & Offline Audio state
    val reciterPlaybackState by viewModel.reciterPlaybackState.collectAsStateWithLifecycle()
    val offlineAudioState by viewModel.offlineAudioState.collectAsStateWithLifecycle()

    // Worship (Tasbeeh & Khatmah) state
    val tasbeehState by viewModel.tasbeehState.collectAsStateWithLifecycle()
    val khatmahState by viewModel.khatmahState.collectAsStateWithLifecycle()

    // Encyclopedia & Noor Ala Al-Darb & Luhaidan/Fawzan state
    val selectedEncyclopediaSection by viewModel.selectedEncyclopediaSection.collectAsStateWithLifecycle()
    val playingScholarEntryId by viewModel.playingScholarEntryId.collectAsStateWithLifecycle()
    val scholarAudioState by viewModel.scholarAudioState.collectAsStateWithLifecycle()

    // Reminder & Worship Alarms state
    val reminderSettings by viewModel.reminderSettings.collectAsStateWithLifecycle()
    val worshipReminders by viewModel.worshipReminders.collectAsStateWithLifecycle()
    val remainingSeconds by viewModel.remainingReminderSeconds.collectAsStateWithLifecycle()
    val latestReminder by viewModel.latestReminderItem.collectAsStateWithLifecycle()
    val recentReminders by viewModel.recentReminders.collectAsStateWithLifecycle()

    // Adhan, GPS Region & Pre-Adhan Wudu state
    val activeCity by viewModel.activeCity.collectAsStateWithLifecycle()
    val isDetectingLocation by viewModel.isDetectingLocation.collectAsStateWithLifecycle()
    val locationStatusMessage by viewModel.locationStatusMessage.collectAsStateWithLifecycle()
    val preAdhanSettings by viewModel.preAdhanSettings.collectAsStateWithLifecycle()
    val preAdhanBannerMessage by viewModel.preAdhanBannerMessage.collectAsStateWithLifecycle()
    val adhanMasterEnabled by viewModel.adhanMasterEnabled.collectAsStateWithLifecycle()
    val prayerTimes by viewModel.prayerTimes.collectAsStateWithLifecycle()
    val nextPrayerCountdown by viewModel.nextPrayerCountdown.collectAsStateWithLifecycle()
    val adhanPhase by viewModel.adhanPhase.collectAsStateWithLifecycle()
    val adhanHadith by viewModel.adhanHadith.collectAsStateWithLifecycle()
    val savedPilgrimSpots by viewModel.savedPilgrimSpots.collectAsStateWithLifecycle()
    val liveDownloadCount by viewModel.liveDownloadCount.collectAsStateWithLifecycle()
    val formattedLiveDownloads = remember(liveDownloadCount) {
        NumberFormat.getNumberInstance(Locale.US).format(liveDownloadCount)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = SanctuaryCard,
                    drawerContentColor = SanctuaryIvory
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = SanctuaryEmerald,
                            border = BorderStroke(1.2.dp, SanctuaryGold.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = strings.mainMenuTitle,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SanctuaryGoldBright
                                )
                                Text(
                                    text = strings.designerSubtitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SanctuaryIvory
                                )
                                Text(
                                    text = stringResource(R.string.door_brother_dedication),
                                    fontFamily = ArefRuqaaFontFamily,
                                    fontSize = 17.sp,
                                    color = SanctuaryGoldBright
                                )

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = SanctuaryDeep.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.55f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("drawer_live_download_counter")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CloudDownload,
                                            contentDescription = null,
                                            tint = SanctuaryGoldBright,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "تم تحميل التطبيق: $formattedLiveDownloads+ ↑",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = SanctuaryGoldBright
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            drawerScope.launch { drawerState.close() }
                                            copyDirectAppDownloadLink(context, customShareUrl)
                                            viewModel.openShareSheet()
                                        },
                                        border = BorderStroke(1.dp, SanctuaryGoldBright.copy(alpha = 0.7f)),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = SanctuaryDeep.copy(alpha = 0.55f),
                                            contentColor = SanctuaryGoldBright
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("drawer_quick_qr_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.QrCode2,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text(
                                            text = "باركود التحميل",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            drawerScope.launch { drawerState.close() }
                                            viewModel.replayDoorIntro()
                                        },
                                        border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.55f)),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = SanctuaryDeep.copy(alpha = 0.35f),
                                            contentColor = SanctuaryIvory
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("top_door_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DoorFront,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text(
                                            text = "شاشة الباب",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        DrawerCategoryHeader(title = "القرآن والتلاوة والعبادة")

                        listOf(AppTab.ECHO, AppTab.RECITERS, AppTab.WORSHIP).forEach { tab ->
                            val icon = when (tab) {
                                AppTab.ECHO -> Icons.Rounded.GraphicEq
                                AppTab.RECITERS -> Icons.Rounded.RecordVoiceOver
                                AppTab.WORSHIP -> Icons.Rounded.AutoAwesome
                                else -> Icons.Rounded.GraphicEq
                            }
                            val title = when (tab) {
                                AppTab.ECHO -> strings.tabEcho
                                AppTab.RECITERS -> strings.tabReciters
                                AppTab.WORSHIP -> strings.tabWorship
                                else -> ""
                            }
                            NavigationDrawerItem(
                                selected = !showLuhaidanFawzanSection && selectedTab == tab,
                                onClick = {
                                    viewModel.selectTab(tab)
                                    drawerScope.launch { drawerState.close() }
                                },
                                icon = { Icon(imageVector = icon, contentDescription = null) },
                                label = {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = NavigationDrawerItemDefaults.colors(
                                    selectedContainerColor = SanctuaryEmerald,
                                    selectedIconColor = SanctuaryGoldBright,
                                    selectedTextColor = SanctuaryGoldBright,
                                    unselectedContainerColor = SanctuaryElevated.copy(alpha = 0.55f),
                                    unselectedIconColor = SanctuarySage,
                                    unselectedTextColor = SanctuaryIvory
                                )
                            )
                        }

                        DrawerCategoryHeader(title = "الصلاة والقبلة والمواقيت")

                        NavigationDrawerItem(
                            selected = !showLuhaidanFawzanSection && selectedTab == AppTab.PRAYER_REMINDERS,
                            onClick = {
                                viewModel.selectTab(AppTab.PRAYER_REMINDERS)
                                drawerScope.launch { drawerState.close() }
                            },
                            icon = { Icon(imageVector = Icons.Rounded.Mosque, contentDescription = null) },
                            label = {
                                Text(
                                    text = strings.tabAdhan,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = SanctuaryEmerald,
                                selectedIconColor = SanctuaryGoldBright,
                                selectedTextColor = SanctuaryGoldBright,
                                unselectedContainerColor = SanctuaryElevated.copy(alpha = 0.55f),
                                unselectedIconColor = SanctuaryGoldBright,
                                unselectedTextColor = SanctuaryIvory
                            )
                        )

                        NavigationDrawerItem(
                            selected = false,
                            onClick = {
                                viewModel.selectTab(AppTab.PRAYER_REMINDERS)
                                drawerScope.launch { drawerState.close() }
                            },
                            icon = { Icon(imageVector = Icons.Rounded.Explore, contentDescription = null) },
                            label = {
                                Text(
                                    text = "بوصلة اتجاه القبلة الدقيقة",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                unselectedContainerColor = SanctuaryElevated.copy(alpha = 0.55f),
                                unselectedIconColor = SanctuaryGoldBright,
                                unselectedTextColor = SanctuaryIvory
                            ),
                            modifier = Modifier.testTag("drawer_item_qibla_compass")
                        )

                        DrawerCategoryHeader(title = "الحرمين والموسوعة والعلماء")

                        NavigationDrawerItem(
                            selected = !showLuhaidanFawzanSection &&
                                selectedTab == AppTab.ENCYCLOPEDIA &&
                                selectedEncyclopediaSection == EncyclopediaSection.HARAMAIN_MAPS,
                            onClick = {
                                viewModel.openEncyclopediaSection(EncyclopediaSection.HARAMAIN_MAPS)
                                drawerScope.launch { drawerState.close() }
                            },
                            icon = { Icon(imageVector = Icons.Rounded.Map, contentDescription = null) },
                            label = {
                                Text(
                                    text = strings.secHaramainMaps,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = SanctuaryEmerald,
                                selectedIconColor = SanctuaryGoldBright,
                                selectedTextColor = SanctuaryGoldBright,
                                unselectedContainerColor = SanctuaryElevated.copy(alpha = 0.55f),
                                unselectedIconColor = SanctuaryGoldBright,
                                unselectedTextColor = SanctuaryIvory
                            ),
                            modifier = Modifier.testTag("drawer_item_haramain_maps")
                        )

                        NavigationDrawerItem(
                            selected = !showLuhaidanFawzanSection &&
                                selectedTab == AppTab.ENCYCLOPEDIA &&
                                selectedEncyclopediaSection == EncyclopediaSection.MY_LOCATION,
                            onClick = {
                                viewModel.openEncyclopediaSection(EncyclopediaSection.MY_LOCATION)
                                drawerScope.launch { drawerState.close() }
                            },
                            icon = { Icon(imageVector = Icons.Rounded.MyLocation, contentDescription = null) },
                            label = {
                                Text(
                                    text = "${strings.secMyLocation} وصورة المبنى",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = SanctuaryEmerald,
                                selectedIconColor = SanctuaryGoldBright,
                                selectedTextColor = SanctuaryGoldBright,
                                unselectedContainerColor = SanctuaryElevated.copy(alpha = 0.55f),
                                unselectedIconColor = SanctuaryGoldBright,
                                unselectedTextColor = SanctuaryIvory
                            ),
                            modifier = Modifier.testTag("drawer_item_my_location")
                        )

                        NavigationDrawerItem(
                            selected = !showLuhaidanFawzanSection &&
                                selectedTab == AppTab.ENCYCLOPEDIA &&
                                selectedEncyclopediaSection == EncyclopediaSection.PILGRIM_TRANSLATOR,
                            onClick = {
                                viewModel.openEncyclopediaSection(EncyclopediaSection.PILGRIM_TRANSLATOR)
                                drawerScope.launch { drawerState.close() }
                            },
                            icon = { Icon(imageVector = Icons.Rounded.Translate, contentDescription = null) },
                            label = {
                                Text(
                                    text = strings.secPilgrimTranslator,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = SanctuaryEmerald,
                                selectedIconColor = SanctuaryGoldBright,
                                selectedTextColor = SanctuaryGoldBright,
                                unselectedContainerColor = SanctuaryElevated.copy(alpha = 0.55f),
                                unselectedIconColor = SanctuaryGoldBright,
                                unselectedTextColor = SanctuaryIvory
                            ),
                            modifier = Modifier.testTag("drawer_item_pilgrim_translator")
                        )

                        NavigationDrawerItem(
                            selected = !showLuhaidanFawzanSection &&
                                selectedTab == AppTab.ENCYCLOPEDIA &&
                                selectedEncyclopediaSection == EncyclopediaSection.TELECOM_CARRIERS,
                            onClick = {
                                viewModel.openEncyclopediaSection(EncyclopediaSection.TELECOM_CARRIERS)
                                drawerScope.launch { drawerState.close() }
                            },
                            icon = { Icon(imageVector = Icons.Rounded.CellTower, contentDescription = null) },
                            label = {
                                Text(
                                    text = "${strings.secTelecomCarriers} (سوا وموبايلي وزين)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = SanctuaryEmerald,
                                selectedIconColor = SanctuaryGoldBright,
                                selectedTextColor = SanctuaryGoldBright,
                                unselectedContainerColor = SanctuaryElevated.copy(alpha = 0.55f),
                                unselectedIconColor = SanctuaryGoldBright,
                                unselectedTextColor = SanctuaryIvory
                            ),
                            modifier = Modifier.testTag("drawer_item_telecom_carriers")
                        )

                        NavigationDrawerItem(
                            selected = !showLuhaidanFawzanSection &&
                                selectedTab == AppTab.ENCYCLOPEDIA &&
                                selectedEncyclopediaSection == EncyclopediaSection.UMRAH,
                            onClick = {
                                viewModel.openEncyclopediaSection(EncyclopediaSection.UMRAH)
                                drawerScope.launch { drawerState.close() }
                            },
                            icon = { Icon(imageVector = Icons.Rounded.Explore, contentDescription = null) },
                            label = {
                                Text(
                                    text = strings.secUmrah,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = SanctuaryEmerald,
                                selectedIconColor = SanctuaryGoldBright,
                                selectedTextColor = SanctuaryGoldBright,
                                unselectedContainerColor = SanctuaryElevated.copy(alpha = 0.55f),
                                unselectedIconColor = SanctuaryGoldBright,
                                unselectedTextColor = SanctuaryIvory
                            ),
                            modifier = Modifier.testTag("drawer_item_umrah")
                        )

                        NavigationDrawerItem(
                            selected = !showLuhaidanFawzanSection &&
                                selectedTab == AppTab.ENCYCLOPEDIA &&
                                selectedEncyclopediaSection == EncyclopediaSection.HAJJ,
                            onClick = {
                                viewModel.openEncyclopediaSection(EncyclopediaSection.HAJJ)
                                drawerScope.launch { drawerState.close() }
                            },
                            icon = { Icon(imageVector = Icons.Rounded.Terrain, contentDescription = null) },
                            label = {
                                Text(
                                    text = strings.secHajj,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = SanctuaryEmerald,
                                selectedIconColor = SanctuaryGoldBright,
                                selectedTextColor = SanctuaryGoldBright,
                                unselectedContainerColor = SanctuaryElevated.copy(alpha = 0.55f),
                                unselectedIconColor = SanctuaryGoldBright,
                                unselectedTextColor = SanctuaryIvory
                            ),
                            modifier = Modifier.testTag("drawer_item_hajj")
                        )

                        NavigationDrawerItem(
                            selected = !showLuhaidanFawzanSection &&
                                selectedTab == AppTab.ENCYCLOPEDIA &&
                                selectedEncyclopediaSection == EncyclopediaSection.QURAN_ETHICS_CREATION,
                            onClick = {
                                viewModel.openEncyclopediaSection(EncyclopediaSection.QURAN_ETHICS_CREATION)
                                drawerScope.launch { drawerState.close() }
                            },
                            icon = { Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null) },
                            label = {
                                Text(
                                    text = strings.secQuranEthicsCreation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = SanctuaryEmerald,
                                selectedIconColor = SanctuaryGoldBright,
                                selectedTextColor = SanctuaryGoldBright,
                                unselectedContainerColor = SanctuaryElevated.copy(alpha = 0.55f),
                                unselectedIconColor = SanctuaryGoldBright,
                                unselectedTextColor = SanctuaryIvory
                            ),
                            modifier = Modifier.testTag("drawer_item_quran_ethics")
                        )

                        NavigationDrawerItem(
                            selected = !showLuhaidanFawzanSection &&
                                selectedTab == AppTab.ENCYCLOPEDIA &&
                                selectedEncyclopediaSection == EncyclopediaSection.ADHKAR_SABAH_MASAA,
                            onClick = {
                                viewModel.openEncyclopediaSection(EncyclopediaSection.ADHKAR_SABAH_MASAA)
                                drawerScope.launch { drawerState.close() }
                            },
                            icon = { Icon(imageVector = Icons.Rounded.WbTwilight, contentDescription = null) },
                            label = {
                                Text(
                                    text = strings.secAdhkarSabahMasaa,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = SanctuaryEmerald,
                                selectedIconColor = SanctuaryGoldBright,
                                selectedTextColor = SanctuaryGoldBright,
                                unselectedContainerColor = SanctuaryElevated.copy(alpha = 0.55f),
                                unselectedIconColor = SanctuaryGoldBright,
                                unselectedTextColor = SanctuaryIvory
                            ),
                            modifier = Modifier.testTag("drawer_item_adhkar_sabah_masaa")
                        )

                        NavigationDrawerItem(
                            selected = !showLuhaidanFawzanSection &&
                                selectedTab == AppTab.ENCYCLOPEDIA &&
                                selectedEncyclopediaSection == EncyclopediaSection.PROPHETS,
                            onClick = {
                                viewModel.openEncyclopediaSection(EncyclopediaSection.PROPHETS)
                                drawerScope.launch { drawerState.close() }
                            },
                            icon = { Icon(imageVector = Icons.Rounded.HistoryEdu, contentDescription = null) },
                            label = {
                                Text(
                                    text = strings.secProphets,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = SanctuaryEmerald,
                                selectedIconColor = SanctuaryGoldBright,
                                selectedTextColor = SanctuaryGoldBright,
                                unselectedContainerColor = SanctuaryElevated.copy(alpha = 0.55f),
                                unselectedIconColor = SanctuaryGoldBright,
                                unselectedTextColor = SanctuaryIvory
                            ),
                            modifier = Modifier.testTag("drawer_item_prophet_stories")
                        )

                        NavigationDrawerItem(
                            selected = !showLuhaidanFawzanSection &&
                                selectedTab == AppTab.ENCYCLOPEDIA &&
                                selectedEncyclopediaSection == EncyclopediaSection.ANGELS_AND_NATIONS,
                            onClick = {
                                viewModel.openEncyclopediaSection(EncyclopediaSection.ANGELS_AND_NATIONS)
                                drawerScope.launch { drawerState.close() }
                            },
                            icon = { Icon(imageVector = Icons.Rounded.Shield, contentDescription = null) },
                            label = {
                                Text(
                                    text = strings.secAngelsAndNations,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = SanctuaryEmerald,
                                selectedIconColor = SanctuaryGoldBright,
                                selectedTextColor = SanctuaryGoldBright,
                                unselectedContainerColor = SanctuaryElevated.copy(alpha = 0.55f),
                                unselectedIconColor = SanctuaryGoldBright,
                                unselectedTextColor = SanctuaryIvory
                            ),
                            modifier = Modifier.testTag("drawer_item_angels_nations")
                        )

                        NavigationDrawerItem(
                            selected = !showLuhaidanFawzanSection && selectedTab == AppTab.ENCYCLOPEDIA,
                            onClick = {
                                viewModel.selectTab(AppTab.ENCYCLOPEDIA)
                                drawerScope.launch { drawerState.close() }
                            },
                            icon = { Icon(imageVector = Icons.Rounded.AutoStories, contentDescription = null) },
                            label = {
                                Text(
                                    text = strings.tabEncyclopedia,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = SanctuaryEmerald,
                                selectedIconColor = SanctuaryGoldBright,
                                selectedTextColor = SanctuaryGoldBright,
                                unselectedContainerColor = SanctuaryElevated.copy(alpha = 0.55f),
                                unselectedIconColor = SanctuarySage,
                                unselectedTextColor = SanctuaryIvory
                            )
                        )

                        NavigationDrawerItem(
                            selected = showLuhaidanFawzanSection,
                            onClick = {
                                viewModel.openLuhaidanFawzanSection()
                                drawerScope.launch { drawerState.close() }
                            },
                            icon = { Icon(imageVector = Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null) },
                            label = {
                                Text(
                                    text = strings.luhaidanFawzanTitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = SanctuaryGold,
                                selectedIconColor = SanctuaryDeep,
                                selectedTextColor = SanctuaryDeep,
                                unselectedContainerColor = SanctuaryElevated,
                                unselectedIconColor = SanctuaryGoldBright,
                                unselectedTextColor = SanctuaryGoldBright
                            ),
                            modifier = Modifier.testTag("drawer_item_luhaidan_fawzan")
                        )

                        DrawerCategoryHeader(title = "اللغة والباركود والمشاركة")

                        NavigationDrawerItem(
                            selected = false,
                            onClick = {
                                drawerScope.launch { drawerState.close() }
                                showLanguagePicker = true
                            },
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Language,
                                    contentDescription = strings.chooseLanguage
                                )
                            },
                            label = {
                                Column {
                                    Text(
                                        text = strings.chooseLanguage,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${appLanguage.nativeName} • ${appLanguage.arabicName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SanctuaryGoldBright
                                    )
                                }
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                unselectedContainerColor = SanctuaryEmerald.copy(alpha = 0.45f),
                                unselectedIconColor = SanctuaryGoldBright,
                                unselectedTextColor = SanctuaryIvory
                            ),
                            modifier = Modifier.testTag("drawer_language_item")
                        )

                        NavigationDrawerItem(
                            selected = appVolumeBoostPercent > 100,
                            onClick = {
                                drawerScope.launch { drawerState.close() }
                                showVolumeBoostDialog = true
                            },
                            icon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "رفع وتقوية صوت التطبيق"
                                )
                            },
                            label = {
                                Text(
                                    text = "رفع وتقوية صوت التطبيق (${appVolumeBoostPercent}٪)",
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = SanctuaryEmerald,
                                selectedIconColor = SanctuaryGoldBright,
                                selectedTextColor = SanctuaryGoldBright,
                                unselectedContainerColor = SanctuaryElevated.copy(alpha = 0.55f),
                                unselectedIconColor = SanctuaryGoldBright,
                                unselectedTextColor = SanctuaryIvory
                            ),
                            modifier = Modifier.testTag("drawer_volume_boost_item")
                        )

                        NavigationDrawerItem(
                            selected = false,
                            onClick = {
                                drawerScope.launch { drawerState.close() }
                                copyDirectAppDownloadLink(context, customShareUrl)
                                viewModel.openShareSheet()
                            },
                            icon = { Icon(imageVector = Icons.Rounded.QrCode2, contentDescription = null) },
                            label = {
                                Text(
                                    text = "باركود التحميل ومشاركة التطبيق",
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                unselectedContainerColor = SanctuaryElevated.copy(alpha = 0.55f),
                                unselectedIconColor = SanctuaryGoldBright,
                                unselectedTextColor = SanctuaryIvory
                            ),
                            modifier = Modifier.testTag("drawer_share_qr_item")
                        )

                        NavigationDrawerItem(
                            selected = false,
                            onClick = {
                                drawerScope.launch { drawerState.close() }
                                showAppDocumentationSheet = true
                            },
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = "توثيق التطبيق وشهادة المصداقية"
                                )
                            },
                            label = {
                                Text(
                                    text = "توثيق التطبيق وشهادة المصداقية ✓",
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                unselectedContainerColor = SanctuaryEmerald.copy(alpha = 0.55f),
                                unselectedIconColor = SanctuaryGoldBright,
                                unselectedTextColor = SanctuaryGoldBright
                            ),
                            modifier = Modifier.testTag("drawer_item_app_documentation")
                        )

                        NavigationDrawerItem(
                            selected = false,
                            onClick = {
                                drawerScope.launch { drawerState.close() }
                                viewModel.setShowDedicationSheet(true)
                            },
                            icon = { Icon(imageVector = Icons.Rounded.Info, contentDescription = null) },
                            label = { Text(strings.dedicationInfo) },
                            colors = NavigationDrawerItemDefaults.colors(
                                unselectedContainerColor = SanctuaryElevated.copy(alpha = 0.55f),
                                unselectedIconColor = SanctuaryGoldBright,
                                unselectedTextColor = SanctuaryIvory
                            )
                        )
                    }
                }
            }
        ) {
            Scaffold(
                containerColor = SanctuaryDeep,
                topBar = {
                    Surface(
                        color = SanctuaryCard,
                        tonalElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .statusBarsPadding()
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = { drawerScope.launch { drawerState.open() } },
                                modifier = Modifier.testTag("main_menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Menu,
                                    contentDescription = "القائمة الرئيسية",
                                    tint = SanctuaryGoldBright
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.appTitle,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SanctuaryGoldBright,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = strings.designerSubtitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SanctuarySage,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showLanguagePicker = true },
                                border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.65f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = SanctuaryEmerald.copy(alpha = 0.65f),
                                    contentColor = SanctuaryGoldBright
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("top_language_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Language,
                                    contentDescription = strings.chooseLanguage,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.size(4.dp))
                                Text(
                                    text = appLanguage.code.uppercase(),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }

                            IconButton(
                                onClick = {
                                    copyDirectAppDownloadLink(context, customShareUrl)
                                    viewModel.openShareSheet()
                                },
                                modifier = Modifier.testTag("top_share_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.QrCode2,
                                    contentDescription = "باركود التحميل ومشاركة التطبيق",
                                    tint = SanctuaryGoldBright
                                )
                            }

                            IconButton(
                                onClick = { viewModel.setShowDedicationSheet(true) },
                                modifier = Modifier.testTag("top_info_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = strings.dedicationInfo,
                                    tint = SanctuaryGoldBright
                                )
                            }
                        }
                    }
                }
            },
            bottomBar = {
                NavigationBar(
                    containerColor = SanctuaryCard,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    AppTab.entries.forEach { tab ->
                        val icon = when (tab) {
                            AppTab.ECHO -> Icons.Rounded.GraphicEq
                            AppTab.RECITERS -> Icons.Rounded.RecordVoiceOver
                            AppTab.WORSHIP -> Icons.Rounded.AutoAwesome
                            AppTab.ENCYCLOPEDIA -> Icons.Rounded.AutoStories
                            AppTab.PRAYER_REMINDERS -> Icons.Rounded.Mosque
                        }
                        val tabLabel = when (tab) {
                            AppTab.ECHO -> strings.tabEcho
                            AppTab.RECITERS -> strings.tabReciters
                            AppTab.WORSHIP -> strings.tabWorship
                            AppTab.ENCYCLOPEDIA -> strings.tabEncyclopedia
                            AppTab.PRAYER_REMINDERS -> strings.tabAdhan
                        }
                        NavigationBarItem(
                            selected = !showLuhaidanFawzanSection && selectedTab == tab,
                            onClick = { viewModel.selectTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tabLabel
                                )
                            },
                            label = {
                                Text(
                                    text = tabLabel,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SanctuaryDeep,
                                selectedTextColor = SanctuaryGoldBright,
                                indicatorColor = SanctuaryGold,
                                unselectedIconColor = SanctuarySage,
                                unselectedTextColor = SanctuarySage
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.route}")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(max = 780.dp)
                        .fillMaxSize()
                ) {
                    if (showLuhaidanFawzanSection) {
                        BackHandler { viewModel.closeLuhaidanFawzanSection() }
                        LuhaidanFawzanScreen(
                            scholarAudioState = scholarAudioState,
                            onToggleAudio = { viewModel.toggleLuhaidanFawzanAudio(it) },
                            onStopAudio = { viewModel.stopScholarAudio() },
                            onBack = { viewModel.closeLuhaidanFawzanSection() }
                        )
                    } else {
                    when (selectedTab) {
                    AppTab.ECHO -> {
                        EchoStudioScreen(
                            appLanguage = appLanguage,
                            echoSettings = echoSettings,
                            processorState = voiceProcessorState,
                            selectedSurah = selectedSurah,
                            surahAyahs = surahAyahs,
                            surahTranslations = surahTranslations,
                            isLoadingTranslation = isLoadingTranslation,
                            showTranslation = showQuranTranslation,
                            surahTafsirs = surahTafsirs,
                            isLoadingTafsir = isLoadingTafsir,
                            tafsirError = tafsirError,
                            isLoadingSurah = isLoadingSurah,
                            surahLoadError = surahLoadError,
                            quranFontSize = quranFontSize,
                            isReaderDarkMode = quranReaderDarkMode,
                            liveDownloadCount = liveDownloadCount,
                            volumeBoostPercent = appVolumeBoostPercent,
                            offlineSurahCount = offlineSurahCount,
                            isDownloadingAllQuran = isDownloadingAllQuran,
                            quranOfflineStatusMessage = quranOfflineStatusMessage,
                            isSurahOfflineReady = { num -> viewModel.isSurahTextOfflineReady(num) },
                            onDownloadAllQuranOffline = { viewModel.downloadAllQuranOffline() },
                            onToggleReaderDarkMode = { viewModel.toggleQuranReaderDarkMode() },
                            onChangeVolumeBoost = { viewModel.setAppVolumeBoostPercent(it) },
                            onToggleEcho = { viewModel.toggleEchoEngine() },
                            onToggleRecording = { viewModel.toggleEchoRecording() },
                            onTogglePlaySavedRecording = { viewModel.togglePlaySavedRecording() },
                            onSelectPreset = { viewModel.selectEchoPreset(it) },
                            onUpdateSettings = { viewModel.updateEchoSettings(it) },
                            onSelectSurah = { viewModel.loadSurah(it) },
                            onOpenTafsir = { viewModel.loadTafsirForSelectedSurah() },
                            onToggleTranslation = { viewModel.toggleShowQuranTranslation() },
                            onOpenLanguagePicker = { showLanguagePicker = true },
                            onChangeFontSize = { viewModel.changeFontSize(it) },
                            onShareApp = {
                                copyDirectAppDownloadLink(context, customShareUrl)
                                viewModel.openShareSheet()
                            }
                        )
                    }
                    AppTab.RECITERS -> {
                        BackHandler { viewModel.selectTab(AppTab.ECHO) }
                        RecitersScreen(
                            playbackState = reciterPlaybackState,
                            offlineAudioState = offlineAudioState,
                            volumeBoostPercent = appVolumeBoostPercent,
                            onChangeVolumeBoost = { viewModel.setAppVolumeBoostPercent(it) },
                            onSelectReciter = { viewModel.selectReciter(it) },
                            onPlaySurah = { viewModel.playSurahWithSelectedReciter(it) },
                            onDownloadSurah = { reciter, surah -> viewModel.downloadSurahAudioOffline(reciter, surah) },
                            onDownloadShortSurahs = { reciter -> viewModel.downloadShortSurahsAudioOffline(reciter) },
                            onDeleteSurahDownload = { reciterId, surahNum -> viewModel.deleteSurahAudioOffline(reciterId, surahNum) },
                            onTogglePlayPause = { viewModel.reciterPlayer.togglePlayPause() },
                            onNextSurah = { viewModel.reciterPlayer.playNextSurah() },
                            onPrevSurah = { viewModel.reciterPlayer.playPreviousSurah() },
                            onSeekTo = { viewModel.reciterPlayer.seekTo(it) }
                        )
                    }
                    AppTab.WORSHIP -> {
                        BackHandler { viewModel.selectTab(AppTab.ECHO) }
                        WorshipScreen(
                            tasbeehState = tasbeehState,
                            khatmahState = khatmahState,
                            onTapTasbeeh = { viewModel.tapTasbeeh() },
                            onResetTasbeeh = { viewModel.resetTasbeeh() },
                            onSelectPhrase = { viewModel.selectTasbeehPhrase(it) },
                            onSetTasbeehTarget = { viewModel.setTasbeehTarget(it) },
                            onAddKhatmahPages = { viewModel.addKhatmahPages(it) },
                            onSetDailyGoal = { viewModel.setKhatmahDailyGoal(it) },
                            onResetKhatmah = { viewModel.resetKhatmahProgress() }
                        )
                    }
                    AppTab.ENCYCLOPEDIA -> {
                        BackHandler { viewModel.selectTab(AppTab.ECHO) }
                        EncyclopediaHubScreen(
                            selectedSection = selectedEncyclopediaSection,
                            playingScholarEntryId = playingScholarEntryId,
                            savedPilgrimSpots = savedPilgrimSpots,
                            onSelectSection = { viewModel.selectEncyclopediaSection(it) },
                            onToggleScholarAudio = { viewModel.toggleScholarAudio(it) },
                            onSavePilgrimSpot = { name, cat, notes, lat, lon, photo ->
                                viewModel.savePilgrimSpot(name, cat, notes, lat, lon, photo)
                            },
                            onDeletePilgrimSpot = { spotId -> viewModel.deletePilgrimSpot(spotId) }
                        )
                    }
                    AppTab.PRAYER_REMINDERS -> {
                        BackHandler { viewModel.selectTab(AppTab.ECHO) }
                        PrayerAndTimersHubScreen(
                            activeCity = activeCity,
                            isDetectingLocation = isDetectingLocation,
                            locationStatusMessage = locationStatusMessage,
                            adhanMasterEnabled = adhanMasterEnabled,
                            prayerTimes = prayerTimes,
                            nextPrayerCountdown = nextPrayerCountdown,
                            adhanPhase = adhanPhase,
                            currentHadith = adhanHadith,
                            preAdhanSettings = preAdhanSettings,
                            worshipReminders = worshipReminders,
                            reminderSettings = reminderSettings,
                            remainingSeconds = remainingSeconds,
                            latestReminder = latestReminder,
                            recentReminders = recentReminders,
                            onSelectCity = { viewModel.selectCity(it) },
                            onDetectGpsLocation = { viewModel.detectCurrentRegionViaGps() },
                            onSetAdhanMasterEnabled = { viewModel.setAdhanMasterEnabled(it) },
                            onTogglePrayerAlarm = { viewModel.togglePrayerAlarm(it) },
                            onTestHadithThenAdhan = { viewModel.testHadithThenAdhan() },
                            onStopAdhan = { viewModel.stopAdhan() },
                            onSetPreAdhanEnabled = { viewModel.setPreAdhanEnabled(it) },
                            onSetPreAdhanMinutes = { viewModel.setPreAdhanMinutes(it) },
                            onTestPreAdhanWuduAlert = { viewModel.testPreAdhanWuduAlert() },
                            onSetDuhaEnabled = { viewModel.setDuhaEnabled(it) },
                            onSetDuhaTime = { h, m -> viewModel.setDuhaTime(h, m) },
                            onSetQiyamEnabled = { viewModel.setQiyamEnabled(it) },
                            onSetQiyamTime = { h, m -> viewModel.setQiyamTime(h, m) },
                            onTestWorshipNotification = { isDuha -> viewModel.testWorshipNotification(isDuha) },
                            onSetReminderEnabled = { viewModel.setReminderEnabled(it) },
                            onSetReminderInterval = { viewModel.setReminderInterval(it) },
                            onSetReminderContentType = { viewModel.setReminderContentType(it) },
                            onSendTestReminderNow = { viewModel.sendTestReminderNow() }
                        )
                    }
                    }
                }
                }

                // In-app Pre-Adhan Wudu Banner (2-3 minutes before Adhan)
                AnimatedVisibility(
                    visible = preAdhanBannerMessage != null,
                    enter = slideInVertically { -it } + fadeIn(),
                    exit = slideOutVertically { -it } + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(12.dp)
                ) {
                    preAdhanBannerMessage?.let { msg ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = SanctuaryEmerald,
                            border = BorderStroke(1.5.dp, SanctuaryGoldBright),
                            shadowElevation = 12.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "تنبيه الاستعداد للصلاة — هل أنت على وضوء؟",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SanctuaryGoldBright,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text(
                                        text = msg,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 19.sp,
                                        color = SanctuaryIvory
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.dismissPreAdhanBanner() }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "إغلاق تنبيه الوضوء",
                                        tint = SanctuaryGoldBright
                                    )
                                }
                            }
                        }
                    }
                }

                // In-app Ayah/Hadith/Benefit Reminder Toast Banner when timer triggers while foregrounded
                AnimatedVisibility(
                    visible = inAppBanner != null,
                    enter = slideInVertically { -it } + fadeIn(),
                    exit = slideOutVertically { -it } + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(12.dp)
                ) {
                    inAppBanner?.let { item ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = SanctuaryEmerald,
                            border = BorderStroke(1.5.dp, SanctuaryGold),
                            shadowElevation = 10.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${item.title} • ${item.source}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SanctuaryGoldBright,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text(
                                        text = item.body,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 18.sp,
                                        color = SanctuaryIvory
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.dismissInAppReminderBanner() }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "إغلاق التنبيه",
                                        tint = SanctuaryGoldBright
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        }

        if (showLanguagePicker) {
            LanguagePickerSheet(
                currentLanguage = appLanguage,
                onSelectLanguage = { viewModel.setAppLanguage(it) },
                onDismiss = { showLanguagePicker = false }
            )
        }

        if (showVolumeBoostDialog) {
            Dialog(onDismissRequest = { showVolumeBoostDialog = false }) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = SanctuaryCard,
                    border = BorderStroke(1.2.dp, SanctuaryGold.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "رفع وتقوية صوت التطبيق",
                                fontFamily = AmiriFontFamily,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = SanctuaryGoldBright
                            )
                            IconButton(onClick = { showVolumeBoostDialog = false }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "إغلاق نافذة الصوت",
                                    tint = SanctuaryGoldBright
                                )
                            }
                        }
                        VolumeBoostControlCard(
                            volumeBoostPercent = appVolumeBoostPercent,
                            onChangeVolumeBoost = { viewModel.setAppVolumeBoostPercent(it) }
                        )
                    }
                }
            }
        }

        if (showDedicationSheet) {
            DedicationAndShareSheet(
                shareUrl = customShareUrl,
                focusShareSection = focusShareSection,
                liveDownloadCount = liveDownloadCount,
                onSaveShareUrl = { realUrl ->
                    viewModel.saveShareUrl(realUrl)
                },
                onOpenDocumentation = {
                    viewModel.setShowDedicationSheet(false)
                    showAppDocumentationSheet = true
                },
                onDismiss = { viewModel.setShowDedicationSheet(false) }
            )
        }

        if (showAppDocumentationSheet) {
            AppDocumentationSheet(
                onDismiss = { showAppDocumentationSheet = false }
            )
        }

        // Animated Opening Door Intro
        AnimatedVisibility(
            visible = showDoorIntro,
            exit = fadeOut()
        ) {
            DoorIntroOverlay(
                onOpened = { viewModel.openDoor() },
                liveDownloadCount = liveDownloadCount,
                onShareApp = {
                    copyDirectAppDownloadLink(context, customShareUrl)
                    viewModel.openShareSheet()
                }
            )
        }
    }
}

@Composable
private fun DrawerCategoryHeader(title: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 4.dp, start = 8.dp, end = 8.dp)
    ) {
        HorizontalDivider(color = SanctuaryBorder)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = SanctuaryGoldBright
        )
    }
}
