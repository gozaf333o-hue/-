package com.example.model

enum class HaramMosque(val label: String, val citySubtitle: String) {
    MASJID_NABAWI("المسجد النبوي الشريف", "المدينة المنورة — الروضة الشريفة والأبواب والأقسام"),
    MASJID_HARAM("المسجد الحرام", "مكة المكرمة — الكعبة والمسعى والأبواب والأقسام")
}

enum class MapPointCategory(val label: String) {
    ALL("الكل"),
    GATE("الأبواب والمداخل"),
    SACRED("الروضة والمعالم"),
    SECTION("الأقسام والخدمات")
}

data class HaramMapPin(
    val id: String,
    val mosque: HaramMosque,
    val category: MapPointCategory,
    val name: String,
    val gateOrZoneCode: String,
    val directionLabel: String,
    val normX: Float,
    val normY: Float,
    val summary: String,
    val guidanceNote: String
)

enum class QuranReflectionTopic(val label: String) {
    ALL("الكل"),
    VIRTUES("الوفاء والطيبة والصدقة"),
    LOVE_FEAR("المحبة والخوف وما يحبه الله"),
    FORBIDDEN("المحرمات ومخاطر الانتحار"),
    ANIMALS("الحيوانات والدواب والطيور والقطط"),
    CREATION("خلق الكون والإنسان")
}

data class QuranReflectionEntry(
    val id: String,
    val topic: QuranReflectionTopic,
    val badge: String,
    val title: String,
    val quranEvidence: String,
    val quranReference: String,
    val explanation: String,
    val practicalLesson: String
)

data class ZamzamFactEntry(
    val id: String,
    val badge: String,
    val title: String,
    val detail: String,
    val evidence: String
)

data class SaudiKingExpansionEntry(
    val id: String,
    val kingName: String,
    val reignPeriod: String,
    val expansionTitle: String,
    val makkahAchievements: List<String>,
    val madinahAchievements: List<String>,
    val notableLegacy: String
)

data class SavedPilgrimSpot(
    val id: String,
    val name: String,
    val categoryLabel: String,
    val notes: String,
    val latitude: Double,
    val longitude: Double,
    val photoFileName: String? = null,
    val savedAtMillis: Long = System.currentTimeMillis()
)

enum class TranslatorLanguage(
    val code: String,
    val speechLocaleTag: String,
    val nativeName: String,
    val arabicName: String
) {
    AR("ar", "ar-SA", "العربية", "العربية"),
    EN("en", "en-US", "English", "الإنجليزية"),
    UR("ur", "ur-PK", "اردو", "الأردية"),
    ID("id", "id-ID", "Bahasa Indonesia", "الإندونيسية"),
    TR("tr", "tr-TR", "Türkçe", "التركية"),
    FA("fa", "fa-IR", "فارسی", "الفارسية"),
    FR("fr", "fr-FR", "Français", "الفرنسية"),
    BN("bn", "bn-BD", "বাংলা", "البنغالية"),
    MS("ms", "ms-MY", "Bahasa Melayu", "الماليزية"),
    UZ("uz", "uz-UZ", "Oʻzbekcha", "الأوزبكية")
}

enum class TelecomCarrierRegion(val label: String) {
    ALL("الكل"),
    SAUDI("السعودية والحرمين (سوا وموبايلي وزين)"),
    ARAB_GULF("الخليج والعالم العربي"),
    GLOBAL_ESIM("شرائح السفر الدولية eSIM")
}

data class TelecomCarrierEntry(
    val id: String,
    val region: TelecomCarrierRegion,
    val name: String,
    val countryName: String,
    val badge: String,
    val officialWebsiteUrl: String,
    val simPackagesOrEsimUrl: String,
    val customerCareShortCode: String,
    val description: String
)

