package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.GroundedAnswerResult
import com.example.data.local.VerseEntity
import com.example.ui.QaUiState
import com.example.ui.components.ArabicVerseBlock
import com.example.ui.components.ErrorStatePanel
import com.example.ui.components.HakikatCard
import com.example.ui.components.HakikatSecondaryButton
import com.example.ui.components.VerifiedTagChip
import com.example.ui.theme.HakikatSpacing
import com.example.ui.theme.hakikatColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QaAnswerScreen(
    qaState: QaUiState,
    isAnswerSaved: Boolean,
    arabicFontSizeSp: Float,
    onBack: () -> Unit,
    onRetry: (String) -> Unit,
    onOpenVerseDetail: (VerseEntity) -> Unit,
    onToggleSaveAnswer: (GroundedAnswerResult, String) -> Unit,
    onShareAnswer: (GroundedAnswerResult) -> Unit,
    onMarkHelpful: (String) -> Unit,
    onSubmitReport: (String, String, String) -> Unit
) {
    BackHandler { onBack() }

    var showSourcesDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kaynaklı Araştırma", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("qa_back_button")) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Geri")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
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
            when (qaState) {
                is QaUiState.Idle -> {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Ana sayfadan veya arama ekranından bir soru sorarak başlayın.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                is QaUiState.Loading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 520.dp)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Spacer(Modifier.height(64.dp))
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(Modifier.height(20.dp))
                        Text(
                            text = qaState.stageText,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Doğrulanmamış ayet veya hadis kullanılmaz; referanslar tek tek kontrol edilir.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                is QaUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                            .padding(20.dp)
                    ) {
                        ErrorStatePanel(
                            title = "Cevap oluşturulamadı",
                            message = qaState.message,
                            onRetry = if (qaState.question.isNotBlank()) ({ onRetry(qaState.question) }) else null
                        )
                    }
                }

                is QaUiState.Success -> {
                    val answer = qaState.result
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 640.dp),
                        contentPadding = PaddingValues(horizontal = HakikatSpacing.screenHorizontal, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Question Card
                        item {
                            HakikatCard(containerColor = MaterialTheme.hakikatColors.softGreenTint) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    VerifiedTagChip(text = answer.detectedTopic)
                                    val statusLabel = when {
                                        answer.hasLocalVerifiedSource -> "Doğrulanmış Yerel Kayıt"
                                        answer.sourceFound -> "Klasik Kaynaklı"
                                        else -> "Doğrudan Kaynak Yok"
                                    }
                                    VerifiedTagChip(
                                        text = statusLabel,
                                        goldAccent = !answer.hasLocalVerifiedSource,
                                        showIcon = answer.hasLocalVerifiedSource
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = answer.question,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }

                        // Kısa Cevap
                        item {
                            HakikatCard {
                                Text(
                                    text = "Kısa Cevap",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = answer.shortAnswer,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // Kur'an-ı Kerim'de
                        if (answer.citedVerses.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Kur'an-ı Kerim'de",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            answer.citedVerses.forEachIndexed { idx, verse ->
                                val key = "v_${verse.referenceId.ifBlank { "${verse.surahName}_${verse.ayahNumber}_$idx" }}"
                                item(key = key) {
                                    val localVerse = remember(answer.verifiedVerses, verse.referenceId) {
                                        if (verse.referenceId.isBlank()) null
                                        else answer.verifiedVerses.firstOrNull { it.id == verse.referenceId }
                                    }
                                    val ayahLabel = if (verse.ayahNumber.isNotBlank()) {
                                        if (verse.ayahNumber.contains("ayet", ignoreCase = true)) {
                                            verse.ayahNumber
                                        } else {
                                            "${verse.ayahNumber}. ayet"
                                        }
                                    } else {
                                        ""
                                    }
                                    val verseHeader = if (ayahLabel.isNotBlank()) {
                                        "${verse.surahName} Suresi, $ayahLabel"
                                    } else {
                                        verse.surahName
                                    }
                                    HakikatCard(
                                        onClick = localVerse?.let { v -> { onOpenVerseDetail(v) } }
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    Icons.Outlined.MenuBook,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    text = verseHeader,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            VerifiedTagChip(
                                                text = if (verse.verifiedLocally) "Doğrulanmış Meal" else "Kaynak Referansı",
                                                goldAccent = !verse.verifiedLocally,
                                                showIcon = verse.verifiedLocally
                                            )
                                        }
                                        if (verse.arabicText.isNotBlank()) {
                                            Spacer(Modifier.height(12.dp))
                                            ArabicVerseBlock(
                                                arabicText = verse.arabicText,
                                                sizeSp = arabicFontSizeSp
                                            )
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        Text(
                                            text = "\"${verse.turkishMeal}\"",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = "Kaynak: ${verse.mealSource}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // Hadislerde
                        if (answer.citedHadiths.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Hadislerde",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            answer.citedHadiths.forEachIndexed { idx, hadith ->
                                val key = "h_${hadith.referenceId.ifBlank { "${hadith.book}_${hadith.referenceNumber}_$idx" }}"
                                item(key = key) {
                                    HakikatCard {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Outlined.FormatQuote,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "${hadith.book} • ${hadith.referenceNumber}",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            val gradingLabel = if (
                                                hadith.gradingSource.isNotBlank() &&
                                                !hadith.gradingSource.equals(hadith.book, ignoreCase = true) &&
                                                !hadith.gradingSource.equals(hadith.grading, ignoreCase = true)
                                            ) {
                                                "${hadith.grading} (${hadith.gradingSource})"
                                            } else {
                                                hadith.grading
                                            }
                                            VerifiedTagChip(
                                                text = gradingLabel,
                                                goldAccent = true
                                            )
                                            VerifiedTagChip(
                                                text = if (hadith.verifiedLocally) "Yerel Doğrulama" else "Klasik Kaynak",
                                                goldAccent = !hadith.verifiedLocally,
                                                showIcon = hadith.verifiedLocally
                                            )
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        Text(
                                            text = "\"${hadith.turkishText}\"",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = "Ravi: ${hadith.narrator}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // Âlimlerin Görüşleri
                        if (answer.scholarViews.isNotBlank()) {
                            item {
                                HakikatCard {
                                    Text(
                                        text = "Âlimlerin Görüşleri (Tefsir ve Yorum)",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = answer.scholarViews,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        // Mezheplere Göre Değerlendirme
                        if (answer.madhhabViews.isNotBlank()) {
                            item {
                                HakikatCard {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Outlined.Balance,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "Mezheplere Göre Değerlendirme",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = answer.madhhabViews,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        // Sonuç & Disclaimer
                        item {
                            HakikatCard(containerColor = MaterialTheme.hakikatColors.subtleSurface) {
                                Text(
                                    text = "Sonuç",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = answer.conclusion,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    color = MaterialTheme.hakikatColors.border
                                )
                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(
                                        Icons.Outlined.Info,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Meal, tefsir ve fıkıh açıklamaları birbirinden ayrılmıştır. Önemli dinî değerlendirmeler uzman incelemesine açıktır.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Interaction Actions
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    HakikatSecondaryButton(
                                        text = if (isAnswerSaved) "Kaydedildi" else "Kaydet",
                                        icon = if (isAnswerSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                        onClick = { onToggleSaveAnswer(answer, qaState.questionId) },
                                        modifier = Modifier.weight(1f),
                                        testTag = "qa_save_button"
                                    )
                                    HakikatSecondaryButton(
                                        text = "Paylaş",
                                        icon = Icons.Outlined.Share,
                                        onClick = { onShareAnswer(answer) },
                                        modifier = Modifier.weight(1f),
                                        testTag = "qa_share_button"
                                    )
                                }
                                HakikatSecondaryButton(
                                    text = "Kaynakları görüntüle (${answer.bibliography.size})",
                                    icon = Icons.Outlined.Verified,
                                    onClick = { showSourcesDialog = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "qa_sources_button"
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    TextButton(
                                        onClick = { onMarkHelpful(qaState.questionId) },
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("qa_helpful_button")
                                    ) {
                                        Icon(Icons.Outlined.ThumbUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Cevabı faydalı buldum")
                                    }
                                    TextButton(
                                        onClick = { showReportDialog = true },
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("qa_report_button")
                                    ) {
                                        Icon(
                                            Icons.Outlined.Flag,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            "Hatalı bilgi bildir",
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(16.dp))
                        }
                    }

                    if (showSourcesDialog) {
                        AlertDialog(
                            onDismissRequest = { showSourcesDialog = false },
                            title = { Text("Kaynakça") },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (answer.bibliography.isEmpty()) {
                                        Text("Doğrudan doğrulanmış kaynak listelenmedi.")
                                    } else {
                                        answer.bibliography.forEach { ref ->
                                            Text("• $ref", style = MaterialTheme.typography.bodySmall)
                                        }
                                        if (!answer.hasLocalVerifiedSource) {
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = "Not: Yerel veritabanı dışındaki klasik kaynak referanslarını gerektiğinde birincil eserlerden teyit ediniz.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = { showSourcesDialog = false }) { Text("Kapat") }
                            }
                        )
                    }

                    if (showReportDialog) {
                        AlertDialog(
                            onDismissRequest = { showReportDialog = false },
                            title = { Text("Hatalı bilgi bildir") },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        "Eksik, hatalı veya kaynak dışı olduğunu düşündüğünüz bölümü açıklayın. Bildiriminiz yönetici incelemesine iletilir.",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    OutlinedTextField(
                                        value = reportReason,
                                        onValueChange = { reportReason = it },
                                        placeholder = { Text("Kısa açıklama yazın…") },
                                        minLines = 3,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        onSubmitReport(
                                            answer.question,
                                            answer.shortAnswer.take(400),
                                            reportReason
                                        )
                                        reportReason = ""
                                        showReportDialog = false
                                    }
                                ) {
                                    Text("Gönder", fontWeight = FontWeight.SemiBold)
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showReportDialog = false }) { Text("İptal") }
                            }
                        )
                    }
                }
            }
        }
    }
}
