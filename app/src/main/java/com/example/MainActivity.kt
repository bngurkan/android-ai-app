package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.firebase.configureAppCheck
import com.example.notification.DailyVerseNotifier
import com.example.ui.HakikatApp

class MainActivity : ComponentActivity() {
    private var deepLinkVerseId by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // MUST run first with launch intent before Compose UI, ViewModels, or Firebase operations
        configureAppCheck(this, intent)

        DailyVerseNotifier.ensureChannel(this)
        deepLinkVerseId = intent?.getStringExtra(DailyVerseNotifier.EXTRA_DAILY_VERSE_ID)

        enableEdgeToEdge()
        setContent {
            HakikatApp(
                deepLinkVerseId = deepLinkVerseId,
                onDeepLinkConsumed = { deepLinkVerseId = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val verseId = intent.getStringExtra(DailyVerseNotifier.EXTRA_DAILY_VERSE_ID)
        if (!verseId.isNullOrBlank()) {
            deepLinkVerseId = verseId
        }
    }
}
