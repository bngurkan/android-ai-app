package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Healing
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.TurkishTextMatcher
import com.example.data.seed.DuaItem
import com.example.data.seed.DuaSeed
import com.example.ui.components.ArabicVerseBlock
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.HakikatCard
import com.example.ui.components.HakikatPrimaryButton
import com.example.ui.components.HakikatSecondaryButton
import com.example.ui.components.VerifiedTagChip
import com.example.ui.theme.HakikatGold
import com.example.ui.theme.HakikatSpacing
import com.example.ui.theme.hakikatColors

fun duaCategoryIcon(category: String): ImageVector = when (category) {
    DuaSeed.CAT_SIFA -> Icons.Outlined.Healing
    DuaSeed.CAT_RIZIK -> Icons.Outlined.AccountBalanceWallet
    DuaSeed.CAT_YAGMUR -> Icons.Outlined.WaterDrop
    DuaSeed.CAT_SIKINTI -> Icons.Outlined.Spa
    DuaSeed.CAT_ILIM -> Icons.Outlined.School
    DuaSeed.CAT_AILE -> Icons.Outlined.Shield
    DuaSeed.CAT_TOVBE -> Icons.Outlined.VolunteerActivism
    DuaSeed.CAT_SABAH -> Icons.Outlined.WbTwilight
    DuaSeed.CAT_GUNLUK -> Icons.Outlined.Explore
    else -> Icons.Outlined.AutoAwesome
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuaScreen(
    initialCategory: String?,
    bookmarkedIds: Set<String>,
    arabicFontSizeSp: Float,
    turkishFontSizeSp: Float,
    onOpenDuaDetail: (DuaItem) -> Unit,
    onToggleSaveDua: (DuaItem) -> Unit,
    onCopyDua: (DuaItem) -> Unit,
    onShareDua: (DuaItem) -> Unit,
    snackbarHostState: SnackbarHostState? = null,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    Scaffold(
        snackbarHost = {
            if (snackbarHostState != null) SnackbarHost(snackbarHostState)
        },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Dualar", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${DuaSeed.allDuas.size} doğrulanmış dua • ${DuaSeed.allCategories.size} kategori",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("dua_back_btn")) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Geri")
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
            DuaCatalogContent(
                initialCategory = initialCategory,
                showHeroBanner = true,
                bookmarkedIds = bookmarkedIds,
                arabicFontSizeSp = arabicFontSizeSp,
                turkishFontSizeSp = turkishFontSizeSp,
                onOpenDuaDetail = onOpenDuaDetail,
                onToggleSaveDua = onToggleSaveDua,
                onCopyDua = onCopyDua,
                onShareDua = onShareDua,
                modifier = Modifier.widthIn(max = 640.dp)
            )
        }
    }
}

