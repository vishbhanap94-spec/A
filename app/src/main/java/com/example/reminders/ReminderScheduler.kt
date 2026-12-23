package com.example.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.local.ReminderSetting
import java.util.Calendar

object ReminderScheduler {

    private fun requestCodeFor(id: String): Int = when (id) {
        "morning" -> 201
        "midday" -> 202
        "gratitude" -> 203
        "evening" -> 204
        else -> 299
    }

    fun scheduleReminder(context: Context, setting: ReminderSetting) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_TITLE, "NiVi · ${setting.title}")
            putExtra(ReminderReceiver.EXTRA_MESSAGE, setting.message)
            putExtra(ReminderReceiver.EXTRA_NOTIFICATION_ID, requestCodeFor(setting.id))
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCodeFor(setting.id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (!setting.enabled) {
            alarmManager.cancel(pendingIntent)
            return
        }

        val triggerAt = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, setting.hour)
            set(Calendar.MINUTE, setting.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }.timeInMillis

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAt,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    fun sendPreviewNotification(context: Context) {
        ReminderReceiver.showReminderNotification(
            context = context,
            notificationId = 9001,
            title = "NiVi · Gentle Pause",
            message = "Think it. Feel it. Live it. Take one slow breath and notice your inner calm."
        )
    }
}
