package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.CityCoordinate
import com.example.model.EchoPreset
import com.example.model.EchoSettings
import com.example.model.KhatmahState
import com.example.model.PreAdhanSettings
import com.example.model.ReminderContentType
import com.example.model.ReminderSettings
import com.example.model.SavedPilgrimSpot
import com.example.model.TasbeehState
import com.example.model.WorshipRemindersSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sada_quran_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val DELAY_MS = intPreferencesKey("echo_delay_ms")
        val FEEDBACK = floatPreferencesKey("echo_feedback")
        val REVERB_MIX = floatPreferencesKey("echo_reverb_mix")
        val ECHO_INTENSITY = floatPreferencesKey("echo_intensity")
        val WARMTH = floatPreferencesKey("echo_warmth")
        val CLARITY = floatPreferencesKey("echo_clarity")
        val MIC_GAIN = floatPreferencesKey("echo_mic_gain")
        val NOISE_GATE = floatPreferencesKey("echo_noise_gate")
        val ECHO_PRESET = stringPreferencesKey("echo_preset")

        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_INTERVAL_MIN = intPreferencesKey("reminder_interval_min")
        val REMINDER_CONTENT_TYPE = stringPreferencesKey("reminder_content_type")
        val REMINDER_INDEX = intPreferencesKey("reminder_index")
        val NEXT_REMINDER_EPOCH = longPreferencesKey("next_reminder_epoch")

        val SELECTED_CITY = stringPreferencesKey("selected_city")
        val ADHAN_MASTER_ENABLED = booleanPreferencesKey("adhan_master_enabled")
        val ENABLED_PRAYERS = stringSetPreferencesKey("enabled_prayers")

        val LAST_SURAH_NUMBER = intPreferencesKey("last_surah_number")
        val QURAN_FONT_SIZE = floatPreferencesKey("quran_font_size")
        val QURAN_READER_DARK_MODE = booleanPreferencesKey("quran_reader_dark_mode")
        val APP_VOLUME_BOOST_PERCENT = intPreferencesKey("app_volume_boost_percent")

        // Tasbeeh
        val TASBEEH_PHRASE_INDEX = intPreferencesKey("tasbeeh_phrase_index")
        val TASBEEH_CURRENT = intPreferencesKey("tasbeeh_current")
        val TASBEEH_TOTAL = intPreferencesKey("tasbeeh_total")
        val TASBEEH_TARGET = intPreferencesKey("tasbeeh_target")

        // Khatmah
        val KHATMAH_TOTAL_PAGES = intPreferencesKey("khatmah_total_pages")
        val KHATMAH_TODAY_PAGES = intPreferencesKey("khatmah_today_pages")
        val KHATMAH_LAST_DATE = stringPreferencesKey("khatmah_last_date")
        val KHATMAH_DAILY_GOAL = intPreferencesKey("khatmah_daily_goal")
        val KHATMAH_COMPLETED = intPreferencesKey("khatmah_completed")

        // Duha & Qiyam reminders
        val DUHA_ENABLED = booleanPreferencesKey("duha_enabled")
        val DUHA_HOUR = intPreferencesKey("duha_hour")
        val DUHA_MINUTE = intPreferencesKey("duha_minute")
        val QIYAM_ENABLED = booleanPreferencesKey("qiyam_enabled")
        val QIYAM_HOUR = intPreferencesKey("qiyam_hour")
        val QIYAM_MINUTE = intPreferencesKey("qiyam_minute")

        // GPS Region & Pre-Adhan Wudu Alert
        val USE_GPS_LOCATION = booleanPreferencesKey("use_gps_location")
        val GPS_REGION_NAME = stringPreferencesKey("gps_region_name")
        val GPS_LAT = doublePreferencesKey("gps_lat")
        val GPS_LON = doublePreferencesKey("gps_lon")
        val GPS_TZ_OFFSET = doublePreferencesKey("gps_tz_offset")
        val PRE_ADHAN_ENABLED = booleanPreferencesKey("pre_adhan_enabled")
        val PRE_ADHAN_MINUTES = intPreferencesKey("pre_adhan_minutes")

        // App Language
        val APP_LANGUAGE = stringPreferencesKey("app_language")

        // Custom Share Links (Landing, Android Store, iPhone App Store)
        val CUSTOM_SHARE_URL = stringPreferencesKey("custom_share_url")
        val ANDROID_STORE_URL = stringPreferencesKey("android_store_url")
        val IPHONE_SHARE_URL = stringPreferencesKey("iphone_share_url")

        // Saved Pilgrim Hotel / Landmark Spots
        val SAVED_PILGRIM_SPOTS_JSON = stringPreferencesKey("saved_pilgrim_spots_v1")
    }

    private fun todayDateKey(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    val echoSettingsFlow: Flow<EchoSettings> = context.dataStore.data.map { prefs ->
        val presetName = prefs[Keys.ECHO_PRESET] ?: EchoPreset.HARAM_HALL.name
        val preset = runCatching { EchoPreset.valueOf(presetName) }.getOrDefault(EchoPreset.HARAM_HALL)
        EchoSettings(
            delayMs = prefs[Keys.DELAY_MS] ?: 260,
            feedback = prefs[Keys.FEEDBACK] ?: 0.45f,
            reverbMix = prefs[Keys.REVERB_MIX] ?: 0.65f,
            echoIntensity = prefs[Keys.ECHO_INTENSITY] ?: 0.70f,
            warmth = prefs[Keys.WARMTH] ?: 0.55f,
            clarity = prefs[Keys.CLARITY] ?: 0.70f,
            micGain = prefs[Keys.MIC_GAIN] ?: 1.40f,
            noiseGate = prefs[Keys.NOISE_GATE] ?: 0.02f,
            activePreset = preset
        )
    }

    val reminderSettingsFlow: Flow<ReminderSettings> = context.dataStore.data.map { prefs ->
        val typeName = prefs[Keys.REMINDER_CONTENT_TYPE] ?: ReminderContentType.BOTH.name
        val contentType = runCatching { ReminderContentType.valueOf(typeName) }
            .getOrDefault(ReminderContentType.BOTH)
        ReminderSettings(
            enabled = prefs[Keys.REMINDER_ENABLED] ?: false,
            intervalMinutes = (prefs[Keys.REMINDER_INTERVAL_MIN] ?: 2).coerceIn(1, 180),
            contentType = contentType
        )
    }

    val worshipRemindersFlow: Flow<WorshipRemindersSettings> = context.dataStore.data.map { prefs ->
        WorshipRemindersSettings(
            duhaEnabled = prefs[Keys.DUHA_ENABLED] ?: true,
            duhaHour = prefs[Keys.DUHA_HOUR] ?: 8,
            duhaMinute = prefs[Keys.DUHA_MINUTE] ?: 30,
            qiyamEnabled = prefs[Keys.QIYAM_ENABLED] ?: true,
            qiyamHour = prefs[Keys.QIYAM_HOUR] ?: 2,
            qiyamMinute = prefs[Keys.QIYAM_MINUTE] ?: 30
        )
    }

    val tasbeehStateFlow: Flow<TasbeehState> = context.dataStore.data.map { prefs ->
        TasbeehState(
            selectedPhraseIndex = prefs[Keys.TASBEEH_PHRASE_INDEX] ?: 0,
            currentCount = prefs[Keys.TASBEEH_CURRENT] ?: 0,
            totalCount = prefs[Keys.TASBEEH_TOTAL] ?: 0,
            targetCount = prefs[Keys.TASBEEH_TARGET] ?: 33
        )
    }

    val khatmahStateFlow: Flow<KhatmahState> = context.dataStore.data.map { prefs ->
        val today = todayDateKey()
        val savedDate = prefs[Keys.KHATMAH_LAST_DATE] ?: today
        val todayPages = if (savedDate == today) (prefs[Keys.KHATMAH_TODAY_PAGES] ?: 0) else 0
        KhatmahState(
            totalPagesRead = prefs[Keys.KHATMAH_TOTAL_PAGES] ?: 0,
            pagesReadToday = todayPages,
            dailyGoalPages = prefs[Keys.KHATMAH_DAILY_GOAL] ?: 10,
            completedKhatmahs = prefs[Keys.KHATMAH_COMPLETED] ?: 0
        )
    }

    val selectedCityFlow: Flow<String> = context.dataStore.data.map { prefs ->
        val useGps = prefs[Keys.USE_GPS_LOCATION] ?: false
        if (useGps) {
            prefs[Keys.GPS_REGION_NAME] ?: "موقعي الحالي"
        } else {
            prefs[Keys.SELECTED_CITY] ?: "مكة المكرمة"
        }
    }

    val activeCityCoordinateFlow: Flow<CityCoordinate> = context.dataStore.data.map { prefs ->
        val useGps = prefs[Keys.USE_GPS_LOCATION] ?: false
        val lat = prefs[Keys.GPS_LAT]
        val lon = prefs[Keys.GPS_LON]
        val tz = prefs[Keys.GPS_TZ_OFFSET]
        val gpsName = prefs[Keys.GPS_REGION_NAME]
        if (useGps && lat != null && lon != null && tz != null && !gpsName.isNullOrBlank()) {
            CityCoordinate(
                name = gpsName,
                latitude = lat,
                longitude = lon,
                timeZoneOffsetHours = tz,
                isGpsDetected = true
            )
        } else {
            val cityName = prefs[Keys.SELECTED_CITY] ?: "مكة المكرمة"
            QuranCatalog.cities.find { it.name == cityName } ?: QuranCatalog.cities.first()
        }
    }

    val preAdhanSettingsFlow: Flow<PreAdhanSettings> = context.dataStore.data.map { prefs ->
        PreAdhanSettings(
            enabled = prefs[Keys.PRE_ADHAN_ENABLED] ?: true,
            minutesBefore = (prefs[Keys.PRE_ADHAN_MINUTES] ?: 2).coerceIn(2, 3)
        )
    }

    val adhanMasterEnabledFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.ADHAN_MASTER_ENABLED] ?: true
    }

    val enabledPrayersFlow: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.ENABLED_PRAYERS] ?: setOf("fajr", "dhuhr", "asr", "maghrib", "isha")
    }

    val lastSurahFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.LAST_SURAH_NUMBER] ?: 1
    }

    val quranFontSizeFlow: Flow<Float> = context.dataStore.data.map { prefs ->
        prefs[Keys.QURAN_FONT_SIZE] ?: 24f
    }

    val quranReaderDarkModeFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.QURAN_READER_DARK_MODE] ?: true
    }

    val appVolumeBoostPercentFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        (prefs[Keys.APP_VOLUME_BOOST_PERCENT] ?: 100).coerceIn(50, 200)
    }

    val appLanguageFlow: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        val savedCode = prefs[Keys.APP_LANGUAGE]
        if (savedCode != null) {
            AppLanguage.fromCode(savedCode)
        } else {
            AppLanguage.fromCode(Locale.getDefault().language)
        }
    }

    val customShareUrlFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.CUSTOM_SHARE_URL]?.trim()
        if (raw.isNullOrBlank()) {
            null
        } else {
            val lower = raw.lowercase()
            if (lower.contains("sadaquran.app") ||
                lower.contains("play.google.com") ||
                lower.contains("192.168.")
            ) {
                null
            } else {
                raw
            }
        }
    }

    val savedPilgrimSpotsFlow: Flow<List<SavedPilgrimSpot>> = context.dataStore.data.map { prefs ->
        PilgrimSpotStorageCodec.decodeList(prefs[Keys.SAVED_PILGRIM_SPOTS_JSON].orEmpty())
    }

    suspend fun saveEchoSettings(settings: EchoSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DELAY_MS] = settings.delayMs
            prefs[Keys.FEEDBACK] = settings.feedback
            prefs[Keys.REVERB_MIX] = settings.reverbMix
            prefs[Keys.ECHO_INTENSITY] = settings.echoIntensity
            prefs[Keys.WARMTH] = settings.warmth
            prefs[Keys.CLARITY] = settings.clarity
            prefs[Keys.MIC_GAIN] = settings.micGain
            prefs[Keys.NOISE_GATE] = settings.noiseGate
            prefs[Keys.ECHO_PRESET] = settings.activePreset.name
        }
    }

    suspend fun saveReminderSettings(settings: ReminderSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.REMINDER_ENABLED] = settings.enabled
            prefs[Keys.REMINDER_INTERVAL_MIN] = settings.intervalMinutes.coerceIn(1, 180)
            prefs[Keys.REMINDER_CONTENT_TYPE] = settings.contentType.name
        }
    }

    suspend fun saveWorshipReminders(settings: WorshipRemindersSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DUHA_ENABLED] = settings.duhaEnabled
            prefs[Keys.DUHA_HOUR] = settings.duhaHour
            prefs[Keys.DUHA_MINUTE] = settings.duhaMinute
            prefs[Keys.QIYAM_ENABLED] = settings.qiyamEnabled
            prefs[Keys.QIYAM_HOUR] = settings.qiyamHour
            prefs[Keys.QIYAM_MINUTE] = settings.qiyamMinute
        }
    }

    suspend fun incrementTasbeeh() {
        context.dataStore.edit { prefs ->
            val target = prefs[Keys.TASBEEH_TARGET] ?: 33
            val current = (prefs[Keys.TASBEEH_CURRENT] ?: 0) + 1
            prefs[Keys.TASBEEH_CURRENT] = if (target > 0 && current > target) 1 else current
            prefs[Keys.TASBEEH_TOTAL] = (prefs[Keys.TASBEEH_TOTAL] ?: 0) + 1
        }
    }

    suspend fun resetCurrentTasbeeh() {
        context.dataStore.edit { prefs ->
            prefs[Keys.TASBEEH_CURRENT] = 0
        }
    }

    suspend fun setTasbeehPhrase(index: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TASBEEH_PHRASE_INDEX] = index
            prefs[Keys.TASBEEH_CURRENT] = 0
        }
    }

    suspend fun setTasbeehTarget(target: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TASBEEH_TARGET] = target
        }
    }

    suspend fun addKhatmahPages(pagesDelta: Int) {
        val today = todayDateKey()
        context.dataStore.edit { prefs ->
            val savedDate = prefs[Keys.KHATMAH_LAST_DATE] ?: today
            val currentToday = if (savedDate == today) (prefs[Keys.KHATMAH_TODAY_PAGES] ?: 0) else 0
            val newToday = (currentToday + pagesDelta).coerceAtLeast(0)
            prefs[Keys.KHATMAH_LAST_DATE] = today
            prefs[Keys.KHATMAH_TODAY_PAGES] = newToday

            val rawTotal = (prefs[Keys.KHATMAH_TOTAL_PAGES] ?: 0) + pagesDelta
            if (rawTotal >= KhatmahState.TOTAL_MUSHAF_PAGES) {
                val extraKhatmahs = rawTotal / KhatmahState.TOTAL_MUSHAF_PAGES
                prefs[Keys.KHATMAH_COMPLETED] = (prefs[Keys.KHATMAH_COMPLETED] ?: 0) + extraKhatmahs
                prefs[Keys.KHATMAH_TOTAL_PAGES] = rawTotal % KhatmahState.TOTAL_MUSHAF_PAGES
            } else {
                prefs[Keys.KHATMAH_TOTAL_PAGES] = rawTotal.coerceAtLeast(0)
            }
        }
    }

    suspend fun setKhatmahDailyGoal(goalPages: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.KHATMAH_DAILY_GOAL] = goalPages.coerceIn(1, 100)
        }
    }

    suspend fun resetKhatmahProgress() {
        context.dataStore.edit { prefs ->
            prefs[Keys.KHATMAH_TOTAL_PAGES] = 0
            prefs[Keys.KHATMAH_TODAY_PAGES] = 0
        }
    }

    suspend fun getReminderSettingsSnapshot(): ReminderSettings {
        return reminderSettingsFlow.first()
    }

    suspend fun getAndIncrementReminderIndex(): Int {
        var current = 0
        context.dataStore.edit { prefs ->
            current = prefs[Keys.REMINDER_INDEX] ?: 0
            prefs[Keys.REMINDER_INDEX] = current + 1
        }
        return current
    }

    suspend fun saveNextReminderEpoch(epochMs: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NEXT_REMINDER_EPOCH] = epochMs
        }
    }

    suspend fun saveSelectedCity(cityName: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USE_GPS_LOCATION] = false
            prefs[Keys.SELECTED_CITY] = cityName
        }
    }

    suspend fun saveGpsCityCoordinate(city: CityCoordinate) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USE_GPS_LOCATION] = true
            prefs[Keys.GPS_REGION_NAME] = city.name
            prefs[Keys.GPS_LAT] = city.latitude
            prefs[Keys.GPS_LON] = city.longitude
            prefs[Keys.GPS_TZ_OFFSET] = city.timeZoneOffsetHours
        }
    }

    suspend fun savePreAdhanSettings(settings: PreAdhanSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PRE_ADHAN_ENABLED] = settings.enabled
            prefs[Keys.PRE_ADHAN_MINUTES] = settings.minutesBefore.coerceIn(2, 3)
        }
    }

    suspend fun saveAdhanMasterEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ADHAN_MASTER_ENABLED] = enabled
        }
    }

    suspend fun togglePrayerAlarm(prayerId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.ENABLED_PRAYERS] ?: setOf("fajr", "dhuhr", "asr", "maghrib", "isha")
            prefs[Keys.ENABLED_PRAYERS] = if (prayerId in current) current - prayerId else current + prayerId
        }
    }

    suspend fun saveLastSurah(surahNumber: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_SURAH_NUMBER] = surahNumber
        }
    }

    suspend fun saveQuranFontSize(fontSize: Float) {
        context.dataStore.edit { prefs ->
            prefs[Keys.QURAN_FONT_SIZE] = fontSize.coerceIn(18f, 36f)
        }
    }

    suspend fun saveQuranReaderDarkMode(isDark: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.QURAN_READER_DARK_MODE] = isDark
        }
    }

    suspend fun saveAppVolumeBoostPercent(percent: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.APP_VOLUME_BOOST_PERCENT] = percent.coerceIn(50, 200)
        }
    }

    suspend fun saveAppLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = language.code
        }
    }

    suspend fun saveShareUrl(url: String) {
        context.dataStore.edit { prefs ->
            val trimmed = url.trim()
            if (trimmed.isBlank()) {
                prefs.remove(Keys.CUSTOM_SHARE_URL)
            } else {
                prefs[Keys.CUSTOM_SHARE_URL] = trimmed
            }
            prefs.remove(Keys.ANDROID_STORE_URL)
            prefs.remove(Keys.IPHONE_SHARE_URL)
        }
    }

    suspend fun savePilgrimSpot(spot: SavedPilgrimSpot) {
        context.dataStore.edit { prefs ->
            val current = PilgrimSpotStorageCodec.decodeList(prefs[Keys.SAVED_PILGRIM_SPOTS_JSON].orEmpty())
            val updated = listOf(spot) + current.filterNot { it.id == spot.id }
            prefs[Keys.SAVED_PILGRIM_SPOTS_JSON] = PilgrimSpotStorageCodec.encodeList(updated)
        }
    }

    suspend fun deletePilgrimSpot(spotId: String) {
        context.dataStore.edit { prefs ->
            val current = PilgrimSpotStorageCodec.decodeList(prefs[Keys.SAVED_PILGRIM_SPOTS_JSON].orEmpty())
            val updated = current.filterNot { it.id == spotId }
            prefs[Keys.SAVED_PILGRIM_SPOTS_JSON] = PilgrimSpotStorageCodec.encodeList(updated)
        }
    }
}