@Composable
fun DuaCatalogContent(
    initialCategory: String?,
    showHeroBanner: Boolean,
    bookmarkedIds: Set<String>,
    arabicFontSizeSp: Float,
    turkishFontSizeSp: Float,
    onOpenDuaDetail: (DuaItem) -> Unit,
    onToggleSaveDua: (DuaItem) -> Unit,
    onCopyDua: (DuaItem) -> Unit,
    onShareDua: (DuaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val allCategories = remember { listOf("Tümü") + DuaSeed.allCategories }
    var selectedCategory by remember(initialCategory) {
        mutableStateOf(
            if (initialCategory != null && initialCategory in DuaSeed.allCategories) initialCategory else "Tümü"
        )
    }
    var searchQuery by remember { mutableStateOf("") }

    val filteredDuas = remember(selectedCategory, searchQuery) {
        val q = searchQuery.trim()
        DuaSeed.allDuas.filter { dua ->
            val catOk = selectedCategory == "Tümü" || dua.category == selectedCategory
            val queryOk = q.isEmpty() || TurkishTextMatcher.scoreForSearch(
                q,
                dua.title,
                dua.category,
                dua.turkishMeaning,
                dua.transliteration,
                dua.source,
                dua.occasionNote
            ) > 0
            catOk && queryOk
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = HakikatSpacing.screenHorizontal,
            end = HakikatSpacing.screenHorizontal,
            top = 12.dp,
            bottom = 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showHeroBanner) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF0B2923),
                                    Color(0xFF123D32),
                                    Color(0xFF245747)
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        VerifiedTagChip(
                            text = "KUR'AN & SAHİH HADİS KAYNAKLI",
                            goldAccent = true,
                            showIcon = true
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Her hâl için sahih dualar",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = Color(0xFFF7F6F1)
                        )
                        Text(
                            text = "Şifa, rızık, yağmur, sıkıntı, ilim, aile ve günlük hayat dualarına Arapça okunuşu ve Türkçe anlamıyla ulaşın.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD5DDD8)
                        )
                    }
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Yağmur, şifa, rızık, borç, nazar ara…") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Outlined.Clear, contentDescription = "Temizle")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = MaterialTheme.hakikatColors.border
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dua_search_input")
            )
        }

        // Category Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(allCategories, key = { "dua_cat_$it" }) { cat ->
                    val isSelected = selectedCategory == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = cat },
                        leadingIcon = {
                            Icon(
                                imageVector = duaCategoryIcon(cat),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(cat) },
                        shape = RoundedCornerShape(10.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.hakikatColors.softGreenTint,
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("dua_chip_${cat.lowercase().replace(" ", "_")}")
                    )
                }
            }
        }

        // Active Category Summary
        if (selectedCategory != "Tümü" || searchQuery.isNotBlank()) {
            item {
                Text(
                    text = "${filteredDuas.size} dua listeleniyor" +
                        if (selectedCategory != "Tümü") " • $selectedCategory" else "",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (filteredDuas.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Outlined.Search,
                    title = "Dua bulunamadı",
                    description = "\"$searchQuery\" için eşleşen bir dua bulunamadı. Farklı bir kelime deneyebilir veya tüm kategorilere dönebilirsiniz.",
                    actionLabel = "Filtreyi temizle",
                    onAction = {
                        searchQuery = ""
                        selectedCategory = "Tümü"
                    }
                )
            }
        } else {
            items(filteredDuas, key = { it.id }) { dua ->
                val isSaved = "DUA_${dua.id}" in bookmarkedIds
                DuaCardItem(
                    dua = dua,
                    isSaved = isSaved,
                    arabicFontSizeSp = arabicFontSizeSp,
                    turkishFontSizeSp = turkishFontSizeSp,
                    onClick = { onOpenDuaDetail(dua) },
                    onToggleSave = { onToggleSaveDua(dua) },
                    onCopy = { onCopyDua(dua) },
                    onShare = { onShareDua(dua) }
                )
            }
        }
    }
}

