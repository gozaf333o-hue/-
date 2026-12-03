package com.example.util

import android.net.Uri
import com.example.model.AppTab
import com.example.model.EncyclopediaSection

sealed class DeepLinkTarget {
    data class Tab(val tab: AppTab) : DeepLinkTarget()
    data class Encyclopedia(val section: EncyclopediaSection) : DeepLinkTarget()
    data class Surah(val surahNumber: Int) : DeepLinkTarget()
}

object AppDeepLinkRouter {

    const val ANDROID_PACKAGE_ID = "com.aistudio.sadaquran.ymahdi"
    const val UNIVERSAL_LINK_SCHEME = "https"
    const val UNIVERSAL_LINK_HOST = "ais-pre-yxxkcmyymihj5sxsukowho-746740838176.europe-west2.run.app"
    const val CUSTOM_APP_SCHEME = "sadaquran"

    /**
     * Real shared application URL for QR code and direct sharing.
     */
    const val REAL_APP_SHARE_URL =
        "https://ais-pre-yxxkcmyymihj5sxsukowho-746740838176.europe-west2.run.app"

    fun resolveRealShareUrl(customUrl: String? = null): String {
        val trimmed = customUrl?.trim().orEmpty()
        if (trimmed.isBlank() || trimmed == "https://..." || trimmed.contains("[")) {
            return REAL_APP_SHARE_URL
        }
        val lower = trimmed.lowercase()
        val isLegacyFake = lower.contains("sadaquran.app") ||
            lower.contains("play.google.com") ||
            lower.contains("192.168.") ||
            lower.contains("localhost")
        return if (isLegacyFake) REAL_APP_SHARE_URL else trimmed
    }

    fun buildDirectShareMessage(appUrl: String = REAL_APP_SHARE_URL): String {
        val realUrl = resolveRealShareUrl(appUrl)
        return buildString {
            appendLine("تطبيق صدى القرآن الكريم")
            appendLine(realUrl)
            appendLine()
            appendLine("اقرأ القرآن بصوتك واستمع لصدى تلاوتك، مع تلاوات لكبار القراء، ومناسك العمرة والحج، وفتاوى ودروس الشيخين ابن باز وابن عثيمين رحمهما الله، وتنبيهات الأذكار والأذان.")
            appendLine()
            appendLine("تصميم: يوسف ناصر حمدان الأحمدي (صدقة جارية)")
            append("صدقة جارية عن أخي بندر ناصر")
        }
    }

    fun parseUri(uri: Uri?): DeepLinkTarget? {
        if (uri == null) return null
        return parseComponents(
            scheme = uri.scheme,
            host = uri.host,
            path = uri.path,
            queryTab = uri.getQueryParameter("tab"),
            querySurah = uri.getQueryParameter("surah")
        )
    }

