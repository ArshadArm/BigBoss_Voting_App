package com.example.bigboss_voting_app

import kotlin.test.Test
import kotlin.test.assertTrue

class SharedLogicIOSTest {

    @Test
    fun testIOSPlatformGreeting() {
        val greeting = Greeting().greet()
        assertTrue(greeting.startsWith("Hello, "), "iOS greeting should start with 'Hello, '")
    }
}