package com.example.bigboss_voting_app

interface Notifier {
    fun sendNotification(title: String, message: String)
    fun scheduleAlarm(id: String, title: String, message: String, delaySeconds: Int)
    fun cancelAlarm(id: String)
    fun requestPermission()
}

expect fun getNotifier(): Notifier
