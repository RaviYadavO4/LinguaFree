package com.dev.linguafree

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.dev.linguafree.core.StreakReminderWorker
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit

@HiltAndroidApp
class LinguaApp : Application() {

    override fun onCreate() {
        super.onCreate()
        scheduleDailyStreakReminder()
    }

    private fun scheduleDailyStreakReminder() {
        val workRequest = PeriodicWorkRequestBuilder<StreakReminderWorker>(
            24, TimeUnit.HOURS
        )
            .setInitialDelay(24, TimeUnit.HOURS)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "daily_streak_reminder",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}
