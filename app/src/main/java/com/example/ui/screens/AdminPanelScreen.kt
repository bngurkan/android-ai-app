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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.cloud.CloudAuditLog
import com.example.data.cloud.CloudCuratedSource
import com.example.data.cloud.CloudErrorReport
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ErrorStatePanel
import com.example.ui.components.HakikatCard
import com.example.ui.components.HakikatSecondaryButton
import com.example.ui.components.VerifiedTagChip
import com.example.ui.theme.HakikatSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    isAdmin: Boolean,
    reports: List<CloudErrorReport>,
    sources: List<CloudCuratedSource>,
    auditLogs: List<CloudAuditLog>,
    adminError: String?,
    onUpdateReportStatus: (String, String, String) -> Unit,
    onAddSource: (String, String, String, String, String, String, String, Boolean) -> Unit,
    onToggleSourceVerified: (String, Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddSourceDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Yönetici Paneli") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Geri")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            if (isAdmin && selectedTab == 1) {
                FloatingActionButton(
                    onClick = { showAddSourceDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Yeni kaynak ekle")
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (!isAdmin) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                ErrorStatePanel(
                    title = "Yetkisiz Erişim",
                    message = "Bu panel yalnızca doğrulanmış yönetici ve editör hesaplarına açıktır."
                )
            }
            return@Scaffold
        }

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
            ) {
                if (adminError != null) {
                    ErrorStatePanel(
                        message = adminError,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }

                TabRow(selectedTabIndex = selectedTab) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Raporlar (${reports.size})") })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Kaynaklar (${sources.size})") })
                    Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Geçmiş") })
                }

                when (selectedTab) {
                    0 -> {
                        if (reports.isEmpty()) {
                            EmptyStatePanel(
                                title = "Açık rapor yok",
                                description = "Kullanıcılar tarafından bildirilen hatalı bilgi kayıtları burada listelenir."
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(HakikatSpacing.screenHorizontal),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(reports, key = { it.id }) { report ->
                                    HakikatCard(elevation = 0.dp) {
                                        VerifiedTagChip(
                                            text = report.status,
                                            goldAccent = report.status == "OPEN"
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(report.questionText, style = MaterialTheme.typography.titleSmall)
                                        Text("Sebep: ${report.reason}", style = MaterialTheme.typography.bodyMedium)
                                        Text("Cevap özeti: ${report.answerSnippet}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Spacer(Modifier.height(10.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            HakikatSecondaryButton(
                                                text = "İncelendi",
                                                onClick = { onUpdateReportStatus(report.id, "REVIEWED", "Editör incelemesine alındı.") },
                                                modifier = Modifier.weight(1f)
                                            )
                                            HakikatSecondaryButton(
                                                text = "Çözüldü",
                                                onClick = { onUpdateReportStatus(report.id, "RESOLVED", "Düzeltme tamamlandı.") },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        if (sources.isEmpty()) {
                            EmptyStatePanel(
                                title = "Bulut kaynak eklenmedi",
                                description = "Doğrulanmış ek ayet, hadis, tefsir veya fıkıh kayıtları eklemek için + butonuna dokunun."
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(HakikatSpacing.screenHorizontal),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(sources, key = { it.id }) { src ->
                                    HakikatCard(elevation = 0.dp) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            VerifiedTagChip(text = "${src.sourceType} • ${src.reference}")
                                            Switch(
                                                checked = src.verified,
                                                onCheckedChange = { onToggleSourceVerified(src.id, it) }
                                            )
                                        }
                                        Text(src.title, style = MaterialTheme.typography.titleSmall)
                                        Text(src.turkishText, style = MaterialTheme.typography.bodySmall)
                                        Text("${src.sourceBook} • ${src.licenseInfo}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        if (auditLogs.isEmpty()) {
                            EmptyStatePanel(
                                title = "Değişiklik kaydı yok",
                                description = "Yönetici işlemleri güvenlik amacıyla burada kaydedilir."
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(HakikatSpacing.screenHorizontal),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(auditLogs, key = { it.id }) { log ->
                                    HakikatCard(elevation = 0.dp) {
                                        VerifiedTagChip(text = log.action)
                                        Spacer(Modifier.height(4.dp))
                                        Text(log.summary, style = MaterialTheme.typography.bodyMedium)
                                        Text(log.targetPath, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddSourceDialog) {
        AddSourceDialog(
            onDismiss = { showAddSourceDialog = false },
            onSubmit = { type, title, book, ref, ar, tr, license ->
                onAddSource(type, title, book, ref, ar, tr, license, true)
                showAddSourceDialog = false
            }
        )
    }
}

@Composable
private fun AddSourceDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, String, String, String) -> Unit
) {
    var type by remember { mutableStateOf("HADITH") }
    var title by remember { mutableStateOf("") }
    var book by remember { mutableStateOf("") }
    var reference by remember { mutableStateOf("") }
    var arabic by remember { mutableStateOf("") }
    var turkish by remember { mutableStateOf("") }
    var license by remember { mutableStateOf("Doğrulanmış Editoryal Kayıt") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yeni Doğrulanmış Kaynak") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("QURAN", "HADITH", "TAFSIR", "FIQH").forEach { t ->
                        FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t.take(4)) })
                    }
                }
                OutlinedTextField(title, { title = it }, label = { Text("Başlık") }, singleLine = true, shape = RoundedCornerShape(10.dp))
                OutlinedTextField(book, { book = it }, label = { Text("Kaynak Eser") }, singleLine = true, shape = RoundedCornerShape(10.dp))
                OutlinedTextField(reference, { reference = it }, label = { Text("Referans (Sure/Ayet/No)") }, singleLine = true, shape = RoundedCornerShape(10.dp))
                OutlinedTextField(arabic, { arabic = it }, label = { Text("Arapça (isteğe bağlı)") }, singleLine = true, shape = RoundedCornerShape(10.dp))
                OutlinedTextField(turkish, { turkish = it }, label = { Text("Türkçe Metin") }, minLines = 2, shape = RoundedCornerShape(10.dp))
                OutlinedTextField(license, { license = it }, label = { Text("Baskı / Lisans Bilgisi") }, singleLine = true, shape = RoundedCornerShape(10.dp))
            }
        },
        confirmButton = {
            TextButton(onClick = { onSubmit(type, title, book, reference, arabic, turkish, license) }) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal") }
        }
    )
}
