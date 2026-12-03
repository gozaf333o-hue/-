package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.APP_DOWNLOAD_URL
import com.example.audio.AdhanManager
import com.example.audio.AppAudioRuntime
import com.example.audio.ReciterPlaybackState
import com.example.audio.ScholarAudioPlayer
import com.example.audio.ScholarAudioState
import com.example.audio.VoiceProcessorState
import com.example.audio.VoiceReverbApi
import com.example.data.OfflineAudioState
import com.example.data.QuranCatalog
import com.example.model.AdhanPlaybackPhase
import com.example.model.AppLanguage
import com.example.model.AppTab
import com.example.model.AyahTafsir
import com.example.model.AyahText
import com.example.model.AyahTranslation
import com.example.model.CityCoordinate
import com.example.model.EchoPreset
import com.example.model.EchoSettings
import com.example.model.EncyclopediaSection
import com.example.model.KhatmahState
import com.example.model.LuhaidanFawzanEntry
import com.example.model.PrayerTimeEntry
import com.example.model.PreAdhanSettings
import com.example.model.Reciter
import com.example.model.ReminderContentType
import com.example.model.ReminderItem
import com.example.model.ReminderSettings
import com.example.model.SavedPilgrimSpot
import com.example.model.ScholarEntry
import com.example.model.SurahMetadata
import com.example.model.TasbeehState
import com.example.model.WorshipRemindersSettings
import com.example.notifications.NotificationHelper
import com.example.util.AppDeepLinkRouter
import com.example.util.DeepLinkTarget
import com.example.util.LocationRegionHelper
import com.example.util.PrayerTimeCalculator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext

    init {
        AppAudioRuntime.init(appContext)
    }

    private val prefsRepo = AppAudioRuntime.prefsRepo
    private val quranTextRepo = AppAudioRuntime.quranTextRepo
    private val offlineAudioStore = AppAudioRuntime.offlineAudioStore

    val echoEngine = AppAudioRuntime.echoEngine
    val voiceReverbApi: VoiceReverbApi = echoEngine
    val reciterPlayer = AppAudioRuntime.reciterPlayer
    val adhanManager = AdhanManager(appContext, viewModelScope)
    val scholarAudioPlayer = ScholarAudioPlayer(appContext)

    val playingScholarEntryId: StateFlow<String?> = scholarAudioPlayer.playingEntryId
    val scholarAudioState: StateFlow<ScholarAudioState> = scholarAudioPlayer.audioState

    private val _showDoorIntro = MutableStateFlow(true)
    val showDoorIntro: StateFlow<Boolean> = _showDoorIntro.asStateFlow()

    private val _selectedTab = MutableStateFlow(AppTab.ECHO)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _showLuhaidanFawzanSection = MutableStateFlow(false)
    val showLuhaidanFawzanSection: StateFlow<Boolean> = _showLuhaidanFawzanSection.asStateFlow()

    private val _selectedEncyclopediaSection = MutableStateFlow(EncyclopediaSection.NOOR_DARB)
    val selectedEncyclopediaSection: StateFlow<EncyclopediaSection> = _selectedEncyclopediaSection.asStateFlow()

    private val _showDedicationSheet = MutableStateFlow(false)
    val showDedicationSheet: StateFlow<Boolean> = _showDedicationSheet.asStateFlow()

    private val _focusShareSection = MutableStateFlow(false)
    val focusShareSection: StateFlow<Boolean> = _focusShareSection.asStateFlow()

    val customShareUrl: StateFlow<String> = prefsRepo.customShareUrlFlow
        .map { AppDeepLinkRouter.resolveRealShareUrl(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, APP_DOWNLOAD_URL)

    val offlineSurahCount: StateFlow<Int> = quranTextRepo.offlineSurahCount
    val offlineAudioState: StateFlow<OfflineAudioState> = offlineAudioStore.state

    private val _isDownloadingAllQuran = MutableStateFlow(false)
    val isDownloadingAllQuran: StateFlow<Boolean> = _isDownloadingAllQuran.asStateFlow()

    private val _quranOfflineStatusMessage = MutableStateFlow<String?>(null)
    val quranOfflineStatusMessage: StateFlow<String?> = _quranOfflineStatusMessage.asStateFlow()

    // Echo & Quran Reader state
    val echoSettings: StateFlow<EchoSettings> = prefsRepo.echoSettingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, EchoSettings())

    val voiceProcessorState: StateFlow<VoiceProcessorState> = voiceReverbApi.processorState

    private val recordedEchoFile: File
        get() = AppAudioRuntime.recordedEchoFile

    private val _selectedSurah = MutableStateFlow(QuranCatalog.surahs.first())
    val selectedSurah: StateFlow<SurahMetadata> = _selectedSurah.asStateFlow()

    private val _surahAyahs = MutableStateFlow<List<AyahText>>(
        QuranCatalog.preloadedSurahTexts[1].orEmpty()
    )
    val surahAyahs: StateFlow<List<AyahText>> = _surahAyahs.asStateFlow()

    private val _surahTafsirs = MutableStateFlow<List<AyahTafsir>>(emptyList())
    val surahTafsirs: StateFlow<List<AyahTafsir>> = _surahTafsirs.asStateFlow()

    private val _isLoadingTafsir = MutableStateFlow(false)
    val isLoadingTafsir: StateFlow<Boolean> = _isLoadingTafsir.asStateFlow()

    private val _tafsirError = MutableStateFlow<String?>(null)
    val tafsirError: StateFlow<String?> = _tafsirError.asStateFlow()

    private val _isLoadingSurah = MutableStateFlow(false)
    val isLoadingSurah: StateFlow<Boolean> = _isLoadingSurah.asStateFlow()

    private val _surahLoadError = MutableStateFlow<String?>(null)
    val surahLoadError: StateFlow<String?> = _surahLoadError.asStateFlow()

    val quranFontSize: StateFlow<Float> = prefsRepo.quranFontSizeFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, 24f)

    val quranReaderDarkMode: StateFlow<Boolean> = prefsRepo.quranReaderDarkModeFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val appVolumeBoostPercent: StateFlow<Int> = prefsRepo.appVolumeBoostPercentFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, 100)

    // Multi-language & Quran Translation state
    val appLanguage: StateFlow<AppLanguage> = prefsRepo.appLanguageFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppLanguage.AR)

    private val _surahTranslations = MutableStateFlow<List<AyahTranslation>>(emptyList())
    val surahTranslations: StateFlow<List<AyahTranslation>> = _surahTranslations.asStateFlow()

    private val _isLoadingTranslation = MutableStateFlow(false)
    val isLoadingTranslation: StateFlow<Boolean> = _isLoadingTranslation.asStateFlow()

    private val _showQuranTranslation = MutableStateFlow(true)
    val showQuranTranslation: StateFlow<Boolean> = _showQuranTranslation.asStateFlow()

    // Reciters
    val reciterPlaybackState: StateFlow<ReciterPlaybackState> = reciterPlayer.state

    // Tasbeeh & Khatmah
    val tasbeehState: StateFlow<TasbeehState> = prefsRepo.tasbeehStateFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, TasbeehState())

    val khatmahState: StateFlow<KhatmahState> = prefsRepo.khatmahStateFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, KhatmahState())

    // Periodic Reminders
    val reminderSettings: StateFlow<ReminderSettings> = prefsRepo.reminderSettingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, ReminderSettings())

    val worshipReminders: StateFlow<WorshipRemindersSettings> = prefsRepo.worshipRemindersFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, WorshipRemindersSettings())

    private val _remainingReminderSeconds = MutableStateFlow(0)
    val remainingReminderSeconds: StateFlow<Int> = _remainingReminderSeconds.asStateFlow()

    private val _latestReminderItem = MutableStateFlow(QuranCatalog.hadithsForNotifications.first())
    val latestReminderItem: StateFlow<ReminderItem> = _latestReminderItem.asStateFlow()

    private val _recentReminders = MutableStateFlow<List<ReminderItem>>(emptyList())
    val recentReminders: StateFlow<List<ReminderItem>> = _recentReminders.asStateFlow()

    private val _inAppReminderBanner = MutableStateFlow<ReminderItem?>(null)
    val inAppReminderBanner: StateFlow<ReminderItem?> = _inAppReminderBanner.asStateFlow()

    // Adhan, GPS Region & Pre-Adhan Wudu Alerts
    val activeCity: StateFlow<CityCoordinate> = prefsRepo.activeCityCoordinateFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, QuranCatalog.cities.first())

    val preAdhanSettings: StateFlow<PreAdhanSettings> = prefsRepo.preAdhanSettingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, PreAdhanSettings())

    private val _isDetectingLocation = MutableStateFlow(false)
    val isDetectingLocation: StateFlow<Boolean> = _isDetectingLocation.asStateFlow()

    private val _locationStatusMessage = MutableStateFlow<String?>(null)
    val locationStatusMessage: StateFlow<String?> = _locationStatusMessage.asStateFlow()

    private val _preAdhanBannerMessage = MutableStateFlow<String?>(null)
    val preAdhanBannerMessage: StateFlow<String?> = _preAdhanBannerMessage.asStateFlow()

    val adhanMasterEnabled: StateFlow<Boolean> = prefsRepo.adhanMasterEnabledFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val enabledPrayers: StateFlow<Set<String>> = prefsRepo.enabledPrayersFlow
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            setOf("fajr", "dhuhr", "asr", "maghrib", "isha")
        )

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())

    val prayerTimes: StateFlow<List<PrayerTimeEntry>> = combine(
        activeCity,
        enabledPrayers,
        _nowMillis
    ) { city, enabledSet, now ->
        PrayerTimeCalculator.calculatePrayersForToday(city, enabledSet, now)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val nextPrayerCountdown: StateFlow<String> = combine(prayerTimes, _nowMillis) { list, now ->
        val next = list.firstOrNull { it.isNext }
        if (next != null) PrayerTimeCalculator.formatCountdown(next.epochMillis, now) else "--:--:--"
    }.stateIn(viewModelScope, SharingStarted.Eagerly, "--:--:--")

    val adhanPhase: StateFlow<AdhanPlaybackPhase> = adhanManager.phase
    val adhanHadith: StateFlow<String> = adhanManager.currentHadith

    // Saved Hotel / Pilgrim Spots
    val savedPilgrimSpots: StateFlow<List<SavedPilgrimSpot>> = prefsRepo.savedPilgrimSpotsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Continuously incrementing download counter that never stops
    private val _liveDownloadCount = MutableStateFlow(estimateBaseDownloadCount())
    val liveDownloadCount: StateFlow<Int> = _liveDownloadCount.asStateFlow()

    private var foregroundReminderTickerJob: Job? = null
    private var lastPreAdhanAlertedEpoch: Long = -1L

    init {
        NotificationHelper.createChannels(appContext)
        viewModelScope.launch {
            val savedSurah = prefsRepo.lastSurahFlow.first()
            val savedLang = prefsRepo.appLanguageFlow.first()
            loadSurah(savedSurah)
            if (savedLang != AppLanguage.AR) {
                loadTranslationForSurah(savedSurah, savedLang)
            }
            // Automatically pre-cache all 114 surahs for offline reading when internet is available
            if (quranTextRepo.offlineSurahCount.value < 114) {
                quranTextRepo.downloadAllSurahsOffline()
            }
        }
        startClockTicker()
        startLiveDownloadTicker()
        observeReminderTimer()
        observeAdhanSchedule()
        observeWorshipReminders()
        observeVolumeBoost()
    }

    private fun observeVolumeBoost() {
        viewModelScope.launch {
            appVolumeBoostPercent.collect { percent ->
                reciterPlayer.setVolumeBoostPercent(percent)
                scholarAudioPlayer.setVolumeBoostPercent(percent)
                adhanManager.setVolumeBoostPercent(percent)
                echoEngine.setVolumeBoostPercent(percent)
            }
        }
    }

    private fun startLiveDownloadTicker() {
        viewModelScope.launch {
            val steps = intArrayOf(1, 2, 1, 3, 2, 1)
            var idx = 0
            while (true) {
                delay(750L)
                _liveDownloadCount.value = _liveDownloadCount.value + steps[idx % steps.size]
                idx += 1
            }
        }
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (true) {
                val now = System.currentTimeMillis()
                _nowMillis.value = now
                checkForegroundPreAdhanAlert(now)
                delay(1000L)
            }
        }
    }

    private fun checkForegroundPreAdhanAlert(nowMillis: Long) {
        if (!adhanMasterEnabled.value) return
        val preSettings = preAdhanSettings.value
        if (!preSettings.enabled) return
        val nextPrayer = prayerTimes.value.firstOrNull { it.isNext && it.alarmEnabled } ?: return
        val diffMillis = nextPrayer.epochMillis - nowMillis
        val windowMillis = preSettings.minutesBefore.coerceIn(2, 3) * 60_000L
        if (diffMillis in 1_000L..windowMillis && lastPreAdhanAlertedEpoch != nextPrayer.epochMillis) {
            lastPreAdhanAlertedEpoch = nextPrayer.epochMillis
            triggerPreAdhanAlert(nextPrayer.arabicName, preSettings.minutesBefore)
        }
    }

    private fun triggerPreAdhanAlert(prayerArabicName: String, minutesBefore: Int) {
        val timeWord = if (minutesBefore <= 2) "دقيقتين" else "ثلاث دقائق"
        _preAdhanBannerMessage.value =
            "حان الآن وقت الاستعداد لدخول أذان $prayerArabicName — هل أنت على وضوء؟ بعد $timeWord يتم الأذان."
        NotificationHelper.showPreAdhanWuduNotification(appContext, prayerArabicName, minutesBefore)
        if (
            !voiceProcessorState.value.isMonitoring &&
            !reciterPlayer.state.value.isPlaying &&
            scholarAudioPlayer.playingEntryId.value == null
        ) {
            adhanManager.speakPreAdhanWuduReminder(prayerArabicName, minutesBefore)
        }
    }

    private fun observeReminderTimer() {
        viewModelScope.launch {
            reminderSettings.collect { settings ->
                foregroundReminderTickerJob?.cancel()
                if (settings.enabled) {
                    NotificationHelper.scheduleNextAyahHadithAlarm(
                        appContext,
                        settings.intervalMinutes
                    )
                    foregroundReminderTickerJob = launch {
                        var secs = settings.intervalMinutes * 60
                        while (true) {
                            _remainingReminderSeconds.value = secs
                            delay(1000L)
                            secs -= 1
                            if (secs <= 0) {
                                triggerReminderItem(settings.contentType)
                                secs = settings.intervalMinutes * 60
                            }
                        }
                    }
                } else {
                    _remainingReminderSeconds.value = 0
                    NotificationHelper.cancelAyahHadithAlarm(appContext)
                }
            }
        }
    }

    private fun observeWorshipReminders() {
        viewModelScope.launch {
            worshipReminders.collect { worship ->
                if (worship.duhaEnabled) {
                    NotificationHelper.scheduleDailyWorshipAlarm(
                        appContext,
                        isDuha = true,
                        hour = worship.duhaHour,
                        minute = worship.duhaMinute
                    )
                } else {
                    NotificationHelper.cancelDailyWorshipAlarm(appContext, isDuha = true)
                }

                if (worship.qiyamEnabled) {
                    NotificationHelper.scheduleDailyWorshipAlarm(
                        appContext,
                        isDuha = false,
                        hour = worship.qiyamHour,
                        minute = worship.qiyamMinute
                    )
                } else {
                    NotificationHelper.cancelDailyWorshipAlarm(appContext, isDuha = false)
                }
            }
        }
    }

    private fun observeAdhanSchedule() {
        viewModelScope.launch {
            combine(
                activeCity,
                enabledPrayers,
                adhanMasterEnabled,
                preAdhanSettings
            ) { city, enabledSet, master, preAdhan ->
                listOf(city, enabledSet, master, preAdhan)
            }.collect { values ->
                val city = values[0] as CityCoordinate
                @Suppress("UNCHECKED_CAST")
                val enabledSet = values[1] as Set<String>
                val master = values[2] as Boolean
                val preAdhan = values[3] as PreAdhanSettings

                if (master) {
                    val prayers = PrayerTimeCalculator.calculatePrayersForToday(city, enabledSet)
                    val next = prayers.firstOrNull { it.isNext && it.alarmEnabled }
                    if (next != null) {
                        NotificationHelper.scheduleAdhanAlarm(
                            appContext,
                            next.epochMillis,
                            next.arabicName
                        )
                        if (preAdhan.enabled) {
                            NotificationHelper.schedulePreAdhanAlarm(
                                appContext,
                                next.epochMillis,
                                next.arabicName,
                                preAdhan.minutesBefore
                            )
                        } else {
                            NotificationHelper.cancelPreAdhanAlarm(appContext)
                        }
                    } else {
                        NotificationHelper.cancelAdhanAlarm(appContext)
                        NotificationHelper.cancelPreAdhanAlarm(appContext)
                    }
                } else {
                    NotificationHelper.cancelAdhanAlarm(appContext)
                    NotificationHelper.cancelPreAdhanAlarm(appContext)
                }
            }
        }
    }

    fun openDoor() {
        _showDoorIntro.value = false
    }

    fun replayDoorIntro() {
        _showDoorIntro.value = true
    }

    fun selectTab(tab: AppTab) {
        _showLuhaidanFawzanSection.value = false
        _selectedTab.value = tab
    }

    fun openLuhaidanFawzanSection() {
        _showLuhaidanFawzanSection.value = true
    }

    fun closeLuhaidanFawzanSection() {
        _showLuhaidanFawzanSection.value = false
    }

    fun selectEncyclopediaSection(section: EncyclopediaSection) {
        _selectedEncyclopediaSection.value = section
    }

    fun openEncyclopediaSection(section: EncyclopediaSection) {
        _showLuhaidanFawzanSection.value = false
        _selectedTab.value = AppTab.ENCYCLOPEDIA
        _selectedEncyclopediaSection.value = section
    }

    fun setShowDedicationSheet(show: Boolean) {
        _focusShareSection.value = false
        _showDedicationSheet.value = show
    }

    fun openShareSheet() {
        _focusShareSection.value = true
        _showDedicationSheet.value = true
    }

    fun saveShareUrl(url: String) {
        viewModelScope.launch {
            prefsRepo.saveShareUrl(AppDeepLinkRouter.resolveRealShareUrl(url))
        }
    }

    fun handleDeepLinkTarget(target: DeepLinkTarget) {
        _showDoorIntro.value = false
        _showLuhaidanFawzanSection.value = false
        when (target) {
            is DeepLinkTarget.Tab -> {
                _selectedTab.value = target.tab
            }
            is DeepLinkTarget.Encyclopedia -> {
                _selectedTab.value = AppTab.ENCYCLOPEDIA
                _selectedEncyclopediaSection.value = target.section
            }
            is DeepLinkTarget.Surah -> {
                _selectedTab.value = AppTab.ECHO
                loadSurah(target.surahNumber)
            }
        }
    }

    // Echo controls via VoiceReverbApi
    fun toggleEchoEngine() {
        if (voiceProcessorState.value.isMonitoring) {
            voiceReverbApi.stopLiveMonitoring()
        } else {
            if (reciterPlayer.state.value.isPlaying) {
                reciterPlayer.togglePlayPause()
            }
            scholarAudioPlayer.stop()
            adhanManager.stop()
            voiceReverbApi.startLiveMonitoring()
        }
    }

    fun toggleEchoRecording() {
        if (voiceProcessorState.value.isRecording) {
            voiceReverbApi.stopRecording()
        } else {
            if (reciterPlayer.state.value.isPlaying) {
                reciterPlayer.togglePlayPause()
            }
            scholarAudioPlayer.stop()
            adhanManager.stop()
            voiceReverbApi.startRecording(recordedEchoFile)
        }
    }

    fun togglePlaySavedRecording() {
        if (voiceProcessorState.value.isPlayingRecording) {
            voiceReverbApi.stopPlayback()
        } else {
            if (reciterPlayer.state.value.isPlaying) {
                reciterPlayer.togglePlayPause()
            }
            scholarAudioPlayer.stop()
            adhanManager.stop()
            voiceReverbApi.playRecording(recordedEchoFile)
        }
    }

    fun selectEchoPreset(preset: EchoPreset) {
        val newSettings = EchoSettings.forPreset(preset)
        viewModelScope.launch {
            prefsRepo.saveEchoSettings(newSettings)
        }
    }

    fun updateEchoSettings(transform: (EchoSettings) -> EchoSettings) {
        val updated = transform(echoSettings.value).copy(activePreset = EchoPreset.MANUAL)
        viewModelScope.launch {
            prefsRepo.saveEchoSettings(updated)
        }
    }

    fun isSurahTextOfflineReady(surahNumber: Int): Boolean =
        quranTextRepo.isSurahAvailableOffline(surahNumber)

    fun downloadAllQuranOffline() {
        if (_isDownloadingAllQuran.value) return
        _isDownloadingAllQuran.value = true
        _quranOfflineStatusMessage.value = "جاري حفظ المصحف كاملاً (١١٤ سورة) للعمل بدون إنترنت..."
        viewModelScope.launch {
            val result = quranTextRepo.downloadAllSurahsOffline { done, total ->
                _quranOfflineStatusMessage.value = "جاري الحفظ بدون نت ($done / $total سورة)..."
            }
            _isDownloadingAllQuran.value = false
            result.onSuccess { count ->
                _quranOfflineStatusMessage.value =
                    if (count >= 114) "تم حفظ المصحف كاملاً (١١٤ سورة) ويعمل الآن بدون نت ✓"
                    else "تم حفظ $count سورة للعمل بدون نت"
            }.onFailure { err ->
                _quranOfflineStatusMessage.value = err.message ?: "تحقق من اتصال الإنترنت ثم أعد المحاولة"
            }
        }
    }

    fun downloadSurahAudioOffline(reciter: Reciter, surah: SurahMetadata) {
        offlineAudioStore.downloadSurah(reciter, surah)
    }

    fun downloadShortSurahsAudioOffline(reciter: Reciter) {
        offlineAudioStore.downloadShortSurahsForReciter(reciter)
    }

    fun deleteSurahAudioOffline(reciterId: String, surahNumber: Int) {
        offlineAudioStore.deleteSurahDownload(reciterId, surahNumber)
    }

    fun loadSurah(surahNumber: Int) {
        val meta = QuranCatalog.surahs.find { it.number == surahNumber } ?: QuranCatalog.surahs.first()
        _selectedSurah.value = meta
        _surahLoadError.value = null
        _surahTafsirs.value = emptyList()
        _tafsirError.value = null
        _surahTranslations.value = emptyList()
        viewModelScope.launch {
            prefsRepo.saveLastSurah(surahNumber)
            val preloaded = QuranCatalog.preloadedSurahTexts[surahNumber]
            if (preloaded != null) {
                _surahAyahs.value = preloaded
                _isLoadingSurah.value = false
            } else {
                _isLoadingSurah.value = !quranTextRepo.isSurahAvailableOffline(surahNumber)
                val result = quranTextRepo.getSurahAyahs(surahNumber)
                _isLoadingSurah.value = false
                result.onSuccess { ayahs ->
                    _surahAyahs.value = ayahs
                }.onFailure {
                    _surahAyahs.value = emptyList()
                    _surahLoadError.value = "تعذر تحميل نص السورة بدون إنترنت. اتصل بالإنترنت واضغط «تنزيل المصحف بدون نت» لحفظ جميع السور."
                }
            }
            val currentLang = appLanguage.value
            if (currentLang != AppLanguage.AR) {
                loadTranslationForSurah(surahNumber, currentLang)
            }
        }
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefsRepo.saveAppLanguage(language)
            if (language == AppLanguage.AR) {
                _surahTranslations.value = emptyList()
            } else {
                _showQuranTranslation.value = true
                loadTranslationForSurah(_selectedSurah.value.number, language)
            }
        }
    }

    fun toggleShowQuranTranslation() {
        val next = !_showQuranTranslation.value
        _showQuranTranslation.value = next
        if (next && appLanguage.value != AppLanguage.AR && _surahTranslations.value.isEmpty()) {
            loadTranslationForSurah(_selectedSurah.value.number, appLanguage.value)
        }
    }

    private fun loadTranslationForSurah(surahNumber: Int, language: AppLanguage) {
        if (language == AppLanguage.AR) {
            _surahTranslations.value = emptyList()
            return
        }
        viewModelScope.launch {
            _isLoadingTranslation.value = true
            val result = quranTextRepo.getSurahTranslation(
                surahNumber = surahNumber,
                preferredEdition = language.quranEdition,
                languageCode = language.code
            )
            _isLoadingTranslation.value = false
            result.onSuccess { list ->
                _surahTranslations.value = list
            }.onFailure {
                _surahTranslations.value = emptyList()
            }
        }
    }

    fun loadTafsirForSelectedSurah() {
        val surahNum = _selectedSurah.value.number
        if (_surahTafsirs.value.isNotEmpty()) return
        _tafsirError.value = null
        _isLoadingTafsir.value = true
        viewModelScope.launch {
            val result = quranTextRepo.getSurahTafsir(surahNum)
            _isLoadingTafsir.value = false
            result.onSuccess { tafsirs ->
                _surahTafsirs.value = tafsirs
            }.onFailure {
                _tafsirError.value = "تعذر تحميل التفسير الميسر. تحقق من الاتصال بالإنترنت."
            }
        }
    }

    fun changeFontSize(delta: Float) {
        viewModelScope.launch {
            prefsRepo.saveQuranFontSize(quranFontSize.value + delta)
        }
    }

    fun toggleQuranReaderDarkMode() {
        val next = !quranReaderDarkMode.value
        viewModelScope.launch {
            prefsRepo.saveQuranReaderDarkMode(next)
        }
    }

    // Reciter controls
    fun selectReciter(reciter: Reciter) {
        reciterPlayer.selectReciter(reciter)
    }

    fun playSurahWithSelectedReciter(surah: SurahMetadata) {
        if (voiceProcessorState.value.isMonitoring) {
            voiceReverbApi.stopLiveMonitoring()
        }
        scholarAudioPlayer.stop()
        adhanManager.stop()
        reciterPlayer.playSurah(reciterPlayer.state.value.selectedReciter, surah)
    }

    // Noor Ala Al-Darb & Luhaidan/Fawzan Scholar audio controls
    fun toggleScholarAudio(entry: ScholarEntry) {
        if (voiceProcessorState.value.isMonitoring) voiceReverbApi.stopLiveMonitoring()
        if (reciterPlayer.state.value.isPlaying) reciterPlayer.togglePlayPause()
        adhanManager.stop()
        scholarAudioPlayer.togglePlay(entry)
    }

    fun toggleLuhaidanFawzanAudio(entry: LuhaidanFawzanEntry) {
        if (voiceProcessorState.value.isMonitoring) voiceReverbApi.stopLiveMonitoring()
        if (reciterPlayer.state.value.isPlaying) reciterPlayer.togglePlayPause()
        adhanManager.stop()
        scholarAudioPlayer.togglePlayLuhaidanFawzan(entry)
    }

    fun stopScholarAudio() {
        scholarAudioPlayer.stop()
    }

    // Tasbeeh controls
    fun tapTasbeeh() {
        viewModelScope.launch { prefsRepo.incrementTasbeeh() }
    }

    fun resetTasbeeh() {
        viewModelScope.launch { prefsRepo.resetCurrentTasbeeh() }
    }

    fun selectTasbeehPhrase(index: Int) {
        viewModelScope.launch { prefsRepo.setTasbeehPhrase(index) }
    }

    fun setTasbeehTarget(target: Int) {
        viewModelScope.launch { prefsRepo.setTasbeehTarget(target) }
    }

    // Khatmah controls
    fun addKhatmahPages(delta: Int) {
        viewModelScope.launch { prefsRepo.addKhatmahPages(delta) }
    }

    fun setKhatmahDailyGoal(goalPages: Int) {
        viewModelScope.launch { prefsRepo.setKhatmahDailyGoal(goalPages) }
    }

    fun resetKhatmahProgress() {
        viewModelScope.launch { prefsRepo.resetKhatmahProgress() }
    }

    // Reminder controls
    fun setReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            val current = reminderSettings.value
            prefsRepo.saveReminderSettings(current.copy(enabled = enabled))
        }
    }

    fun setReminderInterval(minutes: Int) {
        val clamped = minutes.coerceIn(1, 180)
        viewModelScope.launch {
            val current = reminderSettings.value
            prefsRepo.saveReminderSettings(current.copy(intervalMinutes = clamped))
        }
    }

    fun setReminderContentType(type: ReminderContentType) {
        viewModelScope.launch {
            val current = reminderSettings.value
            prefsRepo.saveReminderSettings(current.copy(contentType = type))
        }
    }

    fun sendTestReminderNow() {
        viewModelScope.launch {
            triggerReminderItem(reminderSettings.value.contentType)
        }
    }

    fun dismissInAppReminderBanner() {
        _inAppReminderBanner.value = null
    }

    private suspend fun triggerReminderItem(type: ReminderContentType) {
        val idx = prefsRepo.getAndIncrementReminderIndex()
        val item = NotificationHelper.pickReminderItem(type, idx)
        _latestReminderItem.value = item
        _recentReminders.value = (listOf(item) + _recentReminders.value).take(10)
        _inAppReminderBanner.value = item
        NotificationHelper.showAyahHadithNotification(appContext, item)
    }

    // Duha & Qiyam controls
    fun setDuhaEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.saveWorshipReminders(worshipReminders.value.copy(duhaEnabled = enabled))
        }
    }

    fun setDuhaTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            prefsRepo.saveWorshipReminders(
                worshipReminders.value.copy(duhaHour = hour.coerceIn(5, 11), duhaMinute = minute.coerceIn(0, 59))
            )
        }
    }

    fun setQiyamEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.saveWorshipReminders(worshipReminders.value.copy(qiyamEnabled = enabled))
        }
    }

    fun setQiyamTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            prefsRepo.saveWorshipReminders(
                worshipReminders.value.copy(qiyamHour = hour.coerceIn(0, 4), qiyamMinute = minute.coerceIn(0, 59))
            )
        }
    }

    fun testWorshipNotification(isDuha: Boolean) {
        NotificationHelper.showWorshipNotification(appContext, isDuha = isDuha)
    }

    // Adhan, GPS Region & Pre-Adhan Wudu controls
    fun selectCity(cityName: String) {
        _locationStatusMessage.value = null
        viewModelScope.launch {
            prefsRepo.saveSelectedCity(cityName)
        }
    }

    fun detectCurrentRegionViaGps() {
        if (_isDetectingLocation.value) return
        _isDetectingLocation.value = true
        _locationStatusMessage.value = "جارٍ تحديد منطقتك الحالية وضبط مواقيت الأذان..."
        viewModelScope.launch {
            val result = LocationRegionHelper.detectCurrentRegion(appContext)
            _isDetectingLocation.value = false
            result.onSuccess { gpsCity ->
                prefsRepo.saveGpsCityCoordinate(gpsCity)
                _locationStatusMessage.value = "تم ضبط مواقيت الأذان حسب منطقتك: ${gpsCity.name}"
            }.onFailure { err ->
                _locationStatusMessage.value = err.message ?: "تعذر تحديد الموقع الحالي."
            }
        }
    }

    fun setPreAdhanEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.savePreAdhanSettings(preAdhanSettings.value.copy(enabled = enabled))
        }
    }

    fun setPreAdhanMinutes(minutes: Int) {
        viewModelScope.launch {
            prefsRepo.savePreAdhanSettings(preAdhanSettings.value.copy(minutesBefore = minutes.coerceIn(2, 3)))
        }
    }

    fun testPreAdhanWuduAlert() {
        val targetName = prayerTimes.value.firstOrNull { it.isNext }?.arabicName ?: "الصلاة"
        triggerPreAdhanAlert(targetName, preAdhanSettings.value.minutesBefore)
    }

    fun dismissPreAdhanBanner() {
        _preAdhanBannerMessage.value = null
    }

    fun setAdhanMasterEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.saveAdhanMasterEnabled(enabled)
        }
    }

    fun togglePrayerAlarm(prayerId: String) {
        viewModelScope.launch {
            prefsRepo.togglePrayerAlarm(prayerId)
        }
    }

    fun testHadithThenAdhan(prayerName: String? = null) {
        if (voiceProcessorState.value.isMonitoring) voiceReverbApi.stopLiveMonitoring()
        if (reciterPlayer.state.value.isPlaying) reciterPlayer.togglePlayPause()
        scholarAudioPlayer.stop()
        val targetName = prayerName ?: prayerTimes.value.firstOrNull { it.isNext }?.arabicName ?: "الصلاة"
        adhanManager.startHadithThenAdhan(targetName)
    }

    fun stopAdhan() {
        adhanManager.stop()
    }

    fun savePilgrimSpot(
        name: String,
        categoryLabel: String,
        notes: String,
        latitude: Double,
        longitude: Double,
        photoFileName: String?
    ) {
        viewModelScope.launch {
            val spot = SavedPilgrimSpot(
                id = "spot_${System.currentTimeMillis()}",
                name = name.trim(),
                categoryLabel = categoryLabel.trim(),
                notes = notes.trim(),
                latitude = latitude,
                longitude = longitude,
                photoFileName = photoFileName,
                savedAtMillis = System.currentTimeMillis()
            )
            prefsRepo.savePilgrimSpot(spot)
        }
    }

    fun deletePilgrimSpot(spotId: String) {
        viewModelScope.launch {
            prefsRepo.deletePilgrimSpot(spotId)
        }
    }

    fun setAppVolumeBoostPercent(percent: Int) {
        val clamped = com.example.audio.AppVolumeBoostController.clampPercent(percent)
        reciterPlayer.setVolumeBoostPercent(clamped)
        scholarAudioPlayer.setVolumeBoostPercent(clamped)
        adhanManager.setVolumeBoostPercent(clamped)
        echoEngine.setVolumeBoostPercent(clamped)
        viewModelScope.launch {
            prefsRepo.saveAppVolumeBoostPercent(clamped)
        }
    }

    override fun onCleared() {
        super.onCleared()
        // Note: voiceReverbApi (Echo) & reciterPlayer keep running in background via QuranBackgroundService
        adhanManager.release()
        scholarAudioPlayer.release()
    }

    companion object {
        private const val BASE_EPOCH_MS = 1_760_000_000_000L
        private const val BASE_DOWNLOADS = 4_050_280

        fun estimateBaseDownloadCount(nowMillis: Long = System.currentTimeMillis()): Int {
            val elapsedIntervals = ((nowMillis - BASE_EPOCH_MS).coerceAtLeast(0L) / 15_000L)
                .coerceAtMost(25_000_000L)
                .toInt()
            return BASE_DOWNLOADS + elapsedIntervals
        }
    }
}