object PilgrimSpotStorageCodec {
    private const val FIELD_SEP = '\u001F'
    private const val RECORD_SEP = '\u001E'

    private fun escapeField(raw: String): String {
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            when (ch) {
                '\\' -> sb.append("\\\\")
                FIELD_SEP -> sb.append("\\f")
                RECORD_SEP -> sb.append("\\r")
                '\n' -> sb.append("\\n")
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun unescapeField(encoded: String): String {
        val sb = StringBuilder(encoded.length)
        var i = 0
        while (i < encoded.length) {
            val ch = encoded[i]
            if (ch == '\\' && i + 1 < encoded.length) {
                when (encoded[i + 1]) {
                    '\\' -> { sb.append('\\'); i += 2; continue }
                    'f' -> { sb.append(FIELD_SEP); i += 2; continue }
                    'r' -> { sb.append(RECORD_SEP); i += 2; continue }
                    'n' -> { sb.append('\n'); i += 2; continue }
                }
            }
            sb.append(ch)
            i += 1
        }
        return sb.toString()
    }

    fun encodeList(spots: List<SavedPilgrimSpot>): String {
        if (spots.isEmpty()) return ""
        return spots.joinToString(separator = RECORD_SEP.toString()) { spot ->
            listOf(
                escapeField(spot.id),
                escapeField(spot.name),
                escapeField(spot.categoryLabel),
                escapeField(spot.notes),
                spot.latitude.toString(),
                spot.longitude.toString(),
                escapeField(spot.photoFileName.orEmpty()),
                spot.savedAtMillis.toString()
            ).joinToString(separator = FIELD_SEP.toString())
        }
    }

    fun decodeList(serialized: String): List<SavedPilgrimSpot> {
        if (serialized.isBlank()) return emptyList()
        return serialized.split(RECORD_SEP).mapNotNull { record ->
            if (record.isBlank()) return@mapNotNull null
            val parts = record.split(FIELD_SEP)
            if (parts.size < 8) return@mapNotNull null
            val lat = parts[4].toDoubleOrNull() ?: return@mapNotNull null
            val lon = parts[5].toDoubleOrNull() ?: return@mapNotNull null
            val savedAt = parts[7].toLongOrNull() ?: 0L
            val photoName = unescapeField(parts[6]).takeIf { it.isNotBlank() }
            SavedPilgrimSpot(
                id = unescapeField(parts[0]),
                name = unescapeField(parts[1]),
                categoryLabel = unescapeField(parts[2]),
                notes = unescapeField(parts[3]),
                latitude = lat,
                longitude = lon,
                photoFileName = photoName,
                savedAtMillis = savedAt
            )
        }
    }
}

