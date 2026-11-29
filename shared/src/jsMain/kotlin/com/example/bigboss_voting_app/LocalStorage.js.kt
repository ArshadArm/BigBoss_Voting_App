package com.example.bigboss_voting_app

class JsLocalStorage : LocalStorage {
    override fun getString(key: String, defaultValue: String): String {
        val result = js("typeof window !== 'undefined' && window.localStorage ? window.localStorage.getItem(key) : null") as? String
        return result ?: defaultValue
    }

    override fun setString(key: String, value: String) {
        js("if (typeof window !== 'undefined' && window.localStorage) { window.localStorage.setItem(key, value); }")
    }

    override fun getInt(key: String, defaultValue: Int): Int {
        val str = getString(key, "")
        return str.toIntOrNull() ?: defaultValue
    }

    override fun setInt(key: String, value: Int) {
        setString(key, value.toString())
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        val str = getString(key, "")
        return str.toBooleanStrictOrNull() ?: defaultValue
    }

    override fun setBoolean(key: String, value: Boolean) {
        setString(key, value.toString())
    }

    override fun remove(key: String) {
        js("if (typeof window !== 'undefined' && window.localStorage) { window.localStorage.removeItem(key); }")
    }

    override fun clear() {
        js("if (typeof window !== 'undefined' && window.localStorage) { window.localStorage.clear(); }")
    }
}

private val jsStorageInstance by lazy { JsLocalStorage() }

actual fun getLocalStorage(): LocalStorage = jsStorageInstance
