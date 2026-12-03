package com.example.model

enum class AppTab(val route: String, val label: String) {
    ECHO("echo", "القرآن والصدى"),
    RECITERS("reciters", "القراء"),
    WORSHIP("worship", "التسبيح والختمة"),
    ENCYCLOPEDIA("encyclopedia", "الموسوعة"),
    PRAYER_REMINDERS("prayer_reminders", "الأذان والمؤقت")
}

enum class EncyclopediaSection(val label: String) {
    NOOR_DARB("نور على الدرب"),
    HARAMAIN_MAPS("خرائط الحرمين"),
    MY_LOCATION("موقعي والفندق"),
    PILGRIM_TRANSLATOR("مترجم الحجيج"),
    TELECOM_CARRIERS("شركات الاتصالات والشرائح"),
    ADHKAR_SABAH_MASAA("أذكار الصباح والمساء"),
    PROPHETS("قصص الأنبياء وصناعاتهم"),
    ANGELS_AND_NATIONS("الملائكة والأقوام السابقة"),
    QURAN_ETHICS_CREATION("الأخلاق والخلق في القرآن"),
    UMRAH("صفة العمرة"),
    HAJJ("صفة الحج"),
    SEERAH("السيرة النبوية"),
    PRAYER_GUIDES("صفة الصلوات"),
    HUMAN_BODY("آيات جسم الإنسان")
}

enum class EchoPreset(val label: String) {
    HARAM_HALL("صدى الحرم"),
    CALM_CAVE("صدى الغار"),
    STUDIO_CLEAR("استوديو نقي"),
    MANUAL("ضبط يدوي")
}

data class EchoSettings(
    val delayMs: Int = 240,
    val feedback: Float = 0.45f,
    val reverbMix: Float = 0.60f,
    val echoIntensity: Float = 0.65f,
    val warmth: Float = 0.55f,
    val clarity: Float = 0.65f,
    val micGain: Float = 1.35f,
    val noiseGate: Float = 0.02f,
    val activePreset: EchoPreset = EchoPreset.HARAM_HALL
) {
    companion object {
        fun forPreset(preset: EchoPreset): EchoSettings = when (preset) {
            EchoPreset.HARAM_HALL -> EchoSettings(
                delayMs = 260,
                feedback = 0.48f,
                reverbMix = 0.68f,
                echoIntensity = 0.72f,
                warmth = 0.55f,
                clarity = 0.70f,
                micGain = 1.40f,
                noiseGate = 0.02f,
                activePreset = EchoPreset.HARAM_HALL
            )
            EchoPreset.CALM_CAVE -> EchoSettings(
                delayMs = 340,
                feedback = 0.54f,
                reverbMix = 0.50f,
                echoIntensity = 0.60f,
                warmth = 0.75f,
                clarity = 0.45f,
                micGain = 1.30f,
                noiseGate = 0.025f,
                activePreset = EchoPreset.CALM_CAVE
            )
            EchoPreset.STUDIO_CLEAR -> EchoSettings(
                delayMs = 110,
                feedback = 0.18f,
                reverbMix = 0.25f,
                echoIntensity = 0.25f,
                warmth = 0.45f,
                clarity = 0.85f,
                micGain = 1.25f,
                noiseGate = 0.03f,
                activePreset = EchoPreset.STUDIO_CLEAR
            )
            EchoPreset.MANUAL -> EchoSettings(activePreset = EchoPreset.MANUAL)
        }
    }
}

data class SurahMetadata(
    val number: Int,
    val arabicName: String,
    val ayahCount: Int,
    val revelationType: String
)

data class AyahText(
    val numberInSurah: Int,
    val text: String
)

data class AyahTafsir(
    val numberInSurah: Int,
    val tafsirText: String
)

data class Reciter(
    val id: String,
    val name: String,
    val title: String,
    val style: String,
    val serverBaseUrl: String
) {
    fun audioUrlForSurah(surahNumber: Int): String {
        val padded = surahNumber.toString().padStart(3, '0')
        return "$serverBaseUrl$padded.mp3"
    }
}

