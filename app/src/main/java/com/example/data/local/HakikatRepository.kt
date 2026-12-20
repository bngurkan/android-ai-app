package com.example.data.local

import com.example.data.remote.QuranApiClient
import com.example.data.seed.DuaItem
import com.example.data.seed.DuaSeed
import com.example.data.seed.HadithSeed
import com.example.data.seed.QuranSurahSeed
import com.example.data.seed.QuranVerseSeed
import com.example.data.seed.TafsirAndFiqhSeed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

data class UnifiedSearchResults(
    val surahs: List<SurahEntity> = emptyList(),
    val verses: List<VerseEntity> = emptyList(),
    val hadiths: List<HadithEntity> = emptyList(),
    val tafsirs: List<TafsirEntity> = emptyList(),
    val fiqhTopics: List<FiqhTopicEntity> = emptyList(),
    val duas: List<DuaItem> = emptyList(),
    val questions: List<QuestionHistoryEntity> = emptyList()
) {
    val totalCount: Int
        get() = surahs.size + verses.size + hadiths.size + tafsirs.size + fiqhTopics.size + duas.size + questions.size
}

class HakikatRepository(private val dao: HakikatDao) {
    val surahs: Flow<List<SurahEntity>> = dao.observeSurahs()
    val verses: Flow<List<VerseEntity>> = dao.observeAllVerses()
    val hadiths: Flow<List<HadithEntity>> = dao.observeHadiths()
    val tafsirs: Flow<List<TafsirEntity>> = dao.observeTafsirs()
    val fiqhTopics: Flow<List<FiqhTopicEntity>> = dao.observeFiqhTopics()
    val bookmarks: Flow<List<BookmarkEntity>> = dao.observeBookmarks()
    val questionHistory: Flow<List<QuestionHistoryEntity>> = dao.observeQuestions()

    val cachedVerseCount: Flow<Int> = dao.observeVerseCount()
    val surahVerseCounts: Flow<List<SurahVerseCount>> = dao.observeSurahVerseCounts()

    private val seedTagsById: Map<String, String> by lazy {
        QuranVerseSeed.verses.associate { it.id to it.topicTags }
    }

    private val surahNameByNumber: Map<Int, String> by lazy {
        QuranSurahSeed.all114Surahs.associate { it.number to it.nameTr }
    }

    private val seedMutex = Mutex()
    @Volatile
    private var isSeeded = false

    suspend fun ensureSeeded() {
        if (isSeeded) return
        seedMutex.withLock {
            if (isSeeded) return
            if (dao.countSurahs() < 114) {
                dao.insertSurahs(QuranSurahSeed.all114Surahs)
            }
            // Non-destructive IGNORE inserts ensure upgraded installs receive newly added seed items
            // without overwriting downloaded Quran verses or user records.
            dao.insertVersesIgnore(QuranVerseSeed.verses)
            dao.insertHadithsIgnore(HadithSeed.hadiths)
            dao.insertTafsirsIgnore(TafsirAndFiqhSeed.tafsirEntries)
            dao.insertFiqhTopicsIgnore(TafsirAndFiqhSeed.fiqhTopics)
            dao.insertDailyVerses(QuranVerseSeed.dailyVersePool)
            isSeeded = true
        }
    }

    fun observeVersesForSurah(surahNumber: Int): Flow<List<VerseEntity>> =
        dao.observeVersesBySurah(surahNumber)

    fun observeVersesForJuz(juzNumber: Int): Flow<List<VerseEntity>> =
        dao.observeVersesByJuz(juzNumber)

    fun observeVersesForPage(pageNumber: Int): Flow<List<VerseEntity>> =
        dao.observeVersesByPage(pageNumber)

    fun observeTafsirsForSurah(surahNumber: Int): Flow<List<TafsirEntity>> =
        dao.observeTafsirsBySurah(surahNumber)

