package com.example.waterdrinkingreminder

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat

class DrinkReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        WaterTracker.addDrink(context)

        val (intake, goal) = WaterTracker.getProgress(context)

        val notification = NotificationCompat.Builder(context, "water_channel")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Good job 💧")
            .setContentText("Progress: $intake / $goal ml")
            .build()

        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(1001, notification)
    }
}
