package com.example.waterdrinkingreminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var progressText: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var reminderStatusText: TextView

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) {
                Toast.makeText(this, R.string.toast_permission_denied, Toast.LENGTH_LONG).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        progressText = findViewById(R.id.progressText)
        progressBar = findViewById(R.id.progressBar)
        reminderStatusText = findViewById(R.id.reminderStatusText)

        createNotificationChannel()
        requestNotificationPermissionIfNeeded()
        updateProgress()
        updateReminderStatus()

        findViewById<Button>(R.id.btnAddGlass).setOnClickListener {
            WaterTracker.addDrink(this)
            updateProgress()
        }

        findViewById<Button>(R.id.btnAddCustom).setOnClickListener {
            showAddCustomAmountDialog()
        }

        findViewById<Button>(R.id.btnUndoDrink).setOnClickListener {
            val undone = WaterTracker.undoLastDrink(this)
            updateProgress()
            val messageRes = if (undone) R.string.toast_undo_success else R.string.toast_undo_nothing
            Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnSetGoal).setOnClickListener {
            showSetGoalDialog()
        }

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

    override fun onResume() {
        super.onResume()
        updateProgress()
        updateReminderStatus()
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

        val granted = ContextCompat.checkSelfPermission(
            this, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

        if (!granted) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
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
        WaterTracker.setIntervalMinutes(this, intervalMinutes)
        updateReminderStatus()
        requestNotificationPermissionIfNeeded()
    }

    private fun stopWaterReminder() {
        WorkManager.getInstance(this)
            .cancelUniqueWork("water_reminder")
        WaterTracker.clearInterval(this)
        updateReminderStatus()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                WaterReminderWorker.CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun updateProgress() {
        val (intake, goal) = WaterTracker.getProgress(this)
        progressText.text = getString(R.string.progress_format, intake, goal)
        progressBar.max = goal
        progressBar.progress = intake.coerceIn(0, goal)
    }

    private fun updateReminderStatus() {
        val interval = WaterTracker.getIntervalMinutes(this)
        reminderStatusText.text = if (interval != null) {
            getString(R.string.reminder_status_active, interval)
        } else {
            getString(R.string.reminder_status_off)
        }
    }

    private fun showSetGoalDialog() {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(WaterTracker.getGoal(this@MainActivity).toString())
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_set_goal_title)
            .setView(input)
            .setPositiveButton(R.string.dialog_set_goal_positive) { _, _ ->
                val value = input.text.toString().toIntOrNull()
                if (value == null || value < WaterTracker.MIN_GOAL || value > WaterTracker.MAX_GOAL) {
                    Toast.makeText(
                        this,
                        getString(R.string.dialog_set_goal_error, WaterTracker.MIN_GOAL, WaterTracker.MAX_GOAL),
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    WaterTracker.setGoal(this, value)
                    updateProgress()
                    Toast.makeText(this, R.string.toast_goal_updated, Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.dialog_set_goal_negative, null)
            .show()
    }

    private fun showAddCustomAmountDialog() {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_add_custom_title)
            .setView(input)
            .setPositiveButton(R.string.dialog_add_custom_positive) { _, _ ->
                val value = input.text.toString().toIntOrNull()
                if (value == null || value < WaterTracker.MIN_CUSTOM_AMOUNT || value > WaterTracker.MAX_CUSTOM_AMOUNT) {
                    Toast.makeText(
                        this,
                        getString(
                            R.string.dialog_add_custom_error,
                            WaterTracker.MIN_CUSTOM_AMOUNT,
                            WaterTracker.MAX_CUSTOM_AMOUNT
                        ),
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    WaterTracker.addDrink(this, value)
                    updateProgress()
                }
            }
            .setNegativeButton(R.string.dialog_set_goal_negative, null)
            .show()
    }
}
