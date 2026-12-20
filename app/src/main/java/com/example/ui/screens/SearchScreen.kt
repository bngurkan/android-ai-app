package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.FiqhTopicEntity
import com.example.data.local.HadithEntity
import com.example.data.local.QuestionHistoryEntity
import com.example.data.local.SurahEntity
import com.example.data.local.TafsirEntity
import com.example.data.local.VerseEntity
import com.example.data.seed.DuaItem
import com.example.ui.SearchUiState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ErrorStatePanel
import com.example.ui.components.HakikatCard
import com.example.ui.components.HakikatPrimaryButton
import com.example.ui.components.VerifiedTagChip
import com.example.ui.theme.HakikatSpacing
import com.example.ui.theme.hakikatColors

private val SEARCH_FILTERS = listOf("Tümü", "Dualar", "Ayetler", "Hadisler", "Sureler", "Tefsir", "Fıkıh", "Sorular")

@Composable
fun SearchScreen(
    searchState: SearchUiState,
    onSearch: (String) -> Unit,
    onAskAi: (String) -> Unit,
    onOpenSurah: (SurahEntity) -> Unit,
    onOpenVerse: (VerseEntity) -> Unit,
    onOpenHadith: (HadithEntity) -> Unit,
    onOpenTafsir: (TafsirEntity) -> Unit,
    onOpenFiqh: (FiqhTopicEntity) -> Unit,
    onOpenDua: (DuaItem) -> Unit,
    onOpenQuestion: (QuestionHistoryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Tümü") }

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
                .padding(horizontal = HakikatSpacing.screenHorizontal)
        ) {
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Araştır",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Ayet, hadis, sure, tefsir, fıkıh ve önceki sorularda ara",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    onSearch(it)
                },
                placeholder = { Text("Örn: sabır, faiz, namaz, İnşirah…") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = {
                            query = ""
                            onSearch("")
                        }) {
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
                    .testTag("search_input")
            )

            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SEARCH_FILTERS) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) },
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            when (searchState) {
                is SearchUiState.Idle -> {
                    EmptyStatePanel(
                        icon = Icons.Outlined.Search,
                        title = "Bilgi havuzunda ara",
                        description = "Anahtar kelime yazarak doğrulanmış ayet, hadis, tefsir ve fıkıh kayıtlarına anında ulaşabilirsiniz."
                    )
                }

                is SearchUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(32.dp))
                    }
                }

                is SearchUiState.Error -> {
                    ErrorStatePanel(
                        message = searchState.message,
                        onRetry = { onSearch(query) }
                    )
                }

                is SearchUiState.Results -> {
                    val data = searchState.data
                    val showVerses = selectedFilter == "Tümü" || selectedFilter == "Ayetler"
                    val showHadiths = selectedFilter == "Tümü" || selectedFilter == "Hadisler"
                    val showSurahs = selectedFilter == "Tümü" || selectedFilter == "Sureler"
                    val showTafsir = selectedFilter == "Tümü" || selectedFilter == "Tefsir"
                    val showFiqh = selectedFilter == "Tümü" || selectedFilter == "Fıkıh"
                    val showDuas = selectedFilter == "Tümü" || selectedFilter == "Dualar"
                    val showQuestions = selectedFilter == "Tümü" || selectedFilter == "Sorular"

                    if (data.totalCount == 0) {
                        EmptyStatePanel(
                            title = "Sonuç bulunamadı",
                            description = "\"${searchState.query}\" için yerel kaynaklarda doğrudan eşleşme bulunamadı. Dilerseniz yapay zekâ destekli araştırma başlatabilirsiniz.",
                            actionLabel = "Soruyu AI ile araştır",
                            onAction = { onAskAi(searchState.query) }
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (showSurahs && data.surahs.isNotEmpty()) {
                                items(data.surahs, key = { "s_${it.number}" }) { surah ->
                                    HakikatCard(onClick = { onOpenSurah(surah) }) {
                                        VerifiedTagChip(text = "Sure • ${surah.number}")
                                        Spacer(Modifier.height(6.dp))
                                        Text("${surah.nameTr} (${surah.meaningTr})", style = MaterialTheme.typography.titleMedium)
                                        Text("${surah.verseCount} ayet • ${surah.revelationPlace}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            if (showVerses && data.verses.isNotEmpty()) {
                                items(data.verses, key = { "v_${it.id}" }) { verse ->
                                    HakikatCard(onClick = { onOpenVerse(verse) }) {
                                        VerifiedTagChip(text = "Ayet • ${verse.surahNameTr} ${verse.ayahNumber}")
                                        Spacer(Modifier.height(6.dp))
                                        Text(verse.mealDiyanet, style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                            if (showHadiths && data.hadiths.isNotEmpty()) {
                                items(data.hadiths, key = { "h_${it.id}" }) { hadith ->
                                    HakikatCard(onClick = { onOpenHadith(hadith) }) {
                                        VerifiedTagChip(text = "Hadis • ${hadith.book}", goldAccent = true)
                                        Spacer(Modifier.height(6.dp))
                                        Text(hadith.turkishText, style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                            if (showTafsir && data.tafsirs.isNotEmpty()) {
                                items(data.tafsirs, key = { "t_${it.id}" }) { tafsir ->
                                    HakikatCard(onClick = { onOpenTafsir(tafsir) }) {
                                        VerifiedTagChip(text = "Tefsir • ${tafsir.surahNameTr} ${tafsir.ayahRange}")
                                        Spacer(Modifier.height(6.dp))
                                        Text(tafsir.mufassir, style = MaterialTheme.typography.titleSmall)
                                        Text(tafsir.tafsirText, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                            if (showFiqh && data.fiqhTopics.isNotEmpty()) {
                                items(data.fiqhTopics, key = { "f_${it.id}" }) { fiqh ->
                                    HakikatCard(onClick = { onOpenFiqh(fiqh) }) {
                                        VerifiedTagChip(text = "Fıkıh • ${fiqh.category}")
                                        Spacer(Modifier.height(6.dp))
                                        Text(fiqh.title, style = MaterialTheme.typography.titleSmall)
                                        Text(fiqh.summary, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                            if (showDuas && data.duas.isNotEmpty()) {
                                items(data.duas, key = { "d_${it.id}" }) { dua ->
                                    HakikatCard(onClick = { onOpenDua(dua) }) {
                                        VerifiedTagChip(text = "Dua • ${dua.category}", goldAccent = true)
                                        Spacer(Modifier.height(6.dp))
                                        Text(dua.title, style = MaterialTheme.typography.titleSmall)
                                        Text(dua.turkishMeaning, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                            if (showQuestions && data.questions.isNotEmpty()) {
                                items(data.questions, key = { "q_${it.id}" }) { q ->
                                    HakikatCard(onClick = { onOpenQuestion(q) }) {
                                        VerifiedTagChip(text = "Önceki Soru")
                                        Spacer(Modifier.height(6.dp))
                                        Text(q.questionText, style = MaterialTheme.typography.titleSmall)
                                        Text(q.shortAnswer, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                            item {
                                Spacer(Modifier.height(6.dp))
                                HakikatPrimaryButton(
                                    text = "\"${searchState.query}\" hakkında AI araştırması yap",
                                    onClick = { onAskAi(searchState.query) },
                                    testTag = "search_ask_ai_button"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
