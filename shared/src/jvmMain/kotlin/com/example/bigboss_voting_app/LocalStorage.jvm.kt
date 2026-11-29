package com.example.bigboss_voting_app

import java.util.prefs.Preferences

class DesktopLocalStorage : LocalStorage {
    private val prefs: Preferences by lazy {
        Preferences.userRoot().node("com/example/bigboss_voting_app")
    }

    override fun getString(key: String, defaultValue: String): String {
        return try {
            prefs.get(key, defaultValue)
        } catch (_: Exception) {
            defaultValue
        }
    }

    override fun setString(key: String, value: String) {
        try {
            prefs.put(key, value)
            prefs.flush()
        } catch (_: Exception) {
            // Best effort flush
        }
    }

    override fun getInt(key: String, defaultValue: Int): Int {
        return try {
            prefs.getInt(key, defaultValue)
        } catch (_: Exception) {
            defaultValue
        }
    }

    override fun setInt(key: String, value: Int) {
        try {
            prefs.putInt(key, value)
            prefs.flush()
        } catch (_: Exception) {
            // Best effort flush
        }
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        return try {
            prefs.getBoolean(key, defaultValue)
        } catch (_: Exception) {
            defaultValue
        }
    }

    override fun setBoolean(key: String, value: Boolean) {
        try {
            prefs.putBoolean(key, value)
            prefs.flush()
        } catch (_: Exception) {
            // Best effort flush
        }
    }

    override fun remove(key: String) {
        try {
            prefs.remove(key)
            prefs.flush()
        } catch (_: Exception) {
            // Best effort
        }
    }

    override fun clear() {
        try {
            prefs.clear()
            prefs.flush()
        } catch (_: Exception) {
            // Best effort
        }
    }
}

private val desktopStorageInstance by lazy { DesktopLocalStorage() }

actual fun getLocalStorage(): LocalStorage = desktopStorageInstance
