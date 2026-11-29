package com.example.bigboss_voting_app

class IosBiometricAuthenticator : BiometricAuthenticator {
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

private val iosBiometricInstance by lazy { IosBiometricAuthenticator() }

actual fun getBiometricAuthenticator(): BiometricAuthenticator = iosBiometricInstance
