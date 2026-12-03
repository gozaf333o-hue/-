package com.example

import com.example.audio.EchoDspProcessor
import com.example.data.IslamicEncyclopediaCatalog
import com.example.data.NoorAlaAlDarbCatalog
import com.example.data.QuranCatalog
import com.example.model.EchoSettings
import com.example.model.ReminderContentType
import com.example.model.ScholarName
import com.example.model.ScholarTopic
import com.example.notifications.NotificationHelper
import com.example.util.PrayerTimeCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun quranCatalog_has114SurahsAndRequestedReciters() {
        assertEquals(114, QuranCatalog.surahs.size)
        val names = QuranCatalog.reciters.map { it.name }
        assertTrue(names.contains("ياسر الدوسري"))
        assertTrue(names.contains("فارس عباد"))
        assertTrue(names.contains("ماهر المعيقلي"))
        assertTrue(names.contains("مشاري العفاسي"))
        assertTrue(names.contains("مختار الحاج"))
        assertTrue(names.contains("بدر التركي"))
        assertTrue(names.contains("عبد الله الجهني"))
        assertTrue(names.contains("إدريس أبكر"))
        assertTrue(names.contains("وديع اليمني"))
        assertTrue(names.contains("خالد الجليل"))
    }

    @Test
    fun noorAlaAlDarbCatalog_includesBothScholarsAndAllTopics() {
        val scholars = NoorAlaAlDarbCatalog.entries.map { it.scholar }.toSet()
        assertTrue(scholars.contains(ScholarName.IBN_BAZ))
        assertTrue(scholars.contains(ScholarName.IBN_UTHAYMEEN))

        val topics = NoorAlaAlDarbCatalog.entries.map { it.topic }.toSet()
        assertTrue(topics.contains(ScholarTopic.PRAYER))
        assertTrue(topics.contains(ScholarTopic.FASTING))
        assertTrue(topics.contains(ScholarTopic.ADHKAR))
        assertTrue(topics.contains(ScholarTopic.TAFSIR))
    }

    @Test
    fun prayerCalculator_returnsFivePrayersWithOneNext() {
        val makkah = QuranCatalog.cities.first()
        val prayers = PrayerTimeCalculator.calculatePrayersForToday(
            city = makkah,
            enabledPrayers = setOf("fajr", "dhuhr", "asr", "maghrib", "isha")
        )
        assertEquals(5, prayers.size)
        assertEquals(1, prayers.count { it.isNext })
    }

    @Test
    fun echoDspProcessor_producesNonZeroEchoedSignal() {
        val processor = EchoDspProcessor(sampleRate = 44100)
        val input = ShortArray(1024) { i ->
            if (i < 256) (8000 * kotlin.math.sin(i * 0.1)).toInt().toShort() else 0
        }
        val output = ShortArray(1024)
        val level = processor.processBuffer(
            input = input,
            output = output,
            length = 1024,
            settings = EchoSettings(
                delayMs = 10,
                feedback = 0.5f,
                echoIntensity = 0.8f,
                micGain = 1.2f
            )
        )
        assertTrue(level > 0f)
        assertTrue(output.any { it.toInt() != 0 })
    }

    @Test
    fun notificationPicker_rotatesAyahHadithAndScholarBenefit() {
        val item0 = NotificationHelper.pickReminderItem(ReminderContentType.BOTH, 0)
        val item1 = NotificationHelper.pickReminderItem(ReminderContentType.BOTH, 1)
        val item2 = NotificationHelper.pickReminderItem(ReminderContentType.BOTH, 2)
        assertEquals("آية قرآنية", item0.title)
        assertEquals("حديث شريف", item1.title)
        assertTrue(item2.title.contains("فائدة"))
    }

    @Test
    fun encyclopediaCatalog_contains25ProphetsPrayersDuasAndHumanBodySigns() {
        val prophets = IslamicEncyclopediaCatalog.all25Prophets
        assertEquals(25, prophets.size)
        val prophetNames = prophets.map { it.name }
        assertTrue(prophetNames.any { it.contains("نوح") })
        assertTrue(prophetNames.any { it.contains("إبراهيم") })
        assertTrue(prophetNames.any { it.contains("يوسف") })
        assertTrue(prophetNames.any { it.contains("يونس") })
        assertTrue(prophetNames.any { it.contains("عيسى") })
        assertTrue(prophetNames.any { it.contains("محمد") })

        assertEquals(4, IslamicEncyclopediaCatalog.prayerGuides.size)
        val guideTitles = IslamicEncyclopediaCatalog.prayerGuides.joinToString(" ") { it.title }
        assertTrue(guideTitles.contains("الميت"))
        assertTrue(guideTitles.contains("الاستسقاء"))
        assertTrue(guideTitles.contains("العيد"))

        val duasText = IslamicEncyclopediaCatalog.situationalDuas.joinToString(" ") { it.occasionTitle }
        assertTrue(duasText.contains("الريح"))
        assertTrue(duasText.contains("المطر"))
        assertTrue(duasText.contains("جميل"))

        val bodyText = IslamicEncyclopediaCatalog.humanBodySigns.joinToString(" ") { it.countLabel }
        assertTrue(bodyText.contains("٣٦٠ مفصلاً"))
    }

    @Test
    fun seerahCatalog_coversFullPropheticBiographyAndQiblaCalculatorWorks() {
        val seerah = IslamicEncyclopediaCatalog.seerahChapters
        assertEquals(10, seerah.size)
        val combinedTitles = seerah.joinToString(" ") { it.eraTitle }
        assertTrue(combinedTitles.contains("المولد"))
        assertTrue(combinedTitles.contains("غار حراء"))
        assertTrue(combinedTitles.contains("الإسراء والمعراج"))
        assertTrue(combinedTitles.contains("الهجرة"))
        assertTrue(combinedTitles.contains("بدر"))
        assertTrue(combinedTitles.contains("فتح مكة"))
        assertTrue(combinedTitles.contains("حجة الوداع"))

        // Riyadh to Makkah Qibla bearing should be roughly WSW (~244 degrees)
        val qiblaFromRiyadh = PrayerTimeCalculator.calculateQiblaBearingDegrees(24.7136, 46.6753)
        assertTrue(qiblaFromRiyadh in 230.0..260.0)
        val distanceKm = PrayerTimeCalculator.calculateDistanceToMakkahKm(24.7136, 46.6753)
        assertTrue(distanceKm in 700..900)
    }

    @Test
    fun luhaidanFawzanCatalog_coversBothScholarsAndAllTopics() {
        val entries = com.example.data.LuhaidanFawzanCatalog.entries
        val scholars = entries.map { it.scholar }.toSet()
        assertTrue(scholars.contains(com.example.model.LuhaidanFawzanScholar.AL_LUHAIDAN))
        assertTrue(scholars.contains(com.example.model.LuhaidanFawzanScholar.AL_FAWZAN))

        val topics = entries.map { it.topic }.toSet()
        assertTrue(topics.contains(com.example.model.ScholarLessonTopic.AQEEDAH))
        assertTrue(topics.contains(com.example.model.ScholarLessonTopic.PRAYER))
        assertTrue(topics.contains(com.example.model.ScholarLessonTopic.FASTING))
        assertTrue(topics.contains(com.example.model.ScholarLessonTopic.MUAMALAT))
        assertTrue(topics.contains(com.example.model.ScholarLessonTopic.ADHKAR_ADAB))
    }

    @Test
    fun ummahLanguages_resolveAllStringsAndDirections() {
        val languages = com.example.model.AppLanguage.entries
        assertEquals(14, languages.size)
        assertEquals(14, languages.map { it.code }.toSet().size)

        val rtlCodes = setOf("ar", "ur", "fa", "ku")
        languages.forEach { lang ->
            assertEquals(lang.code in rtlCodes, lang.isRtl)
            assertTrue(lang.nativeName.isNotBlank())
            assertTrue(lang.arabicName.isNotBlank())
            assertTrue(lang.quranEdition.isNotBlank())

            val strings = com.example.localization.AppStringsCatalog.forLanguage(lang)
            assertTrue(strings.appTitle.isNotBlank())
            assertTrue(strings.chooseLanguage.isNotBlank())
            assertTrue(strings.tabEcho.isNotBlank())
            assertTrue(strings.tabReciters.isNotBlank())
            assertTrue(strings.tabWorship.isNotBlank())
            assertTrue(strings.tabEncyclopedia.isNotBlank())
            assertTrue(strings.tabAdhan.isNotBlank())
            assertTrue(strings.secNoorDarb.isNotBlank())
            assertTrue(strings.secHaramainMaps.isNotBlank())
            assertTrue(strings.secMyLocation.isNotBlank())
            assertTrue(strings.secPilgrimTranslator.isNotBlank())
            assertTrue(strings.secTelecomCarriers.isNotBlank())
            assertTrue(strings.secQuranEthicsCreation.isNotBlank())
            assertTrue(strings.secAdhkarSabahMasaa.isNotBlank())
            assertTrue(strings.secAngelsAndNations.isNotBlank())
            assertTrue(strings.secUmrah.isNotBlank())
            assertTrue(strings.secHajj.isNotBlank())
            assertTrue(strings.copyBenefit.isNotBlank())
            assertTrue(strings.shareWhatsApp.isNotBlank())
        }
    }

    @Test
    fun manasikCatalog_containsFullUmrahAndHajjGuides() {
        val umrah = com.example.data.ManasikCatalog.umrahSteps
        assertEquals(6, umrah.size)
        assertEquals(5, com.example.data.ManasikCatalog.mawaqitList.size)
        assertTrue(com.example.data.ManasikCatalog.umrahDuas.isNotEmpty())

        assertEquals(4, com.example.data.ManasikCatalog.hajjPillars.size)
        assertEquals(7, com.example.data.ManasikCatalog.hajjWajibs.size)
        assertEquals(3, com.example.model.HajjNusukType.entries.size)
        assertEquals(5, com.example.data.ManasikCatalog.hajjDays.size)
        assertTrue(com.example.data.ManasikCatalog.hajjDuas.isNotEmpty())
    }

    @Test
    fun appDeepLinkRouter_parsesUniversalAndCustomLinksAndBuildsDownloadUrl() {
        val expectedRealUrl =
            "https://ais-pre-yxxkcmyymihj5sxsukowho-746740838176.europe-west2.run.app"
        assertEquals(expectedRealUrl, APP_DOWNLOAD_URL)
        assertEquals(
            expectedRealUrl,
            com.example.util.AppDeepLinkRouter.resolveRealShareUrl("https://sadaquran.app/download")
        )
        assertEquals(
            expectedRealUrl,
            com.example.util.AppDeepLinkRouter.resolveRealShareUrl("https://...")
        )

        val surahTarget = com.example.util.AppDeepLinkRouter.parseComponents(
            scheme = "https",
            host = "ais-pre-yxxkcmyymihj5sxsukowho-746740838176.europe-west2.run.app",
            path = "/surah/18",
            queryTab = null,
            querySurah = null
        )
        assertEquals(com.example.util.DeepLinkTarget.Surah(18), surahTarget)

        val umrahTarget = com.example.util.AppDeepLinkRouter.parseComponents(
            scheme = "sadaquran",
            host = "umrah",
            path = "",
            queryTab = null,
            querySurah = null
        )
        assertEquals(
            com.example.util.DeepLinkTarget.Encyclopedia(com.example.model.EncyclopediaSection.UMRAH),
            umrahTarget
        )

        val hajjQueryTarget = com.example.util.AppDeepLinkRouter.parseComponents(
            scheme = "https",
            host = "ais-pre-yxxkcmyymihj5sxsukowho-746740838176.europe-west2.run.app",
            path = "/",
            queryTab = "hajj",
            querySurah = null
        )
        assertEquals(
            com.example.util.DeepLinkTarget.Encyclopedia(com.example.model.EncyclopediaSection.HAJJ),
            hajjQueryTarget
        )

        val directMessage = com.example.util.AppDeepLinkRouter.buildDirectShareMessage()
        assertTrue(directMessage.contains(expectedRealUrl))
        assertTrue(!directMessage.contains("sadaquran.app"))
        assertTrue(!directMessage.contains("play.google.com"))
    }

    @Test
    fun offlineQuranTextRepository_providesPreloadedSurahsOffline() = kotlinx.coroutines.runBlocking {
        val repo = com.example.data.QuranTextRepository(context = null)
        assertTrue(repo.offlineSurahCount.value >= 12)
        assertTrue(repo.isSurahAvailableOffline(1))
        assertTrue(repo.isSurahAvailableOffline(112))

        val fatihah = repo.getSurahAyahs(1)
        assertTrue(fatihah.isSuccess)
        assertEquals(7, fatihah.getOrNull()?.size)

        val tafsir = repo.getSurahTafsir(112)
        assertTrue(tafsir.isSuccess)
        assertEquals(4, tafsir.getOrNull()?.size)
    }

    @Test
    fun backgroundNotificationActions_andEchoPresets_areDistinctAndValid() {
        val actions = setOf(
            com.example.audio.QuranNotificationReceiver.ACTION_QURAN_TOGGLE,
            com.example.audio.QuranNotificationReceiver.ACTION_QURAN_NEXT,
            com.example.audio.QuranNotificationReceiver.ACTION_QURAN_PREV,
            com.example.audio.QuranNotificationReceiver.ACTION_QURAN_STOP,
            com.example.audio.QuranNotificationReceiver.ACTION_ECHO_NEXT_PRESET,
            com.example.audio.QuranNotificationReceiver.ACTION_ECHO_STEP_INTENSITY,
            com.example.audio.QuranNotificationReceiver.ACTION_ECHO_STOP
        )
        assertEquals(7, actions.size)

        val haram = EchoSettings.forPreset(com.example.model.EchoPreset.HARAM_HALL)
        val cave = EchoSettings.forPreset(com.example.model.EchoPreset.CALM_CAVE)
        assertTrue(haram.echoIntensity in 0f..1f)
        assertTrue(cave.reverbMix in 0f..1f)
    }

    @Test
    fun haramainMapsCatalog_includesNabawiRawdahGatesAndHaramLandmarks() {
        val nabawi = com.example.data.HaramainMapsCatalog.masjidNabawiPins
        val haram = com.example.data.HaramainMapsCatalog.masjidHaramPins

        assertTrue(nabawi.any { it.name.contains("الروضة الشريفة") })
        assertTrue(nabawi.any { it.name.contains("باب السلام") })
        assertTrue(nabawi.any { it.name.contains("باب الملك فهد") })
        assertTrue(nabawi.any { it.category == com.example.model.MapPointCategory.SECTION })

        assertTrue(haram.any { it.name.contains("الكعبة المشرفة") })
        assertTrue(haram.any { it.name.contains("الصفا") })
        assertTrue(haram.any { it.name.contains("المروة") })
        assertTrue(haram.any { it.name.contains("باب الملك عبد العزيز") })
        assertTrue(haram.any { it.name.contains("باب الملك عبد الله") })

        (nabawi + haram).forEach { pin ->
            assertTrue(pin.normX in 0f..1f)
            assertTrue(pin.normY in 0f..1f)
        }
    }

    @Test
    fun quranCreationAndEthicsCatalog_coversAllRequestedTopics() {
        val combined = com.example.data.QuranCreationAndEthicsCatalog.entries.joinToString(" ") {
            "${it.title} ${it.badge} ${it.quranEvidence} ${it.explanation}"
        }
        assertTrue(combined.contains("الوفاء"))
        assertTrue(combined.contains("الطيبة"))
        assertTrue(combined.contains("الصدقة"))
        assertTrue(combined.contains("الحب"))
        assertTrue(combined.contains("الخوف"))
        assertTrue(combined.contains("الكذب"))
        assertTrue(combined.contains("الخيانة"))
        assertTrue(combined.contains("التفرقة"))
        assertTrue(combined.contains("الشماتة"))
        assertTrue(combined.contains("الكلب"))
        assertTrue(combined.contains("الطيور") || combined.contains("الطير"))
        assertTrue(combined.contains("القطط"))
        assertTrue(combined.contains("خلق الكون"))
        assertTrue(combined.contains("خلق الإنسان"))
    }

    @Test
    fun qiblaCompass_anglesAndExtremeLatitude_workWithoutNaN() {
        val bearing = PrayerTimeCalculator.calculateQiblaBearingDegrees(24.7136, 46.6753)
        val relativeWhenFacing = PrayerTimeCalculator.qiblaArrowAngleDegrees(bearing, bearing)
        assertEquals(0.0, relativeWhenFacing, 0.01)
        assertTrue(PrayerTimeCalculator.isFacingQibla(bearing, bearing))

        // Wraparound check: 358 deg vs 2 deg = 4 deg apart -> aligned within 8 deg
        assertTrue(PrayerTimeCalculator.isFacingQibla(2.0, 358.0))
        assertTrue(!PrayerTimeCalculator.isFacingQibla(180.0, 10.0))

        // Extreme high latitude must never yield NaN or crash
        val polarCity = com.example.model.CityCoordinate("Polar", 89.9, 0.0, 0.0)
        val prayers = PrayerTimeCalculator.calculatePrayersForToday(polarCity, setOf("fajr"))
        assertEquals(5, prayers.size)
        assertTrue(prayers.all { it.timeFormatted.isNotBlank() && !it.timeFormatted.contains("NaN") })
        assertTrue(PrayerTimeCalculator.calculateDistanceToMakkahKm(-21.422487, -140.173794) >= 0)
    }

    @Test
    fun qrCodeGenerator_encodesDownloadUrlsIntoScannableSquareMatrix() {
        val realAppQr = com.example.util.QrCodeGenerator.encode(APP_DOWNLOAD_URL)
        assertTrue(realAppQr != null && realAppQr.size >= 21)
        assertTrue(realAppQr!!.darkModuleCount > 40)

        assertEquals(null, com.example.util.QrCodeGenerator.encode("   "))
    }

    @Test
    fun haramainAndEthics_includeSuicidePreventionAndHaramainGuidance() {
        val ethicsCombined = com.example.data.QuranCreationAndEthicsCatalog.entries.joinToString(" ") {
            "${it.title} ${it.badge} ${it.quranEvidence} ${it.explanation} ${it.practicalLesson}"
        }
        assertTrue(ethicsCombined.contains("الانتحار"))
        assertTrue(ethicsCombined.contains("شبابيك الفنادق"))
        assertTrue(ethicsCombined.contains("مكة"))
        assertTrue(ethicsCombined.contains("المدينة"))
        assertTrue(ethicsCombined.contains("الجنة"))

        val scholarCombined = NoorAlaAlDarbCatalog.entries.joinToString(" ") {
            "${it.title} ${it.questionOrVerse} ${it.answerText}"
        }
        assertTrue(scholarCombined.contains("الانتحار"))
        assertTrue(scholarCombined.contains("فنادق مكة والمدينة"))
    }

    @Test
    fun haramainCatalog_coversAllSevenSaudiKingsAndZamzamWell() {
        val zamzam = com.example.data.HaramainMapsCatalog.zamzamWellDetails
        assertEquals(6, zamzam.size)
        val zamzamText = zamzam.joinToString(" ") { "${it.title} ${it.detail} ${it.evidence}" }
        assertTrue(zamzamText.contains("هاجر"))
        assertTrue(zamzamText.contains("إسماعيل"))
        assertTrue(zamzamText.contains("زمزم"))

        val kings = com.example.data.HaramainMapsCatalog.saudiKingsExpansions
        assertEquals(7, kings.size)
        val kingNames = kings.joinToString(" ") { it.kingName }
        assertTrue(kingNames.contains("عبد العزيز"))
        assertTrue(kingNames.contains("سعود"))
        assertTrue(kingNames.contains("فيصل"))
        assertTrue(kingNames.contains("خالد"))
        assertTrue(kingNames.contains("فهد"))
        assertTrue(kingNames.contains("عبد الله"))
        assertTrue(kingNames.contains("سلمان"))
    }

    @Test
    fun locationHelper_distanceAndCompassAndStorageCodec_workCorrectly() {
        // Kaaba to nearby point (~1.5 km North)
        val distMeters = com.example.util.LocationRegionHelper.calculateDistanceMeters(
            21.4225, 39.8262,
            21.4360, 39.8262
        )
        assertTrue(distMeters in 1300.0..1700.0)
        assertEquals("450 متر", com.example.util.LocationRegionHelper.formatDistanceArabic(450.0))
        assertTrue(com.example.util.LocationRegionHelper.formatDistanceArabic(1500.0).contains("كم"))

        val bearingNorth = com.example.util.LocationRegionHelper.calculateBearingDegrees(
            21.4225, 39.8262,
            21.4360, 39.8262
        )
        assertEquals("شمال", com.example.util.LocationRegionHelper.arabicCompassDirection(bearingNorth))

        val original = listOf(
            com.example.model.SavedPilgrimSpot(
                id = "spot_1",
                name = "فندق دار التوحيد",
                categoryLabel = "فندق / سكن",
                notes = "الدور ٥\nغرفة ٥١٢ - قرب باب الملك فهد",
                latitude = 21.4211,
                longitude = 39.8240,
                photoFileName = "spot_123.jpg",
                savedAtMillis = 1_760_100_000_000L
            )
        )
        val encoded = com.example.data.PilgrimSpotStorageCodec.encodeList(original)
        val decoded = com.example.data.PilgrimSpotStorageCodec.decodeList(encoded)
        assertEquals(original, decoded)
    }

    @Test
    fun pilgrimTranslatorAndTelecomCatalog_andGlobalCities_workWorldwide() {
        val enResult = com.example.data.PilgrimTranslatorCatalog.translateOfflineOrNull(
            input = "أين ماء زمزم البارد؟",
            source = com.example.model.TranslatorLanguage.AR,
            target = com.example.model.TranslatorLanguage.EN
        )
        assertTrue(enResult != null && enResult.contains("Zamzam"))

        val urResult = com.example.data.PilgrimTranslatorCatalog.translateOfflineOrNull(
            input = "Where is the way to Al-Masjid Al-Haram?",
            source = com.example.model.TranslatorLanguage.EN,
            target = com.example.model.TranslatorLanguage.UR
        )
        assertTrue(urResult != null && urResult.contains("مسجد الحرام"))

        val carriers = com.example.data.TelecomCarriersCatalog.entries
        assertTrue(carriers.any { it.name.contains("سوا") && it.officialWebsiteUrl.startsWith("https://") })
        assertTrue(carriers.any { it.name.contains("موبايلي") && it.officialWebsiteUrl.startsWith("https://") })
        assertTrue(carriers.any { it.name.contains("زين") && it.officialWebsiteUrl.startsWith("https://") })
        assertTrue(carriers.any { it.region == com.example.model.TelecomCarrierRegion.GLOBAL_ESIM })

        val cityNames = QuranCatalog.cities.map { it.name }.toSet()
        assertTrue("لندن" in cityNames)
        assertTrue("نيويورك" in cityNames)
        assertTrue("جاكرتا" in cityNames)
        assertTrue("سيدني" in cityNames)

        val nyCity = QuranCatalog.cities.first { it.name == "نيويورك" }
        val nyPrayers = PrayerTimeCalculator.calculatePrayersForToday(nyCity, setOf("fajr", "dhuhr"))
        assertEquals(5, nyPrayers.size)

        val t1 = com.example.ui.MainViewModel.estimateBaseDownloadCount(1_760_000_000_000L)
        val t2 = com.example.ui.MainViewModel.estimateBaseDownloadCount(1_760_000_150_000L)
        assertTrue(t2 > t1)
    }

    @Test
    fun adhkarProphetsAngelsNationsAndDuaCatalogs_containRequestedContent() {
        val adhkar = com.example.data.AdhkarSabahMasaaCatalog.entries
        assertTrue(adhkar.size >= 10)
        val adhkarJoined = adhkar.joinToString(" ") { "${it.title} ${it.morningText} ${it.eveningText}" }
        assertTrue(adhkarJoined.contains("الكرسي"))
        assertTrue(adhkarJoined.contains("الفلق"))
        assertTrue(adhkarJoined.contains("أنت ربي"))

        assertEquals(5, com.example.data.ProphetStoriesCatalog.uluAlAzmMessengers.size)
        assertEquals(25, com.example.data.ProphetStoriesCatalog.detailsByNumber.size)
        val idris = com.example.data.ProphetStoriesCatalog.detailsByNumber.values.first { it.craftOrProfession.contains("الخياطة") }
        assertTrue(idris.storyNarrative.isNotBlank())
        val dawud = com.example.data.ProphetStoriesCatalog.detailsByNumber.values.first { it.craftOrProfession.contains("الحدادة") || it.craftOrProfession.contains("الدروع") }
        assertTrue(dawud.craftOrProfession.isNotBlank())

        val angels = com.example.data.AngelsAndNationsCatalog.angels
        val angelsText = angels.joinToString(" ") { "${it.name} ${it.assignedDuty}" }
        assertTrue(angelsText.contains("جبريل"))
        assertTrue(angelsText.contains("ميكائيل"))
        assertTrue(angelsText.contains("إسرافيل"))
        assertTrue(angelsText.contains("مَلَك الموت") || angelsText.contains("ملك الموت"))

        val nations = com.example.data.AngelsAndNationsCatalog.ancientNations
        val nationsText = nations.joinToString(" ") {
            "${it.nationName} ${it.prophetSent} ${it.civilizationAndHomes} ${it.punishmentSentByAllah}"
        }
        assertTrue(nationsText.contains("ثمود") && nationsText.contains("صالح") && nationsText.contains("الجبال"))
        assertTrue(nationsText.contains("عاد") && nationsText.contains("هود") && nationsText.contains("ريح"))

        val duaTimes = IslamicEncyclopediaCatalog.answeredDuaTimes
        assertTrue(duaTimes.size >= 5)
        assertTrue(duaTimes.joinToString(" ") { "${it.occasionTitle} ${it.duaText}" }.contains("السجود"))

        val ethicsIds = com.example.data.QuranCreationAndEthicsCatalog.entries.associateBy { it.id }
        val forty = ethicsIds["creation_age_forty"]
        assertTrue(forty != null && forty.quranReference.contains("الأحقاف") && forty.title.contains("الأربعين"))
        val speaksToAllah = ethicsIds["how_human_speaks_to_allah"]
        assertTrue(speaksToAllah != null && speaksToAllah.explanation.contains("يسمع") && speaksToAllah.explanation.contains("مناجاتك"))
    }

    @Test
    fun volumeBoostController_calculatesGainAndClampingCorrectly() {
        assertEquals(50, com.example.audio.AppVolumeBoostController.clampPercent(10))
        assertEquals(200, com.example.audio.AppVolumeBoostController.clampPercent(300))
        assertEquals(0.5f, com.example.audio.AppVolumeBoostController.computeScalarVolume(50), 0.01f)
        assertEquals(1.0f, com.example.audio.AppVolumeBoostController.computeScalarVolume(200), 0.01f)
        assertEquals(0, com.example.audio.AppVolumeBoostController.computeBoostMillibels(100))
        assertEquals(750, com.example.audio.AppVolumeBoostController.computeBoostMillibels(150))
        assertEquals(1500, com.example.audio.AppVolumeBoostController.computeBoostMillibels(200))
    }

    @Test
    fun appDocumentationHelper_buildsCompleteVerifiedCertificate() {
        assertTrue(com.example.util.AppDocumentationHelper.authenticatedSources.size >= 3)
        assertTrue(com.example.util.AppDocumentationHelper.privacyGuarantees.size >= 3)
        assertTrue(com.example.util.AppDocumentationHelper.documentedFeatures.size >= 5)

        val sha = com.example.util.AppDocumentationHelper.computeSha256Hex("sada_quran".toByteArray())
        assertTrue(sha.contains(":") && sha.length > 40)

        val cert = com.example.util.AppVerificationCertificate(
            appName = "صدى القرآن",
            applicationId = "com.aistudio.sadaquran.ymahdi",
            versionName = "1.0",
            versionCode = 1L,
            ownerName = "يوسف ناصر حمدان الأحمدي (صدقة جارية)",
            dedicationLine = "صدقة جارية عن أخي بندر ناصر",
            contactPhones = "0565911517 • 0565911414",
            contactEmail = "uu.221@live.com",
            signingSha256Fingerprint = sha,
            isSignatureValid = true,
            verifiedAtFormatted = "2026-12-03 • 12:00"
        )
        val docText = com.example.util.AppDocumentationHelper.buildFullDocumentationText(cert)
        assertTrue(docText.contains("صدى القرآن"))
        assertTrue(docText.contains("يوسف ناصر حمدان الأحمدي"))
        assertTrue(docText.contains("بندر ناصر"))
        assertTrue(docText.contains(sha))
        assertTrue(docText.contains("المصادر الشرعية"))
        assertTrue(docText.contains("الخصوصية والأمان"))
    }
}