    private suspend fun saveFetchedVersesPreservingTags(fetched: List<VerseEntity>) {
        if (fetched.isEmpty()) return
        val merged = fetched.map { v ->
            val tags = seedTagsById[v.id]
            if (!tags.isNullOrBlank()) v.copy(topicTags = tags) else v
        }
        // Chunked insert prevents SQLite bind-parameter spikes on 6,236-verse imports
        merged.chunked(500).forEach { batch ->
            dao.insertVerses(batch)
        }
    }

    suspend fun ensureSurahLoaded(surah: SurahEntity, forceRefresh: Boolean = false): Result<Unit> {
        ensureSeeded()
        val cachedCount = dao.countVersesForSurah(surah.number)
        if (!forceRefresh && cachedCount >= surah.verseCount) {
            return Result.success(Unit)
        }
        return QuranApiClient.fetchSurah(surah.number, surah.nameTr)
            .mapCatching { verses ->
                saveFetchedVersesPreservingTags(verses)
            }
    }

    suspend fun ensureJuzLoaded(juzNumber: Int, forceRefresh: Boolean = false): Result<Unit> {
        ensureSeeded()
        val expectedMin = if (juzNumber == 30) 560 else 100
        val cachedCount = dao.countVersesForJuz(juzNumber)
        val totalCached = dao.observeVerseCount().first()
        if (!forceRefresh && (totalCached >= 6236 || cachedCount >= expectedMin)) {
            return Result.success(Unit)
        }
        return QuranApiClient.fetchJuz(juzNumber, surahNameByNumber)
            .mapCatching { verses ->
                saveFetchedVersesPreservingTags(verses)
            }
    }

    suspend fun ensurePageLoaded(pageNumber: Int, forceRefresh: Boolean = false): Result<Unit> {
        ensureSeeded()
        val totalCached = dao.observeVerseCount().first()
        val cachedCount = dao.countVersesForPage(pageNumber)
        if (!forceRefresh && (totalCached >= 6236 || (cachedCount > 0 && pageNumber == 1 && cachedCount >= 7))) {
            return Result.success(Unit)
        }
        return QuranApiClient.fetchPage(pageNumber, surahNameByNumber)
            .mapCatching { verses ->
                saveFetchedVersesPreservingTags(verses)
            }
    }

    suspend fun downloadFullQuran(onProgress: (Float, String) -> Unit): Result<Int> {
        ensureSeeded()
        return QuranApiClient.fetchFullQuran(surahNameByNumber, onProgress)
            .mapCatching { allVerses ->
                saveFetchedVersesPreservingTags(allVerses)
                allVerses.size
            }
    }

    suspend fun getVerseById(id: String): VerseEntity? = dao.getVerseById(id)

    suspend fun getAllSurahsSync(): List<SurahEntity> {
        ensureSeeded()
        return QuranSurahSeed.all114Surahs
    }

    suspend fun getAllVersesSync(): List<VerseEntity> {
        ensureSeeded()
        return dao.getAllVersesSync()
    }

    suspend fun getAllHadithsSync(): List<HadithEntity> {
        ensureSeeded()
        return dao.getAllHadithsSync()
    }

    suspend fun getAllTafsirsSync(): List<TafsirEntity> {
        ensureSeeded()
        return dao.getAllTafsirsSync()
    }

    suspend fun getAllFiqhSync(): List<FiqhTopicEntity> {
        ensureSeeded()
        return dao.getAllFiqhSync()
    }

    suspend fun pickDailyVerseForToday(epochDay: Long): VerseEntity? {
        ensureSeeded()
        val pool = dao.getDailyVersePool()
        if (pool.isEmpty()) return dao.getVerseById("94:5")

        val alreadyToday = pool.firstOrNull { it.lastShownEpochDay == epochDay }
        if (alreadyToday != null) {
            return dao.getVerseById(alreadyToday.verseId)
        }

        val unshown = pool.filter { it.lastShownEpochDay < 0L }
        val chosen = if (unshown.isNotEmpty()) {
            unshown.random()
        } else {
            pool.minByOrNull { it.lastShownEpochDay } ?: pool.first()
        }
        dao.markDailyVerseShown(chosen.verseId, epochDay)
        return dao.getVerseById(chosen.verseId)
    }

