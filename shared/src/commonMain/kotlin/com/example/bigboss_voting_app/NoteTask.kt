package com.example.bigboss_voting_app

data class NoteTask(
    val id: String,
    val title: String,
    val description: String = "",
    val category: String = "Show Note",
    val isCompleted: Boolean = false,
    val createdAtMillis: Long = 0L,
    val timerDelaySeconds: Int = 0,
    val isAlarmScheduled: Boolean = false,
)
