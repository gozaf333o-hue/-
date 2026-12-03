package com.example.data

import android.content.Context
import com.example.model.AyahTafsir
import com.example.model.AyahText
import com.example.model.AyahTranslation
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.io.File
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class SurahApiResponse(
    val code: Int,
    val status: String,
    val data: SurahApiData?
)

@JsonClass(generateAdapter = true)
data class SurahApiData(
    val number: Int,
    val name: String,
    val ayahs: List<SurahApiAyah>
)

@JsonClass(generateAdapter = true)
data class SurahApiAyah(
    val numberInSurah: Int,
    val text: String
)

@JsonClass(generateAdapter = true)
data class FullQuranApiResponse(
    val code: Int,
    val status: String,
    val data: FullQuranData?
)

@JsonClass(generateAdapter = true)
data class FullQuranData(
    val surahs: List<SurahApiData>
)

@JsonClass(generateAdapter = true)
data class EditionLookupResponse(
    val code: Int,
    val status: String,
    val data: List<EditionItem>?
)

@JsonClass(generateAdapter = true)
data class EditionItem(
    val identifier: String,
    val language: String,
    val name: String,
    val englishName: String,
    val format: String,
    val type: String
)

interface QuranCloudApi {
    @GET("v1/surah/{surahNumber}/quran-uthmani")
    suspend fun getSurah(@Path("surahNumber") surahNumber: Int): SurahApiResponse

    @GET("v1/surah/{surahNumber}/ar.muyassar")
    suspend fun getSurahTafsir(@Path("surahNumber") surahNumber: Int): SurahApiResponse

    @GET("v1/quran/quran-uthmani")
    suspend fun getFullQuran(): FullQuranApiResponse

    @GET("v1/quran/ar.muyassar")
    suspend fun getFullQuranTafsir(): FullQuranApiResponse

    @GET("v1/surah/{surahNumber}/{edition}")
    suspend fun getSurahByEdition(
        @Path("surahNumber") surahNumber: Int,
        @Path("edition") edition: String
    ): SurahApiResponse

    @GET("v1/edition")
    suspend fun getEditionsByLanguage(
        @Query("format") format: String = "text",
        @Query("language") language: String
    ): EditionLookupResponse
}

class QuranTextRepository(context: Context? = null) {

    private val offlineDir: File? = context?.applicationContext?.filesDir?.let {
        File(it, "offline_quran_texts").apply { mkdirs() }
    }

    private val cache = mutableMapOf<Int, List<AyahText>>()
    private val tafsirCache = mutableMapOf<Int, List<AyahTafsir>>()
    private val translationCache = mutableMapOf<Pair<Int, String>, List<AyahTranslation>>()
    private val resolvedEditionCache = mutableMapOf<String, String>()

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val ayahListAdapter: JsonAdapter<List<SurahApiAyah>> by lazy {
        val type = Types.newParameterizedType(List::class.java, SurahApiAyah::class.java)
        moshi.adapter(type)
    }

    private val api: QuranCloudApi by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl("https://api.alquran.cloud/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(QuranCloudApi::class.java)
    }

    private val _offlineSurahCount = MutableStateFlow(computeOfflineSurahCount())
    val offlineSurahCount: StateFlow<Int> = _offlineSurahCount.asStateFlow()

    fun isSurahAvailableOffline(surahNumber: Int): Boolean {
        if (QuranCatalog.preloadedSurahTexts.containsKey(surahNumber)) return true
        if (cache.containsKey(surahNumber)) return true
        val file = surahDiskFile(surahNumber)
        return file != null && file.exists() && file.length() > 10L
    }

    private fun computeOfflineSurahCount(): Int {
        return (1..114).count { num ->
            QuranCatalog.preloadedSurahTexts.containsKey(num) ||
                (surahDiskFile(num)?.let { it.exists() && it.length() > 10L } == true)
        }
    }

