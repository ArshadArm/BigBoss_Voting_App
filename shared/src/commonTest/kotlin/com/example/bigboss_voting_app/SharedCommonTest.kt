package com.example.bigboss_voting_app

import kotlin.test.Test
import kotlin.test.assertTrue

class SharedCommonTest {

    @Test
    fun testGreetingContainsPlatformName() {
        val greeting = Greeting().greet()
        assertTrue(greeting.startsWith("Hello, "), "Greeting should start with 'Hello, '")
    }
}