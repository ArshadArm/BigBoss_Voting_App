package com.example.bigboss_voting_app

import kotlin.js.ExperimentalWasmJsInterop

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun("(title, message) => { if (typeof Notification !== 'undefined') { if (Notification.permission === 'granted') { new Notification(title, { body: message }); } else { Notification.requestPermission(); } } }")
private external fun jsSendNotification(title: String, message: String)

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun("(id, title, message, delaySeconds) => { if (typeof window !== 'undefined') { if (!window._taskTimerMap) { window._taskTimerMap = {}; } if (window._taskTimerMap[id]) { clearTimeout(window._taskTimerMap[id]); } var ms = Math.max(0, delaySeconds * 1000); window._taskTimerMap[id] = setTimeout(function() { if (typeof Notification !== 'undefined' && Notification.permission === 'granted') { new Notification(title, { body: message }); } delete window._taskTimerMap[id]; }, ms); } }")
private external fun jsScheduleAlarm(id: String, title: String, message: String, delaySeconds: Int)

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun("(id) => { if (typeof window !== 'undefined' && window._taskTimerMap && window._taskTimerMap[id]) { clearTimeout(window._taskTimerMap[id]); delete window._taskTimerMap[id]; } }")
private external fun jsCancelAlarm(id: String)

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun("() => { if (typeof Notification !== 'undefined' && Notification.permission !== 'granted') { Notification.requestPermission(); } }")
private external fun jsRequestPermission()

class WasmNotifier : Notifier {
    override fun sendNotification(title: String, message: String) {
        jsSendNotification(title, message)
    }

    override fun scheduleAlarm(id: String, title: String, message: String, delaySeconds: Int) {
        jsScheduleAlarm(id, title, message, delaySeconds)
    }

    override fun cancelAlarm(id: String) {
        jsCancelAlarm(id)
    }

    override fun requestPermission() {
        jsRequestPermission()
    }
}

actual fun getNotifier(): Notifier = WasmNotifier()
