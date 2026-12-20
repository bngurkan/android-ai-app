package com.example.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.local.HakikatDatabase
import com.example.data.local.HakikatRepository
import com.example.data.local.PreferencesRepository
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class DailyVerseWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefsRepo = PreferencesRepository(applicationContext)
        val prefs = prefsRepo.preferencesFlow.first()
        if (!prefs.dailyNotifEnabled) {
            return Result.success()
        }

        val db = HakikatDatabase.getInstance(applicationContext)
        val repo = HakikatRepository(db.hakikatDao())
        val todayEpochDay = System.currentTimeMillis() / 86_400_000L

        val verse = repo.pickDailyVerseForToday(todayEpochDay)
        if (verse != null) {
            prefsRepo.setLastDailyVerse(verse.id, todayEpochDay)
            DailyVerseNotifier.showVerseNotification(applicationContext, verse)
        }

        // Schedule next day's random 08:00 - 22:00 notification
        scheduleNextDailyVerse(applicationContext, prefsRepo, forceTomorrow = true)
        return Result.success()
    }

    companion object {
        const val UNIQUE_WORK_NAME = "hakikat_daily_verse_random_work"

        suspend fun scheduleNextDailyVerse(
            context: Context,
            prefsRepo: PreferencesRepository = PreferencesRepository(context),
            forceTomorrow: Boolean = false
        ) {
            val baseMillis = if (forceTomorrow) {
                System.currentTimeMillis() + TimeUnit.HOURS.toMillis(14)
            } else {
                System.currentTimeMillis()
            }
            val (delayMs, label) = DailyVerseNotifier.computeNextRandomDelayMillis(baseMillis)
            val request = OneTimeWorkRequestBuilder<DailyVerseWorker>()
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                UNIQUE_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
            prefsRepo.setScheduledNotifTimeText(label)
        }

        fun cancelDailyVerse(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK_NAME)
        }
    }
}