@Composable
private fun DuaCardItem(
    dua: DuaItem,
    isSaved: Boolean,
    arabicFontSizeSp: Float,
    turkishFontSizeSp: Float,
    onClick: () -> Unit,
    onToggleSave: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    val isQuran = dua.authenticityNote.contains("Kur'an")
    HakikatCard(
        onClick = onClick,
        elevation = 0.dp,
        modifier = Modifier.testTag("dua_card_${dua.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = duaCategoryIcon(dua.category),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = dua.category,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            VerifiedTagChip(
                text = dua.authenticityNote,
                goldAccent = !isQuran
            )
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = dua.title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(Modifier.height(10.dp))
        Surface(
            color = MaterialTheme.hakikatColors.subtleSurface,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                ArabicVerseBlock(
                    arabicText = dua.arabicText,
                    sizeSp = arabicFontSizeSp.coerceIn(20f, 26f),
                    textAlign = TextAlign.End
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = dua.transliteration,
            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(6.dp))
        Text(
            text = "\"${dua.turkishMeaning}\"",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = MaterialTheme.typography.bodyMedium.fontSize * (turkishFontSizeSp / 16f).coerceIn(0.9f, 1.2f)
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(8.dp))
        HorizontalDivider(color = MaterialTheme.hakikatColors.border)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = dua.source,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.testTag("dua_copy_${dua.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = "Duayı kopyala",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier.testTag("dua_save_${dua.id}")
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isSaved) "Kaydedildi" else "Kaydet",
                        tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onShare,
                    modifier = Modifier.testTag("dua_share_${dua.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = "Paylaş",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuaDetailScreen(
    dua: DuaItem,
    isSaved: Boolean,
    arabicFontSizeSp: Float,
    turkishFontSizeSp: Float,
    onChangeArabicSize: (Float) -> Unit,
    onToggleSave: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    snackbarHostState: SnackbarHostState? = null,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    var showTransliteration by remember { mutableStateOf(true) }
    val isQuran = dua.authenticityNote.contains("Kur'an")

    Scaffold(
        snackbarHost = {
            if (snackbarHostState != null) SnackbarHost(snackbarHostState)
        },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = dua.title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("dua_detail_back_btn")) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    IconButton(onClick = onCopy, modifier = Modifier.testTag("dua_detail_copy_btn")) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Kopyala")
                    }
                    IconButton(onClick = onToggleSave, modifier = Modifier.testTag("dua_detail_save_btn")) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isSaved) "Kaydedildi" else "Kaydet",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onShare, modifier = Modifier.testTag("dua_detail_share_btn")) {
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = HakikatSpacing.screenHorizontal, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header Category & Authenticity Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = duaCategoryIcon(dua.category),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = dua.category,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    VerifiedTagChip(
                        text = dua.authenticityNote,
                        goldAccent = !isQuran,
                        showIcon = true
                    )
                }

                // Arabic Hero Display Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF123D32),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF0B2923), Color(0xFF123D32))
                                )
                            )
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = dua.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = HakikatGold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(14.dp))
                        ArabicVerseBlock(
                            arabicText = dua.arabicText,
                            sizeSp = arabicFontSizeSp.coerceIn(22f, 34f),
                            color = Color(0xFFF7F6F1),
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Verified,
                                contentDescription = null,
                                tint = HakikatGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = dua.source,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD5DDD8),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Reading Controls
                HakikatCard(elevation = 0.dp, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Arapça boyut",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.width(4.dp))
                            IconButton(onClick = { onChangeArabicSize((arabicFontSizeSp - 2f).coerceAtLeast(20f)) }) {
                                Text("A-", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { onChangeArabicSize((arabicFontSizeSp + 2f).coerceAtMost(36f)) }) {
                                Text("A+", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Okunuş",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.width(6.dp))
                            Switch(
                                checked = showTransliteration,
                                onCheckedChange = { showTransliteration = it }
                            )
                        }
                    }
                }

                // Transliteration
                AnimatedVisibility(visible = showTransliteration) {
                    HakikatCard(elevation = 0.dp) {
                        Text(
                            text = "OKUNUŞU",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.hakikatColors.gold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = dua.transliteration,
                            style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Turkish Meaning
                HakikatCard(
                    containerColor = MaterialTheme.hakikatColors.softGreenTint,
                    elevation = 0.dp
                ) {
                    Text(
                        text = "TÜRKÇE ANLAMI",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "\"${dua.turkishMeaning}\"",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = MaterialTheme.typography.bodyLarge.fontSize * (turkishFontSizeSp / 16f).coerceIn(0.9f, 1.25f)
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Occasion Note
                HakikatCard(elevation = 0.dp) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "Ne zaman okunur?",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = dua.occasionNote,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HakikatSecondaryButton(
                        text = "Kopyala",
                        icon = Icons.Outlined.ContentCopy,
                        onClick = onCopy,
                        modifier = Modifier.weight(1f),
                        testTag = "dua_detail_copy_cta"
                    )
                    HakikatSecondaryButton(
                        text = "Paylaş",
                        icon = Icons.Outlined.Share,
                        onClick = onShare,
                        modifier = Modifier.weight(1f),
                        testTag = "dua_detail_share_cta"
                    )
                }
                HakikatPrimaryButton(
                    text = if (isSaved) "Kaydedilenlerden Çıkar" else "Kaydedilenlere Ekle",
                    icon = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    onClick = onToggleSave,
                    testTag = "dua_detail_save_cta"
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
