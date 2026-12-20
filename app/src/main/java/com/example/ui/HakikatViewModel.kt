package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GroundedAnswerResult
import com.example.ai.HakikatAiService
import com.example.audio.AudioPlaybackState
import com.example.audio.QuranAudioPlayer
import com.example.data.cloud.CloudAuditLog
import com.example.data.cloud.CloudCuratedSource
import com.example.data.cloud.CloudErrorReport
import com.example.data.cloud.CloudRepository
import com.example.data.local.BookmarkEntity
import com.example.data.local.FiqhTopicEntity
import com.example.data.local.HadithEntity
import com.example.data.local.HakikatDatabase
import com.example.data.local.HakikatRepository
import com.example.data.local.PreferencesRepository
import com.example.data.local.QuestionHistoryEntity
import com.example.data.local.SurahEntity
import com.example.data.local.TafsirEntity
import com.example.data.local.UnifiedSearchResults
import com.example.data.local.UserPreferences
import com.example.data.local.VerseEntity
import com.example.firebase.isAdminUser
import com.example.notification.DailyVerseNotifier
import com.example.notification.DailyVerseWorker
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.util.UUID

sealed interface QaUiState {
    data object Idle : QaUiState
    data class Loading(val stageText: String) : QaUiState
    data class Success(val result: GroundedAnswerResult, val questionId: String) : QaUiState
    data class Error(val message: String, val question: String) : QaUiState
}

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Loading : SearchUiState
    data class Results(val query: String, val data: UnifiedSearchResults) : SearchUiState
    data class Error(val message: String) : SearchUiState
}

sealed interface QuranDownloadState {
    data object Idle : QuranDownloadState
    data class Downloading(val progress: Float, val status: String) : QuranDownloadState
    data class Completed(val verseCount: Int) : QuranDownloadState
    data class Error(val message: String) : QuranDownloadState
}

sealed interface ReaderLoadState {
    data object Idle : ReaderLoadState
    data object Loading : ReaderLoadState
    data class Error(val message: String) : ReaderLoadState
}

class HakikatViewModel(application: Application) : AndroidViewModel(application) {
    private val db = HakikatDatabase.getInstance(application)
    val repository = HakikatRepository(db.hakikatDao())
    private val prefsRepo = PreferencesRepository(application)
    private val aiService = HakikatAiService(repository)
    private val cloudRepo = CloudRepository(application)
    private val auth: FirebaseAuth = Firebase.auth
    private val audioPlayer = QuranAudioPlayer()
    val audioState: StateFlow<AudioPlaybackState> = audioPlayer.state

