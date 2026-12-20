package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import com.example.audio.AudioPlaybackState
import com.example.data.local.SurahEntity
import com.example.data.local.TafsirEntity
import com.example.data.local.VerseEntity
import com.example.data.seed.QuranJuzSeed
import com.example.ui.ReaderLoadState
import com.example.ui.components.ArabicVerseBlock
import com.example.ui.components.HakikatCard
import com.example.ui.components.HakikatSecondaryButton
import com.example.ui.components.VerifiedTagChip
import com.example.ui.theme.HakikatSpacing
import com.example.ui.theme.hakikatColors

private const val BISMILLAH_ARABIC = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"

@Composable
private fun ReaderToolbarCard(
    mealSource: String,
    arabicFontSizeSp: Float,
    onChangeMealSource: (String) -> Unit,
    onChangeArabicSize: (Float) -> Unit
) {
    HakikatCard(containerColor = MaterialTheme.hakikatColors.subtleSurface, elevation = 0.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = mealSource == "DIYANET",
                    onClick = { onChangeMealSource("DIYANET") },
                    label = { Text("Diyanet") }
                )
                FilterChip(
                    selected = mealSource == "ALTERNATIVE",
                    onClick = { onChangeMealSource("ALTERNATIVE") },
                    label = { Text("Elmalılı") }
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onChangeArabicSize(arabicFontSizeSp - 2f) }) {
                    Icon(Icons.Outlined.Remove, contentDescription = "Arapça metni küçült")
                }
                Text("ع", style = MaterialTheme.typography.titleMedium)
                IconButton(onClick = { onChangeArabicSize(arabicFontSizeSp + 2f) }) {
                    Icon(Icons.Outlined.Add, contentDescription = "Arapça metni büyüt")
                }
            }
        }
    }
}

