package com.example.bigboss_voting_app

class WasmBiometricAuthenticator : BiometricAuthenticator {
    override fun isBiometricAvailable(): Boolean = true

    override fun authenticate(
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        onSuccess()
    }
}

private val wasmBiometricInstance by lazy { WasmBiometricAuthenticator() }

actual fun getBiometricAuthenticator(): BiometricAuthenticator = wasmBiometricInstance