    private val _currentUser = MutableStateFlow<FirebaseUser?>(auth.currentUser)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    private val _isAdmin = MutableStateFlow(isAdminUser(auth.currentUser))
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        _currentUser.value = user
        val adminFlag = isAdminUser(user)
        _isAdmin.value = adminFlag
        if (user != null) {
            viewModelScope.launch {
                cloudRepo.upsertUserProfile(
                    displayName = user.displayName ?: "Hakikat Kullanıcısı",
                    email = user.email,
                    photoUrl = user.photoUrl?.toString()
                )
            }
            if (adminFlag) {
                startAdminStreams()
            } else {
                stopAdminStreams()
            }
        } else {
            stopAdminStreams()
        }
    }

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UserPreferences()
    )

    val surahs: StateFlow<List<SurahEntity>> = repository.surahs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    val cachedVerseCount: StateFlow<Int> = repository.cachedVerseCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = 0
    )

    val surahVerseCounts: StateFlow<Map<Int, Int>> = kotlinx.coroutines.flow.flow {
        repository.surahVerseCounts.collect { list ->
            emit(list.associate { it.surahNumber to it.count })
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyMap()
    )

    private val _quranDownloadState = MutableStateFlow<QuranDownloadState>(QuranDownloadState.Idle)
    val quranDownloadState: StateFlow<QuranDownloadState> = _quranDownloadState.asStateFlow()

    private val _readerLoadState = MutableStateFlow<ReaderLoadState>(ReaderLoadState.Idle)
    val readerLoadState: StateFlow<ReaderLoadState> = _readerLoadState.asStateFlow()

    val hadiths: StateFlow<List<HadithEntity>> = repository.hadiths.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    val tafsirs: StateFlow<List<TafsirEntity>> = repository.tafsirs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    val fiqhTopics: StateFlow<List<FiqhTopicEntity>> = repository.fiqhTopics.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.bookmarks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    val questionHistory: StateFlow<List<QuestionHistoryEntity>> = repository.questionHistory.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    private val _dailyVerse = MutableStateFlow<VerseEntity?>(null)
    val dailyVerse: StateFlow<VerseEntity?> = _dailyVerse.asStateFlow()

    private val _qaState = MutableStateFlow<QaUiState>(QaUiState.Idle)
    val qaState: StateFlow<QaUiState> = _qaState.asStateFlow()

    private val _searchState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val searchState: StateFlow<SearchUiState> = _searchState.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _adminReports = MutableStateFlow<List<CloudErrorReport>>(emptyList())
    val adminReports: StateFlow<List<CloudErrorReport>> = _adminReports.asStateFlow()

    private val _adminSources = MutableStateFlow<List<CloudCuratedSource>>(emptyList())
    val adminSources: StateFlow<List<CloudCuratedSource>> = _adminSources.asStateFlow()

    private val _adminAuditLogs = MutableStateFlow<List<CloudAuditLog>>(emptyList())
    val adminAuditLogs: StateFlow<List<CloudAuditLog>> = _adminAuditLogs.asStateFlow()

    private val _adminError = MutableStateFlow<String?>(null)
    val adminError: StateFlow<String?> = _adminError.asStateFlow()

    private var adminStreamJob: Job? = null
    private var askJob: Job? = null
    private var searchJob: Job? = null

    init {
        auth.addAuthStateListener(authListener)
        viewModelScope.launch {
            repository.ensureSeeded()
            val todayEpochDay = System.currentTimeMillis() / 86_400_000L
            val verse = repository.pickDailyVerseForToday(todayEpochDay)
            _dailyVerse.value = verse
            if (verse != null) {
                prefsRepo.setLastDailyVerse(verse.id, todayEpochDay)
            }
            val currentPrefs = prefsRepo.preferencesFlow.first()
            if (currentPrefs.dailyNotifEnabled && currentPrefs.scheduledNotifTimeText.isBlank()) {
                DailyVerseWorker.scheduleNextDailyVerse(getApplication(), prefsRepo)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        auth.removeAuthStateListener(authListener)
        stopAdminStreams()
        audioPlayer.release()
    }

    fun toggleVerseAudio(surahNumber: Int, ayahNumber: Int) {
        audioPlayer.toggleVerse(surahNumber, ayahNumber)
    }

    fun stopAudio() {
        audioPlayer.stop()
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun showFeedback(message: String) {
        _feedbackMessage.value = message
    }

    fun observeVersesForSurah(surahNumber: Int) = repository.observeVersesForSurah(surahNumber)

    fun observeVersesForJuz(juzNumber: Int) = repository.observeVersesForJuz(juzNumber)

    fun observeVersesForPage(pageNumber: Int) = repository.observeVersesForPage(pageNumber)

    private var readerLoadJob: Job? = null
    private var fullDownloadJob: Job? = null

    fun resetReaderLoadState() {
        _readerLoadState.value = ReaderLoadState.Idle
    }

    fun loadSurahIfNeeded(surah: SurahEntity, forceRefresh: Boolean = false) {
        readerLoadJob?.cancel()
        readerLoadJob = viewModelScope.launch {
            _readerLoadState.value = ReaderLoadState.Loading
            repository.ensureSurahLoaded(surah, forceRefresh)
                .onSuccess {
                    _readerLoadState.value = ReaderLoadState.Idle
                }
                .onFailure { err ->
                    _readerLoadState.value = ReaderLoadState.Error(
                        err.message ?: "Sure yüklenemedi. İnternet bağlantınızı kontrol edip tekrar deneyin."
                    )
                }
        }
    }

    fun loadJuzIfNeeded(juzNumber: Int, forceRefresh: Boolean = false) {
        readerLoadJob?.cancel()
        readerLoadJob = viewModelScope.launch {
            _readerLoadState.value = ReaderLoadState.Loading
            repository.ensureJuzLoaded(juzNumber, forceRefresh)
                .onSuccess {
                    _readerLoadState.value = ReaderLoadState.Idle
                }
                .onFailure { err ->
                    _readerLoadState.value = ReaderLoadState.Error(
                        err.message ?: "Cüz yüklenemedi. İnternet bağlantınızı kontrol edip tekrar deneyin."
                    )
                }
        }
    }

    fun loadPageIfNeeded(pageNumber: Int, forceRefresh: Boolean = false) {
        readerLoadJob?.cancel()
        readerLoadJob = viewModelScope.launch {
            _readerLoadState.value = ReaderLoadState.Loading
            repository.ensurePageLoaded(pageNumber, forceRefresh)
                .onSuccess {
                    _readerLoadState.value = ReaderLoadState.Idle
                }
                .onFailure { err ->
                    _readerLoadState.value = ReaderLoadState.Error(
                        err.message ?: "Sayfa yüklenemedi. İnternet bağlantınızı kontrol edip tekrar deneyin."
                    )
                }
        }
    }

    fun downloadFullQuran() {
        if (_quranDownloadState.value is QuranDownloadState.Downloading) return
        fullDownloadJob?.cancel()
        fullDownloadJob = viewModelScope.launch {
            _quranDownloadState.value = QuranDownloadState.Downloading(0.05f, "Bağlantı hazırlanıyor…")
            repository.downloadFullQuran { progress, status ->
                _quranDownloadState.value = QuranDownloadState.Downloading(progress, status)
            }.onSuccess { count ->
                _quranDownloadState.value = QuranDownloadState.Completed(count)
                _feedbackMessage.value = "Tüm Kur'an-ı Kerim ($count ayet) çevrimdışı kullanım için kaydedildi."
            }.onFailure { err ->
                val msg = err.message ?: "Kur'an indirilemedi. İnternet bağlantınızı kontrol edin."
                _quranDownloadState.value = QuranDownloadState.Error(msg)
                _feedbackMessage.value = msg
            }
        }
    }

    fun openVerseById(verseId: String, onFound: (VerseEntity) -> Unit) {
        viewModelScope.launch {
            repository.ensureSeeded()
            val v = repository.getVerseById(verseId)
            if (v != null) {
                onFound(v)
            } else {
                _feedbackMessage.value = "Ayet kaydı bulunamadı."
            }
        }
    }

    fun askQuestion(question: String) {
        val clean = question.trim()
        if (clean.isEmpty()) {
            _qaState.value = QaUiState.Error("Lütfen araştırmak istediğiniz dinî soruyu yazın.", clean)
            return
        }
        if (clean.length > 500) {
            _qaState.value = QaUiState.Error("Sorunuz çok uzun. Lütfen 500 karakteri geçmeyin.", clean)
            return
        }

        askJob?.cancel()
        askJob = viewModelScope.launch {
            _qaState.value = QaUiState.Loading("Konu ve kavramlar belirleniyor…")
            val result = aiService.askGroundedQuestion(clean) { stage ->
                _qaState.value = QaUiState.Loading(stage)
            }
            result.onSuccess { answer ->
                val qId = UUID.randomUUID().toString().replace("-", "")
                val entity = QuestionHistoryEntity(
                    id = qId,
                    questionText = answer.question,
                    detectedTopic = answer.detectedTopic,
                    shortAnswer = answer.shortAnswer,
                    quranRefsJson = serializeCitedVerses(answer.citedVerses),
                    hadithRefsJson = serializeCitedHadiths(answer.citedHadiths),
                    scholarViews = answer.scholarViews,
                    madhhabViews = answer.madhhabViews,
                    conclusion = answer.conclusion,
                    bibliography = answer.bibliography.joinToString("\n"),
                    verifiedSourceCount = answer.citedVerses.size + answer.citedHadiths.size,
                    sourceFound = answer.sourceFound
                )
                repository.saveQuestion(entity)
                if (_currentUser.value != null) {
                    cloudRepo.syncQuestion(entity)
                }
                _qaState.value = QaUiState.Success(answer, qId)
            }.onFailure { err ->
                _qaState.value = QaUiState.Error(
                    err.message ?: "Soru işlenemedi. İnternet bağlantınızı kontrol edip tekrar deneyin.",
                    clean
                )
            }
        }
    }

    fun openSavedQuestion(item: QuestionHistoryEntity) {
        viewModelScope.launch {
            val allVersesMap = repository.getAllVersesSync().associateBy { it.id }
            val allHadithsMap = repository.getAllHadithsSync().associateBy { it.id }
            val citedVerses = deserializeCitedVerses(item.quranRefsJson, allVersesMap)
            val citedHadiths = deserializeCitedHadiths(item.hadithRefsJson, allHadithsMap)
            val localVerses = citedVerses.mapNotNull { allVersesMap[it.referenceId] }
            val result = GroundedAnswerResult(
                question = item.questionText,
                detectedTopic = item.detectedTopic,
                shortAnswer = item.shortAnswer,
                verifiedVerses = localVerses,
                citedVerses = citedVerses,
                citedHadiths = citedHadiths,
                scholarViews = item.scholarViews,
                madhhabViews = item.madhhabViews,
                conclusion = item.conclusion,
                bibliography = item.bibliography.split("\n").filter { it.isNotBlank() },
                sourceFound = item.sourceFound,
                hasLocalVerifiedSource = citedVerses.any { it.verifiedLocally } || citedHadiths.any { it.verifiedLocally }
            )
            _qaState.value = QaUiState.Success(result, item.id)
        }
    }

    private fun serializeCitedVerses(list: List<com.example.ai.CitedVerse>): String {
        val arr = JSONArray()
        list.forEach { v ->
            arr.put(
                org.json.JSONObject().apply {
                    put("referenceId", v.referenceId)
                    put("surahName", v.surahName)
                    put("ayahNumber", v.ayahNumber)
                    put("arabicText", v.arabicText)
                    put("turkishMeal", v.turkishMeal)
                    put("mealSource", v.mealSource)
                    put("verifiedLocally", v.verifiedLocally)
                }
            )
        }
        return arr.toString()
    }

    private fun serializeCitedHadiths(list: List<com.example.ai.CitedHadith>): String {
        val arr = JSONArray()
        list.forEach { h ->
            arr.put(
                org.json.JSONObject().apply {
                    put("referenceId", h.referenceId)
                    put("book", h.book)
                    put("referenceNumber", h.referenceNumber)
                    put("turkishText", h.turkishText)
                    put("narrator", h.narrator)
                    put("grading", h.grading)
                    put("gradingSource", h.gradingSource)
                    put("verifiedLocally", h.verifiedLocally)
                }
            )
        }
        return arr.toString()
    }

    private fun deserializeCitedVerses(json: String, map: Map<String, VerseEntity>): List<com.example.ai.CitedVerse> {
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx)
                if (obj != null) {
                    com.example.ai.CitedVerse(
                        referenceId = obj.optString("referenceId"),
                        surahName = obj.optString("surahName"),
                        ayahNumber = obj.optString("ayahNumber"),
                        arabicText = obj.optString("arabicText"),
                        turkishMeal = obj.optString("turkishMeal"),
                        mealSource = obj.optString("mealSource"),
                        verifiedLocally = obj.optBoolean("verifiedLocally", false)
                    )
                } else {
                    val legacyId = arr.optString(idx)
                    map[legacyId]?.let { v ->
                        com.example.ai.CitedVerse(
                            referenceId = v.id,
                            surahName = v.surahNameTr,
                            ayahNumber = v.ayahNumber.toString(),
                            arabicText = v.arabicText,
                            turkishMeal = v.mealDiyanet,
                            mealSource = v.translationSource,
                            verifiedLocally = true
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun deserializeCitedHadiths(json: String, map: Map<String, HadithEntity>): List<com.example.ai.CitedHadith> {
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx)
                if (obj != null) {
                    com.example.ai.CitedHadith(
                        referenceId = obj.optString("referenceId"),
                        book = obj.optString("book"),
                        referenceNumber = obj.optString("referenceNumber"),
                        turkishText = obj.optString("turkishText"),
                        narrator = obj.optString("narrator"),
                        grading = obj.optString("grading"),
                        gradingSource = obj.optString("gradingSource"),
                        verifiedLocally = obj.optBoolean("verifiedLocally", false)
                    )
                } else {
                    val legacyId = arr.optString(idx)
                    map[legacyId]?.let { h ->
                        com.example.ai.CitedHadith(
                            referenceId = h.id,
                            book = h.book,
                            referenceNumber = h.referenceNumber,
                            turkishText = h.turkishText,
                            narrator = h.narrator,
                            grading = h.grading,
                            gradingSource = h.gradingSource,
                            verifiedLocally = true
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun markQuestionHelpful(questionId: String) {
        viewModelScope.launch {
            repository.setQuestionHelpful(questionId, true)
            val updated = repository.getQuestionById(questionId)
            if (updated != null && _currentUser.value != null) {
                cloudRepo.syncQuestion(updated)
            }
            _feedbackMessage.value = "Geri bildiriminiz için teşekkür ederiz."
        }
    }

    fun submitErrorReport(questionText: String, answerSnippet: String, reason: String) {
        if (_currentUser.value == null) {
            _feedbackMessage.value = "Hatalı bilgi bildirimi göndermek için Profil sekmesinden Google ile giriş yapın."
            return
        }
        viewModelScope.launch {
            cloudRepo.submitErrorReport(questionText, answerSnippet, reason)
                .onSuccess {
                    _feedbackMessage.value = "Bildiriminiz inceleme için yönetici paneline iletildi."
                }
                .onFailure {
                    _feedbackMessage.value = it.message ?: "Bildirim gönderilemedi."
                }
        }
    }

    fun performSearch(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) {
            _searchState.value = SearchUiState.Idle
            return
        }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _searchState.value = SearchUiState.Loading
            try {
                val results = repository.searchAll(clean)
                _searchState.value = SearchUiState.Results(clean, results)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _searchState.value = SearchUiState.Error(e.message ?: "Arama sırasında bir hata oluştu.")
            }
        }
    }

    fun toggleBookmark(bookmark: BookmarkEntity) {
        viewModelScope.launch {
            val saved = repository.toggleBookmark(bookmark)
            if (_currentUser.value != null) {
                if (saved) cloudRepo.syncBookmark(bookmark) else cloudRepo.deleteCloudBookmark(bookmark.id)
            }
            _feedbackMessage.value = if (saved) "Kaydedilenlere eklendi." else "Kaydedilenlerden çıkarıldı."
        }
    }

    fun deleteBookmark(id: String) {
        viewModelScope.launch {
            repository.deleteBookmark(id)
            if (_currentUser.value != null) {
                cloudRepo.deleteCloudBookmark(id)
            }
            _feedbackMessage.value = "Kayıt silindi."
        }
    }

    fun clearQuestionHistory() {
        viewModelScope.launch {
            repository.clearQuestionHistory()
            _feedbackMessage.value = "Soru geçmişi temizlendi."
        }
    }

    fun deleteQuestion(id: String) {
        viewModelScope.launch {
            repository.deleteQuestion(id)
            _feedbackMessage.value = "Soru silindi."
        }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setArabicFontSize(sizeSp: Float) {
        viewModelScope.launch { prefsRepo.setArabicFontSize(sizeSp) }
    }

    fun setTurkishFontSize(sizeSp: Float) {
        viewModelScope.launch { prefsRepo.setTurkishFontSize(sizeSp) }
    }

    fun setMealSource(source: String) {
        viewModelScope.launch { prefsRepo.setMealSource(source) }
    }

    fun setLastRead(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch { prefsRepo.setLastRead(surahNumber, ayahNumber) }
    }

    fun setOnboardingCompleted() {
        viewModelScope.launch { prefsRepo.setOnboardingCompleted(true) }
    }

    fun setDailyNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setDailyNotifEnabled(enabled)
            if (enabled) {
                DailyVerseWorker.scheduleNextDailyVerse(getApplication(), prefsRepo)
                _feedbackMessage.value = "Günün ayeti bildirimi 08.00–22.00 arası rastgele saate planlandı."
            } else {
                DailyVerseWorker.cancelDailyVerse(getApplication())
                prefsRepo.setScheduledNotifTimeText("")
                _feedbackMessage.value = "Günlük ayet bildirimi kapatıldı."
            }
        }
    }

    fun sendTestDailyNotification() {
        viewModelScope.launch {
            val verse = _dailyVerse.value ?: repository.getVerseById("94:5") ?: return@launch
            val sent = DailyVerseNotifier.showVerseNotification(getApplication(), verse)
            _feedbackMessage.value = if (sent) {
                "Günün ayeti test bildirimi gönderildi."
            } else {
                "Bildirim izni verilmediği için gönderilemedi."
            }
        }
    }

    fun shareText(context: Context, title: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, "$text\n\n— HAKİKAT | Merak ettiğini sor, kaynağını öğren.")
        }
        context.startActivity(Intent.createChooser(intent, "Paylaş"))
    }

    fun copyText(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
        if (clipboard != null) {
            val clip = android.content.ClipData.newPlainText(label, text)
            clipboard.setPrimaryClip(clip)
            _feedbackMessage.value = "Panoya kopyalandı."
        }
    }

    // --- Admin Actions ---
    private fun startAdminStreams() {
        if (adminStreamJob != null) return
        adminStreamJob = viewModelScope.launch {
            launch {
                cloudRepo.observeErrorReportsForAdmin()
                    .catch { err ->
                        val fsError = generateSequence(err) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsError == null && err is CancellationException) throw err
                        _adminError.value = fsError?.message ?: err.message
                    }
                    .collect { _adminReports.value = it }
            }
            launch {
                cloudRepo.observeCuratedSources(isAdmin = true)
                    .catch { err ->
                        val fsError = generateSequence(err) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsError == null && err is CancellationException) throw err
                        _adminError.value = fsError?.message ?: err.message
                    }
                    .collect { _adminSources.value = it }
            }
            launch {
                cloudRepo.observeAuditLogsForAdmin()
                    .catch { err ->
                        val fsError = generateSequence(err) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsError == null && err is CancellationException) throw err
                        _adminError.value = fsError?.message ?: err.message
                    }
                    .collect { _adminAuditLogs.value = it }
            }
        }
    }

    private fun stopAdminStreams() {
        adminStreamJob?.cancel()
        adminStreamJob = null
        _adminReports.value = emptyList()
        _adminSources.value = emptyList()
        _adminAuditLogs.value = emptyList()
        _adminError.value = null
    }

    fun updateReportStatus(reportId: String, status: String, note: String) {
        viewModelScope.launch {
            cloudRepo.updateErrorReportStatus(reportId, status, note)
                .onSuccess { _feedbackMessage.value = "Rapor durumu güncellendi." }
                .onFailure { _feedbackMessage.value = it.message ?: "Güncelleme başarısız." }
        }
    }

    fun addCuratedSource(
        sourceType: String,
        title: String,
        sourceBook: String,
        reference: String,
        arabicText: String,
        turkishText: String,
        licenseInfo: String,
        verified: Boolean
    ) {
        viewModelScope.launch {
            cloudRepo.addCuratedSource(
                sourceType, title, sourceBook, reference, arabicText, turkishText, licenseInfo, verified
            ).onSuccess {
                _feedbackMessage.value = "Yeni kaynak başarıyla eklendi."
            }.onFailure {
                _feedbackMessage.value = it.message ?: "Kaynak eklenemedi."
            }
        }
    }

    fun toggleSourceVerified(sourceId: String, verified: Boolean) {
        viewModelScope.launch {
            cloudRepo.toggleCuratedSourceVerified(sourceId, verified)
                .onSuccess { _feedbackMessage.value = "Kaynak doğrulama durumu güncellendi." }
                .onFailure { _feedbackMessage.value = it.message ?: "Güncelleme başarısız." }
        }
    }

    fun deleteAccountData() {
        viewModelScope.launch {
            cloudRepo.deleteUserCloudData()
                .onSuccess {
                    repository.clearQuestionHistory()
                    _feedbackMessage.value = "Bulut verileriniz ve yerel geçmişiniz silindi."
                }
                .onFailure {
                    _feedbackMessage.value = it.message ?: "Bulut verileri silinemedi."
                }
        }
    }
}
