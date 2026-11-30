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
}
