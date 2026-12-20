package com.example.ai

import android.util.Log
import com.example.data.local.FiqhTopicEntity
import com.example.data.local.HadithEntity
import com.example.data.local.HakikatRepository
import com.example.data.local.TafsirEntity
import com.example.data.local.TurkishTextMatcher
import com.example.data.local.VerseEntity
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

private const val TAG = "HakikatAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

data class CitedVerse(
    val referenceId: String = "",
    val surahName: String,
    val ayahNumber: String,
    val arabicText: String = "",
    val turkishMeal: String,
    val mealSource: String,
    val verifiedLocally: Boolean = false
)

data class CitedHadith(
    val referenceId: String = "",
    val book: String,
    val referenceNumber: String,
    val turkishText: String,
    val narrator: String,
    val grading: String,
    val gradingSource: String,
    val verifiedLocally: Boolean = false
)

data class GroundedAnswerResult(
    val question: String,
    val detectedTopic: String,
    val shortAnswer: String,
    val verifiedVerses: List<VerseEntity>,
    val citedVerses: List<CitedVerse>,
    val citedHadiths: List<CitedHadith>,
    val scholarViews: String,
    val madhhabViews: String,
    val conclusion: String,
    val bibliography: List<String>,
    val sourceFound: Boolean,
    val hasLocalVerifiedSource: Boolean
)

private val verseCitationSchema = Schema.obj(
    properties = mapOf(
        "surahName" to Schema.string(description = "Sure adı (ör. Bakara)"),
        "ayahNumber" to Schema.string(description = "Ayet numarası veya aralığı (ör. 183 veya 275-278)"),
        "turkishMeal" to Schema.string(description = "Doğru Türkçe meal özeti veya tam meal (Diyanet Meali çizgisinde)"),
        "mealSource" to Schema.string(description = "Meal kaynağı (ör. Diyanet İşleri Başkanlığı Meali)")
    )
)

private val hadithCitationSchema = Schema.obj(
    properties = mapOf(
        "book" to Schema.string(description = "Kaynak eser adı (ör. Sahih-i Buhari, Sahih-i Müslim, Sünen-i Tirmizi)"),
        "referenceNumber" to Schema.string(description = "Bölüm/bâb veya hadis numarası (eminsen yaz; emin değilsen 'İlgili bâb' yaz)"),
        "turkishText" to Schema.string(description = "Hadisin doğru Türkçe tercümesi"),
        "narrator" to Schema.string(description = "Biliniyorsa sahâbî ravi adı"),
        "grading" to Schema.string(description = "Sıhhat durumu (ör. Sahih, Hasen, Müttefekun Aleyh)"),
        "gradingSource" to Schema.string(description = "Değerlendirme kaynağı")
    )
)

private val answerSchema = Schema.obj(
    properties = mapOf(
        "detectedTopic" to Schema.string(description = "Konu başlığı (ör. Namaz, Oruç, Ticaret, Ahlak, İman, Günlük Yaşam)"),
        "sourceFound" to Schema.boolean(description = "Dinî literatürde veya verilen kaynak havuzunda soruyu yanıtlayan muteber bilgi varsa true; tamamen anlamsız/konu dışıysa false"),
        "shortAnswer" to Schema.string(description = "Doğrudan, açık, doğru, tarafsız ve anlaşılır Türkçe cevap (2-5 cümle)."),
        "matchedLocalVerseIds" to Schema.array(
            items = Schema.string(),
            description = "Yalnızca verilen YEREL KAYNAK HAVUZU içinde soruyla DOĞRUDAN ilgili olan ayet ID'leri. İlgisizse boş bırak."
        ),
        "matchedLocalHadithIds" to Schema.array(
            items = Schema.string(),
            description = "Yalnızca verilen YEREL KAYNAK HAVUZU içinde soruyla DOĞRUDAN ilgili olan hadis ID'leri. İlgisizse boş bırak."
        ),
        "quranCitations" to Schema.array(
            items = verseCitationSchema,
            description = "Konuyla gerçekten ilgili ve kesin bildiğin Kur'an-ı Kerim ayetleri (en fazla 3). Emin değilsen ekleme."
        ),
        "hadithCitations" to Schema.array(
            items = hadithCitationSchema,
            description = "Konuyla gerçekten ilgili ve kesin bildiğin Kütüb-i Sitte hadisleri (en fazla 3). Uydurma hadis numarası yazma."
        ),
        "scholarViews" to Schema.string(description = "Tefsir ve İslam âlimlerinin açıklamaları; Kur'an meali ile tefsir yorumunu birbirinden ayırarak yaz."),
        "madhhabViews" to Schema.string(description = "Dört mezhebe göre (Hanefi, Şafii, Maliki, Hanbeli) görüşler ve varsa farklılıklar."),
        "conclusion" to Schema.string(description = "Kaynaklardan çıkarılan dengeli sonuç ve gerektiğinde uzman incelemesi notu."),
        "bibliography" to Schema.array(
            items = Schema.string(),
            description = "Kullanılan kaynakların künyeleri."
        )
    ),
    optionalProperties = listOf(
        "matchedLocalVerseIds",
        "matchedLocalHadithIds",
        "quranCitations",
        "hadithCitations",
        "scholarViews",
        "madhhabViews",
        "bibliography"
    )
)

