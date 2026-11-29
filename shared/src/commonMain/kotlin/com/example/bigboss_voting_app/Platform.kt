package com.example.bigboss_voting_app

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform