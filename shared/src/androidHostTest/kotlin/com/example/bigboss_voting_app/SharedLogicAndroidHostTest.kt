package com.example.bigboss_voting_app

import kotlin.test.Test
import kotlin.test.assertTrue

class SharedLogicAndroidHostTest {

    @Test
    fun testAndroidPlatformGreeting() {
        val greeting = Greeting().greet()
        assertTrue(greeting.contains("Android"), "Android greeting should contain 'Android'")
    }
}