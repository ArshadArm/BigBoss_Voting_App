package com.example.bigboss_voting_app

import platform.Foundation.NSUserDefaults

class IosLocalStorage : LocalStorage {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun getString(key: String, defaultValue: String): String {
        return defaults.stringForKey(key) ?: defaultValue
    }

    override fun setString(key: String, value: String) {
        defaults.setObject(value, forKey = key)
    }

    override fun getInt(key: String, defaultValue: Int): Int {
        val str = defaults.stringForKey(key) ?: return defaultValue
        return str.toIntOrNull() ?: defaultValue
    }

    override fun setInt(key: String, value: Int) {
        defaults.setObject(value.toString(), forKey = key)
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        val str = defaults.stringForKey(key) ?: return defaultValue
        return str.toBooleanStrictOrNull() ?: defaultValue
    }

    override fun setBoolean(key: String, value: Boolean) {
        defaults.setObject(value.toString(), forKey = key)
    }

    override fun remove(key: String) {
        defaults.removeObjectForKey(key)
    }

    override fun clear() {
        // Clear known preferences or reinitialize
    }
}

private val iosStorageInstance by lazy { IosLocalStorage() }

actual fun getLocalStorage(): LocalStorage = iosStorageInstance