enum class ScholarName(val label: String) {
    ALL("الشيخان"),
    IBN_BAZ("الشيخ ابن باز"),
    IBN_UTHAYMEEN("الشيخ ابن عثيمين")
}

enum class ScholarTopic(val label: String) {
    ALL("الكل"),
    PRAYER("الصلاة"),
    FASTING("الصيام"),
    ADHKAR("الأذكار"),
    TAFSIR("تفسير الآيات")
}

data class ScholarEntry(
    val id: String,
    val scholar: ScholarName,
    val topic: ScholarTopic,
    val title: String,
    val questionOrVerse: String,
    val answerText: String,
    val reference: String,
    val audioUrl: String? = null
)

enum class ReminderContentType(val label: String) {
    AYAH("آية قرآنية"),
    HADITH("حديث نبوي"),
    SCHOLAR_BENEFIT("فائدة: ابن باز وابن عثيمين"),
    BOTH("متنوع (آية، حديث، فائدة)")
}

data class ReminderItem(
    val title: String,
    val body: String,
    val source: String,
    val isHadith: Boolean
)

data class ReminderSettings(
    val enabled: Boolean = false,
    val intervalMinutes: Int = 2,
    val contentType: ReminderContentType = ReminderContentType.BOTH
)

data class WorshipRemindersSettings(
    val duhaEnabled: Boolean = true,
    val duhaHour: Int = 8,
    val duhaMinute: Int = 30,
    val qiyamEnabled: Boolean = true,
    val qiyamHour: Int = 2,
    val qiyamMinute: Int = 30
)

data class TasbeehState(
    val selectedPhraseIndex: Int = 0,
    val currentCount: Int = 0,
    val totalCount: Int = 0,
    val targetCount: Int = 33
)

data class KhatmahState(
    val totalPagesRead: Int = 0,
    val pagesReadToday: Int = 0,
    val dailyGoalPages: Int = 10,
    val completedKhatmahs: Int = 0
) {
    companion object {
        const val TOTAL_MUSHAF_PAGES = 604
    }

    val progressFraction: Float
        get() = (totalPagesRead.toFloat() / TOTAL_MUSHAF_PAGES).coerceIn(0f, 1f)
}

data class PrayerGuide(
    val id: String,
    val title: String,
    val subtitle: String,
    val steps: List<String>,
    val rulingNote: String
)

data class SituationalDua(
    val id: String,
    val occasionTitle: String,
    val duaText: String,
    val source: String
)

data class HumanBodySign(
    val id: String,
    val organTitle: String,
    val countLabel: String,
    val detail: String,
    val quranOrHadith: String
)

data class ProphetInfo(
    val number: Int,
    val name: String,
    val title: String,
    val commandFromAllah: String,
    val quranReference: String
)

enum class DhikrTimeFilter(val label: String) {
    MORNING("أذكار الصباح"),
    EVENING("أذكار المساء")
}

data class MorningEveningDhikr(
    val id: String,
    val title: String,
    val morningText: String,
    val eveningText: String = morningText,
    val repeatCount: Int,
    val virtueNote: String,
    val source: String
)

data class ProphetStoryDetail(
    val number: Int,
    val craftOrProfession: String,
    val storyNarrative: String,
    val keyLesson: String
)

data class AngelProfile(
    val id: String,
    val name: String,
    val title: String,
    val assignedDuty: String,
    val evidenceNote: String
)

data class AncientNationRecord(
    val id: String,
    val nationName: String,
    val prophetSent: String,
    val civilizationAndHomes: String,
    val sinAndRejection: String,
    val punishmentSentByAllah: String,
    val quranReference: String
)

data class SeerahChapter(
    val number: Int,
    val eraTitle: String,
    val periodLabel: String,
    val summary: String,
    val keyEvents: List<String>,
    val lessonsAndEvidence: String
)