    suspend fun getSurahAyahs(surahNumber: Int): Result<List<AyahText>> = withContext(Dispatchers.IO) {
        QuranCatalog.preloadedSurahTexts[surahNumber]?.let {
            return@withContext Result.success(it)
        }
        cache[surahNumber]?.let {
            return@withContext Result.success(it)
        }
        readSurahFromDisk(surahNumber)?.let { diskAyahs ->
            cache[surahNumber] = diskAyahs
            return@withContext Result.success(diskAyahs)
        }
        return@withContext try {
            val response = api.getSurah(surahNumber)
            val ayahs = response.data?.ayahs?.map { AyahText(it.numberInSurah, it.text) }
            if (!ayahs.isNullOrEmpty()) {
                cache[surahNumber] = ayahs
                saveSurahToDisk(surahNumber, ayahs)
                _offlineSurahCount.value = computeOfflineSurahCount()
                Result.success(ayahs)
            } else {
                Result.failure(IllegalStateException("لم يتم العثور على آيات السورة"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSurahTafsir(surahNumber: Int): Result<List<AyahTafsir>> = withContext(Dispatchers.IO) {
        tafsirCache[surahNumber]?.let {
            return@withContext Result.success(it)
        }
        readTafsirFromDisk(surahNumber)?.let { diskTafsir ->
            tafsirCache[surahNumber] = diskTafsir
            return@withContext Result.success(diskTafsir)
        }
        offlineTafsirs[surahNumber]?.let {
            return@withContext Result.success(it)
        }
        return@withContext try {
            val response = api.getSurahTafsir(surahNumber)
            val tafsirs = response.data?.ayahs?.map { AyahTafsir(it.numberInSurah, it.text) }
            if (!tafsirs.isNullOrEmpty()) {
                tafsirCache[surahNumber] = tafsirs
                saveTafsirToDisk(surahNumber, tafsirs)
                Result.success(tafsirs)
            } else {
                Result.failure(IllegalStateException("تعذر تحميل التفسير"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSurahTranslation(
        surahNumber: Int,
        preferredEdition: String,
        languageCode: String
    ): Result<List<AyahTranslation>> = withContext(Dispatchers.IO) {
        if (languageCode.equals("ar", ignoreCase = true)) {
            return@withContext Result.success(emptyList())
        }
        val activeEdition = resolvedEditionCache[languageCode] ?: preferredEdition
        translationCache[surahNumber to activeEdition]?.let {
            return@withContext Result.success(it)
        }
        readTranslationFromDisk(surahNumber, languageCode)?.let { diskTrans ->
            translationCache[surahNumber to activeEdition] = diskTrans
            return@withContext Result.success(diskTrans)
        }
        if (surahNumber == 1) {
            offlineFatihahTranslations[languageCode]?.let {
                return@withContext Result.success(it)
            }
        }
        return@withContext try {
            val primaryResult = runCatching {
                api.getSurahByEdition(surahNumber, activeEdition)
            }.getOrNull()
            val primaryList = primaryResult?.data?.ayahs?.map {
                AyahTranslation(it.numberInSurah, it.text)
            }
            if (!primaryList.isNullOrEmpty()) {
                translationCache[surahNumber to activeEdition] = primaryList
                saveTranslationToDisk(surahNumber, languageCode, primaryList)
                Result.success(primaryList)
            } else {
                val editionsResp = api.getEditionsByLanguage("text", languageCode)
                val fallbackEdition = editionsResp.data
                    ?.firstOrNull { it.type.equals("translation", ignoreCase = true) }
                    ?.identifier
                    ?: editionsResp.data?.firstOrNull()?.identifier
                if (fallbackEdition != null) {
                    resolvedEditionCache[languageCode] = fallbackEdition
                    val fallbackResp = api.getSurahByEdition(surahNumber, fallbackEdition)
                    val fallbackList = fallbackResp.data?.ayahs?.map {
                        AyahTranslation(it.numberInSurah, it.text)
                    }
                    if (!fallbackList.isNullOrEmpty()) {
                        translationCache[surahNumber to fallbackEdition] = fallbackList
                        saveTranslationToDisk(surahNumber, languageCode, fallbackList)
                        return@withContext Result.success(fallbackList)
                    }
                }
                Result.failure(IllegalStateException("Translation unavailable"))
            }
        } catch (e: Exception) {
            if (surahNumber == 1) {
                offlineFatihahTranslations[languageCode]?.let {
                    return@withContext Result.success(it)
                }
            }
            Result.failure(e)
        }
    }

    /**
     * Downloads all 114 Surahs (and optionally Tafsir) to persistent storage so the entire Holy Quran
     * runs 100% offline. Uses the fast single-request QuranCloud endpoint first, falling back to per-surah requests.
     */
    suspend fun downloadAllSurahsOffline(
        onProgress: (completed: Int, total: Int) -> Unit = { _, _ -> }
    ): Result<Int> = withContext(Dispatchers.IO) {
        if (computeOfflineSurahCount() >= 114) {
            _offlineSurahCount.value = 114
            onProgress(114, 114)
            return@withContext Result.success(114)
        }

        // Fast bulk download of entire Uthmani Mushaf in 1 request
        val bulkSuccess = runCatching {
            val fullResp = api.getFullQuran()
            val surahs = fullResp.data?.surahs.orEmpty()
            if (surahs.size == 114) {
                surahs.forEachIndexed { idx, sData ->
                    val ayahs = sData.ayahs.map { AyahText(it.numberInSurah, it.text) }
                    cache[sData.number] = ayahs
                    saveSurahToDisk(sData.number, ayahs)
                    if (idx % 12 == 0 || idx == 113) {
                        onProgress(idx + 1, 114)
                    }
                }
                true
            } else {
                false
            }
        }.getOrDefault(false)

        if (bulkSuccess) {
            // Also fetch full Tafsir quietly in background
            runCatching {
                val tafsirResp = api.getFullQuranTafsir()
                tafsirResp.data?.surahs?.forEach { sData ->
                    val tafsirs = sData.ayahs.map { AyahTafsir(it.numberInSurah, it.text) }
                    tafsirCache[sData.number] = tafsirs
                    saveTafsirToDisk(sData.number, tafsirs)
                }
            }
            val count = computeOfflineSurahCount()
            _offlineSurahCount.value = count
            onProgress(count, 114)
            return@withContext Result.success(count)
        }

        // Per-surah fallback
        var saved = 0
        for (num in 1..114) {
            if (!isSurahAvailableOffline(num)) {
                val res = getSurahAyahs(num)
                if (res.isSuccess) saved++
            } else {
                saved++
            }
            if (num % 5 == 0 || num == 114) {
                onProgress(computeOfflineSurahCount(), 114)
            }
        }
        val finalCount = computeOfflineSurahCount()
        _offlineSurahCount.value = finalCount
        if (finalCount > 12) Result.success(finalCount)
        else Result.failure(IllegalStateException("تعذر تنزيل المصحف حالياً، تحقق من اتصال الإنترنت"))
    }

    private fun surahDiskFile(surahNumber: Int): File? =
        offlineDir?.let { File(it, "surah_$surahNumber.json") }

    private fun tafsirDiskFile(surahNumber: Int): File? =
        offlineDir?.let { File(it, "tafsir_$surahNumber.json") }

    private fun transDiskFile(surahNumber: Int, langCode: String): File? =
        offlineDir?.let { File(it, "trans_${surahNumber}_$langCode.json") }

    private fun saveSurahToDisk(surahNumber: Int, ayahs: List<AyahText>) {
        val file = surahDiskFile(surahNumber) ?: return
        runCatching {
            val dto = ayahs.map { SurahApiAyah(it.numberInSurah, it.text) }
            file.writeText(ayahListAdapter.toJson(dto))
        }
    }

    private fun readSurahFromDisk(surahNumber: Int): List<AyahText>? {
        val file = surahDiskFile(surahNumber) ?: return null
        if (!file.exists()) return null
        return runCatching {
            ayahListAdapter.fromJson(file.readText())?.map { AyahText(it.numberInSurah, it.text) }
        }.getOrNull()?.takeIf { it.isNotEmpty() }
    }

    private fun saveTafsirToDisk(surahNumber: Int, tafsirs: List<AyahTafsir>) {
        val file = tafsirDiskFile(surahNumber) ?: return
        runCatching {
            val dto = tafsirs.map { SurahApiAyah(it.numberInSurah, it.tafsirText) }
            file.writeText(ayahListAdapter.toJson(dto))
        }
    }

    private fun readTafsirFromDisk(surahNumber: Int): List<AyahTafsir>? {
        val file = tafsirDiskFile(surahNumber) ?: return null
        if (!file.exists()) return null
        return runCatching {
            ayahListAdapter.fromJson(file.readText())?.map { AyahTafsir(it.numberInSurah, it.text) }
        }.getOrNull()?.takeIf { it.isNotEmpty() }
    }

    private fun saveTranslationToDisk(
        surahNumber: Int,
        langCode: String,
        translations: List<AyahTranslation>
    ) {
        val file = transDiskFile(surahNumber, langCode) ?: return
        runCatching {
            val dto = translations.map { SurahApiAyah(it.numberInSurah, it.translatedText) }
            file.writeText(ayahListAdapter.toJson(dto))
        }
    }

    private fun readTranslationFromDisk(surahNumber: Int, langCode: String): List<AyahTranslation>? {
        val file = transDiskFile(surahNumber, langCode) ?: return null
        if (!file.exists()) return null
        return runCatching {
            ayahListAdapter.fromJson(file.readText())?.map { AyahTranslation(it.numberInSurah, it.text) }
        }.getOrNull()?.takeIf { it.isNotEmpty() }
    }

    companion object {
        private val offlineFatihahTranslations: Map<String, List<AyahTranslation>> = mapOf(
            "en" to listOf(
                AyahTranslation(1, "In the name of Allah, the Entirely Merciful, the Especially Merciful."),
                AyahTranslation(2, "[All] praise is [due] to Allah, Lord of the worlds -"),
                AyahTranslation(3, "The Entirely Merciful, the Especially Merciful,"),
                AyahTranslation(4, "Sovereign of the Day of Recompense."),
                AyahTranslation(5, "It is You we worship and You we ask for help."),
                AyahTranslation(6, "Guide us to the straight path -"),
                AyahTranslation(7, "The path of those upon whom You have bestowed favor, not of those who have evoked [Your] anger or of those who are astray.")
            ),
            "ur" to listOf(
                AyahTranslation(1, "شروع اللہ کے نام سے جو بڑا مہربان نہایت رحم والا ہے۔"),
                AyahTranslation(2, "سب تعریف اللہ ہی کے لیے ہے جو تمام جہانوں کا پالنے والا ہے۔"),
                AyahTranslation(3, "بڑا مہربان نہایت رحم والا۔"),
                AyahTranslation(4, "بدلے کے دن (قیامت) کا مالک ہے۔"),
                AyahTranslation(5, "ہم تیری ہی عبادت کرتے ہیں اور تجھی سے مدد مانگتے ہیں۔"),
                AyahTranslation(6, "ہمیں سیدھے راستے پر چلا۔"),
                AyahTranslation(7, "ان لوگوں کے راستے پر جن پر تو نے انعام کیا، نہ ان کے جن پر غضب کیا گیا اور نہ گمراہوں کے۔")
            ),
            "id" to listOf(
                AyahTranslation(1, "Dengan menyebut nama Allah Yang Maha Pemurah lagi Maha Penyayang."),
                AyahTranslation(2, "Segala puji bagi Allah, Tuhan semesta alam."),
                AyahTranslation(3, "Maha Pemurah lagi Maha Penyayang."),
                AyahTranslation(4, "Yang menguasai di Hari Pembalasan."),
                AyahTranslation(5, "Hanya Engkaulah yang kami sembah, dan hanya kepada Engkaulah kami meminta pertolongan."),
                AyahTranslation(6, "Tunjukilah kami jalan yang lurus,"),
                AyahTranslation(7, "(yaitu) Jalan orang-orang yang telah Engkau beri nikmat kepada mereka; bukan (jalan) mereka yang dimurkai dan bukan (pula jalan) mereka yang sesat.")
            ),
            "tr" to listOf(
                AyahTranslation(1, "Rahmân ve Rahîm olan Allah'ın adıyla."),
                AyahTranslation(2, "Hamd, Âlemlerin Rabbi Allah'a mahsustur."),
                AyahTranslation(3, "O, Rahmân'dır ve Rahîm'dir."),
                AyahTranslation(4, "Din (hesap) gününün sahibidir."),
                AyahTranslation(5, "Ancak sana kulluk eder ve yalnız senden yardım dileriz."),
                AyahTranslation(6, "Bizi dosdoğru yola ilet;"),
                AyahTranslation(7, "Kendilerine nimet verdiklerinin yoluna; gazaba uğrayanların ve sapıtanların yoluna değil.")
            ),
            "fa" to listOf(
                AyahTranslation(1, "به نام خداوند بخشنده مهربان."),
                AyahTranslation(2, "ستایش مخصوص خداوندی است که پروردگار جهانیان است."),
                AyahTranslation(3, "بخشنده و مهربان."),
                AyahTranslation(4, "مالک روز جزا."),
                AyahTranslation(5, "تنها تو را می‌پرستیم و تنها از تو یاری می‌جوییم."),
                AyahTranslation(6, "ما را به راه راست هدایت فرما."),
                AyahTranslation(7, "راه کسانی که به آنان نعمت دادی، نه راه غضب‌شدگان و نه گمراهان.")
            ),
            "fr" to listOf(
                AyahTranslation(1, "Au nom d'Allah, le Tout Miséricordieux, le Très Miséricordieux."),
                AyahTranslation(2, "Louange à Allah, Seigneur de l'univers."),
                AyahTranslation(3, "Le Tout Miséricordieux, le Très Miséricordieux,"),
                AyahTranslation(4, "Maître du Jour de la rétribution."),
                AyahTranslation(5, "C'est Toi [Seul] que nous adorons, et c'est Toi [Seul] dont nous implorons secours."),
                AyahTranslation(6, "Guide-nous dans le droit chemin,"),
                AyahTranslation(7, "le chemin de ceux que Tu as comblés de faveurs, non pas de ceux qui ont encouru Ta colère, ni des égarés.")
            ),
            "bn" to listOf(
                AyahTranslation(1, "পরম করুণাময় অসীম দয়ালু আল্লাহর নামে শুরু করছি।"),
                AyahTranslation(2, "যাবতীয় প্রশংসা জগতসমূহের প্রতিপালক আল্লাহরই জন্য।"),
                AyahTranslation(3, "যিনি পরম করুণাময়, অতি দয়ালু।"),
                AyahTranslation(4, "প্রতিফল দিবসের মালিক।"),
                AyahTranslation(5, "আমরা কেবল আপনারই ইবাদত করি এবং আপনারই নিকট সাহায্য প্রার্থনা করি।"),
                AyahTranslation(6, "আমাদেরকে সরল পথ প্রদর্শন করুন।"),
                AyahTranslation(7, "তাদের পথ, যাদেরকে আপনি অনুগ্রহ দান করেছেন; তাদের পথ নয় যারা অভিশপ্ত ও পথভ্রষ্ট।")
            ),
            "ms" to listOf(
                AyahTranslation(1, "Dengan nama Allah, Yang Maha Pemurah, lagi Maha Mengasihani."),
                AyahTranslation(2, "Segala puji tertentu bagi Allah, Tuhan yang memelihara dan mentadbirkan sekalian alam."),
                AyahTranslation(3, "Yang Maha Pemurah, lagi Maha Mengasihani."),
                AyahTranslation(4, "Yang Menguasai pemerintahan hari Pembalasan (hari Akhirat)."),
                AyahTranslation(5, "Engkaulah sahaja (Ya Allah) yang kami sembah, dan kepada Engkaulah sahaja kami memohon pertolongan."),
                AyahTranslation(6, "Tunjukilah kami jalan yang lurus."),
                AyahTranslation(7, "Iaitu jalan orang-orang yang Engkau telah kurniakan nikmat kepada mereka, bukan (jalan) orang-orang yang Engkau telah murkai, dan bukan pula (jalan) orang-orang yang sesat.")
            ),
            "sw" to listOf(
                AyahTranslation(1, "Kwa jina la Mwenyezi Mungu Mwingi wa Rehema Mwenye Kurehemu."),
                AyahTranslation(2, "Sifa njema zote ni za Mwenyezi Mungu, Mola Mlezi wa viumbe vyote;"),
                AyahTranslation(3, "Mwingi wa Rehema Mwenye Kurehemu;"),
                AyahTranslation(4, "Mwenye kumiliki Siku ya Malipo."),
                AyahTranslation(5, "Wewe tu tunakuabudu, na Wewe tu tunakuomba msaada."),
                AyahTranslation(6, "Tuongoze njia iliyo nyooka,"),
                AyahTranslation(7, "Njia ya ulio waneemesha, siyo ya walio kasirikiwa, wala walio potea.")
            ),
            "ha" to listOf(
                AyahTranslation(1, "Da sunan Allah, Mai rahama, Mai jin ƙai."),
                AyahTranslation(2, "Godiya ta tabbata ga Allah, Ubangijin talikai."),
                AyahTranslation(3, "Mai rahama, Mai jin ƙai."),
                AyahTranslation(4, "Mamallakin ranar sakamako."),
                AyahTranslation(5, "Kai kaɗai muke bauta wa, kuma Kai kaɗai muke neman taimako."),
                AyahTranslation(6, "Ka shiryar da mu ga hanya madaidaiciya."),
                AyahTranslation(7, "Hanyar waɗanda Ka yi wa ni'ima, ba waɗanda aka yi wa fushi ba, kuma ba ɓatattu ba.")
            ),
            "ku" to listOf(
                AyahTranslation(1, "بە ناوی خوای بەخشندە و میهرەبان."),
                AyahTranslation(2, "هەموو سوپاس و ستایشێک بۆ خوای پەروەردگاری هەموو جیهانیانە."),
                AyahTranslation(3, "بەخشندە و میهرەبانە."),
                AyahTranslation(4, "خاوەن و فەرمانڕەوای ڕۆژی دوایی و پاداشتە."),
                AyahTranslation(5, "تەنها تۆ دەپەرستین و تەنها لە تۆش داوای یارمەتی دەکەین."),
                AyahTranslation(6, "ڕێنماییمان بکە بۆ ڕێگەی ڕاست."),
                AyahTranslation(7, "ڕێگەی ئەوانەی نیعمەتت بەسەردا ڕشتوون، نەک ئەوانەی خەشم لێگیراون و نە گومڕا بووان.")
            ),
            "so" to listOf(
                AyahTranslation(1, "Magaca Eebe yaan ku bilaabaynaa ee Naxariista guud iyo mid gaaraba naxariista."),
                AyahTranslation(2, "Mahad oo dhan Eebaa iska leh ee ah Rabbigii uunka."),
                AyahTranslation(3, "Ee Naxariista guud iyo mid gaaraba naxariista."),
                AyahTranslation(4, "Ee hanta Maalinta Abaalmarinta."),
                AyahTranslation(5, "Adiga uun baan ku caabudaynaa, Adiga uun baana kaaalmo weydiisanaynaa."),
                AyahTranslation(6, "Nagu hanuuni jidka toosan."),
                AyahTranslation(7, "Jidka kuwii aad u nicmaysay, ee aan ahayn kuwii loo carooday iyo kuwii lumay.")
            ),
            "uz" to listOf(
                AyahTranslation(1, "Mehribon va rahmli Allohning nomi bilan boshlayman."),
                AyahTranslation(2, "Barcha hamdu sanolar olamlarning Parvardigori Allohga xosdir."),
                AyahTranslation(3, "U Mehribon va Rahmlidir."),
                AyahTranslation(4, "Jazo (Qiyomat) kunining egasidir."),
                AyahTranslation(5, "Sengagina ibodat qilamiz va Sendangina yordam so'raymiz."),
                AyahTranslation(6, "Bizni to'g'ri yo'lga hidoyat qilgin —"),
                AyahTranslation(7, "O'zing in'om qilgan zotlarning yo'liga; g'azabga duchor bo'lmagan va adashmaganlarning yo'liga.")
            )
        )

        private val offlineTafsirs: Map<Int, List<AyahTafsir>> = mapOf(
            1 to listOf(
                AyahTafsir(1, "أبتدئ قراءة القرآن باسم الله مستعيناً به، والرحمن والرحيم اسمان يدلان على سعة رحمة الله تعالى."),
                AyahTafsir(2, "الثناء على الله بصفاته التي كلها كمال وبنعمه الظاهرة والباطنة، فهو مالك ومربي جميع الخلائق."),
                AyahTafsir(3, "ذو الرحمة العامة لجميع خلقه والرحمة الخاصة بالمؤمنين."),
                AyahTafsir(4, "هو وحده مالك يوم الحساب والجزاء حيث لا ملك إلا لله."),
                AyahTafsir(5, "نخصك وحدك بالعبادة ونستعين بك وحدك في جميع أمورنا."),
                AyahTafsir(6, "دلّنا وأرشدنا وثبّتنا على الطريق الواضح المستقيم وهو الإسلام."),
                AyahTafsir(7, "طريق الذين أنعمت عليهم من النبيين والصديقين والشهداء والصالحين، غير طريق المغضوب عليهم ولا الضالين.")
            ),
            112 to listOf(
                AyahTafsir(1, "قل أيها الرسول: هو الله الواحد الأحد المتفرد بالألوهية والربوبية والأسماء الحسنى."),
                AyahTafsir(2, "الله المقصود في قضاء الحوائج والرغائب، الكامل في غناه عن خلقه."),
                AyahTafsir(3, "لم يكن له ولد ولم يولد من والد؛ لتنزهه عن الحاجة والمثيل."),
                AyahTafsir(4, "ولم يكن له مثيل ولا شبيه ولا نظير في ذاته وأسمائه وصفاته.")
            ),
            113 to listOf(
                AyahTafsir(1, "قل: أعتصم وألتجئ برب الصبح وخابئ الظلام."),
                AyahTafsir(2, "من شر جميع المخلوقات وأذاها."),
                AyahTafsir(3, "ومن شر الليل إذا اشتد ظلامه وما ينتشر فيه من شرور."),
                AyahTafsir(4, "ومن شر الساحرات اللاتي ينفخن في العقد بسحرهن."),
                AyahTafsir(5, "ومن شر الحاسد إذا أظهر حسده وعمل بمقتضاه.")
            ),
            114 to listOf(
                AyahTafsir(1, "قل: أعوذ وأعتصم برب الناس المتصرف فيهم."),
                AyahTafsir(2, "مالك الناس المستغني عنهم."),
                AyahTafsir(3, "إله الناس ومعبودهم الحق وحده."),
                AyahTafsir(4, "من أذى الشيطان الذي يوسوس عند الغفلة ويخنس عند ذكر الله."),
                AyahTafsir(5, "الذي يبث الشك والوسوسة في قلوب الناس."),
                AyahTafsir(6, "من شياطين الجن وشياطين الإنس.")
            )
        )
    }
}
