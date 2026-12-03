package com.elan.app.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.elan.app.R
import com.elan.app.data.ElanStore

class ReminderWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val store = ElanStore(applicationContext)
        if (!store.reminderEnabled()) return Result.success()
        val done = store.completed().size
        val total = store.habits.size
        val title: String
        val message: String
        val inactiveDays = store.daysSinceLastActivity()
        if (inactiveDays >= 3) {
            title = "Élan — reprends à ton rythme"
            message = "Cela fait $inactiveDays jours sans routine cochée. Recommence par une seule petite habitude aujourd'hui."
        } else if (done == 0) {
            title = "Élan — on reprend ?"
            message = "Quelques minutes suffisent pour relancer ta routine. Pas besoin d'être parfait."
        } else if (done < total) {
            title = "Ta progression continue"
            message = "Tu as accompli $done/$total habitudes aujourd'hui. Termine à ton rythme."
        } else {
            title = "Belle journée !"
            message = "Tu as terminé ta routine. Pense aussi à récupérer."
        }
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel("elan_daily", "Rappels Élan", NotificationManager.IMPORTANCE_DEFAULT))
        }
        val notification = NotificationCompat.Builder(applicationContext, "elan_daily")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .build()
        manager.notify(1001, notification)
        return Result.success()
    }
}
