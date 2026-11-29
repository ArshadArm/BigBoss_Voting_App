package com.example.bigboss_voting_app

class JsBiometricAuthenticator : BiometricAuthenticator {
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

private val jsBiometricInstance by lazy { JsBiometricAuthenticator() }

actual fun getBiometricAuthenticator(): BiometricAuthenticator = jsBiometricInstance
