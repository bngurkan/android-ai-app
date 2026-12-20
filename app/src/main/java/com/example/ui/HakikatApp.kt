package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.BookmarkEntity
import com.example.data.local.SurahEntity
import com.example.data.local.VerseEntity
import com.example.data.seed.DuaItem
import com.example.data.seed.DuaSeed
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.DuaDetailScreen
import com.example.ui.screens.DuaScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JuzReaderScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PageReaderScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QaAnswerScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SurahReaderScreen
import com.example.ui.screens.VerseDetailScreen
import com.example.ui.theme.HakikatTheme
import com.example.ui.theme.hakikatColors

private enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    HOME("Ana Sayfa", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    SEARCH("Araştır", Icons.Filled.Search, Icons.Outlined.Search, "nav_search"),
    LIBRARY("Kütüphane", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_library"),
    SAVED("Kaydedilenler", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder, "nav_saved"),
    PROFILE("Profil", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
}

private sealed interface OverlayRoute {
    data object None : OverlayRoute
    data object QaAnswer : OverlayRoute
    data class SurahReader(val surah: SurahEntity) : OverlayRoute
    data class JuzReader(val juzNumber: Int) : OverlayRoute
    data class PageReader(val pageNumber: Int) : OverlayRoute
    data class VerseDetail(val verse: VerseEntity) : OverlayRoute
    data class Duas(val initialCategory: String? = null) : OverlayRoute
    data class DuaDetail(val dua: DuaItem) : OverlayRoute
    data object AdminPanel : OverlayRoute
}

@Composable
fun HakikatApp(
    deepLinkVerseId: String?,
    onDeepLinkConsumed: () -> Unit,
    vm: HakikatViewModel = viewModel()
) {
    val context = LocalContext.current
    val prefs by vm.preferences.collectAsStateWithLifecycle()
    val surahs by vm.surahs.collectAsStateWithLifecycle()
    val cachedVerseCount by vm.cachedVerseCount.collectAsStateWithLifecycle()
    val surahVerseCounts by vm.surahVerseCounts.collectAsStateWithLifecycle()
    val quranDownloadState by vm.quranDownloadState.collectAsStateWithLifecycle()
    val readerLoadState by vm.readerLoadState.collectAsStateWithLifecycle()
    val audioState by vm.audioState.collectAsStateWithLifecycle()
    val hadiths by vm.hadiths.collectAsStateWithLifecycle()
    val tafsirs by vm.tafsirs.collectAsStateWithLifecycle()
    val fiqhTopics by vm.fiqhTopics.collectAsStateWithLifecycle()
    val bookmarks by vm.bookmarks.collectAsStateWithLifecycle()
    val questionHistory by vm.questionHistory.collectAsStateWithLifecycle()
    val dailyVerse by vm.dailyVerse.collectAsStateWithLifecycle()
    val qaState by vm.qaState.collectAsStateWithLifecycle()
    val searchState by vm.searchState.collectAsStateWithLifecycle()
    val currentUser by vm.currentUser.collectAsStateWithLifecycle()
    val isAdmin by vm.isAdmin.collectAsStateWithLifecycle()
    val feedbackMessage by vm.feedbackMessage.collectAsStateWithLifecycle()
    val adminReports by vm.adminReports.collectAsStateWithLifecycle()
    val adminSources by vm.adminSources.collectAsStateWithLifecycle()
    val adminAuditLogs by vm.adminAuditLogs.collectAsStateWithLifecycle()
    val adminError by vm.adminError.collectAsStateWithLifecycle()

    val isDark = when (prefs.darkThemeMode) {
        "DARK" -> true
        "LIGHT" -> false
        else -> isSystemInDarkTheme()
    }

    var showSplash by remember { mutableStateOf(true) }
    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var libraryInitialTab by remember { mutableStateOf("QURAN") }
    var overlay by remember { mutableStateOf<OverlayRoute>(OverlayRoute.None) }
    var previousOverlay by remember { mutableStateOf<OverlayRoute?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    val bookmarkedIds = remember(bookmarks) { bookmarks.map { it.id }.toSet() }

    LaunchedEffect(feedbackMessage) {
        feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearFeedback()
        }
    }

    LaunchedEffect(audioState) {
        val err = audioState as? com.example.audio.AudioPlaybackState.Error
        if (err != null) {
            vm.showFeedback(err.message)
        }
    }

    LaunchedEffect(deepLinkVerseId) {
        if (!deepLinkVerseId.isNullOrBlank()) {
            vm.openVerseById(deepLinkVerseId) { target ->
                showSplash = false
                overlay = OverlayRoute.VerseDetail(target)
                onDeepLinkConsumed()
            }
        }
    }

    HakikatTheme(darkTheme = isDark) {
        if (showSplash) {
            SplashScreen(onFinished = { showSplash = false })
            return@HakikatTheme
        }

        // Secondary Overlay Screens (each handles BackHandler cleanly)
        when (val route = overlay) {
            is OverlayRoute.QaAnswer -> {
                val savedAnswerId = (qaState as? QaUiState.Success)?.questionId?.let { "ANSWER_$it" }
                QaAnswerScreen(
                    qaState = qaState,
                    isAnswerSaved = savedAnswerId != null && savedAnswerId in bookmarkedIds,
                    arabicFontSizeSp = prefs.arabicFontSizeSp,
                    onBack = { overlay = OverlayRoute.None },
                    onRetry = { q -> vm.askQuestion(q) },
                    onOpenVerseDetail = { v ->
                        previousOverlay = OverlayRoute.QaAnswer
                        overlay = OverlayRoute.VerseDetail(v)
                    },
                    onToggleSaveAnswer = { ans, qId ->
                        vm.toggleBookmark(
                            BookmarkEntity(
                                id = "ANSWER_$qId",
                                itemType = "ANSWER",
                                refKey = qId,
                                title = ans.question,
                                subtitle = "${ans.detectedTopic} • ${ans.citedVerses.size + ans.citedHadiths.size} kaynak",
                                bodyPreview = ans.shortAnswer
                            )
                        )
                    },
                    onShareAnswer = { ans ->
                        val text = "${ans.question}\n\n${ans.shortAnswer}\n\nKaynaklar:\n${ans.bibliography.joinToString("\n• ", prefix = "• ")}"
                        vm.shareText(context, ans.question, text)
                    },
                    onMarkHelpful = { qId -> vm.markQuestionHelpful(qId) },
                    onSubmitReport = { qText, snippet, reason -> vm.submitErrorReport(qText, snippet, reason) }
                )
                return@HakikatTheme
            }

            is OverlayRoute.SurahReader -> {
                val surahFlow = remember(route.surah.number) {
                    vm.observeVersesForSurah(route.surah.number)
                }
                val verses by surahFlow.collectAsStateWithLifecycle(initialValue = emptyList())
                SurahReaderScreen(
                    surah = route.surah,
                    verses = verses,
                    loadState = readerLoadState,
                    audioState = audioState,
                    bookmarkedIds = bookmarkedIds,
                    arabicFontSizeSp = prefs.arabicFontSizeSp,
                    turkishFontSizeSp = prefs.turkishFontSizeSp,
                    mealSource = prefs.mealSource,
                    hasPrevSurah = route.surah.number > 1,
                    hasNextSurah = route.surah.number < 114,
                    onPrevSurah = {
                        surahs.firstOrNull { it.number == route.surah.number - 1 }?.let {
                            vm.resetReaderLoadState()
                            overlay = OverlayRoute.SurahReader(it)
                        }
                    },
                    onNextSurah = {
                        surahs.firstOrNull { it.number == route.surah.number + 1 }?.let {
                            vm.resetReaderLoadState()
                            overlay = OverlayRoute.SurahReader(it)
                        }
                    },
                    onRequestLoad = { force -> vm.loadSurahIfNeeded(route.surah, force) },
                    onChangeArabicSize = { vm.setArabicFontSize(it) },
                    onChangeMealSource = { vm.setMealSource(it) },
                    onMarkLastRead = { s, a -> vm.setLastRead(s, a) },
                    onToggleVerseAudio = { s, a -> vm.toggleVerseAudio(s, a) },
                    onToggleSaveVerse = { v ->
                        vm.toggleBookmark(
                            BookmarkEntity(
                                id = "VERSE_${v.id}",
                                itemType = "VERSE",
                                refKey = v.id,
                                title = "${v.surahNameTr} Suresi, ${v.ayahNumber}. ayet",
                                subtitle = v.translationSource,
                                bodyPreview = v.mealDiyanet,
                                arabicText = v.arabicText
                            )
                        )
                    },
                    onShareVerse = { v ->
                        vm.shareText(
                            context,
                            "${v.surahNameTr} ${v.ayahNumber}",
                            "${v.arabicText}\n\n\"${v.mealDiyanet}\"\n(${v.surahNameTr} Suresi, ${v.ayahNumber}. ayet – ${v.translationSource})"
                        )
                    },
                    onOpenVerseDetail = { v ->
                        previousOverlay = route
                        overlay = OverlayRoute.VerseDetail(v)
                    },
                    onBack = {
                        vm.resetReaderLoadState()
                        overlay = OverlayRoute.None
                    }
                )
                return@HakikatTheme
            }

            is OverlayRoute.JuzReader -> {
                val juzFlow = remember(route.juzNumber) {
                    vm.observeVersesForJuz(route.juzNumber)
                }
                val verses by juzFlow.collectAsStateWithLifecycle(initialValue = emptyList())
                JuzReaderScreen(
                    juzNumber = route.juzNumber,
                    verses = verses,
                    loadState = readerLoadState,
                    audioState = audioState,
                    bookmarkedIds = bookmarkedIds,
                    arabicFontSizeSp = prefs.arabicFontSizeSp,
                    turkishFontSizeSp = prefs.turkishFontSizeSp,
                    mealSource = prefs.mealSource,
                    onPrevJuz = {
                        vm.resetReaderLoadState()
                        overlay = OverlayRoute.JuzReader((route.juzNumber - 1).coerceAtLeast(1))
                    },
                    onNextJuz = {
                        vm.resetReaderLoadState()
                        overlay = OverlayRoute.JuzReader((route.juzNumber + 1).coerceAtMost(30))
                    },
                    onRequestLoad = { force -> vm.loadJuzIfNeeded(route.juzNumber, force) },
                    onChangeArabicSize = { vm.setArabicFontSize(it) },
                    onChangeMealSource = { vm.setMealSource(it) },
                    onToggleVerseAudio = { s, a -> vm.toggleVerseAudio(s, a) },
                    onToggleSaveVerse = { v ->
                        vm.toggleBookmark(
                            BookmarkEntity(
                                id = "VERSE_${v.id}",
                                itemType = "VERSE",
                                refKey = v.id,
                                title = "${v.surahNameTr} Suresi, ${v.ayahNumber}. ayet",
                                subtitle = v.translationSource,
                                bodyPreview = v.mealDiyanet,
                                arabicText = v.arabicText
                            )
                        )
                    },
                    onShareVerse = { v ->
                        vm.shareText(
                            context,
                            "${v.surahNameTr} ${v.ayahNumber}",
                            "${v.arabicText}\n\n\"${v.mealDiyanet}\"\n(${v.surahNameTr} Suresi, ${v.ayahNumber}. ayet – ${v.translationSource})"
                        )
                    },
                    onOpenVerseDetail = { v ->
                        previousOverlay = route
                        overlay = OverlayRoute.VerseDetail(v)
                    },
                    onBack = {
                        vm.resetReaderLoadState()
                        overlay = OverlayRoute.None
                    }
                )
                return@HakikatTheme
            }

            is OverlayRoute.PageReader -> {
                val pageFlow = remember(route.pageNumber) {
                    vm.observeVersesForPage(route.pageNumber)
                }
                val verses by pageFlow.collectAsStateWithLifecycle(initialValue = emptyList())
                PageReaderScreen(
                    pageNumber = route.pageNumber,
                    verses = verses,
                    loadState = readerLoadState,
                    audioState = audioState,
                    bookmarkedIds = bookmarkedIds,
                    arabicFontSizeSp = prefs.arabicFontSizeSp,
                    turkishFontSizeSp = prefs.turkishFontSizeSp,
                    mealSource = prefs.mealSource,
                    onPrevPage = {
                        vm.resetReaderLoadState()
                        overlay = OverlayRoute.PageReader((route.pageNumber - 1).coerceAtLeast(1))
                    },
                    onNextPage = {
                        vm.resetReaderLoadState()
                        overlay = OverlayRoute.PageReader((route.pageNumber + 1).coerceAtMost(604))
                    },
                    onRequestLoad = { force -> vm.loadPageIfNeeded(route.pageNumber, force) },
                    onChangeArabicSize = { vm.setArabicFontSize(it) },
                    onChangeMealSource = { vm.setMealSource(it) },
                    onToggleVerseAudio = { s, a -> vm.toggleVerseAudio(s, a) },
                    onToggleSaveVerse = { v ->
                        vm.toggleBookmark(
                            BookmarkEntity(
                                id = "VERSE_${v.id}",
                                itemType = "VERSE",
                                refKey = v.id,
                                title = "${v.surahNameTr} Suresi, ${v.ayahNumber}. ayet",
                                subtitle = v.translationSource,
                                bodyPreview = v.mealDiyanet,
                                arabicText = v.arabicText
                            )
                        )
                    },
                    onShareVerse = { v ->
                        vm.shareText(
                            context,
                            "${v.surahNameTr} ${v.ayahNumber}",
                            "${v.arabicText}\n\n\"${v.mealDiyanet}\"\n(${v.surahNameTr} Suresi, ${v.ayahNumber}. ayet – ${v.translationSource})"
                        )
                    },
                    onOpenVerseDetail = { v ->
                        previousOverlay = route
                        overlay = OverlayRoute.VerseDetail(v)
                    },
                    onBack = {
                        vm.resetReaderLoadState()
                        overlay = OverlayRoute.None
                    }
                )
                return@HakikatTheme
            }

            is OverlayRoute.VerseDetail -> {
                val relatedTafsirs = remember(tafsirs, route.verse.surahNumber) {
                    tafsirs.filter { it.surahNumber == route.verse.surahNumber }
                }
                VerseDetailScreen(
                    verse = route.verse,
                    relatedTafsirs = relatedTafsirs,
                    isSaved = "VERSE_${route.verse.id}" in bookmarkedIds,
                    audioState = audioState,
                    arabicFontSizeSp = prefs.arabicFontSizeSp,
                    useAlternativeMeal = prefs.mealSource == "ALTERNATIVE",
                    onToggleAudio = { vm.toggleVerseAudio(route.verse.surahNumber, route.verse.ayahNumber) },
                    onToggleSave = {
                        val v = route.verse
                        vm.toggleBookmark(
                            BookmarkEntity(
                                id = "VERSE_${v.id}",
                                itemType = "VERSE",
                                refKey = v.id,
                                title = "${v.surahNameTr} Suresi, ${v.ayahNumber}. ayet",
                                subtitle = v.translationSource,
                                bodyPreview = v.mealDiyanet,
                                arabicText = v.arabicText
                            )
                        )
                    },
                    onShare = {
                        val v = route.verse
                        vm.shareText(
                            context,
                            "${v.surahNameTr} ${v.ayahNumber}",
                            "${v.arabicText}\n\n\"${v.mealDiyanet}\"\n(${v.surahNameTr} Suresi, ${v.ayahNumber}. ayet – ${v.translationSource})"
                        )
                    },
                    onBack = {
                        overlay = previousOverlay ?: OverlayRoute.None
                        previousOverlay = null
                    }
                )
                return@HakikatTheme
            }

            is OverlayRoute.Duas -> {
                DuaScreen(
                    initialCategory = route.initialCategory,
                    bookmarkedIds = bookmarkedIds,
                    arabicFontSizeSp = prefs.arabicFontSizeSp,
                    turkishFontSizeSp = prefs.turkishFontSizeSp,
                    onOpenDuaDetail = { dua ->
                        previousOverlay = route
                        overlay = OverlayRoute.DuaDetail(dua)
                    },
                    onToggleSaveDua = { dua ->
                        vm.toggleBookmark(
                            BookmarkEntity(
                                id = "DUA_${dua.id}",
                                itemType = "DUA",
                                refKey = dua.id,
                                title = dua.title,
                                subtitle = "${dua.category} • ${dua.source}",
                                bodyPreview = dua.turkishMeaning,
                                arabicText = dua.arabicText
                            )
                        )
                    },
                    onCopyDua = { dua ->
                        val text = formatDuaText(dua)
                        vm.copyText(context, dua.title, text)
                    },
                    onShareDua = { dua ->
                        vm.shareText(context, dua.title, formatDuaText(dua))
                    },
                    snackbarHostState = snackbarHostState,
                    onBack = { overlay = OverlayRoute.None }
                )
                return@HakikatTheme
            }

            is OverlayRoute.DuaDetail -> {
                val dua = route.dua
                DuaDetailScreen(
                    dua = dua,
                    isSaved = "DUA_${dua.id}" in bookmarkedIds,
                    arabicFontSizeSp = prefs.arabicFontSizeSp,
                    turkishFontSizeSp = prefs.turkishFontSizeSp,
                    onChangeArabicSize = { vm.setArabicFontSize(it) },
                    onToggleSave = {
                        vm.toggleBookmark(
                            BookmarkEntity(
                                id = "DUA_${dua.id}",
                                itemType = "DUA",
                                refKey = dua.id,
                                title = dua.title,
                                subtitle = "${dua.category} • ${dua.source}",
                                bodyPreview = dua.turkishMeaning,
                                arabicText = dua.arabicText
                            )
                        )
                    },
                    onCopy = { vm.copyText(context, dua.title, formatDuaText(dua)) },
                    onShare = { vm.shareText(context, dua.title, formatDuaText(dua)) },
                    snackbarHostState = snackbarHostState,
                    onBack = {
                        overlay = previousOverlay ?: OverlayRoute.None
                        previousOverlay = null
                    }
                )
                return@HakikatTheme
            }

            is OverlayRoute.AdminPanel -> {
                AdminPanelScreen(
                    isAdmin = isAdmin,
                    reports = adminReports,
                    sources = adminSources,
                    auditLogs = adminAuditLogs,
                    adminError = adminError,
                    onUpdateReportStatus = { id, st, note -> vm.updateReportStatus(id, st, note) },
                    onAddSource = { type, title, book, ref, ar, tr, lic, ver ->
                        vm.addCuratedSource(type, title, book, ref, ar, tr, lic, ver)
                    },
                    onToggleSourceVerified = { id, ver -> vm.toggleSourceVerified(id, ver) },
                    onBack = { overlay = OverlayRoute.None }
                )
                return@HakikatTheme
            }

            is OverlayRoute.None -> Unit
        }

        // Main Adaptive Shell (NavigationBar on Compact, NavigationRail on Medium/Expanded)
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { activeTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            maxLines = 1,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.hakikatColors.softGreenTint,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(tab.tag)
                                )
                            }
                        }
                    }
                },
                containerColor = MaterialTheme.colorScheme.background
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            MainTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { activeTab = tab },
                                    icon = {
                                        Icon(
                                            if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        AnimatedContent(
                            targetState = activeTab,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "main_tab_transition"
                        ) { tab ->
                            when (tab) {
                                MainTab.HOME -> HomeScreen(
                                    dailyVerse = dailyVerse,
                                    isDailyVerseSaved = dailyVerse?.let { "VERSE_${it.id}" in bookmarkedIds } ?: false,
                                    audioState = audioState,
                                    arabicFontSizeSp = prefs.arabicFontSizeSp,
                                    useAlternativeMeal = prefs.mealSource == "ALTERNATIVE",
                                    onAskQuestion = { q ->
                                        overlay = OverlayRoute.QaAnswer
                                        vm.askQuestion(q)
                                    },
                                    onOpenLibraryTab = { libTab ->
                                        libraryInitialTab = libTab
                                        activeTab = MainTab.LIBRARY
                                    },
                                    onOpenDuas = { initialCat ->
                                        previousOverlay = null
                                        overlay = OverlayRoute.Duas(initialCat)
                                    },
                                    onOpenNotifications = { activeTab = MainTab.PROFILE },
                                    onOpenProfile = { activeTab = MainTab.PROFILE },
                                    onOpenVerseDetail = { v -> overlay = OverlayRoute.VerseDetail(v) },
                                    onToggleAudioDailyVerse = { v -> vm.toggleVerseAudio(v.surahNumber, v.ayahNumber) },
                                    onToggleSaveDailyVerse = { v ->
                                        vm.toggleBookmark(
                                            BookmarkEntity(
                                                id = "VERSE_${v.id}",
                                                itemType = "VERSE",
                                                refKey = v.id,
                                                title = "${v.surahNameTr} Suresi, ${v.ayahNumber}. ayet",
                                                subtitle = v.translationSource,
                                                bodyPreview = v.mealDiyanet,
                                                arabicText = v.arabicText
                                            )
                                        )
                                    },
                                    onShareDailyVerse = { v ->
                                        vm.shareText(
                                            context,
                                            "Günün Ayeti – ${v.surahNameTr} ${v.ayahNumber}",
                                            "${v.arabicText}\n\n\"${v.mealDiyanet}\"\n(${v.surahNameTr} Suresi, ${v.ayahNumber}. ayet – ${v.translationSource})"
                                        )
                                    }
                                )

                                MainTab.SEARCH -> SearchScreen(
                                    searchState = searchState,
                                    onSearch = { vm.performSearch(it) },
                                    onAskAi = { q ->
                                        overlay = OverlayRoute.QaAnswer
                                        vm.askQuestion(q)
                                    },
                                    onOpenSurah = { s -> overlay = OverlayRoute.SurahReader(s) },
                                    onOpenVerse = { v -> overlay = OverlayRoute.VerseDetail(v) },
                                    onOpenHadith = {
                                        libraryInitialTab = "HADITH"
                                        activeTab = MainTab.LIBRARY
                                    },
                                    onOpenTafsir = {
                                        libraryInitialTab = "TAFSIR"
                                        activeTab = MainTab.LIBRARY
                                    },
                                    onOpenFiqh = {
                                        libraryInitialTab = "FIQH"
                                        activeTab = MainTab.LIBRARY
                                    },
                                    onOpenDua = { dua ->
                                        previousOverlay = null
                                        overlay = OverlayRoute.DuaDetail(dua)
                                    },
                                    onOpenQuestion = { q ->
                                        vm.openSavedQuestion(q)
                                        overlay = OverlayRoute.QaAnswer
                                    }
                                )

                                MainTab.LIBRARY -> LibraryScreen(
                                    initialTab = libraryInitialTab,
                                    surahs = surahs,
                                    hadiths = hadiths,
                                    tafsirs = tafsirs,
                                    fiqhTopics = fiqhTopics,
                                    bookmarkedIds = bookmarkedIds,
                                    lastReadSurah = prefs.lastReadSurah,
                                    cachedVerseCount = cachedVerseCount,
                                    surahVerseCounts = surahVerseCounts,
                                    arabicFontSizeSp = prefs.arabicFontSizeSp,
                                    turkishFontSizeSp = prefs.turkishFontSizeSp,
                                    quranDownloadState = quranDownloadState,
                                    onDownloadFullQuran = { vm.downloadFullQuran() },
                                    onOpenSurah = { s ->
                                        vm.resetReaderLoadState()
                                        overlay = OverlayRoute.SurahReader(s)
                                    },
                                    onOpenJuz = { j ->
                                        vm.resetReaderLoadState()
                                        overlay = OverlayRoute.JuzReader(j)
                                    },
                                    onOpenPage = { p ->
                                        vm.resetReaderLoadState()
                                        overlay = OverlayRoute.PageReader(p)
                                    },
                                    onToggleSaveHadith = { h ->
                                        vm.toggleBookmark(
                                            BookmarkEntity(
                                                id = "HADITH_${h.id}",
                                                itemType = "HADITH",
                                                refKey = h.id,
                                                title = "${h.book} • ${h.referenceNumber}",
                                                subtitle = "${h.topic} • ${h.grading}",
                                                bodyPreview = h.turkishText,
                                                arabicText = h.arabicText
                                            )
                                        )
                                    },
                                    onShareHadith = { h ->
                                        vm.shareText(
                                            context,
                                            h.book,
                                            "\"${h.turkishText}\"\n(${h.book}, ${h.referenceNumber} – ${h.grading})"
                                        )
                                    },
                                    onToggleSaveTafsir = { t ->
                                        vm.toggleBookmark(
                                            BookmarkEntity(
                                                id = "TAFSIR_${t.id}",
                                                itemType = "TAFSIR",
                                                refKey = t.id,
                                                title = "${t.surahNameTr} ${t.ayahRange} Tefsiri",
                                                subtitle = "${t.mufassir} • ${t.workTitle}",
                                                bodyPreview = t.tafsirText
                                            )
                                        )
                                    },
                                    onToggleSaveFiqh = { f ->
                                        vm.toggleBookmark(
                                            BookmarkEntity(
                                                id = "FIQH_${f.id}",
                                                itemType = "FIQH",
                                                refKey = f.id,
                                                title = f.title,
                                                subtitle = "Fıkıh • ${f.category}",
                                                bodyPreview = f.summary
                                            )
                                        )
                                    },
                                    onOpenDuaDetail = { dua ->
                                        previousOverlay = null
                                        overlay = OverlayRoute.DuaDetail(dua)
                                    },
                                    onToggleSaveDua = { dua ->
                                        vm.toggleBookmark(
                                            BookmarkEntity(
                                                id = "DUA_${dua.id}",
                                                itemType = "DUA",
                                                refKey = dua.id,
                                                title = dua.title,
                                                subtitle = "${dua.category} • ${dua.source}",
                                                bodyPreview = dua.turkishMeaning,
                                                arabicText = dua.arabicText
                                            )
                                        )
                                    },
                                    onCopyDua = { dua ->
                                        vm.copyText(context, dua.title, formatDuaText(dua))
                                    },
                                    onShareDua = { dua ->
                                        vm.shareText(context, dua.title, formatDuaText(dua))
                                    }
                                )

                                MainTab.SAVED -> SavedScreen(
                                    bookmarks = bookmarks,
                                    onOpenBookmark = { bm ->
                                        when (bm.itemType) {
                                            "VERSE" -> {
                                                vm.openVerseById(bm.refKey) { target ->
                                                    overlay = OverlayRoute.VerseDetail(target)
                                                }
                                            }
                                            "ANSWER", "QUESTION" -> {
                                                questionHistory.firstOrNull { it.id == bm.refKey }?.let { q ->
                                                    vm.openSavedQuestion(q)
                                                    overlay = OverlayRoute.QaAnswer
                                                }
                                            }
                                            "HADITH" -> {
                                                libraryInitialTab = "HADITH"
                                                activeTab = MainTab.LIBRARY
                                            }
                                            "TAFSIR" -> {
                                                libraryInitialTab = "TAFSIR"
                                                activeTab = MainTab.LIBRARY
                                            }
                                            "FIQH" -> {
                                                libraryInitialTab = "FIQH"
                                                activeTab = MainTab.LIBRARY
                                            }
                                            "DUA" -> {
                                                DuaSeed.getById(bm.refKey)?.let { dua ->
                                                    previousOverlay = null
                                                    overlay = OverlayRoute.DuaDetail(dua)
                                                } ?: run {
                                                    previousOverlay = null
                                                    overlay = OverlayRoute.Duas()
                                                }
                                            }
                                        }
                                    },
                                    onDeleteBookmark = { vm.deleteBookmark(it) }
                                )

                                MainTab.PROFILE -> ProfileScreen(
                                    currentUser = currentUser,
                                    isAdmin = isAdmin,
                                    preferences = prefs,
                                    savedCount = bookmarks.size,
                                    questionHistory = questionHistory,
                                    onSetThemeMode = { vm.setThemeMode(it) },
                                    onSetArabicFontSize = { vm.setArabicFontSize(it) },
                                    onSetTurkishFontSize = { vm.setTurkishFontSize(it) },
                                    onSetMealSource = { vm.setMealSource(it) },
                                    onSetDailyNotifEnabled = { vm.setDailyNotificationsEnabled(it) },
                                    onSendTestNotification = { vm.sendTestDailyNotification() },
                                    onOpenQuestion = { q ->
                                        vm.openSavedQuestion(q)
                                        overlay = OverlayRoute.QaAnswer
                                    },
                                    onDeleteQuestion = { vm.deleteQuestion(it) },
                                    onClearHistory = { vm.clearQuestionHistory() },
                                    onOpenAdminPanel = { overlay = OverlayRoute.AdminPanel },
                                    onDeleteAccountData = { vm.deleteAccountData() },
                                    onShowMessage = { vm.showFeedback(it) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatDuaText(dua: DuaItem): String =
    "${dua.title}\n\n${dua.arabicText}\n\nOkunuşu:\n${dua.transliteration}\n\nAnlamı:\n\"${dua.turkishMeaning}\"\n\nKaynak: ${dua.source} (${dua.authenticityNote})"
