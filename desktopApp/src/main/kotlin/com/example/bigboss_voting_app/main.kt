package com.example.bigboss_voting_app

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "BigBoss_Voting_App",
    ) {
        App()
    }
}