data class ManasikStep(
    val id: String,
    val orderNumber: Int,
    val title: String,
    val badge: String,
    val summary: String,
    val details: List<String>,
    val duaOrDhikr: String,
    val sourceNote: String
)

data class MeeqatInfo(
    val id: String,
    val name: String,
    val forWhom: String,
    val distanceNote: String
)

enum class HajjNusukType(
    val title: String,
    val badge: String,
    val ihramWording: String,
    val description: String,
    val hadyRuling: String
) {
    TAMATTU(
        title = "حج التمتع",
        badge = "الأفضل لغير سائق الهدي",
        ihramWording = "«لَبَّيْكَ اللَّهُمَّ عُمْرَةً» (وفي اليوم الثامن: «لَبَّيْكَ اللَّهُمَّ حَجًّا»)",
        description = "يحرم بالعمرة وحدها في أشهر الحج، فيطوف ويسعى ويقصر ويتحلل تحللاً كاملاً، ثم يحرم بالحج من مكانه يوم التروية (٨ ذو الحجة).",
        hadyRuling = "يجب عليه هدي التمتع (شاة أو سُبع بدنة/بقرة)، فإن لم يجد صام ٣ أيام في الحج و٧ إذا رجع."
    ),
    QIRAN(
        title = "حج القِران",
        badge = "لمن ساق الهدي",
        ihramWording = "«لَبَّيْكَ اللَّهُمَّ عُمْرَةً وَحَجًّا»",
        description = "يحرم بالعمرة والحج معاً من الميقات، ويبقى على إحرامه بعد طواف القدوم وسعي الحج حتى يتحلل يوم النحر بعد رمي جمرة العقبة والحلق.",
        hadyRuling = "يجب عليه هدي القِران كالمتمتع، ولا يكفي عنه طواف وسعي واحد إلا للحج والعمرة معاً."
    ),
    IFRAD(
        title = "حج الإفراد",
        badge = "بدون هدي واجب",
        ihramWording = "«لَبَّيْكَ اللَّهُمَّ حَجًّا»",
        description = "يحرم بالحج وحده من الميقات، ويؤدي أعمال الحج كاملة ويبقى محرماً حتى يوم النحر دون أن يسبقه بعمرة.",
        hadyRuling = "لا يجب عليه هدي (ولا بأس أن يهدي تطوعاً)."
    )
}

data class HajjDayGuide(
    val id: String,
    val dayNumber: Int,
    val dateLabel: String,
    val title: String,
    val summary: String,
    val steps: List<String>,
    val keyDua: String,
    val rulingNote: String
)

data class ManasikDua(
    val id: String,
    val title: String,
    val arabicText: String,
    val occasion: String,
    val source: String
)

data class CityCoordinate(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneOffsetHours: Double,
    val isGpsDetected: Boolean = false
)

data class PreAdhanSettings(
    val enabled: Boolean = true,
    val minutesBefore: Int = 2
)

data class PrayerTimeEntry(
    val id: String,
    val arabicName: String,
    val timeFormatted: String,
    val epochMillis: Long,
    val isNext: Boolean,
    val alarmEnabled: Boolean
)

enum class AdhanPlaybackPhase(val statusLabel: String) {
    IDLE("جاهز للتذكير"),
    PRE_ADHAN_WUDU("تنبيه الوضوء قبل الأذان"),
    SPEAKING_HADITH("الآن: قراءة حديث شريف عن النبي ﷺ"),
    PLAYING_ADHAN("الآن: رفع الأذان")
}

