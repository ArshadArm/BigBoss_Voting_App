package com.example.bigboss_voting_app

import java.awt.Image
import java.awt.SystemTray
import java.awt.Toolkit
import java.awt.TrayIcon
import java.awt.image.BufferedImage
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit

class DesktopNotifier : Notifier {
    private var trayIcon: TrayIcon? = null
    private val scheduler = Executors.newScheduledThreadPool(2)
    private val scheduledTasks = ConcurrentHashMap<String, ScheduledFuture<*>>()

    init {
        if (SystemTray.isSupported()) {
            val tray = SystemTray.getSystemTray()
            val image: Image = BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB)
            trayIcon = TrayIcon(image, "Task Notifier").apply {
                isImageAutoSize = true
            }
            try {
                tray.add(trayIcon)
            } catch (_: Exception) {
                trayIcon = null
            }
        }
    }

    override fun sendNotification(title: String, message: String) {
        if (SystemTray.isSupported()) {
            trayIcon?.displayMessage(title, message, TrayIcon.MessageType.INFO)
                ?: Toolkit.getDefaultToolkit().beep()
        } else {
            println("Notification [$title]: $message")
        }
    }

    override fun scheduleAlarm(id: String, title: String, message: String, delaySeconds: Int) {
        cancelAlarm(id)
        val future = scheduler.schedule(
            {
                sendNotification(title, message)
                scheduledTasks.remove(id)
            },
            delaySeconds.toLong().coerceAtLeast(0L),
            TimeUnit.SECONDS,
        )
        scheduledTasks[id] = future
    }

    override fun cancelAlarm(id: String) {
        scheduledTasks.remove(id)?.cancel(false)
    }

    override fun requestPermission() {
        // Desktop JVM does not require OS permission dialogs
    }
}

actual fun getNotifier(): Notifier = DesktopNotifier()
