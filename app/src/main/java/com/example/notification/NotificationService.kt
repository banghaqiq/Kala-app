package com.example.notification

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log

class NotificationService private constructor(private val context: Context) {

    companion object {
        @Volatile
        private var INSTANCE: NotificationService? = null

        fun getInstance(context: Context): NotificationService {
            return INSTANCE ?: synchronized(this) {
                val instance = NotificationService(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    @SuppressLint("ScheduleExactAlarm")
    fun scheduleTaskNotification(
        taskId: Int,
        title: String,
        body: String,
        scheduledTimeMs: Long,
        isAlarm: Boolean
    ) {
        // Prevent scheduling alarms in the past
        if (scheduledTimeMs <= System.currentTimeMillis()) {
            Log.w("NotificationService", "Scheduled time is in the past ($scheduledTimeMs). Skipping alarm setup.")
            return
        }

        val intent = Intent(context, NotificationReceiver::class.java).apply {
            action = NotificationReceiver.ACTION_TRIGGER
            putExtra(NotificationReceiver.EXTRA_TASK_ID, taskId)
            putExtra(NotificationReceiver.EXTRA_TITLE, title)
            putExtra(NotificationReceiver.EXTRA_BODY, body)
            putExtra(NotificationReceiver.EXTRA_IS_ALARM, isAlarm)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                // Mimics exactAllowWhileIdle to guarantee firing during Doze/sleep modes
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    scheduledTimeMs,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    scheduledTimeMs,
                    pendingIntent
                )
            }
            Log.d("NotificationService", "Successfully scheduled alarm for task: $taskId at $scheduledTimeMs (isAlarm=$isAlarm)")
        } catch (e: SecurityException) {
            Log.e("NotificationService", "SecurityException scheduling exact alarm. Falling back to non-exact.", e)
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                scheduledTimeMs,
                pendingIntent
            )
        }
    }

    fun cancelNotification(taskId: Int) {
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            action = NotificationReceiver.ACTION_TRIGGER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
            Log.d("NotificationService", "Cancelled scheduled alarm for task: $taskId")
        }
    }

    fun updateNotification(
        taskId: Int,
        title: String,
        body: String,
        scheduledTimeMs: Long,
        isAlarm: Boolean
    ) {
        cancelNotification(taskId)
        scheduleTaskNotification(taskId, title, body, scheduledTimeMs, isAlarm)
    }
}
