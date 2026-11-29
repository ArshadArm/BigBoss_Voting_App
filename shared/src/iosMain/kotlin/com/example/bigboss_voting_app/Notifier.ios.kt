package com.example.bigboss_voting_app

import platform.Foundation.NSDate
import platform.Foundation.timeIntervalSince1970
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter

class IOSNotifier : Notifier {
    override fun sendNotification(title: String, message: String) {
        scheduleAlarm(
            id = NSDate().timeIntervalSince1970.toString(),
            title = title,
            message = message,
            delaySeconds = 1,
        )
    }

    override fun scheduleAlarm(id: String, title: String, message: String, delaySeconds: Int) {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        val content = UNMutableNotificationContent().apply {
            setTitle(title)
            setBody(message)
        }
        val seconds = if (delaySeconds <= 0) 1.0 else delaySeconds.toDouble()
        val trigger = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(
            timeInterval = seconds,
            repeats = false,
        )
        val request = UNNotificationRequest.requestWithIdentifier(
            identifier = id,
            content = content,
            trigger = trigger,
        )
        center.addNotificationRequest(request) { error ->
            if (error != null) {
                println("Error scheduling iOS alarm notification: ${error.localizedDescription}")
            }
        }
    }

    override fun cancelAlarm(id: String) {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        center.removePendingNotificationRequestsWithIdentifiers(listOf(id))
    }

    override fun requestPermission() {
        val center = UNUserNotificationCenter.currentNotificationCenter()
        val options = UNAuthorizationOptionAlert or UNAuthorizationOptionSound
        center.requestAuthorizationWithOptions(options) { _, error ->
            if (error != null) {
                println("iOS Notification authorization error: ${error.localizedDescription}")
            }
        }
    }
}

actual fun getNotifier(): Notifier = IOSNotifier()
