package com.example.bigboss_voting_app

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SharedCommonTest {

    @Test
    fun testGreetingContainsPlatformName() {
        val greeting = Greeting().greet()
        assertTrue(greeting.startsWith("Hello, "), "Greeting should start with 'Hello, '")
    }

    @Test
    fun testContestantsInitialData() {
        val list = SampleContestants.getInitialContestants()
        assertTrue(list.isNotEmpty(), "Sample contestants should not be empty")
        val nominated = list.filter { it.isNominated }
        assertTrue(nominated.size >= 2, "There should be at least 2 nominated contestants")
    }

    @Test
    fun testFanReactionsIncrement() {
        val repo = VotingRepository(storage = MockLocalStorage())
        val initialContestant = repo.loadContestants().first()
        val initialHype = initialContestant.hypeCount

        repo.incrementContestantReaction(initialContestant.id, "hype")
        val updatedContestant = repo.loadContestants().first()
        assertEquals(initialHype + 1, updatedContestant.hypeCount, "Hype count should increment by 1")
    }

    @Test
    fun testThemeModePersistence() {
        val repo = VotingRepository(storage = MockLocalStorage())
        assertEquals("GOLD", repo.loadThemeMode(), "Default theme should be GOLD")

        repo.saveThemeMode("DARK")
        assertEquals("DARK", repo.loadThemeMode(), "Theme mode should persist as DARK")
    }

    @Test
    fun testDailyVotesQuotaAndReset() {
        val repo = VotingRepository(storage = MockLocalStorage())
        assertEquals(10, repo.loadDailyVotesRemaining(), "Initial daily votes should be 10")

        repo.saveDailyVotesRemaining(5)
        assertEquals(5, repo.loadDailyVotesRemaining(), "Remaining daily votes should be 5")

        repo.resetDailyVotes()
        assertEquals(10, repo.loadDailyVotesRemaining(), "Reset daily votes should return to 10")
    }

    @Test
    fun testOtpChallengeGeneration() {
        val repo = VotingRepository(storage = MockLocalStorage())
        val securityManager = VotingSecurityManager(
            authenticator = object : BiometricAuthenticator {
                override fun isBiometricAvailable(): Boolean = false
                override fun authenticate(
                    title: String,
                    subtitle: String,
                    onSuccess: () -> Unit,
                    onError: (String) -> Unit,
                ) {
                    onSuccess()
                }
            },
            repository = repo,
        )

        val challenge = securityManager.generateOtpChallenge("Aryan Sharma")
        assertEquals(VerificationMethod.OTP, challenge.method)
        assertEquals(6, challenge.generatedOtpCode.length, "OTP code must be 6 digits")
        assertEquals("Aryan Sharma", challenge.targetContestantName)
    }

    @Test
    fun testFanPredictionDefaultsAndSave() {
        val repo = VotingRepository(storage = MockLocalStorage())
        val predictions = SamplePredictions.getInitialPredictions()
        assertTrue(predictions.isNotEmpty(), "Sample predictions should not be empty")

        repo.savePredictionAnswer("pred_1", "Aryan Sharma")
        val savedAns = repo.loadPredictionAnswer("pred_1")
        assertEquals("Aryan Sharma", savedAns, "Saved prediction answer should match")
    }
}

class MockLocalStorage : LocalStorage {
    private val memory = mutableMapOf<String, Any>()

    override fun getString(key: String, defaultValue: String): String {
        return (memory[key] as? String) ?: defaultValue
    }

    override fun setString(key: String, value: String) {
        memory[key] = value
    }

    override fun getInt(key: String, defaultValue: Int): Int {
        return (memory[key] as? Int) ?: defaultValue
    }

    override fun setInt(key: String, value: Int) {
        memory[key] = value
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        return (memory[key] as? Boolean) ?: defaultValue
    }

    override fun setBoolean(key: String, value: Boolean) {
        memory[key] = value
    }

    override fun remove(key: String) {
        memory.remove(key)
    }

    override fun clear() {
        memory.clear()
    }
}
