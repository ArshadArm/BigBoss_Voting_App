package com.example.bigboss_voting_app

class DesktopBiometricAuthenticator : BiometricAuthenticator {
    override fun isBiometricAvailable(): Boolean {
        // Windows Hello / Touch ID / PAM fallback
        return true
    }

    override fun authenticate(
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        onSuccess()
    }
}

private val desktopBiometricInstance by lazy { DesktopBiometricAuthenticator() }

actual fun getBiometricAuthenticator(): BiometricAuthenticator = desktopBiometricInstance
