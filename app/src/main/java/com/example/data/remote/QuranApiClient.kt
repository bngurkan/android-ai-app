package com.example.data.remote

import com.example.data.local.VerseEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

object QuranApiClient {
    private const val BASE_URL = "https://api.alquran.cloud/v1"
    private const val EDITION_ARABIC = "quran-uthmani"
    private const val EDITION_DIYANET = "tr.diyanet"
    private const val EDITION_ELMALILI = "tr.yazir"
    private const val SRC_DIYANET = "Diyanet İşleri Başkanlığı Meali"
    private const val SRC_ELMALILI = "Elmalılı Hamdi Yazır Meali"

    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 35_000

    private fun httpGetString(urlString: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "HakikatAndroidApp/1.0")
        }
        return try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            if (stream == null) {
                throw IllegalStateException("Sunucudan boş yanıt alındı (HTTP $code).")
            }
            val body = BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
            if (code !in 200..299) {
                throw IllegalStateException("Kur'an servisine erişilemedi (HTTP $code).")
            }
            body
        } finally {
            conn.disconnect()
        }
    }

    suspend fun fetchSurah(surahNumber: Int, surahNameTr: String): Result<List<VerseEntity>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "$BASE_URL/surah/$surahNumber/editions/$EDITION_ARABIC,$EDITION_DIYANET,$EDITION_ELMALILI"
                val root = JSONObject(httpGetString(url))
                val dataArr = root.optJSONArray("data")
                if (dataArr != null && dataArr.length() >= 3) {
                    val arAyahs = dataArr.getJSONObject(0).getJSONArray("ayahs")
                    val diyanetAyahs = dataArr.getJSONObject(1).getJSONArray("ayahs")
                    val yazirAyahs = dataArr.getJSONObject(2).getJSONArray("ayahs")
                    return@runCatching mergeAyahArrays(
                        surahNumber = surahNumber,
                        surahNameTr = surahNameTr,
                        arAyahs = arAyahs,
                        diyanetAyahs = diyanetAyahs,
                        yazirAyahs = yazirAyahs
                    )
                }

                // Fallback: three parallel single-edition requests
                coroutineScope {
                    val arDef = async { JSONObject(httpGetString("$BASE_URL/surah/$surahNumber/$EDITION_ARABIC")).getJSONObject("data").getJSONArray("ayahs") }
                    val trDef = async { JSONObject(httpGetString("$BASE_URL/surah/$surahNumber/$EDITION_DIYANET")).getJSONObject("data").getJSONArray("ayahs") }
                    val elDef = async { JSONObject(httpGetString("$BASE_URL/surah/$surahNumber/$EDITION_ELMALILI")).getJSONObject("data").getJSONArray("ayahs") }
                    mergeAyahArrays(surahNumber, surahNameTr, arDef.await(), trDef.await(), elDef.await())
                }
            }
        }

    suspend fun fetchJuz(
        juzNumber: Int,
        surahNameMap: Map<Int, String>
    ): Result<List<VerseEntity>> = withContext(Dispatchers.IO) {
        runCatching {
            coroutineScope {
                val arDef = async { JSONObject(httpGetString("$BASE_URL/juz/$juzNumber/$EDITION_ARABIC")).getJSONObject("data").getJSONArray("ayahs") }
                val trDef = async { JSONObject(httpGetString("$BASE_URL/juz/$juzNumber/$EDITION_DIYANET")).getJSONObject("data").getJSONArray("ayahs") }
                val elDef = async { JSONObject(httpGetString("$BASE_URL/juz/$juzNumber/$EDITION_ELMALILI")).getJSONObject("data").getJSONArray("ayahs") }
                mergeMultiSurahAyahArrays(surahNameMap, arDef.await(), trDef.await(), elDef.await())
            }
        }
    }

    suspend fun fetchPage(
        pageNumber: Int,
        surahNameMap: Map<Int, String>
    ): Result<List<VerseEntity>> = withContext(Dispatchers.IO) {
        runCatching {
            coroutineScope {
                val arDef = async { JSONObject(httpGetString("$BASE_URL/page/$pageNumber/$EDITION_ARABIC")).getJSONObject("data").getJSONArray("ayahs") }
                val trDef = async { JSONObject(httpGetString("$BASE_URL/page/$pageNumber/$EDITION_DIYANET")).getJSONObject("data").getJSONArray("ayahs") }
                val elDef = async { JSONObject(httpGetString("$BASE_URL/page/$pageNumber/$EDITION_ELMALILI")).getJSONObject("data").getJSONArray("ayahs") }
                mergeMultiSurahAyahArrays(surahNameMap, arDef.await(), trDef.await(), elDef.await())
            }
        }
    }

    suspend fun fetchFullQuran(
        surahNameMap: Map<Int, String>,
        onProgress: (Float, String) -> Unit
    ): Result<List<VerseEntity>> = withContext(Dispatchers.IO) {
        runCatching {
            onProgress(0.10f, "Arapça Kur'an metni indiriliyor…")
            val arSurahs = JSONObject(httpGetString("$BASE_URL/quran/$EDITION_ARABIC"))
                .getJSONObject("data")
                .getJSONArray("surahs")

            onProgress(0.40f, "Diyanet İşleri Başkanlığı meali indiriliyor…")
            val trSurahs = JSONObject(httpGetString("$BASE_URL/quran/$EDITION_DIYANET"))
                .getJSONObject("data")
                .getJSONArray("surahs")

            onProgress(0.70f, "Elmalılı Hamdi Yazır meali indiriliyor…")
            val elSurahs = JSONObject(httpGetString("$BASE_URL/quran/$EDITION_ELMALILI"))
                .getJSONObject("data")
                .getJSONArray("surahs")

            onProgress(0.88f, "Ayetler düzenleniyor ve kaydediliyor…")
            val allVerses = ArrayList<VerseEntity>(6250)
            val count = minOf(arSurahs.length(), trSurahs.length(), elSurahs.length())
            for (sIdx in 0 until count) {
                val arSurah = arSurahs.getJSONObject(sIdx)
                val trSurah = trSurahs.getJSONObject(sIdx)
                val elSurah = elSurahs.getJSONObject(sIdx)
                val sNum = arSurah.getInt("number")
                val sName = surahNameMap[sNum] ?: arSurah.optString("englishName", "Sure $sNum")
                allVerses.addAll(
                    mergeAyahArrays(
                        surahNumber = sNum,
                        surahNameTr = sName,
                        arAyahs = arSurah.getJSONArray("ayahs"),
                        diyanetAyahs = trSurah.getJSONArray("ayahs"),
                        yazirAyahs = elSurah.getJSONArray("ayahs")
                    )
                )
            }
            onProgress(1f, "Tüm Kur'an hazır!")
            allVerses
        }
    }

    private fun mergeAyahArrays(
        surahNumber: Int,
        surahNameTr: String,
        arAyahs: JSONArray,
        diyanetAyahs: JSONArray,
        yazirAyahs: JSONArray
    ): List<VerseEntity> {
        val len = minOf(arAyahs.length(), diyanetAyahs.length(), yazirAyahs.length())
        val list = ArrayList<VerseEntity>(len)
        for (i in 0 until len) {
            val ar = arAyahs.getJSONObject(i)
            val tr = diyanetAyahs.getJSONObject(i)
            val el = yazirAyahs.getJSONObject(i)
            val ayahNum = ar.getInt("numberInSurah")
            list.add(
                VerseEntity(
                    id = "$surahNumber:$ayahNum",
                    surahNumber = surahNumber,
                    ayahNumber = ayahNum,
                    surahNameTr = surahNameTr,
                    arabicText = ar.getString("text").trim(),
                    mealDiyanet = tr.getString("text").trim(),
                    mealAlternatif = el.getString("text").trim(),
                    translationSource = SRC_DIYANET,
                    altTranslationSource = SRC_ELMALILI,
                    juz = ar.optInt("juz", 1),
                    page = ar.optInt("page", 1),
                    topicTags = ""
                )
            )
        }
        return list
    }

    private fun mergeMultiSurahAyahArrays(
        surahNameMap: Map<Int, String>,
        arAyahs: JSONArray,
        diyanetAyahs: JSONArray,
        yazirAyahs: JSONArray
    ): List<VerseEntity> {
        val len = minOf(arAyahs.length(), diyanetAyahs.length(), yazirAyahs.length())
        val list = ArrayList<VerseEntity>(len)
        for (i in 0 until len) {
            val ar = arAyahs.getJSONObject(i)
            val tr = diyanetAyahs.getJSONObject(i)
            val el = yazirAyahs.getJSONObject(i)
            val surahObj = ar.optJSONObject("surah")
            val surahNum = surahObj?.optInt("number") ?: continue
            val ayahNum = ar.getInt("numberInSurah")
            val surahName = surahNameMap[surahNum] ?: surahObj.optString("englishName", "Sure $surahNum")
            list.add(
                VerseEntity(
                    id = "$surahNum:$ayahNum",
                    surahNumber = surahNum,
                    ayahNumber = ayahNum,
                    surahNameTr = surahName,
                    arabicText = ar.getString("text").trim(),
                    mealDiyanet = tr.getString("text").trim(),
                    mealAlternatif = el.getString("text").trim(),
                    translationSource = SRC_DIYANET,
                    altTranslationSource = SRC_ELMALILI,
                    juz = ar.optInt("juz", 1),
                    page = ar.optInt("page", 1),
                    topicTags = ""
                )
            )
        }
        return list
    }
}
