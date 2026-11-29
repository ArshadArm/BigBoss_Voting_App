package com.example.bigboss_voting_app

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

object AndroidNotifierContext {
    var applicationContext: Context? = null
    const val ALARM_ACTION = "com.example.bigboss_voting_app.TASK_ALARM"
    const val EXTRA_TITLE = "extra_alarm_title"
    const val EXTRA_MESSAGE = "extra_alarm_message"
    const val EXTRA_ID = "extra_alarm_id"
}

class AndroidNotifier : Notifier {
    private val channelId = "task_notes_channel"

    override fun sendNotification(title: String, message: String) {
        val context = AndroidNotifierContext.applicationContext ?: return
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Task Notifications",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Notifications for task and notes"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify((System.currentTimeMillis() % 10000).toInt(), notification)
    }

    override fun scheduleAlarm(id: String, title: String, message: String, delaySeconds: Int) {
        val context = AndroidNotifierContext.applicationContext ?: return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val intent = Intent(AndroidNotifierContext.ALARM_ACTION).apply {
            setPackage(context.packageName)
            putExtra(AndroidNotifierContext.EXTRA_ID, id)
            putExtra(AndroidNotifierContext.EXTRA_TITLE, title)
            putExtra(AndroidNotifierContext.EXTRA_MESSAGE, message)
        }

        val requestCode = id.hashCode()
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val triggerAtMillis = System.currentTimeMillis() + (delaySeconds * 1000L)
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
    }

    override fun cancelAlarm(id: String) {
        val context = AndroidNotifierContext.applicationContext ?: return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(AndroidNotifierContext.ALARM_ACTION).apply {
            setPackage(context.packageName)
        }
        val requestCode = id.hashCode()
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    override fun requestPermission() {
        // Android 13+ runtime permissions handled via Activity launcher
    }
}

actual fun getNotifier(): Notifier = AndroidNotifier()
