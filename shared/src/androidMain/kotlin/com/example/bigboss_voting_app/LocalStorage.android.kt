package com.example.bigboss_voting_app

import android.content.Context
import android.content.SharedPreferences

class AndroidLocalStorage : LocalStorage {
    private val prefsName = "bigboss_voting_prefs"
    private val memoryFallback = mutableMapOf<String, Any>()

    private fun getPrefs(): SharedPreferences? {
        val context = AndroidNotifierContext.applicationContext ?: return null
        return context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
    }

    override fun getString(key: String, defaultValue: String): String {
        return getPrefs()?.getString(key, defaultValue)
            ?: (memoryFallback[key] as? String ?: defaultValue)
    }

    override fun setString(key: String, value: String) {
        memoryFallback[key] = value
        getPrefs()?.edit()?.putString(key, value)?.apply()
    }

    override fun getInt(key: String, defaultValue: Int): Int {
        return getPrefs()?.getInt(key, defaultValue)
            ?: (memoryFallback[key] as? Int ?: defaultValue)
    }

    override fun setInt(key: String, value: Int) {
        memoryFallback[key] = value
        getPrefs()?.edit()?.putInt(key, value)?.apply()
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        return getPrefs()?.getBoolean(key, defaultValue)
            ?: (memoryFallback[key] as? Boolean ?: defaultValue)
    }

    override fun setBoolean(key: String, value: Boolean) {
        memoryFallback[key] = value
        getPrefs()?.edit()?.putBoolean(key, value)?.apply()
    }

    override fun remove(key: String) {
        memoryFallback.remove(key)
        getPrefs()?.edit()?.remove(key)?.apply()
    }

    override fun clear() {
        memoryFallback.clear()
        getPrefs()?.edit()?.clear()?.apply()
    }
}

private val androidStorageInstance by lazy { AndroidLocalStorage() }

actual fun getLocalStorage(): LocalStorage = androidStorageInstance
