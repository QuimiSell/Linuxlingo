package com.linuxlingo.app.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.linuxlingo.app.R
import com.linuxlingo.app.data.ProgressRepository
import com.linuxlingo.app.security.AppSecurity
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

class StreakReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val prefs = AppSecurity.createEncryptedPreferences(applicationContext)
        val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val dailyXpDate = prefs.getString("daily_xp_date", "") ?: ""
        val dailyXp = prefs.getInt("daily_xp", 0)
        val streak = prefs.getInt("streak", 0)

        if (streak <= 0) return Result.success()
        if (dailyXpDate == today && dailyXp >= ProgressRepository.DAILY_XP_GOAL) return Result.success()

        showNotification(streak, dailyXp)
        return Result.success()
    }

    private fun showNotification(streak: Int, dailyXp: Int) {
        createChannel()
        val remaining = ProgressRepository.DAILY_XP_GOAL - dailyXp
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle("¡Tu racha está en riesgo! 🔥")
            .setContentText(
                if (dailyXp > 0) {
                    "Te faltan $remaining XP para la meta diaria. Racha actual: $streak días."
                } else {
                    "Practica hoy para mantener tu racha de $streak días."
                }
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(applicationContext).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permission not granted
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Recordatorios de racha",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Avisos para mantener tu racha de práctica"
            }
            val manager = applicationContext.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        private const val CHANNEL_ID = "streak_reminder"
        private const val NOTIFICATION_ID = 1001
        private const val WORK_NAME = "streak_reminder_daily"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<StreakReminderWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(computeInitialDelayMs(), TimeUnit.MILLISECONDS)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        private fun computeInitialDelayMs(): Long {
            val now = java.time.LocalDateTime.now()
            var target = now.withHour(20).withMinute(0).withSecond(0).withNano(0)
            if (now.isAfter(target)) target = target.plusDays(1)
            return java.time.Duration.between(now, target).toMillis()
        }
    }
}