@Composable
private fun ReaderStatusBanner(
    loadState: ReaderLoadState,
    onRetry: () -> Unit
) {
    when (loadState) {
        is ReaderLoadState.Idle -> Unit
        is ReaderLoadState.Loading -> {
            HakikatCard(
                containerColor = MaterialTheme.hakikatColors.softGreenTint,
                elevation = 0.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ayetlerin tamamı yükleniyor…",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Bir kez yüklendikten sonra çevrimdışı olarak saklanır.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        is ReaderLoadState.Error -> {
            HakikatCard(
                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
                elevation = 0.dp
            ) {
                Text(
                    text = "Tüm ayetler alınamadı",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = loadState.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                HakikatSecondaryButton(
                    text = "Tekrar dene",
                    icon = Icons.Outlined.Refresh,
                    onClick = onRetry,
                    testTag = "reader_retry_button"
                )
            }
        }
    }
}

@Composable
private fun BismillahHeaderCard() {
    Surface(
        color = MaterialTheme.hakikatColors.softGreenTint,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ArabicVerseBlock(
                arabicText = BISMILLAH_ARABIC,
                sizeSp = 24f,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Rahmân ve Rahîm olan Allah'ın adıyla",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SurahDividerHeader(surahName: String, surahNumber: Int, showBismillah: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "$surahNumber. $surahName Suresi",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp)
            )
        }
        if (showBismillah) {
            BismillahHeaderCard()
        }
    }
}

@Composable
private fun VerseCardItem(
    verse: VerseEntity,
    isSaved: Boolean,
    audioState: AudioPlaybackState,
    mealSource: String,
    arabicFontSizeSp: Float,
    turkishFontSizeSp: Float,
    onToggleAudio: () -> Unit,
    onToggleSave: () -> Unit,
    onShare: () -> Unit,
    onOpenDetail: (() -> Unit)? = null
) {
    val isLoadingAudio = audioState is AudioPlaybackState.Loading && audioState.verseId == verse.id
    val isPlayingAudio = audioState is AudioPlaybackState.Playing && audioState.verseId == verse.id
    val mealText = if (mealSource == "ALTERNATIVE") verse.mealAlternatif else verse.mealDiyanet
    val srcLabel = if (mealSource == "ALTERNATIVE") verse.altTranslationSource else verse.translationSource
    HakikatCard(
        elevation = 0.dp,
        containerColor = if (isPlayingAudio) MaterialTheme.hakikatColors.softGreenTint else MaterialTheme.colorScheme.surface,
        borderColor = if (isPlayingAudio) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else MaterialTheme.hakikatColors.border,
        onClick = onOpenDetail
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            VerifiedTagChip(text = "${verse.surahNumber}:${verse.ayahNumber} • Cüz ${verse.juz}")
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleAudio,
                    modifier = Modifier.testTag("verse_audio_btn_${verse.surahNumber}_${verse.ayahNumber}")
                ) {
                    when {
                        isLoadingAudio -> CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        isPlayingAudio -> Icon(
                            Icons.Filled.StopCircle,
                            contentDescription = "Okumayı durdur",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        else -> Icon(
                            Icons.Outlined.VolumeUp,
                            contentDescription = "Ayeti sesli dinle",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                IconButton(onClick = onToggleSave) {
                    Icon(
                        if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isSaved) "Kaydedildi" else "Kaydet",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onShare) {
                    Icon(Icons.Outlined.Share, contentDescription = "Paylaş")
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        ArabicVerseBlock(arabicText = verse.arabicText, sizeSp = arabicFontSizeSp)
        Spacer(Modifier.height(12.dp))
        Text(
            text = mealText,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = TextUnit(turkishFontSizeSp, TextUnitType.Sp),
                lineHeight = TextUnit(turkishFontSizeSp * 1.55f, TextUnitType.Sp)
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "$srcLabel • Sayfa ${verse.page}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ReaderBottomNav(
    prevLabel: String?,
    nextLabel: String?,
    onPrev: (() -> Unit)?,
    onNext: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (prevLabel != null && onPrev != null) {
            TextButton(
                onClick = onPrev,
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(prevLabel, maxLines = 1)
            }
        } else {
            Spacer(Modifier.width(8.dp))
        }
        if (nextLabel != null && onNext != null) {
            TextButton(
                onClick = onNext,
                modifier = Modifier.height(48.dp)
            ) {
                Text(nextLabel, maxLines = 1)
                Spacer(Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        } else {
            Spacer(Modifier.width(8.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahReaderScreen(
    surah: SurahEntity,
    verses: List<VerseEntity>,
    loadState: ReaderLoadState,
    audioState: AudioPlaybackState,
    bookmarkedIds: Set<String>,
    arabicFontSizeSp: Float,
    turkishFontSizeSp: Float,
    mealSource: String,
    hasPrevSurah: Boolean,
    hasNextSurah: Boolean,
    onPrevSurah: () -> Unit,
    onNextSurah: () -> Unit,
    onRequestLoad: (Boolean) -> Unit,
    onChangeArabicSize: (Float) -> Unit,
    onChangeMealSource: (String) -> Unit,
    onMarkLastRead: (Int, Int) -> Unit,
    onToggleVerseAudio: (Int, Int) -> Unit,
    onToggleSaveVerse: (VerseEntity) -> Unit,
    onShareVerse: (VerseEntity) -> Unit,
    onOpenVerseDetail: (VerseEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    LaunchedEffect(surah.number) {
        onMarkLastRead(surah.number, verses.firstOrNull()?.ayahNumber ?: 1)
        onRequestLoad(false)
    }

    val firstVerseStartsWithBismillah = verses.firstOrNull()?.let {
        it.ayahNumber == 1 && it.arabicText.startsWith("بِسْمِ")
    } ?: false
    val showBismillah = surah.number != 1 && surah.number != 9 && !firstVerseStartsWithBismillah

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("${surah.number}. ${surah.nameTr} Suresi", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${surah.revelationPlace} • ${verses.size}/${surah.verseCount} ayet • Cüz ${surah.startJuz}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    if (verses.size < surah.verseCount) {
                        IconButton(onClick = { onRequestLoad(true) }) {
                            Icon(Icons.Outlined.Refresh, contentDescription = "Yenile")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(horizontal = HakikatSpacing.screenHorizontal, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    ReaderToolbarCard(
                        mealSource = mealSource,
                        arabicFontSizeSp = arabicFontSizeSp,
                        onChangeMealSource = onChangeMealSource,
                        onChangeArabicSize = onChangeArabicSize
                    )
                }

                if (loadState !is ReaderLoadState.Idle) {
                    item {
                        ReaderStatusBanner(
                            loadState = loadState,
                            onRetry = { onRequestLoad(true) }
                        )
                    }
                }

                if (showBismillah && verses.isNotEmpty()) {
                    item { BismillahHeaderCard() }
                }

                items(verses, key = { it.id }) { verse ->
                    VerseCardItem(
                        verse = verse,
                        isSaved = "VERSE_${verse.id}" in bookmarkedIds,
                        audioState = audioState,
                        mealSource = mealSource,
                        arabicFontSizeSp = arabicFontSizeSp,
                        turkishFontSizeSp = turkishFontSizeSp,
                        onToggleAudio = { onToggleVerseAudio(verse.surahNumber, verse.ayahNumber) },
                        onToggleSave = { onToggleSaveVerse(verse) },
                        onShare = { onShareVerse(verse) },
                        onOpenDetail = { onOpenVerseDetail(verse) }
                    )
                }

                item {
                    ReaderBottomNav(
                        prevLabel = if (hasPrevSurah) "Önceki Sure" else null,
                        nextLabel = if (hasNextSurah) "Sonraki Sure" else null,
                        onPrev = if (hasPrevSurah) onPrevSurah else null,
                        onNext = if (hasNextSurah) onNextSurah else null
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JuzReaderScreen(
    juzNumber: Int,
    verses: List<VerseEntity>,
    loadState: ReaderLoadState,
    audioState: AudioPlaybackState,
    bookmarkedIds: Set<String>,
    arabicFontSizeSp: Float,
    turkishFontSizeSp: Float,
    mealSource: String,
    onPrevJuz: () -> Unit,
    onNextJuz: () -> Unit,
    onRequestLoad: (Boolean) -> Unit,
    onChangeArabicSize: (Float) -> Unit,
    onChangeMealSource: (String) -> Unit,
    onToggleVerseAudio: (Int, Int) -> Unit,
    onToggleSaveVerse: (VerseEntity) -> Unit,
    onShareVerse: (VerseEntity) -> Unit,
    onOpenVerseDetail: (VerseEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val info = QuranJuzSeed.getJuz(juzNumber)

    LaunchedEffect(juzNumber) {
        onRequestLoad(false)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("$juzNumber. Cüz", style = MaterialTheme.typography.titleLarge)
                        if (info != null) {
                            Text(
                                text = "${info.startSurahNameTr} ${info.startAyah} • s.${info.startPage}–${info.endPage} • ${verses.size} ayet",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    IconButton(onClick = { onRequestLoad(true) }) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Yenile")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(horizontal = HakikatSpacing.screenHorizontal, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    ReaderToolbarCard(
                        mealSource = mealSource,
                        arabicFontSizeSp = arabicFontSizeSp,
                        onChangeMealSource = onChangeMealSource,
                        onChangeArabicSize = onChangeArabicSize
                    )
                }

                if (loadState !is ReaderLoadState.Idle) {
                    item {
                        ReaderStatusBanner(
                            loadState = loadState,
                            onRetry = { onRequestLoad(true) }
                        )
                    }
                }

                itemsIndexed(verses, key = { _, v -> "j_${juzNumber}_${v.id}" }) { idx, verse ->
                    val isNewSurah = idx == 0 || verses[idx - 1].surahNumber != verse.surahNumber
                    if (isNewSurah) {
                        val showBis = verse.ayahNumber == 1 && verse.surahNumber != 1 && verse.surahNumber != 9 &&
                            !verse.arabicText.startsWith("بِسْمِ")
                        SurahDividerHeader(verse.surahNameTr, verse.surahNumber, showBis)
                        Spacer(Modifier.height(6.dp))
                    }
                    VerseCardItem(
                        verse = verse,
                        isSaved = "VERSE_${verse.id}" in bookmarkedIds,
                        audioState = audioState,
                        mealSource = mealSource,
                        arabicFontSizeSp = arabicFontSizeSp,
                        turkishFontSizeSp = turkishFontSizeSp,
                        onToggleAudio = { onToggleVerseAudio(verse.surahNumber, verse.ayahNumber) },
                        onToggleSave = { onToggleSaveVerse(verse) },
                        onShare = { onShareVerse(verse) },
                        onOpenDetail = { onOpenVerseDetail(verse) }
                    )
                }

                item {
                    ReaderBottomNav(
                        prevLabel = if (juzNumber > 1) "${juzNumber - 1}. Cüz" else null,
                        nextLabel = if (juzNumber < 30) "${juzNumber + 1}. Cüz" else null,
                        onPrev = if (juzNumber > 1) onPrevJuz else null,
                        onNext = if (juzNumber < 30) onNextJuz else null
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PageReaderScreen(
    pageNumber: Int,
    verses: List<VerseEntity>,
    loadState: ReaderLoadState,
    audioState: AudioPlaybackState,
    bookmarkedIds: Set<String>,
    arabicFontSizeSp: Float,
    turkishFontSizeSp: Float,
    mealSource: String,
    onPrevPage: () -> Unit,
    onNextPage: () -> Unit,
    onRequestLoad: (Boolean) -> Unit,
    onChangeArabicSize: (Float) -> Unit,
    onChangeMealSource: (String) -> Unit,
    onToggleVerseAudio: (Int, Int) -> Unit,
    onToggleSaveVerse: (VerseEntity) -> Unit,
    onShareVerse: (VerseEntity) -> Unit,
    onOpenVerseDetail: (VerseEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    LaunchedEffect(pageNumber) {
        onRequestLoad(false)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Sayfa $pageNumber / 604", style = MaterialTheme.typography.titleLarge)
                        val juzText = verses.firstOrNull()?.juz?.let { "$it. Cüz • " }.orEmpty()
                        Text(
                            text = "${juzText}${verses.size} ayet",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    IconButton(onClick = { onRequestLoad(true) }) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Yenile")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(horizontal = HakikatSpacing.screenHorizontal, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    ReaderToolbarCard(
                        mealSource = mealSource,
                        arabicFontSizeSp = arabicFontSizeSp,
                        onChangeMealSource = onChangeMealSource,
                        onChangeArabicSize = onChangeArabicSize
                    )
                }

                if (loadState !is ReaderLoadState.Idle) {
                    item {
                        ReaderStatusBanner(
                            loadState = loadState,
                            onRetry = { onRequestLoad(true) }
                        )
                    }
                }

                itemsIndexed(verses, key = { _, v -> "p_${pageNumber}_${v.id}" }) { idx, verse ->
                    val isNewSurah = idx == 0 || verses[idx - 1].surahNumber != verse.surahNumber
                    if (isNewSurah) {
                        val showBis = verse.ayahNumber == 1 && verse.surahNumber != 1 && verse.surahNumber != 9 &&
                            !verse.arabicText.startsWith("بِسْمِ")
                        SurahDividerHeader(verse.surahNameTr, verse.surahNumber, showBis)
                        Spacer(Modifier.height(6.dp))
                    }
                    VerseCardItem(
                        verse = verse,
                        isSaved = "VERSE_${verse.id}" in bookmarkedIds,
                        audioState = audioState,
                        mealSource = mealSource,
                        arabicFontSizeSp = arabicFontSizeSp,
                        turkishFontSizeSp = turkishFontSizeSp,
                        onToggleAudio = { onToggleVerseAudio(verse.surahNumber, verse.ayahNumber) },
                        onToggleSave = { onToggleSaveVerse(verse) },
                        onShare = { onShareVerse(verse) },
                        onOpenDetail = { onOpenVerseDetail(verse) }
                    )
                }

                item {
                    ReaderBottomNav(
                        prevLabel = if (pageNumber > 1) "Sayfa ${pageNumber - 1}" else null,
                        nextLabel = if (pageNumber < 604) "Sayfa ${pageNumber + 1}" else null,
                        onPrev = if (pageNumber > 1) onPrevPage else null,
                        onNext = if (pageNumber < 604) onNextPage else null
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerseDetailScreen(
    verse: VerseEntity,
    relatedTafsirs: List<TafsirEntity>,
    isSaved: Boolean,
    audioState: AudioPlaybackState,
    arabicFontSizeSp: Float,
    useAlternativeMeal: Boolean,
    onToggleAudio: () -> Unit,
    onToggleSave: () -> Unit,
    onShare: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val isLoadingAudio = audioState is AudioPlaybackState.Loading && audioState.verseId == verse.id
    val isPlayingAudio = audioState is AudioPlaybackState.Playing && audioState.verseId == verse.id
    val mealText = if (useAlternativeMeal) verse.mealAlternatif else verse.mealDiyanet
    val srcLabel = if (useAlternativeMeal) verse.altTranslationSource else verse.translationSource

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${verse.surahNameTr} Suresi, ${verse.ayahNumber}. Ayet") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    IconButton(onClick = onToggleAudio, modifier = Modifier.testTag("detail_audio_button")) {
                        when {
                            isLoadingAudio -> CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            isPlayingAudio -> Icon(
                                Icons.Filled.StopCircle,
                                contentDescription = "Okumayı durdur",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            else -> Icon(
                                Icons.Outlined.VolumeUp,
                                contentDescription = "Ayeti sesli dinle",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(onClick = onToggleSave) {
                        Icon(
                            if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Kaydet",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Outlined.Share, contentDescription = "Paylaş")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(HakikatSpacing.screenHorizontal),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    HakikatCard {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            VerifiedTagChip(text = "Sure ${verse.surahNumber} • Ayet ${verse.ayahNumber}", showIcon = true)
                            VerifiedTagChip(text = "Cüz ${verse.juz} • s.${verse.page}", goldAccent = true)
                        }
                        Spacer(Modifier.height(18.dp))
                        ArabicVerseBlock(arabicText = verse.arabicText, sizeSp = arabicFontSizeSp + 2f)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "\"$mealText\"",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Meal Kaynağı: $srcLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(14.dp))
                        HakikatSecondaryButton(
                            text = when {
                                isLoadingAudio -> "Ses yükleniyor…"
                                isPlayingAudio -> "Okumayı durdur"
                                else -> "Ayeti sesli dinle (el-Afâsî)"
                            },
                            icon = if (isPlayingAudio) Icons.Filled.StopCircle else Icons.Outlined.VolumeUp,
                            onClick = onToggleAudio,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "detail_audio_cta"
                        )
                    }
                }

                if (relatedTafsirs.isNotEmpty()) {
                    item {
                        Text("İlgili Tefsir Açıklaması (Mealden Ayrı)", style = MaterialTheme.typography.titleLarge)
                    }
                    items(relatedTafsirs, key = { it.id }) { t ->
                        HakikatCard(containerColor = MaterialTheme.hakikatColors.subtleSurface, elevation = 0.dp) {
                            Text("${t.mufassir} • ${t.workTitle}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(8.dp))
                            Text(t.tafsirText, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(8.dp))
                            Text(t.editorialNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
