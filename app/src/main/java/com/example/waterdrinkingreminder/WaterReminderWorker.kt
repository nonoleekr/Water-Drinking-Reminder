package com.example.waterdrinkingreminder

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Worker
import androidx.work.WorkerParameters

class WaterReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    companion object {
        const val CHANNEL_ID = "water_channel"
        const val REMINDER_NOTIFICATION_ID = 1
        const val CONFIRMATION_NOTIFICATION_ID = 2
    }

    override fun doWork(): Result {
        showNotification()
        return Result.success()
    }

    private fun showNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // Notifications aren't permitted; nothing we can post will be shown.
            return
        }

        val intent = Intent(applicationContext, DrinkReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(applicationContext.getString(R.string.notification_reminder_title))
            .setContentText(applicationContext.getString(R.string.notification_reminder_text))
            .setAutoCancel(true)
            .addAction(
                android.R.drawable.ic_input_add,
                applicationContext.getString(R.string.notification_reminder_action),
                pendingIntent
            )
            .build()

        NotificationManagerCompat.from(applicationContext)
            .notify(REMINDER_NOTIFICATION_ID, notification)
    }
}
