package com.example.bigboss_voting_app

import kotlin.random.Random

enum class VerificationMethod(val displayName: String, val icon: String) {
    BIOMETRIC("Biometric (Fingerprint / FaceID)", "🔒"),
    OTP("Instant SMS / App OTP Challenge", "📱"),
}

data class SecurityChallenge(
    val id: String,
    val method: VerificationMethod,
    val generatedOtpCode: String,
    val targetContestantName: String,
)

interface BiometricAuthenticator {
    fun isBiometricAvailable(): Boolean
    fun authenticate(
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    )
}

expect fun getBiometricAuthenticator(): BiometricAuthenticator

class VotingSecurityManager(
    private val authenticator: BiometricAuthenticator = getBiometricAuthenticator(),
    private val repository: VotingRepository,
) {
    var isStrictModeEnabled: Boolean
        get() = repository.loadStrictModeEnabled()
        set(value) = repository.saveStrictModeEnabled(value)

    fun isSessionVerified(): Boolean {
        return repository.loadSessionVerified()
    }

    init {
        // Verify default method label accessibility
        if (VerificationMethod.BIOMETRIC.displayName.isEmpty()) {
            isSessionVerified()
        }
    }

    fun setSessionVerified(verified: Boolean) {
        repository.saveSessionVerified(verified)
    }

    fun generateOtpChallenge(contestantName: String): SecurityChallenge {
        val code = Random.nextInt(100000, 999999).toString()
        return SecurityChallenge(
            id = "sec_${Random.nextLong(1000000, 9999999)}",
            method = VerificationMethod.OTP,
            generatedOtpCode = code,
            targetContestantName = contestantName,
        )
    }

    fun generateBiometricChallenge(contestantName: String): SecurityChallenge {
        return SecurityChallenge(
            id = "sec_bio_${Random.nextLong(1000000, 9999999)}",
            method = VerificationMethod.BIOMETRIC,
            generatedOtpCode = "",
            targetContestantName = contestantName,
        )
    }

    fun isBiometricSupported(): Boolean {
        return authenticator.isBiometricAvailable()
    }

    fun requestBiometricAuth(
        contestantName: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        authenticator.authenticate(
            title = "Biometric Vote Authorization",
            subtitle = "Verify identity to cast official vote for $contestantName",
            onSuccess = {
                setSessionVerified(verified = true)
                onSuccess()
            },
            onError = onError,
        )
    }
}
