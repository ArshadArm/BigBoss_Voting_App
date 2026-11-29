package com.example.bigboss_voting_app

import kotlin.js.ExperimentalWasmJsInterop

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun("(key) => (typeof window !== 'undefined' && window.localStorage ? (window.localStorage.getItem(key) || '') : '')")
private external fun jsStorageGet(key: String): String

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun("(key, value) => { if (typeof window !== 'undefined' && window.localStorage) { window.localStorage.setItem(key, value); } }")
private external fun jsStorageSet(key: String, value: String)

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun("(key) => { if (typeof window !== 'undefined' && window.localStorage) { window.localStorage.removeItem(key); } }")
private external fun jsStorageRemove(key: String)

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun("() => { if (typeof window !== 'undefined' && window.localStorage) { window.localStorage.clear(); } }")
private external fun jsStorageClear()

class WasmLocalStorage : LocalStorage {
    override fun getString(key: String, defaultValue: String): String {
        val str = jsStorageGet(key)
        return str.ifEmpty { defaultValue }
    }

    override fun setString(key: String, value: String) {
        jsStorageSet(key, value)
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
        jsStorageRemove(key)
    }

    override fun clear() {
        jsStorageClear()
    }
}

private val wasmStorageInstance by lazy { WasmLocalStorage() }

actual fun getLocalStorage(): LocalStorage = wasmStorageInstance
