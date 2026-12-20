package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class SurahVerseCount(
    val surahNumber: Int,
    val count: Int
)

@Dao
interface HakikatDao {
    // Surahs
    @Query("SELECT * FROM quran_surahs ORDER BY number ASC")
    fun observeSurahs(): Flow<List<SurahEntity>>

    @Query("SELECT * FROM quran_surahs WHERE nameTr LIKE '%' || :query || '%' OR meaningTr LIKE '%' || :query || '%' OR CAST(number AS TEXT) = :query ORDER BY number ASC")
    suspend fun searchSurahs(query: String): List<SurahEntity>

    @Query("SELECT COUNT(*) FROM quran_surahs")
    suspend fun countSurahs(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSurahs(items: List<SurahEntity>)

    // Verses
    @Query("SELECT * FROM quran_verses ORDER BY surahNumber ASC, ayahNumber ASC")
    fun observeAllVerses(): Flow<List<VerseEntity>>

    @Query("SELECT * FROM quran_verses WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
    fun observeVersesBySurah(surahNumber: Int): Flow<List<VerseEntity>>

    @Query("SELECT * FROM quran_verses WHERE juz = :juzNumber ORDER BY surahNumber ASC, ayahNumber ASC")
    fun observeVersesByJuz(juzNumber: Int): Flow<List<VerseEntity>>

    @Query("SELECT * FROM quran_verses WHERE page = :pageNumber ORDER BY surahNumber ASC, ayahNumber ASC")
    fun observeVersesByPage(pageNumber: Int): Flow<List<VerseEntity>>

    @Query("SELECT COUNT(*) FROM quran_verses")
    fun observeVerseCount(): Flow<Int>

    @Query("SELECT surahNumber, COUNT(*) AS count FROM quran_verses GROUP BY surahNumber")
    fun observeSurahVerseCounts(): Flow<List<SurahVerseCount>>

    @Query("SELECT COUNT(*) FROM quran_verses WHERE surahNumber = :surahNumber")
    suspend fun countVersesForSurah(surahNumber: Int): Int

    @Query("SELECT COUNT(*) FROM quran_verses WHERE juz = :juzNumber")
    suspend fun countVersesForJuz(juzNumber: Int): Int

    @Query("SELECT COUNT(*) FROM quran_verses WHERE page = :pageNumber")
    suspend fun countVersesForPage(pageNumber: Int): Int

    @Query("SELECT * FROM quran_verses WHERE id = :id LIMIT 1")
    suspend fun getVerseById(id: String): VerseEntity?

    @Query("SELECT * FROM quran_verses WHERE mealDiyanet LIKE '%' || :query || '%' OR mealAlternatif LIKE '%' || :query || '%' OR surahNameTr LIKE '%' || :query || '%' OR topicTags LIKE '%' || :query || '%' ORDER BY surahNumber ASC, ayahNumber ASC")
    suspend fun searchVerses(query: String): List<VerseEntity>

    @Query("SELECT * FROM quran_verses ORDER BY surahNumber ASC, ayahNumber ASC")
    suspend fun getAllVersesSync(): List<VerseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerses(items: List<VerseEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertVersesIgnore(items: List<VerseEntity>)

    // Hadiths
    @Query("SELECT * FROM hadiths ORDER BY book ASC, id ASC")
    fun observeHadiths(): Flow<List<HadithEntity>>

    @Query("SELECT * FROM hadiths WHERE topic = :topic ORDER BY book ASC")
    fun observeHadithsByTopic(topic: String): Flow<List<HadithEntity>>

    @Query("SELECT * FROM hadiths WHERE turkishText LIKE '%' || :query || '%' OR book LIKE '%' || :query || '%' OR topic LIKE '%' || :query || '%' OR narrator LIKE '%' || :query || '%'")
    suspend fun searchHadiths(query: String): List<HadithEntity>

    @Query("SELECT * FROM hadiths")
    suspend fun getAllHadithsSync(): List<HadithEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHadiths(items: List<HadithEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertHadithsIgnore(items: List<HadithEntity>)

    // Tafsir
    @Query("SELECT * FROM tafsir_entries ORDER BY surahNumber ASC, id ASC")
    fun observeTafsirs(): Flow<List<TafsirEntity>>

    @Query("SELECT * FROM tafsir_entries WHERE surahNumber = :surahNumber")
    fun observeTafsirsBySurah(surahNumber: Int): Flow<List<TafsirEntity>>

    @Query("SELECT * FROM tafsir_entries WHERE tafsirText LIKE '%' || :query || '%' OR surahNameTr LIKE '%' || :query || '%' OR mufassir LIKE '%' || :query || '%' OR topic LIKE '%' || :query || '%'")
    suspend fun searchTafsirs(query: String): List<TafsirEntity>

    @Query("SELECT * FROM tafsir_entries")
    suspend fun getAllTafsirsSync(): List<TafsirEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTafsirs(items: List<TafsirEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTafsirsIgnore(items: List<TafsirEntity>)

    // Fiqh
    @Query("SELECT * FROM fiqh_opinions ORDER BY category ASC, title ASC")
    fun observeFiqhTopics(): Flow<List<FiqhTopicEntity>>

    @Query("SELECT * FROM fiqh_opinions WHERE title LIKE '%' || :query || '%' OR summary LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' OR hanefi LIKE '%' || :query || '%' OR safii LIKE '%' || :query || '%'")
    suspend fun searchFiqh(query: String): List<FiqhTopicEntity>

    @Query("SELECT * FROM fiqh_opinions")
    suspend fun getAllFiqhSync(): List<FiqhTopicEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFiqhTopics(items: List<FiqhTopicEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFiqhTopicsIgnore(items: List<FiqhTopicEntity>)

    // Daily Verses
    @Query("SELECT * FROM daily_verses ORDER BY editorialOrder ASC")
    suspend fun getDailyVersePool(): List<DailyVerseEntity>

    @Query("UPDATE daily_verses SET lastShownEpochDay = :epochDay WHERE verseId = :verseId")
    suspend fun markDailyVerseShown(verseId: String, epochDay: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDailyVerses(items: List<DailyVerseEntity>)

    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY createdAtMillis DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE id = :id LIMIT 1")
    suspend fun getBookmark(id: String): BookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(item: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: String)

    // Question History
    @Query("SELECT * FROM questions ORDER BY createdAtMillis DESC")
    fun observeQuestions(): Flow<List<QuestionHistoryEntity>>

    @Query("SELECT * FROM questions WHERE id = :id LIMIT 1")
    suspend fun getQuestionById(id: String): QuestionHistoryEntity?

    @Query("SELECT * FROM questions WHERE questionText LIKE '%' || :query || '%' OR shortAnswer LIKE '%' || :query || '%' ORDER BY createdAtMillis DESC")
    suspend fun searchQuestions(query: String): List<QuestionHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(item: QuestionHistoryEntity)

    @Query("UPDATE questions SET helpfulMarked = :helpful WHERE id = :id")
    suspend fun setQuestionHelpful(id: String, helpful: Boolean)

    @Query("DELETE FROM questions WHERE id = :id")
    suspend fun deleteQuestionById(id: String)

    @Query("DELETE FROM questions")
    suspend fun clearQuestionHistory()
}
