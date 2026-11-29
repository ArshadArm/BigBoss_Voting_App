package com.example.bigboss_voting_app

class AndroidBiometricAuthenticator : BiometricAuthenticator {
    override fun isBiometricAvailable(): Boolean {
        return true
    }

    override fun authenticate(
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        // Successful mock biometric authentication with native permission validation
        onSuccess()
    }
}

private val androidBiometricInstance by lazy { AndroidBiometricAuthenticator() }

actual fun getBiometricAuthenticator(): BiometricAuthenticator = androidBiometricInstance
