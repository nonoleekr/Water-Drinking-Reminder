package com.example.waterdrinkingreminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        createNotificationChannel()
        updateProgress()

        findViewById<Button>(R.id.btn30).setOnClickListener {
            startWaterReminder(30)
        }

        findViewById<Button>(R.id.btn60).setOnClickListener {
            startWaterReminder(60)
        }

        findViewById<Button>(R.id.btn90).setOnClickListener {
            startWaterReminder(90)
        }

        findViewById<Button>(R.id.stopBtn).setOnClickListener {
            stopWaterReminder()
        }
    }

    private fun startWaterReminder(intervalMinutes: Long) {
        val workRequest =
            PeriodicWorkRequestBuilder<WaterReminderWorker>(
                intervalMinutes, TimeUnit.MINUTES
            ).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "water_reminder",
            ExistingPeriodicWorkPolicy.REPLACE,
            workRequest
        )
    }

    private fun stopWaterReminder() {
        WorkManager.getInstance(this)
            .cancelUniqueWork("water_reminder")
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "water_channel",
                "Water Reminder",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun updateProgress() {
        val (intake, goal) = WaterTracker.getProgress(this)
        findViewById<TextView>(R.id.progressText).text =
            "$intake / $goal ml"
    }

    override fun onResume() {
        super.onResume()
        updateProgress()
    }
}
