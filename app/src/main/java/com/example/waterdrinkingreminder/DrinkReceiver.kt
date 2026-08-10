package com.example.waterdrinkingreminder

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class DrinkReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        WaterTracker.addDrink(context)

        val (intake, goal) = WaterTracker.getProgress(context)

        val notificationManager = NotificationManagerCompat.from(context)
        // Dismiss the reminder that was just acted on so it doesn't linger in the shade.
        notificationManager.cancel(WaterReminderWorker.REMINDER_NOTIFICATION_ID)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notification = NotificationCompat.Builder(context, WaterReminderWorker.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(context.getString(R.string.notification_confirmation_title))
            .setContentText(context.getString(R.string.notification_confirmation_text, intake, goal))
            .setAutoCancel(true)
            .build()

        notificationManager.notify(WaterReminderWorker.CONFIRMATION_NOTIFICATION_ID, notification)
    }
}
