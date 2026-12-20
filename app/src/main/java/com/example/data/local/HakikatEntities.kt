package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quran_surahs")
data class SurahEntity(
    @PrimaryKey val number: Int,
    val nameTr: String,
    val nameAr: String,
    val meaningTr: String,
    val verseCount: Int,
    val revelationPlace: String, // "Mekki" or "Medeni"
    val startJuz: Int,
    val startPage: Int
)

@Entity(tableName = "quran_verses")
data class VerseEntity(
    @PrimaryKey val id: String, // e.g. "94:5"
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahNameTr: String,
    val arabicText: String,
    val mealDiyanet: String,
    val mealAlternatif: String,
    val translationSource: String,
    val altTranslationSource: String,
    val juz: Int,
    val page: Int,
    val topicTags: String // comma-separated Turkish tags
)

@Entity(tableName = "hadiths")
data class HadithEntity(
    @PrimaryKey val id: String,
    val book: String, // e.g. "Sahih-i Buhari"
    val referenceNumber: String, // e.g. "İman, 1"
    val topic: String, // İman, İbadet, Ahlak, Aile, Ticaret, Dua, Günlük yaşam, Ahiret, Peygamberimizin hayatı
    val arabicText: String,
    val turkishText: String,
    val narrator: String,
    val grading: String, // e.g. "Sahih"
    val gradingSource: String
)

@Entity(tableName = "tafsir_entries")
data class TafsirEntity(
    @PrimaryKey val id: String,
    val surahNumber: Int,
    val ayahRange: String, // e.g. "5-6"
    val surahNameTr: String,
    val mufassir: String,
    val workTitle: String,
    val topic: String,
    val verseMealSnippet: String,
    val tafsirText: String,
    val editorialNote: String,
    val licenseInfo: String
)

@Entity(tableName = "fiqh_opinions")
data class FiqhTopicEntity(
    @PrimaryKey val id: String,
    val category: String, // Abdest, Gusül, Namaz, Oruç, Zekât, Hac, Aile hayatı, Alışveriş, Ticaret, Helal ve haram, Günlük yaşam
    val title: String,
    val summary: String,
    val hanefi: String,
    val safii: String,
    val maliki: String,
    val hanbeli: String,
    val evidenceSources: String,
    val editorialCaution: String
)

@Entity(tableName = "daily_verses")
data class DailyVerseEntity(
    @PrimaryKey val verseId: String,
    val editorialOrder: Int,
    val lastShownEpochDay: Long = -1L
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String, // e.g. "VERSE_94:5"
    val itemType: String, // VERSE, HADITH, QUESTION, ANSWER, FIQH, TAFSIR
    val refKey: String,
    val title: String,
    val subtitle: String,
    val bodyPreview: String,
    val arabicText: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "questions")
data class QuestionHistoryEntity(
    @PrimaryKey val id: String,
    val questionText: String,
    val detectedTopic: String,
    val shortAnswer: String,
    val quranRefsJson: String,
    val hadithRefsJson: String,
    val scholarViews: String,
    val madhhabViews: String,
    val conclusion: String,
    val bibliography: String,
    val verifiedSourceCount: Int,
    val sourceFound: Boolean,
    val helpfulMarked: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)