    suspend fun searchAll(rawQuery: String): UnifiedSearchResults = withContext(Dispatchers.Default) {
        val q = rawQuery.trim()
        if (q.isEmpty()) return@withContext UnifiedSearchResults()
        ensureSeeded()

        val surahNum = q.toIntOrNull()
        val matchedSurahs = QuranSurahSeed.all114Surahs
            .map { s ->
                val score = if (surahNum != null && s.number == surahNum) 100
                else TurkishTextMatcher.scoreForSearch(q, s.nameTr, s.meaningTr, s.revelationPlace, s.number.toString())
                s to score
            }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .map { it.first }

        val matchedVerses = dao.getAllVersesSync()
            .map { v ->
                val score = if (q == v.id || q == "${v.surahNumber}:${v.ayahNumber}") 100
                else TurkishTextMatcher.scoreForSearch(
                    q, v.surahNameTr, v.mealDiyanet, v.mealAlternatif, v.topicTags, v.id
                )
                v to score
            }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .take(60)
            .map { it.first }

        val matchedHadiths = dao.getAllHadithsSync()
            .map { h ->
                h to TurkishTextMatcher.scoreForSearch(
                    q, h.book, h.referenceNumber, h.topic, h.turkishText, h.narrator, h.grading
                )
            }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .map { it.first }

        val matchedTafsirs = dao.getAllTafsirsSync()
            .map { t ->
                t to TurkishTextMatcher.scoreForSearch(
                    q, t.surahNameTr, t.mufassir, t.workTitle, t.topic, t.verseMealSnippet, t.tafsirText
                )
            }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .map { it.first }

        val matchedFiqh = dao.getAllFiqhSync()
            .map { f ->
                f to TurkishTextMatcher.scoreForSearch(
                    q, f.category, f.title, f.summary, f.hanefi, f.safii, f.maliki, f.hanbeli, f.evidenceSources
                )
            }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .map { it.first }

        val matchedDuas = DuaSeed.allDuas
            .map { d ->
                d to TurkishTextMatcher.scoreForSearch(
                    q, d.title, d.category, d.turkishMeaning, d.transliteration, d.source, d.occasionNote
                )
            }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .map { it.first }

        val matchedQuestions = dao.observeQuestions().first()
            .map { qItem ->
                qItem to TurkishTextMatcher.scoreForSearch(
                    q, qItem.questionText, qItem.detectedTopic, qItem.shortAnswer, qItem.conclusion
                )
            }
            .filter { it.second > 0 }
            .sortedWith(compareByDescending<Pair<QuestionHistoryEntity, Int>> { it.second }.thenByDescending { it.first.createdAtMillis })
            .map { it.first }

        UnifiedSearchResults(
            surahs = matchedSurahs,
            verses = matchedVerses,
            hadiths = matchedHadiths,
            tafsirs = matchedTafsirs,
            fiqhTopics = matchedFiqh,
            duas = matchedDuas,
            questions = matchedQuestions
        )
    }

    suspend fun toggleBookmark(entity: BookmarkEntity): Boolean {
        val existing = dao.getBookmark(entity.id)
        return if (existing != null) {
            dao.deleteBookmarkById(entity.id)
            false
        } else {
            dao.insertBookmark(entity)
            true
        }
    }

    suspend fun deleteBookmark(id: String) = dao.deleteBookmarkById(id)

    suspend fun saveQuestion(item: QuestionHistoryEntity) = dao.insertQuestion(item)

    suspend fun getQuestionById(id: String): QuestionHistoryEntity? = dao.getQuestionById(id)

    suspend fun setQuestionHelpful(id: String, helpful: Boolean) = dao.setQuestionHelpful(id, helpful)

    suspend fun deleteQuestion(id: String) = dao.deleteQuestionById(id)

    suspend fun clearQuestionHistory() = dao.clearQuestionHistory()
}
