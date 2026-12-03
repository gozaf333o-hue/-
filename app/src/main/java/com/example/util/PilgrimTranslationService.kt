package com.example.util

import com.example.data.PilgrimTranslatorCatalog
import com.example.model.TranslatorLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

sealed class PilgrimTranslationResult {
    data class Success(
        val translatedText: String,
        val isOfflineDictionary: Boolean
    ) : PilgrimTranslationResult()

    data class Error(val message: String) : PilgrimTranslationResult()
}

object PilgrimTranslationService {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .build()
    }

    suspend fun translate(
        text: String,
        source: TranslatorLanguage,
        target: TranslatorLanguage
    ): PilgrimTranslationResult {
        val trimmed = text.trim()
        if (trimmed.isBlank()) {
            return PilgrimTranslationResult.Error("اكتب الجملة أو اضغط على الميكروفون للتحدث أولاً.")
        }
        if (source == target) {
            return PilgrimTranslationResult.Success(trimmed, isOfflineDictionary = true)
        }

        val offlineMatch = PilgrimTranslatorCatalog.translateOfflineOrNull(trimmed, source, target)
        if (!offlineMatch.isNullOrBlank()) {
            return PilgrimTranslationResult.Success(offlineMatch, isOfflineDictionary = true)
        }

        return withContext(Dispatchers.IO) {
            runCatching {
                val encodedQuery = URLEncoder.encode(trimmed, "UTF-8")
                val url =
                    "https://api.mymemory.translated.net/get?q=$encodedQuery&langpair=${source.code}|${target.code}"
                val request = Request.Builder()
                    .url(url)
                    .get()
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        return@withContext PilgrimTranslationResult.Error(
                            "تعذر الترجمة عبر الإنترنت حالياً (رمز ${response.code}). يمكنك استخدام العبارات السريعة بدون نت أدناه."
                        )
                    }
                    val bodyStr = response.body?.string().orEmpty()
                    val root = JSONObject(bodyStr)
                    val responseStatus = root.optInt("responseStatus", 200)
                    val translated = root.optJSONObject("responseData")
                        ?.optString("translatedText")
                        ?.trim()
                        .orEmpty()

                    if (responseStatus >= 400 || translated.isBlank()) {
                        return@withContext PilgrimTranslationResult.Error(
                            "لم يتم العثور على ترجمة فورية الآن. تحقق من اتصال الإنترنت أو اختر من عبارات الحجيج الجاهزة بدون نت."
                        )
                    }
                    PilgrimTranslationResult.Success(translated, isOfflineDictionary = false)
                }
            }.getOrElse {
                PilgrimTranslationResult.Error(
                    "لا يوجد اتصال بالإنترنت للترجمة الحرة الآن. العبارات الجاهزة بالأسفل تعمل بدون نت بالكامل."
                )
            }
        }
    }
}
