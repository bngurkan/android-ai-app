package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.AudioPlaybackState
import com.example.data.local.VerseEntity
import com.example.data.seed.DuaSeed
import com.example.ui.components.ArabicVerseBlock
import com.example.ui.components.HakikatBrandMark
import com.example.ui.components.HakikatCard
import com.example.ui.components.HakikatPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.VerifiedTagChip
import com.example.ui.theme.HakikatGold
import com.example.ui.theme.HakikatSpacing
import com.example.ui.theme.hakikatColors

private val SAMPLE_QUESTIONS = listOf(
    "Dövme yaptırmak günah mı?",
    "Oruçluyken diş fırçalamak orucu bozar mı?",
    "Faiz Kur'an'da nasıl açıklanıyor?",
    "Namazla ilgili temel hükümler nelerdir?"
)

@Composable
fun HomeScreen(
    dailyVerse: VerseEntity?,
    isDailyVerseSaved: Boolean,
    audioState: AudioPlaybackState,
    arabicFontSizeSp: Float,
    useAlternativeMeal: Boolean,
    onAskQuestion: (String) -> Unit,
    onOpenLibraryTab: (String) -> Unit,
    onOpenDuas: (String?) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenVerseDetail: (VerseEntity) -> Unit,
    onToggleAudioDailyVerse: (VerseEntity) -> Unit,
    onToggleSaveDailyVerse: (VerseEntity) -> Unit,
    onShareDailyVerse: (VerseEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var questionText by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }
    var revealed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { revealed = true }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(
                start = HakikatSpacing.screenHorizontal,
                end = HakikatSpacing.screenHorizontal,
                top = 8.dp,
                bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(HakikatSpacing.sectionGap)
        ) {
            // 1. Top Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HakikatBrandMark(size = 36.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "HAKİKAT",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 2.5.sp
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.testTag("home_notifications_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Bildirimler",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        IconButton(
                            onClick = onOpenProfile,
                            modifier = Modifier.testTag("home_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = "Profil",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }

            // 2. Greeting & Hero Q&A Card
            item {
                AnimatedVisibility(
                    visible = revealed,
                    enter = fadeIn() + slideInVertically { it / 6 }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Merak ettiğini sor.",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Dinî sorularını güvenilir kaynaklarla araştır.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        HakikatCard(elevation = 3.dp) {
                            OutlinedTextField(
                                value = questionText,
                                onValueChange = {
                                    questionText = it
                                    validationError = when {
                                        it.length > 500 -> "Sorunuz çok uzun. Lütfen 500 karakterin altında yazın."
                                        else -> null
                                    }
                                },
                                placeholder = {
                                    Text(
                                        text = "Aklındaki dinî soruyu buraya yaz…",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                minLines = 3,
                                maxLines = 5,
                                isError = validationError != null,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.hakikatColors.border,
                                    focusedContainerColor = MaterialTheme.colorScheme.background,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.background
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_question_input")
                            )

                            if (validationError != null) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = validationError!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Kur'an, hadis, tefsir ve fıkıh kaynaklı",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${questionText.length}/500",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(Modifier.height(14.dp))
                            HakikatPrimaryButton(
                                text = "Soruyu araştır",
                                icon = Icons.Outlined.AutoAwesome,
                                testTag = "home_ask_button",
                                onClick = {
                                    val clean = questionText.trim()
                                    when {
                                        clean.isEmpty() -> validationError = "Lütfen araştırmak istediğiniz dinî soruyu yazın."
                                        clean.length > 500 -> validationError = "Sorunuz çok uzun. Lütfen 500 karakterin altında yazın."
                                        else -> {
                                            validationError = null
                                            onAskQuestion(clean)
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // 3. Örnek Sorular
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Örnek Sorular")
                    SAMPLE_QUESTIONS.forEachIndexed { idx, sample ->
                        HakikatCard(
                            onClick = { onAskQuestion(sample) },
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                            elevation = 0.dp,
                            modifier = Modifier.testTag("sample_question_$idx")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = sample,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.width(12.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Keşfet (2x2 Grid)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(title = "Keşfet")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ExploreTile(
                            title = "Kur'an-ı Kerim",
                            subtitle = "114 sure • 30 cüz",
                            icon = Icons.AutoMirrored.Outlined.MenuBook,
                            onClick = { onOpenLibraryTab("QURAN") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("explore_quran")
                        )
                        ExploreTile(
                            title = "Hadisler",
                            subtitle = "Kütüb-i Sitte",
                            icon = Icons.Outlined.FormatQuote,
                            onClick = { onOpenLibraryTab("HADITH") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("explore_hadith")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ExploreTile(
                            title = "Tefsir",
                            subtitle = "Müfessir şerhleri",
                            icon = Icons.Outlined.HistoryEdu,
                            onClick = { onOpenLibraryTab("TAFSIR") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("explore_tafsir")
                        )
                        ExploreTile(
                            title = "Fıkıh",
                            subtitle = "Mezhep görüşleri",
                            icon = Icons.Outlined.Balance,
                            onClick = { onOpenLibraryTab("FIQH") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("explore_fiqh")
                        )
                    }
                    DuaExploreBannerCard(
                        onOpenAll = { onOpenDuas(null) },
                        onOpenCategory = { cat -> onOpenDuas(cat) }
                    )
                }
            }

            // 5. Günün Ayeti Banner Card
            if (dailyVerse != null) {
                item {
                    DailyVerseHeroCard(
                        verse = dailyVerse,
                        isSaved = isDailyVerseSaved,
                        audioState = audioState,
                        arabicFontSizeSp = arabicFontSizeSp,
                        useAlternativeMeal = useAlternativeMeal,
                        onOpenDetails = { onOpenVerseDetail(dailyVerse) },
                        onToggleAudio = { onToggleAudioDailyVerse(dailyVerse) },
                        onToggleSave = { onToggleSaveDailyVerse(dailyVerse) },
                        onShare = { onShareDailyVerse(dailyVerse) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ExploreTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    HakikatCard(
        onClick = onClick,
        elevation = 0.dp,
        contentPadding = PaddingValues(16.dp),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.hakikatColors.softGreenTint),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DuaExploreBannerCard(
    onOpenAll: () -> Unit,
    onOpenCategory: (String) -> Unit
) {
    val quickCategories = listOf(
        DuaSeed.CAT_SIFA to "Şifa",
        DuaSeed.CAT_RIZIK to "Rızık",
        DuaSeed.CAT_YAGMUR to "Yağmur",
        DuaSeed.CAT_SIKINTI to "Sıkıntı",
        DuaSeed.CAT_TOVBE to "Tövbe"
    )
    HakikatCard(
        onClick = onOpenAll,
        containerColor = MaterialTheme.hakikatColors.softGreenTint,
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
        elevation = 0.dp,
        contentPadding = PaddingValues(16.dp),
        modifier = Modifier.testTag("explore_duas_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VolunteerActivism,
                        contentDescription = null,
                        tint = Color(0xFFF7F6F1),
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Dualar",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Yağmur, şifa, rızık ve ${DuaSeed.allDuas.size} sahih dua",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                contentDescription = "Duaları aç",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(quickCategories, key = { it.first }) { (fullCat, shortLabel) ->
                FilterChip(
                    selected = false,
                    onClick = { onOpenCategory(fullCat) },
                    label = {
                        Text(
                            text = shortLabel,
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("home_dua_chip_${shortLabel.lowercase()}")
                )
            }
        }
    }
}

@Composable
private fun DailyVerseHeroCard(
    verse: VerseEntity,
    isSaved: Boolean,
    audioState: AudioPlaybackState,
    arabicFontSizeSp: Float,
    useAlternativeMeal: Boolean,
    onOpenDetails: () -> Unit,
    onToggleAudio: () -> Unit,
    onToggleSave: () -> Unit,
    onShare: () -> Unit
) {
    val isLoadingAudio = audioState is AudioPlaybackState.Loading && audioState.verseId == verse.id
    val isPlayingAudio = audioState is AudioPlaybackState.Playing && audioState.verseId == verse.id
    val mealText = if (useAlternativeMeal) verse.mealAlternatif else verse.mealDiyanet
    val mealSource = if (useAlternativeMeal) verse.altTranslationSource else verse.translationSource

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF123D32),
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_verse_card")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_verse_banner),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VerifiedTagChip(
                        text = "GÜNÜN AYETİ",
                        goldAccent = true
                    )
                    Text(
                        text = "${verse.surahNameTr}, ${verse.ayahNumber}. ayet",
                        style = MaterialTheme.typography.labelMedium,
                        color = HakikatGold
                    )
                }

                Spacer(Modifier.height(18.dp))
                ArabicVerseBlock(
                    arabicText = verse.arabicText,
                    sizeSp = arabicFontSizeSp.coerceAtMost(28f),
                    color = Color(0xFFF7F6F1),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "\"$mealText\"",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = Color(0xFFF7F6F1),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = mealSource,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFC8D2CC),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onOpenDetails,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("daily_verse_details_btn")
                    ) {
                        Text(
                            text = "Detayları görüntüle",
                            style = MaterialTheme.typography.labelLarge,
                            color = HakikatGold
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onToggleAudio,
                            modifier = Modifier.testTag("daily_verse_audio_btn")
                        ) {
                            when {
                                isLoadingAudio -> CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = HakikatGold
                                )
                                isPlayingAudio -> Icon(
                                    imageVector = Icons.Filled.StopCircle,
                                    contentDescription = "Okumayı durdur",
                                    tint = HakikatGold
                                )
                                else -> Icon(
                                    imageVector = Icons.Outlined.VolumeUp,
                                    contentDescription = "Ayeti sesli dinle",
                                    tint = Color(0xFFF7F6F1)
                                )
                            }
                        }
                        IconButton(
                            onClick = onToggleSave,
                            modifier = Modifier.testTag("daily_verse_save_btn")
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (isSaved) "Kaydedildi" else "Kaydet",
                                tint = if (isSaved) HakikatGold else Color(0xFFF7F6F1)
                            )
                        }
                        IconButton(
                            onClick = onShare,
                            modifier = Modifier.testTag("daily_verse_share_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Paylaş",
                                tint = Color(0xFFF7F6F1)
                            )
                        }
                    }
                }
            }
        }
    }
}
