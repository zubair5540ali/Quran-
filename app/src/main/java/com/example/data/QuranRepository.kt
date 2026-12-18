package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

class QuranRepository(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val cacheDir = File(context.filesDir, "nooraya_cache").apply { mkdirs() }

    suspend fun getSurahAyahs(surahNumber: Int): List<AyahItem> = withContext(Dispatchers.IO) {
        val cacheFile = File(cacheDir, "surah_$surahNumber.json")
        if (cacheFile.exists()) {
            runCatching { parseSurahCache(cacheFile.readText(), surahNumber) }
                .getOrNull()
                ?.takeIf { it.isNotEmpty() }
                ?.let { return@withContext it }
        }

        // Fetch Arabic + English + Urdu from AlQuran Cloud API
        val url = "https://api.alquran.cloud/v1/surah/$surahNumber/editions/quran-uthmani,en.sahih,ur.jalandhry"
        val fetched = runCatching {
            val req = Request.Builder().url(url).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching null
                val body = resp.body?.string() ?: return@runCatching null
                val items = parseAlQuranCloudResponse(body, surahNumber)
                if (items.isNotEmpty()) {
                    saveSurahCache(cacheFile, items)
                }
                items
            }
        }.getOrNull()

        if (!fetched.isNullOrEmpty()) {
            return@withContext fetched
        }

        // Fallback to bundled offline Ayahs or placeholder info for offline resilience
        QuranCatalog.bundledSurahs[surahNumber] ?: buildOfflineFallbackSurah(surahNumber)
    }

    suspend fun downloadSurahToCache(surahNumber: Int): Boolean = withContext(Dispatchers.IO) {
        val cacheFile = File(cacheDir, "surah_$surahNumber.json")
        if (cacheFile.exists()) return@withContext true
        val ayahs = getSurahAyahs(surahNumber)
        ayahs.isNotEmpty()
    }

    fun getCacheStorageBytes(): Long {
        return cacheDir.listFiles()?.sumOf { it.length() } ?: 0L
    }

    fun clearPackCache() {
        cacheDir.listFiles()?.forEach { it.delete() }
    }

    suspend fun fetchHadithByNumber(book: HadithBook, hadithNumber: Int): HadithItem? = withContext(Dispatchers.IO) {
        RecitersAndHadithCatalog.bundledHadiths.find {
            it.bookId == book.id && it.hadithNumber == hadithNumber
        }?.let { return@withContext it }

        val cacheFile = File(cacheDir, "hadith_${book.id}_$hadithNumber.json")
        if (cacheFile.exists()) {
            runCatching {
                val obj = JSONObject(cacheFile.readText())
                return@withContext HadithItem(
                    bookId = book.id,
                    hadithNumber = hadithNumber,
                    chapterTitle = obj.optString("chapter", book.title),
                    arabicText = obj.optString("arabic", ""),
                    englishText = obj.optString("english", ""),
                    narrator = obj.optString("narrator", book.author),
                    grade = obj.optString("grade", "Authentic")
                )
            }
        }

        val engUrl = "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/${book.apiEdition}/$hadithNumber.json"
        val araEdition = book.apiEdition.replace("eng-", "ara-")
        val araUrl = "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/$araEdition/$hadithNumber.json"

        runCatching {
            var engText = ""
            var gradeText = "Sahih"
            client.newCall(Request.Builder().url(engUrl).build()).execute().use { resp ->
                if (resp.isSuccessful) {
                    val json = JSONObject(resp.body?.string() ?: "{}")
                    val arr = json.optJSONArray("hadiths")
                    if (arr != null && arr.length() > 0) {
                        val h = arr.getJSONObject(0)
                        engText = h.optString("text", "")
                        val grades = h.optJSONArray("grades")
                        if (grades != null && grades.length() > 0) {
                            gradeText = grades.getJSONObject(0).optString("grade", "Sahih")
                        }
                    }
                }
            }
            if (engText.isBlank()) return@runCatching null

            var araText = ""
            runCatching {
                client.newCall(Request.Builder().url(araUrl).build()).execute().use { resp ->
                    if (resp.isSuccessful) {
                        val json = JSONObject(resp.body?.string() ?: "{}")
                        val arr = json.optJSONArray("hadiths")
                        if (arr != null && arr.length() > 0) {
                            araText = arr.getJSONObject(0).optString("text", "")
                        }
                    }
                }
            }

            val item = HadithItem(
                bookId = book.id,
                hadithNumber = hadithNumber,
                chapterTitle = "${book.title} · #$hadithNumber",
                arabicText = araText,
                englishText = engText,
                narrator = book.author,
                grade = gradeText
            )

            val saved = JSONObject().apply {
                put("chapter", item.chapterTitle)
                put("arabic", item.arabicText)
                put("english", item.englishText)
                put("narrator", item.narrator)
                put("grade", item.grade)
            }
            cacheFile.writeText(saved.toString())
            item
        }.getOrNull()
    }

    private fun parseAlQuranCloudResponse(body: String, surahNumber: Int): List<AyahItem> {
        val root = JSONObject(body)
        val editions = root.optJSONArray("data") ?: return emptyList()
        if (editions.length() < 2) return emptyList()

        val arabicAyahs = editions.getJSONObject(0).optJSONArray("ayahs") ?: return emptyList()
        val engAyahs = editions.getJSONObject(1).optJSONArray("ayahs")
        val urduAyahs = if (editions.length() > 2) editions.getJSONObject(2).optJSONArray("ayahs") else null

        val list = ArrayList<AyahItem>(arabicAyahs.length())
        for (i in 0 until arabicAyahs.length()) {
            val aObj = arabicAyahs.getJSONObject(i)
            val eObj = engAyahs?.optJSONObject(i)
            val uObj = urduAyahs?.optJSONObject(i)
            list.add(
                AyahItem(
                    surahNumber = surahNumber,
                    numberInSurah = aObj.optInt("numberInSurah", i + 1),
                    arabicText = aObj.optString("text", ""),
                    englishText = eObj?.optString("text", "") ?: "",
                    urduText = uObj?.optString("text", "") ?: "",
                    page = aObj.optInt("page", 1),
                    juz = aObj.optInt("juz", 1)
                )
            )
        }
        return list
    }

    private fun saveSurahCache(file: File, items: List<AyahItem>) {
        val arr = org.json.JSONArray()
        items.forEach { item ->
            arr.put(JSONObject().apply {
                put("n", item.numberInSurah)
                put("ar", item.arabicText)
                put("en", item.englishText)
                put("ur", item.urduText)
                put("p", item.page)
                put("j", item.juz)
            })
        }
        file.writeText(arr.toString())
    }

    private fun parseSurahCache(text: String, surahNumber: Int): List<AyahItem> {
        val arr = org.json.JSONArray(text)
        val list = ArrayList<AyahItem>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                AyahItem(
                    surahNumber = surahNumber,
                    numberInSurah = o.optInt("n", i + 1),
                    arabicText = o.optString("ar", ""),
                    englishText = o.optString("en", ""),
                    urduText = o.optString("ur", ""),
                    page = o.optInt("p", 1),
                    juz = o.optInt("j", 1)
                )
            )
        }
        return list
    }

    private fun buildOfflineFallbackSurah(surahNumber: Int): List<AyahItem> {
        val info = QuranCatalog.surahs.find { it.number == surahNumber } ?: return emptyList()
        return listOf(
            AyahItem(
                surahNumber = surahNumber,
                numberInSurah = 1,
                arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                englishText = "Connect to the internet or download the Ayah mode pack in Offline Downloads to read all ${info.ayahCount} ayahs of Surah ${info.englishName}.",
                urduText = "مکمل سورت پڑھنے کے لیے انٹرنیٹ سے منسلک ہوں یا آف لائن پیک ڈاؤن لوڈ کریں۔",
                page = info.pageStart,
                juz = info.juzStart
            )
        )
    }
}
