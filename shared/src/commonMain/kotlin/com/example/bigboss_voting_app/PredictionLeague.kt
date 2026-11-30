package com.example.bigboss_voting_app

data class FanPrediction(
    val id: String,
    val question: String,
    val options: List<String>,
    val userSelectedOption: String? = null,
    val pointsReward: Int = 50,
    val category: String = "Weekly Task",
    val isResolved: Boolean = false,
    val winningOption: String? = null,
)

data class FanLeaderboardUser(
    val rank: Int,
    val name: String,
    val badge: String,
    val score: Int,
    val avatarEmoji: String,
    val accuracy: String,
    val winStreak: Int = 1,
)

object SamplePredictions {
    fun getInitialPredictions(): List<FanPrediction> = listOf(
        FanPrediction(
            id = "pred_1",
            question = "Who will win the Secret Task announced by Bigg Boss tonight?",
            options = listOf("Aryan Sharma", "Dr. Ananya Roy", "Kabir Khan", "Dev Malhotra"),
            userSelectedOption = "Aryan Sharma",
            pointsReward = 50,
            category = "Secret Task",
        ),
        FanPrediction(
            id = "pred_2",
            question = "Which nominated contestant will receive the HIGHEST public votes this week?",
            options = listOf("Rohan 'RK' Verma", "Priya Mukherjee", "Kabir Khan", "Dev Malhotra"),
            userSelectedOption = "Rohan 'RK' Verma",
            pointsReward = 75,
            category = "Eviction Prediction",
        ),
        FanPrediction(
            id = "pred_3",
            question = "Will Host Salman Khan introduce a wild-card contestant this Weekend Ka Vaar?",
            options = listOf("Yes, Wild Card Entry!", "No Wild Card This Week"),
            userSelectedOption = null,
            pointsReward = 40,
            category = "Weekend Ka Vaar",
        ),
        FanPrediction(
            id = "pred_4",
            question = "Who will be chosen as the Next House Captain during Friday's arena task?",
            options = listOf("Aryan Sharma", "Simran Kaur", "Priya Mukherjee", "Kabir Khan"),
            userSelectedOption = null,
            pointsReward = 60,
            category = "Captaincy Arena",
        ),
    )

    fun getSeasonLeaderboard(): List<FanLeaderboardUser> = listOf(
        FanLeaderboardUser(1, "Aarav Mehta", "👑 Mastermind Guru", 1450, "🦁", "92%", winStreak = 5),
        FanLeaderboardUser(2, "Neha Sharma", "🔥 Trendsetter", 1280, "⭐", "88%", winStreak = 4),
        FanLeaderboardUser(3, "Vikramaditya S.", "🎯 Sharp Eye", 1190, "🦅", "84%", winStreak = 3),
        FanLeaderboardUser(4, "Pooja Varma", "💫 Superfan Elite", 1020, "👑", "79%", winStreak = 2),
        FanLeaderboardUser(5, "Rishi Kapoor", "⚡ Quick Voter", 940, "🐯", "75%", winStreak = 2),
        FanLeaderboardUser(6, "You (Viewer)", "🌟 Rising Analyst", 480, "🗳️", "80%", winStreak = 3),
    )
}
