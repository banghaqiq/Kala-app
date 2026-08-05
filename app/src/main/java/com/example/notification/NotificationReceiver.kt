package com.example.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Vibrator
import android.os.VibratorManager
import android.os.VibrationEffect
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NotificationReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_TRIGGER = "com.example.kala.TRIGGER_NOTIFICATION"
        const val ACTION_DISMISS = "com.example.kala.DISMISS_ALARM"
        const val ACTION_COMPLETE = "com.example.kala.COMPLETE_TASK"

        const val EXTRA_TASK_ID = "task_id"
        const val EXTRA_TITLE = "title"
        const val EXTRA_BODY = "body"
        const val EXTRA_IS_ALARM = "is_alarm"

        private const val STANDARD_CHANNEL_ID = "standard_reminder_channel"
        private const val ALARM_CHANNEL_ID = "alarm_reminder_channel"

        // Dynamic tracking of playing ringtone to allow silencing on Dismiss
        private var activeRingtone: Ringtone? = null
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        val taskId = intent.getIntExtra(EXTRA_TASK_ID, 0)
        
        Log.d("NotificationReceiver", "Received action: $action for task: $taskId")

        when (action) {
            ACTION_TRIGGER -> {
                val title = intent.getStringExtra(EXTRA_TITLE) ?: "Kala Reminder"
                val body = intent.getStringExtra(EXTRA_BODY) ?: "Time to check your schedule!"
                val isAlarm = intent.getBooleanExtra(EXTRA_IS_ALARM, false)
                
                showNotification(context, taskId, title, body, isAlarm)
            }
            ACTION_DISMISS -> {
                dismissAlarm(context, taskId)
            }
            ACTION_COMPLETE -> {
                completeTask(context, taskId)
            }
        }
    }

    private fun showNotification(context: Context, taskId: Int, title: String, body: String, isAlarm: Boolean) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create notification channels
        createNotificationChannels(context, notificationManager)

        // Main action intent to open MainActivity
        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("OPEN_TASK_ID", taskId)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            taskId * 10 + 1,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action intent to dismiss the alarm
        val dismissIntent = Intent(context, NotificationReceiver::class.java).apply {
            this.action = ACTION_DISMISS
            putExtra(EXTRA_TASK_ID, taskId)
        }
        val dismissPendingIntent = PendingIntent.getBroadcast(
            context,
            taskId * 10 + 2,
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action intent to mark task as completed
        val completeIntent = Intent(context, NotificationReceiver::class.java).apply {
            this.action = ACTION_COMPLETE
            putExtra(EXTRA_TASK_ID, taskId)
        }
        val completePendingIntent = PendingIntent.getBroadcast(
            context,
            taskId * 10 + 3,
            completeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = if (isAlarm) ALARM_CHANNEL_ID else STANDARD_CHANNEL_ID

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm) // Using built-in vector icon
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(!isAlarm) // Keep showing alarm notifications until explicitly dismissed
            .setCategory(if (isAlarm) NotificationCompat.CATEGORY_ALARM else NotificationCompat.CATEGORY_REMINDER)

        if (isAlarm) {
            builder.apply {
                setPriority(NotificationCompat.PRIORITY_MAX)
                setFullScreenIntent(contentPendingIntent, true)
                setOngoing(true) // Persistent until dismissed
                // Add rich Material 3 actions for alarms
                addAction(android.R.drawable.ic_menu_close_clear_cancel, "Dismiss", dismissPendingIntent)
                addAction(android.R.drawable.ic_menu_save, "Mark Done", completePendingIntent)
                
                // Set lock screen visibility to public
                setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            }

            // Vibrate pattern for Urgency / Alarms
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vibratorManager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 500, 200, 500, 200), 0))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(longArrayOf(0, 500, 200, 500, 200), 0)
            }

            // Play standard loud Alarm Ringtone
            try {
                activeRingtone?.stop()
                val alarmUri: Uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                val ringtone = RingtoneManager.getRingtone(context, alarmUri)
                ringtone?.play()
                activeRingtone = ringtone
            } catch (e: Exception) {
                Log.e("NotificationReceiver", "Error playing alarm sound", e)
            }

        } else {
            builder.apply {
                setPriority(NotificationCompat.PRIORITY_HIGH)
                setDefaults(NotificationCompat.DEFAULT_ALL)
            }
        }

        notificationManager.notify(taskId, builder.build())
    }

    private fun createNotificationChannels(context: Context, notificationManager: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // 1. Standard Reminder Channel
            val standardChannel = NotificationChannel(
                STANDARD_CHANNEL_ID,
                "Kala Standard Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Standard Push Notifications for Kala Schedules"
                enableLights(true)
                lightColor = android.graphics.Color.BLUE
                enableVibration(true)
            }

            // 2. Alarm Reminder Channel (Loud / Persistent / Max priority)
            val alarmChannel = NotificationChannel(
                ALARM_CHANNEL_ID,
                "Kala Urgent Alarms",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Loud Full-Screen Alarm Notifications for Urgent Tasks"
                enableLights(true)
                lightColor = android.graphics.Color.RED
                enableVibration(true)
                
                // Configure high-importance sound bypass
                val audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                setSound(alarmUri, audioAttributes)
            }

            notificationManager.createNotificationChannel(standardChannel)
            notificationManager.createNotificationChannel(alarmChannel)
        }
    }

    private fun dismissAlarm(context: Context, taskId: Int) {
        try {
            activeRingtone?.stop()
            activeRingtone = null
        } catch (e: Exception) {
            Log.e("NotificationReceiver", "Error stopping alarm ringtone", e)
        }

        // Cancel the notification banner itself
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(taskId)

        // Cancel vibration
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        vibrator.cancel()
    }

    private fun completeTask(context: Context, taskId: Int) {
        dismissAlarm(context, taskId)

        val db = AppDatabase.getDatabase(context.applicationContext)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = db.scheduleDao()
                val schedule = dao.getScheduleById(taskId)
                if (schedule != null) {
                    dao.updateSchedule(schedule.copy(isCompleted = true))
                    Log.d("NotificationReceiver", "Task $taskId successfully marked as completed!")
                }
            } catch (e: Exception) {
                Log.e("NotificationReceiver", "Error marking task as complete in background", e)
            }
        }
    }
}
