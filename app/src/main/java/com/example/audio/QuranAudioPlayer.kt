package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.example.data.seed.QuranSurahSeed
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

private const val TAG = "QuranAudioPlayer"

sealed interface AudioPlaybackState {
    data object Idle : AudioPlaybackState
    data class Loading(val verseId: String) : AudioPlaybackState
    data class Playing(val verseId: String) : AudioPlaybackState
    data class Error(val verseId: String, val message: String) : AudioPlaybackState
}

class QuranAudioPlayer {
    private val _state = MutableStateFlow<AudioPlaybackState>(AudioPlaybackState.Idle)
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var requestToken = 0

    private fun everyAyahUrl(surahNumber: Int, ayahNumber: Int): String {
        val code = String.format(Locale.ROOT, "%03d%03d", surahNumber, ayahNumber)
        return "https://everyayah.com/data/Alafasy_128kbps/$code.mp3"
    }

    private fun islamicNetworkFallbackUrl(surahNumber: Int, ayahNumber: Int): String {
        val preceding = QuranSurahSeed.all114Surahs
            .filter { it.number < surahNumber }
            .sumOf { it.verseCount }
        val globalNumber = preceding + ayahNumber
        return "https://cdn.islamic.network/quran/audio/128/ar.alafasy/$globalNumber.mp3"
    }

    fun toggleVerse(surahNumber: Int, ayahNumber: Int) {
        val verseId = "$surahNumber:$ayahNumber"
        val current = _state.value
        if ((current is AudioPlaybackState.Playing && current.verseId == verseId) ||
            (current is AudioPlaybackState.Loading && current.verseId == verseId)
        ) {
            stop()
            return
        }

        val token = ++requestToken
        releasePlayerOnly()
        _state.value = AudioPlaybackState.Loading(verseId)

        val primaryUrl = everyAyahUrl(surahNumber, ayahNumber)
        val fallbackUrl = islamicNetworkFallbackUrl(surahNumber, ayahNumber)
        startStream(verseId = verseId, url = primaryUrl, fallbackUrl = fallbackUrl, token = token)
    }

    private fun startStream(
        verseId: String,
        url: String,
        fallbackUrl: String?,
        token: Int
    ) {
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setOnPreparedListener { player ->
                    if (token != requestToken) {
                        player.release()
                        return@setOnPreparedListener
                    }
                    try {
                        player.start()
                        _state.value = AudioPlaybackState.Playing(verseId)
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to start MediaPlayer for $verseId", e)
                        if (token == requestToken) {
                            releasePlayerOnly()
                            _state.value = AudioPlaybackState.Error(
                                verseId,
                                "Ses oynatılamadı. Lütfen tekrar deneyin."
                            )
                        }
                    }
                }
                setOnCompletionListener { player ->
                    if (token == requestToken) {
                        releasePlayerOnly()
                        _state.value = AudioPlaybackState.Idle
                    } else {
                        player.release()
                    }
                }
                setOnErrorListener { _, what, extra ->
                    Log.w(TAG, "MediaPlayer error for $verseId (url=$url, what=$what, extra=$extra)")
                    if (token != requestToken) return@setOnErrorListener true
                    releasePlayerOnly()
                    if (fallbackUrl != null) {
                        startStream(verseId = verseId, url = fallbackUrl, fallbackUrl = null, token = token)
                    } else {
                        _state.value = AudioPlaybackState.Error(
                            verseId,
                            "Ayet sesi yüklenemedi. İnternet bağlantınızı kontrol edip tekrar deneyin."
                        )
                    }
                    true
                }
                setDataSource(url)
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize MediaPlayer for $verseId (url=$url)", e)
            if (token != requestToken) return
            releasePlayerOnly()
            if (fallbackUrl != null) {
                startStream(verseId = verseId, url = fallbackUrl, fallbackUrl = null, token = token)
            } else {
                _state.value = AudioPlaybackState.Error(
                    verseId,
                    "Ayet sesi başlatılamadı. Lütfen tekrar deneyin."
                )
            }
        }
    }

    fun stop() {
        requestToken++
        releasePlayerOnly()
        _state.value = AudioPlaybackState.Idle
    }

    fun release() {
        stop()
    }

    private fun releasePlayerOnly() {
        val mp = mediaPlayer ?: return
        mediaPlayer = null
        try {
            if (mp.isPlaying) {
                mp.stop()
            }
        } catch (_: Exception) {
            // Player may not be started yet during async prepare
        }
        try {
            mp.reset()
        } catch (_: Exception) {
        }
        try {
            mp.release()
        } catch (_: Exception) {
        }
    }
}
