package com.example.bigboss_voting_app

import kotlin.test.Test
import kotlin.test.assertTrue

class SharedLogicWebTest {

    @Test
    fun testWebPlatformGreeting() {
        val greeting = Greeting().greet()
        assertTrue(greeting.startsWith("Hello, "), "Web greeting should start with 'Hello, '")
    }
}