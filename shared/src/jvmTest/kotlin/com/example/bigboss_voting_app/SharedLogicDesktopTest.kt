package com.example.bigboss_voting_app

import kotlin.test.Test
import kotlin.test.assertTrue

class SharedLogicDesktopTest {

    @Test
    fun testDesktopPlatformGreeting() {
        val greeting = Greeting().greet()
        assertTrue(greeting.contains("Java"), "Desktop greeting should contain 'Java'")
    }
}