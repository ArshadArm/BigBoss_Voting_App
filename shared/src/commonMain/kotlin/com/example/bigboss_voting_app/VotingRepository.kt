package com.example.bigboss_voting_app

class VotingRepository(
    private val storage: LocalStorage = getLocalStorage(),
) {
    companion object {
        private const val KEY_DAILY_VOTES = "bb_daily_votes_remaining"
        private const val KEY_USER_VOTE_PREFIX = "bb_user_vote_"
        private const val KEY_CONTESTANT_VOTE_PREFIX = "bb_contestant_vote_"
        private const val KEY_REACTION_HYPE_PREFIX = "bb_reaction_hype_"
        private const val KEY_REACTION_LOVE_PREFIX = "bb_reaction_love_"
        private const val KEY_REACTION_WINNER_PREFIX = "bb_reaction_winner_"
        private const val KEY_NOTE_IDS = "bb_saved_note_ids"
        private const val KEY_NOTE_PREFIX = "bb_note_"
        private const val KEY_INITIALIZED = "bb_repo_initialized_v3"
        private const val KEY_SECURITY_STRICT_MODE = "bb_security_strict_mode"
        private const val KEY_VERIFIED_SESSION = "bb_verified_session_active"
        private const val KEY_FAN_SCORE = "bb_fan_prediction_score"
        private const val KEY_PRED_ANSWER_PREFIX = "bb_pred_ans_"
        private const val KEY_THEME_MODE = "bb_app_theme_mode"
    }

    init {
        ensureInitialData()
    }

    private fun ensureInitialData() {
        if (!storage.getBoolean(KEY_INITIALIZED, defaultValue = false)) {
            // Save initial contestant baseline votes & reactions
            SampleContestants.getInitialContestants().forEach { c ->
                storage.setInt(KEY_CONTESTANT_VOTE_PREFIX + c.id, c.votes)
                storage.setInt(KEY_REACTION_HYPE_PREFIX + c.id, c.hypeCount)
                storage.setInt(KEY_REACTION_LOVE_PREFIX + c.id, c.loveCount)
                storage.setInt(KEY_REACTION_WINNER_PREFIX + c.id, c.winnerCount)
            }
            // Save initial 10 daily votes
            storage.setInt(KEY_DAILY_VOTES, 10)
            storage.setString(KEY_THEME_MODE, "GOLD")

            // Save default starter notes
            val defaultNotes = listOf(
                NoteTask(
                    id = "task_bb_1",
                    title = "Weekend Ka Vaar Eviction Voting",
                    description = "Cast all 10 votes before Saturday 9 PM IST when voting lines close!",
                    category = "Eviction Alert",
                    isCompleted = false,
                    timerDelaySeconds = 30,
                    isAlarmScheduled = true,
                ),
                NoteTask(
                    id = "task_bb_2",
                    title = "Captaincy Task Performance Review",
                    description = "Analyze Dr. Ananya's alliance strategy with Aryan and Kabir.",
                    category = "Show Note",
                    isCompleted = false,
                    timerDelaySeconds = 0,
                    isAlarmScheduled = false,
                ),
                NoteTask(
                    id = "task_bb_3",
                    title = "Nomination Night Special Discussion",
                    description = "Check secret nomination twists announced by Bigg Boss.",
                    category = "Nomination Watch",
                    isCompleted = true,
                    timerDelaySeconds = 0,
                    isAlarmScheduled = false,
                ),
            )
            saveNotes(defaultNotes)

            storage.setBoolean(KEY_INITIALIZED, true)
        }
    }

    // --- Contestants, Votes & Reactions ---

    fun loadContestants(): List<Contestant> {
        val initialList = SampleContestants.getInitialContestants()
        return initialList.map { contestant ->
            val persistedVotes = storage.getInt(KEY_CONTESTANT_VOTE_PREFIX + contestant.id, contestant.votes)
            val persistedHype = storage.getInt(KEY_REACTION_HYPE_PREFIX + contestant.id, contestant.hypeCount)
            val persistedLove = storage.getInt(KEY_REACTION_LOVE_PREFIX + contestant.id, contestant.loveCount)
            val persistedWinner = storage.getInt(KEY_REACTION_WINNER_PREFIX + contestant.id, contestant.winnerCount)
            contestant.copy(
                votes = persistedVotes,
                hypeCount = persistedHype,
                loveCount = persistedLove,
                winnerCount = persistedWinner,
            )
        }
    }

    fun saveContestantVote(contestantId: String, newVotes: Int) {
        storage.setInt(KEY_CONTESTANT_VOTE_PREFIX + contestantId, newVotes)
    }

    fun incrementContestantReaction(contestantId: String, reactionType: String): Int {
        val key = when (reactionType.lowercase()) {
            "hype" -> KEY_REACTION_HYPE_PREFIX + contestantId
            "love" -> KEY_REACTION_LOVE_PREFIX + contestantId
            "winner" -> KEY_REACTION_WINNER_PREFIX + contestantId
            else -> KEY_REACTION_HYPE_PREFIX + contestantId
        }
        val current = storage.getInt(key, 0)
        val updated = current + 1
        storage.setInt(key, updated)
        return updated
    }

    fun loadUserVoteHistory(): Map<String, Int> {
        val result = mutableMapOf<String, Int>()
        SampleContestants.getInitialContestants().forEach { contestant ->
            val count = storage.getInt(KEY_USER_VOTE_PREFIX + contestant.id, 0)
            if (count > 0) {
                result[contestant.id] = count
            }
        }
        return result
    }

    fun incrementUserVote(contestantId: String): Int {
        val current = storage.getInt(KEY_USER_VOTE_PREFIX + contestantId, 0)
        val updated = current + 1
        storage.setInt(KEY_USER_VOTE_PREFIX + contestantId, updated)
        return updated
    }

    fun loadDailyVotesRemaining(): Int {
        return storage.getInt(KEY_DAILY_VOTES, 10)
    }

    fun saveDailyVotesRemaining(remaining: Int) {
        storage.setInt(KEY_DAILY_VOTES, remaining.coerceAtLeast(0))
    }

    fun resetDailyVotes() {
        storage.setInt(KEY_DAILY_VOTES, 10)
    }

    // --- Theme Preference ---

    fun loadThemeMode(): String {
        return storage.getString(KEY_THEME_MODE, "GOLD")
    }

    fun saveThemeMode(mode: String) {
        storage.setString(KEY_THEME_MODE, mode)
    }

    // --- Security & Anti-Bot Persistence ---

    fun loadStrictModeEnabled(): Boolean {
        return storage.getBoolean(KEY_SECURITY_STRICT_MODE, true)
    }

    fun saveStrictModeEnabled(enabled: Boolean) {
        storage.setBoolean(KEY_SECURITY_STRICT_MODE, enabled)
    }

    fun loadSessionVerified(): Boolean {
        return storage.getBoolean(KEY_VERIFIED_SESSION, false)
    }

    fun saveSessionVerified(verified: Boolean) {
        storage.setBoolean(KEY_VERIFIED_SESSION, verified)
    }

    // --- Phase 5: Fan Prediction League Persistence ---

    fun loadFanScore(): Int {
        return storage.getInt(KEY_FAN_SCORE, 480)
    }

    fun saveFanScore(score: Int) {
        storage.setInt(KEY_FAN_SCORE, score)
    }

    fun loadPredictionAnswer(predictionId: String): String? {
        val ans = storage.getString(KEY_PRED_ANSWER_PREFIX + predictionId, "")
        return ans.ifBlank { null }
    }

    fun savePredictionAnswer(predictionId: String, answer: String) {
        storage.setString(KEY_PRED_ANSWER_PREFIX + predictionId, answer)
    }

    // --- Notes & Alarms Persistence ---

    fun loadNotes(): List<NoteTask> {
        val idsString = storage.getString(KEY_NOTE_IDS, "")
        if (idsString.isBlank()) return emptyList()

        val ids = idsString.split(",").filter { it.isNotBlank() }
        return ids.mapNotNull { id ->
            val prefix = "$KEY_NOTE_PREFIX$id"
            val title = storage.getString("${prefix}_title", "")
            if (title.isBlank()) null
            else {
                NoteTask(
                    id = id,
                    title = title,
                    description = storage.getString("${prefix}_desc", ""),
                    category = storage.getString("${prefix}_cat", "Show Note"),
                    isCompleted = storage.getBoolean("${prefix}_done", false),
                    timerDelaySeconds = storage.getInt("${prefix}_delay", 0),
                    isAlarmScheduled = storage.getBoolean("${prefix}_alarm", false),
                )
            }
        }
    }

    fun saveNotes(notes: List<NoteTask>) {
        val ids = notes.joinToString(",") { it.id }
        storage.setString(KEY_NOTE_IDS, ids)

        notes.forEach { note ->
            val prefix = "$KEY_NOTE_PREFIX${note.id}"
            storage.setString("${prefix}_title", note.title)
            storage.setString("${prefix}_desc", note.description)
            storage.setString("${prefix}_cat", note.category)
            storage.setBoolean("${prefix}_done", note.isCompleted)
            storage.setInt("${prefix}_delay", note.timerDelaySeconds)
            storage.setBoolean("${prefix}_alarm", note.isAlarmScheduled)
        }
    }

    fun deleteNote(noteId: String) {
        val currentNotes = loadNotes().filterNot { it.id == noteId }
        saveNotes(currentNotes)

        val prefix = "$KEY_NOTE_PREFIX$noteId"
        storage.remove("${prefix}_title")
        storage.remove("${prefix}_desc")
        storage.remove("${prefix}_cat")
        storage.remove("${prefix}_done")
        storage.remove("${prefix}_delay")
        storage.remove("${prefix}_alarm")
    }

    // --- Reset All Data Control ---

    fun resetAllData() {
        storage.clear()
        ensureInitialData()
    }
}
