package com.example.core.calendar

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.CalendarEventEntity
import java.util.Calendar

object CalendarNotificationHelper {
    const val CHANNEL_ID = "raj_calendar_alarms"
    const val EXTRA_TITLE = "extra_cal_title"
    const val EXTRA_BODY = "extra_cal_body"
    const val EXTRA_ID = "extra_cal_id"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Date, Prayer & Event Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Alarms, Sehri/Iftar reminders, birthdays and important dates."
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String
    ): Boolean {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) return false

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_raj)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun scheduleEventAlarm(
        context: Context,
        event: CalendarEventEntity,
        bodyText: String
    ) {
        if (!event.notifyEnabled || event.isCompleted) {
            cancelEventAlarm(context, event.id)
            return
        }
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val cal = Calendar.getInstance(IslamicCalendarEngine.bangladeshTimeZone).apply {
            set(Calendar.YEAR, event.year)
            set(Calendar.MONTH, (event.month - 1).coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, event.day.coerceIn(1, 31))
            set(Calendar.HOUR_OF_DAY, event.hour24.coerceIn(0, 23))
            set(Calendar.MINUTE, event.minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val now = System.currentTimeMillis()
        if (event.isRecurringYearly && cal.timeInMillis <= now) {
            cal.add(Calendar.YEAR, 1)
        }
        if (cal.timeInMillis <= now) return

        val pendingIntent = buildAlarmPendingIntent(context, event.id, event.title, bodyText)
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            pendingIntent
        )
    }

    fun cancelEventAlarm(context: Context, eventId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildAlarmPendingIntent(context, eventId, "", "")
        alarmManager.cancel(pendingIntent)
    }

    private fun buildAlarmPendingIntent(
        context: Context,
        eventId: String,
        title: String,
        body: String
    ): PendingIntent {
        val intent = Intent(context, CalendarAlarmReceiver::class.java).apply {
            action = "com.example.ACTION_CALENDAR_ALARM_$eventId"
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_ID, eventId.hashCode())
        }
        return PendingIntent.getBroadcast(
            context,
            eventId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

class CalendarAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(CalendarNotificationHelper.EXTRA_TITLE)
            ?.takeIf { it.isNotBlank() } ?: "RAJ Calendar Reminder"
        val body = intent.getStringExtra(CalendarNotificationHelper.EXTRA_BODY)
            ?.takeIf { it.isNotBlank() } ?: "Scheduled date & time alert (GMT+6)"
        val notifId = intent.getIntExtra(CalendarNotificationHelper.EXTRA_ID, 4001)
        CalendarNotificationHelper.showNotification(context, notifId, title, body)
    }
}
