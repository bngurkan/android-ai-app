package com.example.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.VerseEntity
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

object DailyVerseNotifier {
    const val CHANNEL_ID = "hakikat_daily_verse_channel"
    const val NOTIFICATION_ID = 1001
    const val EXTRA_DAILY_VERSE_ID = "extra_daily_verse_id"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notif_channel_desc)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showVerseNotification(context: Context, verse: VerseEntity): Boolean {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) return false

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_DAILY_VERSE_ID, verse.id)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val citation = "${verse.surahNameTr} Suresi, ${verse.ayahNumber}. ayet"
        val bigText = "\"${verse.mealDiyanet}\"\n\n$citation"
        val shortText = "\"${verse.mealDiyanet}\" — $citation"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(context.getString(R.string.notif_daily_title))
            .setContentText(shortText)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(bigText)
                    .setSummaryText(verse.translationSource)
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        return true
    }

    fun computeNextRandomDelayMillis(nowMillis: Long = System.currentTimeMillis()): Pair<Long, String> {
        val now = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val target = Calendar.getInstance().apply { timeInMillis = nowMillis }

        // Spec: 08:00 - 22:00 random time window (840 minutes)
        val startMinuteOfDay = 8 * 60
        val endMinuteOfDay = 22 * 60
        val currentMinuteOfDay = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)

        val scheduleToday = currentMinuteOfDay < endMinuteOfDay - 15
        val chosenMinute = if (scheduleToday && currentMinuteOfDay >= startMinuteOfDay) {
            Random.nextInt(currentMinuteOfDay + 10, endMinuteOfDay)
        } else {
            if (!scheduleToday) {
                target.add(Calendar.DAY_OF_YEAR, 1)
            }
            Random.nextInt(startMinuteOfDay, endMinuteOfDay)
        }

        val hour = chosenMinute / 60
        val minute = chosenMinute % 60
        target.set(Calendar.HOUR_OF_DAY, hour)
        target.set(Calendar.MINUTE, minute)
        target.set(Calendar.SECOND, Random.nextInt(0, 60))
        target.set(Calendar.MILLISECOND, 0)

        val delayMs = (target.timeInMillis - nowMillis).coerceAtLeast(60_000L)
        val label = if (target.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)) {
            String.format(Locale("tr", "TR"), "Bugün %02d:%02d", hour, minute)
        } else {
            String.format(Locale("tr", "TR"), "Yarın %02d:%02d", hour, minute)
        }
        return delayMs to label
    }
}
