package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.local.QuestionHistoryEntity
import com.example.data.local.UserPreferences
import com.example.firebase.onGoogleSignInClicked
import com.example.firebase.signOutGoogle
import com.example.notification.DailyVerseNotifier
import com.example.ui.components.HakikatCard
import com.example.ui.components.HakikatPrimaryButton
import com.example.ui.components.HakikatSecondaryButton
import com.example.ui.components.VerifiedTagChip
import com.example.ui.theme.HakikatSpacing
import com.example.ui.theme.hakikatColors
import com.google.firebase.auth.FirebaseUser

@Composable
fun ProfileScreen(
    currentUser: FirebaseUser?,
    isAdmin: Boolean,
    preferences: UserPreferences,
    savedCount: Int,
    questionHistory: List<QuestionHistoryEntity>,
    onSetThemeMode: (String) -> Unit,
    onSetArabicFontSize: (Float) -> Unit,
    onSetTurkishFontSize: (Float) -> Unit,
    onSetMealSource: (String) -> Unit,
    onSetDailyNotifEnabled: (Boolean) -> Unit,
    onSendTestNotification: () -> Unit,
    onOpenQuestion: (QuestionHistoryEntity) -> Unit,
    onDeleteQuestion: (String) -> Unit,
    onClearHistory: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onDeleteAccountData: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isSigningIn by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var hasNotifPermission by remember { mutableStateOf(DailyVerseNotifier.hasNotificationPermission(context)) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        if (granted) {
            onSetDailyNotifEnabled(true)
        } else {
            onShowMessage("Günlük ayet bildirimi için bildirim izni gereklidir.")
        }
    }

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
            contentPadding = PaddingValues(horizontal = HakikatSpacing.screenHorizontal, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Profil ve Ayarlar", style = MaterialTheme.typography.headlineLarge)
            }

            // Account Card (Optional Google Sign-In)
            item {
                HakikatCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.hakikatColors.softGreenTint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentUser?.displayName ?: "Misafir Kullanıcı",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = currentUser?.email ?: "Hesap zorunlu değildir; bulut senkronizasyonu için giriş yapabilirsiniz.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(6.dp))
                            VerifiedTagChip(text = "$savedCount Kayıt • ${questionHistory.size} Soru")
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    if (currentUser == null) {
                        HakikatPrimaryButton(
                            text = "Google ile giriş yap",
                            loading = isSigningIn,
                            testTag = "google_sign_in_button",
                            onClick = {
                                isSigningIn = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onAuthSuccess = {
                                        isSigningIn = false
                                        onShowMessage("Google hesabınızla giriş yapıldı.")
                                    },
                                    onAuthError = { msg ->
                                        isSigningIn = false
                                        onShowMessage(msg)
                                    },
                                    onAuthCancelled = { isSigningIn = false }
                                )
                            }
                        )
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            HakikatSecondaryButton(
                                text = "Çıkış yap",
                                onClick = {
                                    signOutGoogle(credentialManager, scope) {
                                        onShowMessage("Oturum kapatıldı.")
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                            HakikatSecondaryButton(
                                text = "Verilerimi sil",
                                onClick = { showDeleteConfirm = true },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Admin Panel Entry (Only visible to verified admin)
            if (isAdmin) {
                item {
                    HakikatCard(
                        containerColor = MaterialTheme.hakikatColors.goldSoft,
                        borderColor = MaterialTheme.hakikatColors.gold.copy(alpha = 0.5f),
                        onClick = onOpenAdminPanel
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Yönetici Paneli", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onTertiaryContainer)
                                Text("Hata raporları, kaynak ekleme ve doğrulama", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onTertiaryContainer)
                            }
                        }
                    }
                }
            }

            // Günün Ayeti Bildirimleri
            item {
                HakikatCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text("Günün Ayeti Bildirimi", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Her gün 08.00–22.00 arasında farklı ve rastgele bir saatte doğrulanmış bir ayet meali doğrudan bildirim ekranında gönderilir.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Günlük bildirimler", style = MaterialTheme.typography.bodyLarge)
                            if (preferences.dailyNotifEnabled && preferences.scheduledNotifTimeText.isNotBlank()) {
                                Text(
                                    text = "Planlanan: ${preferences.scheduledNotifTimeText}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Switch(
                            checked = preferences.dailyNotifEnabled,
                            onCheckedChange = { enable ->
                                if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onSetDailyNotifEnabled(enable)
                                }
                            },
                            modifier = Modifier.testTag("daily_notif_switch")
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        HakikatSecondaryButton(
                            text = "Bildirim izni ver",
                            onClick = { notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        HakikatSecondaryButton(
                            text = "Örnek bildirim gönder",
                            onClick = onSendTestNotification,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "test_notif_button"
                        )
                    }
                }
            }

            // Tema ve Görünüm
            item {
                HakikatCard {
                    Text("Tema ve Okuma Ayarları", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = preferences.darkThemeMode == "LIGHT",
                            onClick = { onSetThemeMode("LIGHT") },
                            label = { Text("Açık Tema") }
                        )
                        FilterChip(
                            selected = preferences.darkThemeMode == "DARK",
                            onClick = { onSetThemeMode("DARK") },
                            label = { Text("Koyu Tema") }
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Arapça yazı boyutu: ${preferences.arabicFontSizeSp.toInt()} sp", style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = preferences.arabicFontSizeSp,
                        onValueChange = onSetArabicFontSize,
                        valueRange = 18f..34f
                    )
                    Text("Türkçe metin boyutu: ${preferences.turkishFontSizeSp.toInt()} sp", style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = preferences.turkishFontSizeSp,
                        onValueChange = onSetTurkishFontSize,
                        valueRange = 13f..20f
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("Varsayılan Meal", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = preferences.mealSource == "DIYANET",
                            onClick = { onSetMealSource("DIYANET") },
                            label = { Text("Diyanet Meali") }
                        )
                        FilterChip(
                            selected = preferences.mealSource == "ALTERNATIVE",
                            onClick = { onSetMealSource("ALTERNATIVE") },
                            label = { Text("Elmalılı") }
                        )
                    }
                }
            }

            // Soru Geçmişi, Gizlilik, Hakkında
            item {
                HakikatCard(contentPadding = PaddingValues(vertical = 6.dp, horizontal = 8.dp)) {
                    ProfileRowItem(Icons.Outlined.History, "Soru geçmişi (${questionHistory.size})") { showHistoryDialog = true }
                    ProfileRowItem(Icons.Outlined.PrivacyTip, "Gizlilik ve veri güvenliği") { showPrivacyDialog = true }
                    ProfileRowItem(Icons.Outlined.Info, "HAKİKAT hakkında") { showAboutDialog = true }
                }
            }
        }
    }

    if (showHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            title = { Text("Soru Geçmişi") },
            text = {
                if (questionHistory.isEmpty()) {
                    Text("Henüz sorulmuş soru bulunmuyor.")
                } else {
                    LazyColumn(modifier = Modifier.height(260.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(questionHistory, key = { it.id }) { q ->
                            Surface(
                                color = MaterialTheme.colorScheme.background,
                                shape = RoundedCornerShape(10.dp),
                                onClick = {
                                    showHistoryDialog = false
                                    onOpenQuestion(q)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = q.questionText,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { onDeleteQuestion(q.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Sil", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (questionHistory.isNotEmpty()) {
                    TextButton(onClick = {
                        onClearHistory()
                        showHistoryDialog = false
                    }) { Text("Tümünü temizle", color = MaterialTheme.colorScheme.error) }
                }
            },
            dismissButton = {
                TextButton(onClick = { showHistoryDialog = false }) { Text("Kapat") }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Gizlilik ve Güvenlik") },
            text = {
                Text(
                    "• Uygulama hesap olmadan kullanılabilir.\n• Google ile giriş yaptığınızda kayıtlarınız yalnızca size özel olarak saklanır.\n• API anahtarları uygulama içine gömülmez.\n• Dilediğiniz zaman bulut verilerinizi ve soru geçmişinizi silebilirsiniz.",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = { TextButton(onClick = { showPrivacyDialog = false }) { Text("Anladım") } }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("HAKİKAT v1.0") },
            text = {
                Text(
                    "Merak ettiğini sor, kaynağını öğren.\n\nKur'an-ı Kerim, hadis, tefsir ve fıkıh kaynaklarını birbirinden ayırarak güvenilir ve tarafsız bilgi sunan dinî araştırma platformu.",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = { TextButton(onClick = { showAboutDialog = false }) { Text("Kapat") } }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Bulut verileri silinsin mi?") },
            text = { Text("Buluttaki profiliniz, kaydedilenleriniz ve soru geçmişiniz kalıcı olarak silinecektir.") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteAccountData()
                    showDeleteConfirm = false
                }) { Text("Sil", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("İptal") } }
        )
    }
}

@Composable
private fun ProfileRowItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = androidx.compose.ui.graphics.Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Text(label, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
