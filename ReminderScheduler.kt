package com.elan.app.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    fun schedule(context: Context) {
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(2, TimeUnit.HOURS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "elan_daily_reminder", ExistingPeriodicWorkPolicy.UPDATE, request
        )
    }
    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork("elan_daily_reminder")
    }
}
