package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.FiqhTopicEntity
import com.example.data.local.HadithEntity
import com.example.data.local.SurahEntity
import com.example.data.local.TafsirEntity
import com.example.data.local.TurkishTextMatcher
import com.example.data.seed.DuaItem
import com.example.data.seed.HadithSeed
import com.example.data.seed.QuranJuzSeed
import com.example.data.seed.TafsirAndFiqhSeed
import com.example.ui.QuranDownloadState
import com.example.ui.components.ArabicVerseBlock
import com.example.ui.components.HakikatCard
import com.example.ui.components.HakikatPrimaryButton
import com.example.ui.components.VerifiedTagChip
import com.example.ui.theme.HakikatSpacing
import com.example.ui.theme.hakikatColors

@Composable
fun LibraryScreen(
    initialTab: String,
    surahs: List<SurahEntity>,
    hadiths: List<HadithEntity>,
    tafsirs: List<TafsirEntity>,
    fiqhTopics: List<FiqhTopicEntity>,
    bookmarkedIds: Set<String>,
    lastReadSurah: Int,
    cachedVerseCount: Int,
    surahVerseCounts: Map<Int, Int>,
    arabicFontSizeSp: Float,
    turkishFontSizeSp: Float,
    quranDownloadState: QuranDownloadState,
    onDownloadFullQuran: () -> Unit,
    onOpenSurah: (SurahEntity) -> Unit,
    onOpenJuz: (Int) -> Unit,
    onOpenPage: (Int) -> Unit,
    onToggleSaveHadith: (HadithEntity) -> Unit,
    onShareHadith: (HadithEntity) -> Unit,
    onToggleSaveTafsir: (TafsirEntity) -> Unit,
    onToggleSaveFiqh: (FiqhTopicEntity) -> Unit,
    onOpenDuaDetail: (DuaItem) -> Unit,
    onToggleSaveDua: (DuaItem) -> Unit,
    onCopyDua: (DuaItem) -> Unit,
    onShareDua: (DuaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf("QURAN" to "Kur'an", "HADITH" to "Hadis", "TAFSIR" to "Tefsir", "FIQH" to "Fıkıh", "DUA" to "Dualar")
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab.ifBlank { "QURAN" }) }
    var quranViewMode by remember { mutableStateOf("SURAHS") } // SURAHS, JUZ, PAGES
    var surahQuery by remember { mutableStateOf("") }
    var pageInput by remember { mutableStateOf("") }
    var pageError by remember { mutableStateOf<String?>(null) }
    var tafsirQuery by remember { mutableStateOf("") }
    var selectedHadithTopic by remember { mutableStateOf("Tümü") }
    var selectedFiqhCategory by remember { mutableStateOf("Tümü") }

    val selectedIndex = tabs.indexOfFirst { it.first == selectedTab }.coerceAtLeast(0)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
        ) {
            // Header Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = HakikatSpacing.screenHorizontal, vertical = 10.dp)
                    .height(104.dp)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_library_header),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xD90B2923), Color(0x88123D32))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(horizontal = 20.dp)
                ) {
                    Text(
                        text = "Kütüphane",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFFF7F6F1)
                    )
                    Text(
                        text = "Doğrulanmış temel İslami kaynaklar",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD5DDD8)
                    )
                }
            }

            ScrollableTabRow(
                selectedTabIndex = selectedIndex,
                edgePadding = 16.dp,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                tabs.forEachIndexed { idx, pair ->
                    Tab(
                        selected = idx == selectedIndex,
                        onClick = { selectedTab = pair.first },
                        text = {
                            Text(
                                text = pair.second,
                                maxLines = 1,
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        modifier = Modifier.testTag("library_tab_${pair.first.lowercase()}")
                    )
                }
            }

            when (selectedTab) {
                "QURAN" -> {
                    val isFullQuranCached = cachedVerseCount >= 6236
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = HakikatSpacing.screenHorizontal, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Offline Full Quran Download Banner
                        item {
                            HakikatCard(
                                containerColor = if (isFullQuranCached) MaterialTheme.hakikatColors.softGreenTint else MaterialTheme.colorScheme.surface,
                                elevation = 0.dp
                            ) {
                                when (quranDownloadState) {
                                    is QuranDownloadState.Downloading -> {
                                        Text(
                                            text = "Tüm Kur'an İndiriliyor",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = quranDownloadState.status,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        LinearProgressIndicator(
                                            progress = { quranDownloadState.progress.coerceIn(0f, 1f) },
                                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    else -> {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isFullQuranCached) Icons.Outlined.CheckCircle else Icons.Outlined.Download,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(24.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = if (isFullQuranCached) "Tüm Kur'an Çevrimdışı Hazır" else "Çevrimdışı Kur'an Paketi",
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = if (isFullQuranCached) {
                                                        "114 sure • 30 cüz • 604 sayfa ($cachedVerseCount ayet)"
                                                    } else {
                                                        "Şu an $cachedVerseCount / 6236 ayet kayıtlı. Her sure açıldığında otomatik yüklenir veya tek dokunuşla tamamını indirebilirsiniz."
                                                    },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        if (!isFullQuranCached) {
                                            Spacer(Modifier.height(10.dp))
                                            Button(
                                                onClick = onDownloadFullQuran,
                                                shape = RoundedCornerShape(12.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("download_full_quran_btn")
                                            ) {
                                                Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(8.dp))
                                                Text("Tüm Kur'an'ı İndir (Arapça + 2 Meal)")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Sureler | Cüzler | Sayfalar Mode Switcher
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = quranViewMode == "SURAHS",
                                    onClick = { quranViewMode = "SURAHS" },
                                    label = { Text("Sureler (114)") },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("quran_mode_surahs")
                                )
                                FilterChip(
                                    selected = quranViewMode == "JUZ",
                                    onClick = { quranViewMode = "JUZ" },
                                    label = { Text("Cüzler (30)") },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("quran_mode_juz")
                                )
                                FilterChip(
                                    selected = quranViewMode == "PAGES",
                                    onClick = { quranViewMode = "PAGES" },
                                    label = { Text("Sayfalar") },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("quran_mode_pages")
                                )
                            }
                        }

                        when (quranViewMode) {
                            "SURAHS" -> {
                                val filtered = surahs.filter {
                                    val q = surahQuery.trim()
                                    q.isEmpty() || TurkishTextMatcher.scoreForSearch(
                                        q, it.nameTr, it.meaningTr, it.revelationPlace, it.number.toString()
                                    ) > 0
                                }
                                item {
                                    OutlinedTextField(
                                        value = surahQuery,
                                        onValueChange = { surahQuery = it },
                                        placeholder = { Text("Sure adı veya numarası ara…") },
                                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                            unfocusedBorderColor = MaterialTheme.hakikatColors.border
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                val lastSurah = surahs.firstOrNull { it.number == lastReadSurah }
                                if (lastSurah != null && surahQuery.isBlank()) {
                                    item {
                                        HakikatCard(
                                            containerColor = MaterialTheme.hakikatColors.softGreenTint,
                                            onClick = { onOpenSurah(lastSurah) }
                                        ) {
                                            Text("Son Okunan Yer", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                            Spacer(Modifier.height(2.dp))
                                            Text("${lastSurah.number}. ${lastSurah.nameTr} Suresi • Sayfa ${lastSurah.startPage}", style = MaterialTheme.typography.titleMedium)
                                        }
                                    }
                                }
                                items(filtered, key = { "surah_${it.number}" }) { surah ->
                                    val cachedForSurah = surahVerseCounts[surah.number] ?: 0
                                    val isComplete = cachedForSurah >= surah.verseCount
                                    HakikatCard(
                                        onClick = { onOpenSurah(surah) },
                                        elevation = 0.dp,
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                color = MaterialTheme.hakikatColors.softGreenTint,
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.size(40.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = surah.number.toString(),
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = "${surah.nameTr} (${surah.meaningTr})",
                                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f, fill = false)
                                                    )
                                                    if (isComplete) {
                                                        Spacer(Modifier.width(6.dp))
                                                        Icon(
                                                            imageVector = Icons.Outlined.CheckCircle,
                                                            contentDescription = "Çevrimdışı hazır",
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = "${surah.revelationPlace} • ${surah.verseCount} ayet • Cüz ${surah.startJuz} • s.${surah.startPage}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Box(modifier = Modifier.width(68.dp)) {
                                                ArabicVerseBlock(
                                                    arabicText = surah.nameAr,
                                                    sizeSp = 19f,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            "JUZ" -> {
                                items(QuranJuzSeed.all30Juz, key = { "juz_${it.number}" }) { juz ->
                                    HakikatCard(
                                        onClick = { onOpenJuz(juz.number) },
                                        elevation = 0.dp,
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                color = MaterialTheme.hakikatColors.softGreenTint,
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.size(44.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = juz.number.toString(),
                                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${juz.number}. Cüz",
                                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                                                )
                                                Text(
                                                    text = "Başlangıç: ${juz.startSurahNameTr} Suresi, ${juz.startAyah}. ayet",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            VerifiedTagChip(
                                                text = "s.${juz.startPage}–${juz.endPage}",
                                                goldAccent = true
                                            )
                                        }
                                    }
                                }
                            }

                            "PAGES" -> {
                                item {
                                    HakikatCard(elevation = 0.dp) {
                                        Text(
                                            text = "Sayfaya Git (1–604)",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "Standart Medine Mushafı düzenine göre istediğiniz sayfayı açabilirsiniz.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(Modifier.height(10.dp))
                                        OutlinedTextField(
                                            value = pageInput,
                                            onValueChange = {
                                                if (it.all { ch -> ch.isDigit() } && it.length <= 3) {
                                                    pageInput = it
                                                    pageError = null
                                                }
                                            },
                                            placeholder = { Text("Örn: 77 (Nisâ), 293 (Kehf), 440 (Yâsîn)") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            isError = pageError != null,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth().testTag("page_jump_input")
                                        )
                                        if (pageError != null) {
                                            Spacer(Modifier.height(4.dp))
                                            Text(pageError!!, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        HakikatPrimaryButton(
                                            text = "Sayfayı Aç",
                                            icon = Icons.Outlined.MenuBook,
                                            onClick = {
                                                val p = pageInput.toIntOrNull()
                                                if (p == null || p !in 1..604) {
                                                    pageError = "Lütfen 1 ile 604 arasında bir sayfa numarası girin."
                                                } else {
                                                    onOpenPage(p)
                                                }
                                            },
                                            testTag = "page_jump_open_btn"
                                        )
                                    }
                                }
                                item {
                                    Text(
                                        text = "Cüz Başlangıç Sayfaları",
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.padding(top = 6.dp)
                                    )
                                }
                                items(QuranJuzSeed.all30Juz, key = { "pg_${it.number}" }) { juz ->
                                    HakikatCard(
                                        onClick = { onOpenPage(juz.startPage) },
                                        elevation = 0.dp,
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("Sayfa ${juz.startPage} • ${juz.number}. Cüz Başı", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
                                                Text("${juz.startSurahNameTr}, ${juz.startAyah}. ayet", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Icon(Icons.Outlined.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "HADITH" -> {
                    val topics = listOf("Tümü") + HadithSeed.allTopics
                    val filtered = if (selectedHadithTopic == "Tümü") hadiths else hadiths.filter { it.topic == selectedHadithTopic }
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = HakikatSpacing.screenHorizontal, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(topics) { topic ->
                                    FilterChip(
                                        selected = selectedHadithTopic == topic,
                                        onClick = { selectedHadithTopic = topic },
                                        label = { Text(topic) },
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                }
                            }
                        }
                        items(filtered, key = { it.id }) { hadith ->
                            val isSaved = "HADITH_${hadith.id}" in bookmarkedIds
                            HakikatCard(elevation = 0.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    VerifiedTagChip(text = hadith.topic)
                                    VerifiedTagChip(text = hadith.grading, goldAccent = true)
                                }
                                Spacer(Modifier.height(10.dp))
                                ArabicVerseBlock(arabicText = hadith.arabicText, sizeSp = 21f)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "\"${hadith.turkishText}\"",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${hadith.book} • ${hadith.referenceNumber}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                        Text("Ravi: ${hadith.narrator}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row {
                                        IconButton(onClick = { onToggleSaveHadith(hadith) }) {
                                            Icon(
                                                imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                                contentDescription = "Kaydet",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        IconButton(onClick = { onShareHadith(hadith) }) {
                                            Icon(
                                                imageVector = Icons.Outlined.Share,
                                                contentDescription = "Paylaş",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "TAFSIR" -> {
                    val filteredTafsirs = remember(tafsirs, tafsirQuery) {
                        val q = tafsirQuery.trim()
                        if (q.isEmpty()) tafsirs
                        else tafsirs.filter {
                            TurkishTextMatcher.scoreForSearch(
                                q, it.surahNameTr, it.mufassir, it.workTitle, it.topic, it.verseMealSnippet, it.tafsirText
                            ) > 0
                        }
                    }
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = HakikatSpacing.screenHorizontal, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            OutlinedTextField(
                                value = tafsirQuery,
                                onValueChange = { tafsirQuery = it },
                                placeholder = { Text("Sure, konu veya müfessir ara…") },
                                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedBorderColor = MaterialTheme.hakikatColors.border
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        items(filteredTafsirs, key = { it.id }) { tafsir ->
                            val isSaved = "TAFSIR_${tafsir.id}" in bookmarkedIds
                            HakikatCard(elevation = 0.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${tafsir.surahNameTr} Suresi, ${tafsir.ayahRange}. ayet", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                        Text("${tafsir.mufassir} • ${tafsir.workTitle}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { onToggleSaveTafsir(tafsir) }) {
                                        Icon(
                                            if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                            contentDescription = "Kaydet",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                // Visually separated MEAL block
                                Surface(
                                    color = MaterialTheme.hakikatColors.softGreenTint,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text("KUR'AN MEALİ", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.height(4.dp))
                                        Text("\"${tafsir.verseMealSnippet}\"", style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                // Visually separated TEFSİR block
                                Text("TEFSİR AÇIKLAMASI", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.hakikatColors.gold)
                                Spacer(Modifier.height(4.dp))
                                Text(tafsir.tafsirText, style = MaterialTheme.typography.bodyMedium)
                                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.hakikatColors.border)
                                Text(tafsir.editorialNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(tafsir.licenseInfo, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                "FIQH" -> {
                    val cats = listOf("Tümü") + TafsirAndFiqhSeed.allFiqhCategories
                    val filtered = if (selectedFiqhCategory == "Tümü") fiqhTopics else fiqhTopics.filter { it.category == selectedFiqhCategory }
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = HakikatSpacing.screenHorizontal, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(cats) { cat ->
                                    FilterChip(
                                        selected = selectedFiqhCategory == cat,
                                        onClick = { selectedFiqhCategory = cat },
                                        label = { Text(cat) },
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                }
                            }
                        }
                        items(filtered, key = { it.id }) { topic ->
                            val isSaved = "FIQH_${topic.id}" in bookmarkedIds
                            HakikatCard(elevation = 0.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    VerifiedTagChip(text = topic.category)
                                    IconButton(onClick = { onToggleSaveFiqh(topic) }) {
                                        Icon(
                                            if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                            contentDescription = "Kaydet",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(topic.title, style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(6.dp))
                                Text(topic.summary, style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.height(12.dp))
                                MadhhabBlock("Hanefi", topic.hanefi)
                                Spacer(Modifier.height(6.dp))
                                MadhhabBlock("Şafii", topic.safii)
                                Spacer(Modifier.height(6.dp))
                                MadhhabBlock("Maliki", topic.maliki)
                                Spacer(Modifier.height(6.dp))
                                MadhhabBlock("Hanbeli", topic.hanbeli)
                                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.hakikatColors.border)
                                Text("Dayanak: ${topic.evidenceSources}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(4.dp))
                                Text(topic.editorialCaution, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                "DUA" -> {
                    DuaCatalogContent(
                        initialCategory = null,
                        showHeroBanner = false,
                        bookmarkedIds = bookmarkedIds,
                        arabicFontSizeSp = arabicFontSizeSp,
                        turkishFontSizeSp = turkishFontSizeSp,
                        onOpenDuaDetail = onOpenDuaDetail,
                        onToggleSaveDua = onToggleSaveDua,
                        onCopyDua = onCopyDua,
                        onShareDua = onShareDua
                    )
                }
            }
        }
    }
}

@Composable
private fun MadhhabBlock(name: String, text: String) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(2.dp))
            Text(text = text, style = MaterialTheme.typography.bodySmall)
        }
    }
}