enum class LuhaidanFawzanScholar(
    val tabTitle: String,
    val shortName: String,
    val bioTitle: String,
    val bioText: String
) {
    AL_LUHAIDAN(
        tabTitle = "الشيخ صالح بن محمد اللحيدان (رحمه الله)",
        shortName = "الشيخ صالح اللحيدان رحمه الله",
        bioTitle = "نبذة مختصرة عن فضيلة الشيخ صالح بن محمد اللحيدان رحمه الله",
        bioText = "عالم جليل وقاضٍ وفقيه، عضو هيئة كبار العلماء ورئيس مجلس القضاء الأعلى سابقاً (١٣٥٠هـ – ١٤٤٣هـ). اشتهر بعلمه الغزير في الحديث والفقه والعقيدة، ودروسه المؤثرة في المسجد الحرام، ومواعظه المؤصلة، وفتاواه المباركة في برنامج «نور على الدرب»."
    ),
    AL_FAWZAN(
        tabTitle = "الشيخ صالح بن فوزان الفوزان (حفظه الله)",
        shortName = "الشيخ صالح الفوزان حفظه الله",
        bioTitle = "نبذة مختصرة عن فضيلة الشيخ صالح بن فوزان الفوزان حفظه الله",
        bioText = "عالم وفقيه ومُحقق في العقيدة والفقه، عضو هيئة كبار العلماء وعضو اللجنة الدائمة للبحوث العلمية والإفتاء (وُلد ١٣٥٤هـ). له شروحات علمية رصينة في كتب التوحيد والعقيدة، وكتابه الشهير «الملخص الفقهي»، وفتاوى نافعة في أبواب الدين كافة."
    )
}

enum class ScholarLessonTopic(val label: String) {
    ALL("الكل"),
    AQEEDAH("العقيدة"),
    PRAYER("الصلاة"),
    FASTING("الصيام"),
    MUAMALAT("المعاملات"),
    ADHKAR_ADAB("الأذكار والآداب")
}

data class LuhaidanFawzanEntry(
    val id: String,
    val scholar: LuhaidanFawzanScholar,
    val topic: ScholarLessonTopic,
    val categoryBadge: String,
    val title: String,
    val questionOrTopic: String,
    val contentText: String,
    val reference: String,
    val audioTitle: String,
    val audioDurationLabel: String,
    val audioUrl: String? = null
)

data class AyahTranslation(
    val numberInSurah: Int,
    val translatedText: String
)

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val arabicName: String,
    val regionLabel: String,
    val isRtl: Boolean,
    val quranEdition: String
) {
    AR("ar", "العربية", "العربية", "العالم العربي", true, "quran-uthmani"),
    EN("en", "English", "الإنجليزية", "عالمي", false, "en.sahih"),
    UR("ur", "اردو", "الأردية", "باكستان والهند", true, "ur.jalandhry"),
    ID("id", "Bahasa Indonesia", "الإندونيسية", "إندونيسيا", false, "id.indonesian"),
    TR("tr", "Türkçe", "التركية", "تركيا", false, "tr.diyanet"),
    FA("fa", "فارسی", "الفارسية", "إيران وأفغانستان", true, "fa.makarem"),
    FR("fr", "Français", "الفرنسية", "أفريقيا وأوروبا", false, "fr.hamidullah"),
    BN("bn", "বাংলা", "البنغالية", "بنغلاديش", false, "bn.bengali"),
    MS("ms", "Bahasa Melayu", "الماليزية", "ماليزيا وبروناي", false, "ms.basmeih"),
    SW("sw", "Kiswahili", "السواحيلية", "شرق أفريقيا", false, "sw.barwani"),
    HA("ha", "Hausa", "الهوسا", "غرب أفريقيا", false, "ha.gumi"),
    KU("ku", "کوردی", "الكردية", "كردستان", true, "ku.asan"),
    SO("so", "Soomaali", "الصومالية", "الصومال", false, "so.abduh"),
    UZ("uz", "Oʻzbekcha", "الأوزبكية", "آسيا الوسطى", false, "uz.sodik");

    companion object {
        fun fromCode(code: String?): AppLanguage {
            return entries.find { it.code.equals(code, ignoreCase = true) } ?: AR
        }
    }
}
