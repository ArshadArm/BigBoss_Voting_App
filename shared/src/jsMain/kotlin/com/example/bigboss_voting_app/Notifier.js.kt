package com.example.bigboss_voting_app

class JsNotifier : Notifier {
    override fun sendNotification(title: String, message: String) {
        val hasPermission = js("typeof Notification !== 'undefined' && Notification.permission === 'granted'") as Boolean
        if (hasPermission) {
            js("new Notification(title, { body: message })")
        } else {
            requestPermission()
        }
    }

    override fun scheduleAlarm(id: String, title: String, message: String, delaySeconds: Int) {
        js(
            """
            if (typeof window !== 'undefined') {
                if (!window._taskTimerMap) { window._taskTimerMap = {}; }
                if (window._taskTimerMap[id]) { clearTimeout(window._taskTimerMap[id]); }
                var ms = Math.max(0, delaySeconds * 1000);
                window._taskTimerMap[id] = setTimeout(function() {
                    if (typeof Notification !== 'undefined' && Notification.permission === 'granted') {
                        new Notification(title, { body: message });
                    }
                    delete window._taskTimerMap[id];
                }, ms);
            }
            """,
        )
    }

    override fun cancelAlarm(id: String) {
        js(
            """
            if (typeof window !== 'undefined' && window._taskTimerMap && window._taskTimerMap[id]) {
                clearTimeout(window._taskTimerMap[id]);
                delete window._taskTimerMap[id];
            }
            """,
        )
    }

    override fun requestPermission() {
        js("if (typeof Notification !== 'undefined' && Notification.permission !== 'granted') { Notification.requestPermission(); }")
    }
}

actual fun getNotifier(): Notifier = JsNotifier()