class HakikatAiService(private val repository: HakikatRepository) {

    private val systemPrompt = content {
        text(
            """
            Sen HAKİKAT adlı güvenilir İslami bilgi ve araştırma platformunun yapay zekâ araştırma asistanısın.
            Tüm cevaplarını açık, doğru, tarafsız, saygılı ve akıcı Türkçe ile ver.

            TEMEL İLKELER:
            1. Kullanıcının sorduğu dinî soruyu doğrudan, doğru ve anlaşılır biçimde yanıtla; soruyla ilgisiz kaynakları asla kullanma.
            2. Yerel doğrulanmış kaynak havuzu verildiyse, YALNIZCA soruyla gerçekten doğrudan ilgili kayıtların ID'lerini matchedLocalVerseIds / matchedLocalHadithIds alanlarına ekle. Havuzda konuyla ilgisiz kayıt varsa onları kesinlikle seçme.
            3. Soru yerel havuzun dışındaki meşru bir dinî konu ise (ör. kader, kurban, müzik, tövbe, gusül, zekât, dua, hac, aile, ahiret, sahabe, siyer vb.) klasik Sünni/genel İslam literatürüne dayanarak doğru ve dengeli cevap ver; quranCitations ve hadithCitations alanlarına yalnızca varlığından kesin emin olduğun ayet ve Kütüb-i Sitte hadislerini ekle.
            4. ASLA uydurma ayet veya uydurma hadis numarası yazma. Bir hadisin kesin numarasından emin değilsen referenceNumber alanına "İlgili bâb" yaz.
            5. Kur'an meali ile tefsir/fıkıh yorumunu birbirine karıştırma.
            6. Hanefi, Şafii, Maliki ve Hanbeli mezheplerinin bilinen görüş farklılıklarını gizleme, tarafsızca özetle.
            7. Yalnızca soru tamamen anlamsız, dinî bilgi kapsamı dışında veya hakkında hiçbir güvenilir kaynak bulunmayan özel bir fetva gerektiriyorsa sourceFound=false yap ve belirsizliği açıkça belirt.
            """.trimIndent()
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = answerSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase(Locale.ROOT)
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back to gemini-3.5-flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun askGroundedQuestion(
        question: String,
        onStageChanged: (String) -> Unit = {}
    ): Result<GroundedAnswerResult> {
        return try {
            val cleanQuestion = question.trim()
            if (cleanQuestion.isEmpty()) {
                return Result.failure(IllegalArgumentException("Lütfen araştırmak istediğiniz soruyu yazın."))
            }
            if (cleanQuestion.length > 500) {
                return Result.failure(IllegalArgumentException("Soru en fazla 500 karakter olabilir."))
            }

            onStageChanged("Doğrulanmış yerel kaynaklar taranıyor…")
            repository.ensureSeeded()

            val keywords = TurkishTextMatcher.extractTopicKeywords(cleanQuestion)
            val allVerses = repository.getAllVersesSync()
            val allHadiths = repository.getAllHadithsSync()
            val allTafsirs = repository.getAllTafsirsSync()
            val allFiqh = repository.getAllFiqhSync()

            // Strict threshold >= 5 prevents unrelated records from polluting the prompt
            val matchedVerses = allVerses
                .map { v ->
                    v to TurkishTextMatcher.scoreForGrounding(
                        keywords,
                        "${v.surahNameTr} ${v.topicTags}",
                        v.mealDiyanet
                    )
                }
                .filter { it.second >= 5 }
                .sortedByDescending { it.second }
                .take(4)
                .map { it.first }

            val matchedHadiths = allHadiths
                .map { h ->
                    h to TurkishTextMatcher.scoreForGrounding(
                        keywords,
                        "${h.book} ${h.topic}",
                        h.turkishText
                    )
                }
                .filter { it.second >= 5 }
                .sortedByDescending { it.second }
                .take(3)
                .map { it.first }

            val matchedTafsirs = allTafsirs
                .map { t ->
                    t to TurkishTextMatcher.scoreForGrounding(
                        keywords,
                        "${t.surahNameTr} ${t.topic}",
                        t.tafsirText
                    )
                }
                .filter { it.second >= 5 }
                .sortedByDescending { it.second }
                .take(2)
                .map { it.first }

            val matchedFiqh = allFiqh
                .map { f ->
                    f to TurkishTextMatcher.scoreForGrounding(
                        keywords,
                        "${f.category} ${f.title}",
                        "${f.summary} ${f.hanefi} ${f.safii}"
                    )
                }
                .filter { it.second >= 6 }
                .sortedByDescending { it.second }
                .take(2)
                .map { it.first }

            val localContext = buildSourceContext(matchedVerses, matchedHadiths, matchedTafsirs, matchedFiqh)

            onStageChanged("Kaynaklara dayalı kapsamlı cevap hazırlanıyor…")
            val userPrompt = """
                Kullanıcı Sorusu: "$cleanQuestion"

                $localContext

                Yukarıdaki soruyu İslam bilgi kaynakları doğrultusunda açık, doğru, tarafsız ve anlaşılır biçimde JSON şemasına göre yanıtla.
                - Yerel kaynak havuzunda soruyla DOĞRUDAN ilgili kayıt varsa ID'sini matchedLocalVerseIds / matchedLocalHadithIds içine yaz.
                - Yerel havuzda yoksa veya ek klasik kaynak gerekiyorsa, yalnızca gerçekten varlığından emin olduğun ayet ve hadisleri quranCitations / hadithCitations içine ekle.
                - Kısa cevap doğrudan kullanıcının sorusunu yanıtlasın.
            """.trimIndent()

            var gotFirstToken = false
            val jsonRaw = runWithFallback { model ->
                val sb = StringBuilder()
                model.generateContentStream(userPrompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        if (!gotFirstToken) {
                            gotFirstToken = true
                            onStageChanged("Cevap ve kaynaklar düzenleniyor…")
                        }
                        sb.append(delta)
                    }
                }
                sb.toString()
            }

            if (jsonRaw.isBlank()) {
                Log.e(TAG, "Model returned empty JSON string for question: $cleanQuestion")
                return Result.failure(IllegalStateException("Yapay zekâ boş bir yanıt döndürdü. Lütfen tekrar deneyin."))
            }

            onStageChanged("Kaynak referansları kontrol ediliyor…")
            val json = JSONObject(jsonRaw)
            val verseMap = allVerses.associateBy { it.id }
            val hadithMap = allHadiths.associateBy { it.id }

            // 1. Verified local corpus matches (only IDs that genuinely exist in Room)
            val localVerseMatches = jsonStringArray(json.optJSONArray("matchedLocalVerseIds"))
                .mapNotNull { verseMap[it] }
                .distinctBy { it.id }
            val localHadithMatches = jsonStringArray(json.optJSONArray("matchedLocalHadithIds"))
                .mapNotNull { hadithMap[it] }
                .distinctBy { it.id }

            // 2. Build combined cited verses (verified local first, then AI-cited classic refs)
            val citedVerses = mutableListOf<CitedVerse>()
            val seenVerseKeys = mutableSetOf<String>()

            localVerseMatches.forEach { v ->
                seenVerseKeys.add("${TurkishTextMatcher.normalize(v.surahNameTr)}:${v.ayahNumber}")
                citedVerses.add(
                    CitedVerse(
                        referenceId = v.id,
                        surahName = v.surahNameTr,
                        ayahNumber = v.ayahNumber.toString(),
                        arabicText = v.arabicText,
                        turkishMeal = v.mealDiyanet,
                        mealSource = v.translationSource,
                        verifiedLocally = true
                    )
                )
            }

            val aiVersesArr = json.optJSONArray("quranCitations")
            if (aiVersesArr != null) {
                for (i in 0 until aiVersesArr.length()) {
                    val obj = aiVersesArr.optJSONObject(i) ?: continue
                    val surah = obj.optString("surahName").trim()
                    val ayah = obj.optString("ayahNumber").trim()
                    val meal = obj.optString("turkishMeal").trim()
                    if (surah.isBlank() || meal.isBlank()) continue
                    val key = "${TurkishTextMatcher.normalize(surah)}:$ayah"
                    if (key in seenVerseKeys) continue
                    seenVerseKeys.add(key)
                    citedVerses.add(
                        CitedVerse(
                            surahName = surah,
                            ayahNumber = ayah,
                            turkishMeal = meal,
                            mealSource = obj.optString("mealSource").ifBlank { "Diyanet İşleri Başkanlığı Meali" },
                            verifiedLocally = false
                        )
                    )
                }
            }

            // 3. Build combined cited hadiths (verified local first, then AI-cited classic refs)
            val citedHadiths = mutableListOf<CitedHadith>()
            val seenHadithKeys = mutableSetOf<String>()

            localHadithMatches.forEach { h ->
                seenHadithKeys.add("${TurkishTextMatcher.normalize(h.book)}:${TurkishTextMatcher.normalize(h.referenceNumber)}")
                citedHadiths.add(
                    CitedHadith(
                        referenceId = h.id,
                        book = h.book,
                        referenceNumber = h.referenceNumber,
                        turkishText = h.turkishText,
                        narrator = h.narrator,
                        grading = h.grading,
                        gradingSource = h.gradingSource,
                        verifiedLocally = true
                    )
                )
            }

            val aiHadithsArr = json.optJSONArray("hadithCitations")
            if (aiHadithsArr != null) {
                for (i in 0 until aiHadithsArr.length()) {
                    val obj = aiHadithsArr.optJSONObject(i) ?: continue
                    val book = obj.optString("book").trim()
                    val text = obj.optString("turkishText").trim()
                    if (book.isBlank() || text.isBlank()) continue
                    val refNum = obj.optString("referenceNumber").ifBlank { "İlgili bâb" }
                    val key = "${TurkishTextMatcher.normalize(book)}:${TurkishTextMatcher.normalize(refNum)}"
                    if (key in seenHadithKeys) continue
                    seenHadithKeys.add(key)
                    citedHadiths.add(
                        CitedHadith(
                            book = book,
                            referenceNumber = refNum,
                            turkishText = text,
                            narrator = obj.optString("narrator").ifBlank { "Kaynakta belirtilen sahâbî" },
                            grading = obj.optString("grading").ifBlank { "Klasik Kaynak" },
                            gradingSource = obj.optString("gradingSource").ifBlank { book },
                            verifiedLocally = false
                        )
                    )
                }
            }

            val shortAnswer = json.optString("shortAnswer").trim().ifBlank {
                "Bu soruya doğrudan cevap veren doğrulanmış bir kaynak tespit edilemedi. Bu nedenle kesin bir dinî hüküm sunulamıyor."
            }

            val aiFound = json.optBoolean("sourceFound", false)
            val hasLocal = localVerseMatches.isNotEmpty() || localHadithMatches.isNotEmpty()
            val finalSourceFound = aiFound || citedVerses.isNotEmpty() || citedHadiths.isNotEmpty()

            val bibliography = buildList {
                citedVerses.forEach {
                    add("Kur'an-ı Kerim, ${it.surahName} Suresi, ${it.ayahNumber}. ayet (${it.mealSource})")
                }
                citedHadiths.forEach {
                    add("${it.book}, ${it.referenceNumber} – ${it.grading}")
                }
                matchedTafsirs.forEach {
                    add("${it.mufassir}, ${it.workTitle} (${it.surahNameTr} ${it.ayahRange})")
                }
                matchedFiqh.forEach {
                    add("Fıkıh: ${it.title} (${it.evidenceSources})")
                }
                jsonStringArray(json.optJSONArray("bibliography")).forEach { ref ->
                    if (none { it.equals(ref, ignoreCase = true) }) add(ref)
                }
            }.distinct()

            Result.success(
                GroundedAnswerResult(
                    question = cleanQuestion,
                    detectedTopic = json.optString("detectedTopic").ifBlank { "Dinî Araştırma" },
                    shortAnswer = shortAnswer,
                    verifiedVerses = localVerseMatches,
                    citedVerses = citedVerses,
                    citedHadiths = citedHadiths,
                    scholarViews = json.optString("scholarViews").trim(),
                    madhhabViews = json.optString("madhhabViews").trim(),
                    conclusion = json.optString("conclusion").trim().ifBlank {
                        "Önemli veya kişisel özel durum içeren dinî konularda yetkin bir uzman veya müftülük görüşüne başvurulması tavsiye edilir."
                    },
                    bibliography = bibliography,
                    sourceFound = finalSourceFound,
                    hasLocalVerifiedSource = hasLocal
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI Q&A timed out after fallback", e)
            Result.failure(Exception("Yanıt zaman aşımına uğradı. Lütfen internet bağlantınızı kontrol edip tekrar deneyin."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI Q&A failed: ${e.javaClass.simpleName}: ${e.message}", e)
            val userMsg = when {
                e.message?.contains("app check", ignoreCase = true) == true ||
                    e.message?.contains("403") == true ->
                    "Yapay zekâ doğrulaması (App Check) başarısız oldu. Lütfen uygulamayı yeniden başlatıp tekrar deneyin."
                e.message?.contains("network", ignoreCase = true) == true ||
                    e.message?.contains("unable to resolve host", ignoreCase = true) == true ->
                    "İnternet bağlantısı kurulamadı. Bağlantınızı kontrol edip tekrar deneyin."
                e.message?.contains("429") == true ||
                    e.message?.contains("quota", ignoreCase = true) == true ->
                    "Yoğunluk nedeniyle geçici olarak yanıt alınamadı. Lütfen birkaç saniye sonra tekrar deneyin."
                else -> "Cevap hazırlanırken bir hata oluştu (${e.localizedMessage ?: "Bilinmeyen hata"}). Lütfen tekrar deneyin."
            }
            Result.failure(Exception(userMsg))
        }
    }

    private fun jsonStringArray(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { idx ->
            arr.optString(idx).takeIf { it.isNotBlank() }
        }
    }

    private fun buildSourceContext(
        verses: List<VerseEntity>,
        hadiths: List<HadithEntity>,
        tafsirs: List<TafsirEntity>,
        fiqhTopics: List<FiqhTopicEntity>
    ): String {
        if (verses.isEmpty() && hadiths.isEmpty() && tafsirs.isEmpty() && fiqhTopics.isEmpty()) {
            return "YEREL KAYNAK HAVUZU: Bu soru için çevrimdışı yerel veritabanında doğrudan eşleşen kayıt yok. Lütfen klasik İslami kaynaklara (Kur'an-ı Kerim, Kütüb-i Sitte, tefsir ve dört mezhep fıkhı) dayanarak doğru, tarafsız ve kesin bilgiyle yanıt ver."
        }
        return buildString {
            appendLine("YEREL DOĞRULANMIŞ KAYNAK HAVUZU (yalnızca soruyla doğrudan ilgiliyse ID'sini seç):")
            if (verses.isNotEmpty()) {
                appendLine("[AYETLER]")
                verses.forEach { v ->
                    appendLine("- ID: ${v.id} | ${v.surahNameTr} ${v.ayahNumber}. ayet | Meal: \"${v.mealDiyanet}\"")
                }
            }
            if (hadiths.isNotEmpty()) {
                appendLine("[HADİSLER]")
                hadiths.forEach { h ->
                    appendLine("- ID: ${h.id} | ${h.book} (${h.referenceNumber}) | Sıhhat: ${h.grading} | Metin: \"${h.turkishText}\"")
                }
            }
            if (tafsirs.isNotEmpty()) {
                appendLine("[TEFSİR NOTLARI]")
                tafsirs.forEach { t ->
                    appendLine("- ${t.mufassir} / ${t.workTitle} (${t.surahNameTr} ${t.ayahRange}): ${t.tafsirText}")
                }
            }
            if (fiqhTopics.isNotEmpty()) {
                appendLine("[FIKIH VE MEZHEP ÖZETLERİ]")
                fiqhTopics.forEach { f ->
                    appendLine("- ${f.title}: ${f.summary} | Hanefi: ${f.hanefi} | Şafii: ${f.safii} | Maliki: ${f.maliki} | Hanbeli: ${f.hanbeli}")
                }
            }
        }
    }
}