    fun parseComponents(
        scheme: String?,
        host: String?,
        path: String?,
        queryTab: String?,
        querySurah: String?
    ): DeepLinkTarget? {
        val normalizedScheme = scheme?.lowercase()?.trim() ?: return null
        if (normalizedScheme != CUSTOM_APP_SCHEME &&
            normalizedScheme != UNIVERSAL_LINK_SCHEME &&
            normalizedScheme != "http"
        ) {
            return null
        }

        val normalizedHost = host?.lowercase()?.trim().orEmpty()
        if ((normalizedScheme == UNIVERSAL_LINK_SCHEME || normalizedScheme == "http") &&
            normalizedHost != UNIVERSAL_LINK_HOST &&
            !normalizedHost.endsWith(".run.app")
        ) {
            return null
        }

        val surahFromQuery = querySurah?.toIntOrNull()?.takeIf { it in 1..114 }
        if (surahFromQuery != null) {
            return DeepLinkTarget.Surah(surahFromQuery)
        }

        val segments = path.orEmpty()
            .trim('/')
            .split('/')
            .filter { it.isNotBlank() }
            .map { it.lowercase() }

        if (normalizedScheme == CUSTOM_APP_SCHEME) {
            when (normalizedHost) {
                "surah" -> {
                    val number = segments.firstOrNull()?.toIntOrNull()?.takeIf { it in 1..114 }
                    if (number != null) return DeepLinkTarget.Surah(number)
                }
                "umrah" -> return DeepLinkTarget.Encyclopedia(EncyclopediaSection.UMRAH)
                "hajj" -> return DeepLinkTarget.Encyclopedia(EncyclopediaSection.HAJJ)
                "maps", "haramain", "nabawi" -> return DeepLinkTarget.Encyclopedia(EncyclopediaSection.HARAMAIN_MAPS)
                "location", "hotel", "spot" -> return DeepLinkTarget.Encyclopedia(EncyclopediaSection.MY_LOCATION)
                "translator", "translate" -> return DeepLinkTarget.Encyclopedia(EncyclopediaSection.PILGRIM_TRANSLATOR)
                "telecom", "sim", "esim", "stc", "mobily", "zain" -> return DeepLinkTarget.Encyclopedia(EncyclopediaSection.TELECOM_CARRIERS)
                "adhkar", "azkar", "sabah", "masaa" -> return DeepLinkTarget.Encyclopedia(EncyclopediaSection.ADHKAR_SABAH_MASAA)
                "prophets", "messengers", "anbiya" -> return DeepLinkTarget.Encyclopedia(EncyclopediaSection.PROPHETS)
                "angels", "nations", "thamud", "aad" -> return DeepLinkTarget.Encyclopedia(EncyclopediaSection.ANGELS_AND_NATIONS)
                "ethics", "creation", "animals" -> return DeepLinkTarget.Encyclopedia(EncyclopediaSection.QURAN_ETHICS_CREATION)
                "reciters" -> return DeepLinkTarget.Tab(AppTab.RECITERS)
                "worship", "tasbeeh" -> return DeepLinkTarget.Tab(AppTab.WORSHIP)
                "encyclopedia" -> return DeepLinkTarget.Tab(AppTab.ENCYCLOPEDIA)
                "adhan", "prayer" -> return DeepLinkTarget.Tab(AppTab.PRAYER_REMINDERS)
            }
        }

        if (segments.firstOrNull() == "surah") {
            val number = segments.getOrNull(1)?.toIntOrNull()?.takeIf { it in 1..114 }
            if (number != null) return DeepLinkTarget.Surah(number)
        }

        val routeToken = (queryTab ?: segments.lastOrNull())?.lowercase()?.trim()
        return when (routeToken) {
            "umrah" -> DeepLinkTarget.Encyclopedia(EncyclopediaSection.UMRAH)
            "hajj" -> DeepLinkTarget.Encyclopedia(EncyclopediaSection.HAJJ)
            "maps", "haramain", "nabawi" -> DeepLinkTarget.Encyclopedia(EncyclopediaSection.HARAMAIN_MAPS)
            "location", "hotel", "spot" -> DeepLinkTarget.Encyclopedia(EncyclopediaSection.MY_LOCATION)
            "translator", "translate" -> DeepLinkTarget.Encyclopedia(EncyclopediaSection.PILGRIM_TRANSLATOR)
            "telecom", "sim", "esim", "stc", "mobily", "zain" -> DeepLinkTarget.Encyclopedia(EncyclopediaSection.TELECOM_CARRIERS)
            "adhkar", "azkar", "sabah", "masaa" -> DeepLinkTarget.Encyclopedia(EncyclopediaSection.ADHKAR_SABAH_MASAA)
            "prophets", "messengers", "anbiya" -> DeepLinkTarget.Encyclopedia(EncyclopediaSection.PROPHETS)
            "angels", "nations", "thamud", "aad" -> DeepLinkTarget.Encyclopedia(EncyclopediaSection.ANGELS_AND_NATIONS)
            "ethics", "creation", "animals" -> DeepLinkTarget.Encyclopedia(EncyclopediaSection.QURAN_ETHICS_CREATION)
            "seerah" -> DeepLinkTarget.Encyclopedia(EncyclopediaSection.SEERAH)
            "echo", "quran" -> DeepLinkTarget.Tab(AppTab.ECHO)
            "reciters" -> DeepLinkTarget.Tab(AppTab.RECITERS)
            "worship", "tasbeeh" -> DeepLinkTarget.Tab(AppTab.WORSHIP)
            "encyclopedia" -> DeepLinkTarget.Tab(AppTab.ENCYCLOPEDIA)
            "adhan", "prayer", "prayer_reminders" -> DeepLinkTarget.Tab(AppTab.PRAYER_REMINDERS)
            else -> DeepLinkTarget.Tab(AppTab.ECHO)
        }
    }
}
