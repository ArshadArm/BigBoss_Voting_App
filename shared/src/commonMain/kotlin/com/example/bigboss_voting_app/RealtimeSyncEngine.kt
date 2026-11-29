package com.example.bigboss_voting_app

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class SyncConnectionStatus(val label: String, val icon: String) {
    DISCONNECTED("Disconnected", "⚪"),
    CONNECTING("Connecting...", "🟡"),
    CONNECTED("Live WebSocket", "🟢"),
    SYNCING("Syncing...", "🔄"),
}

data class SyncAuditLog(
    val id: String,
    val message: String,
    val timestampFormatted: String,
    val isIncoming: Boolean,
)

class RealtimeSyncEngine(
    private val scope: CoroutineScope,
    private val repository: VotingRepository,
    private val onContestantsUpdated: (List<Contestant>) -> Unit,
) {
    private val _status = MutableStateFlow(SyncConnectionStatus.CONNECTED)
    val status: StateFlow<SyncConnectionStatus> = _status.asStateFlow()

    private val _auditLogs = MutableStateFlow<List<SyncAuditLog>>(emptyList())
    val auditLogs: StateFlow<List<SyncAuditLog>> = _auditLogs.asStateFlow()

    private var simulationJob: Job? = null
    private var simulatedTickCounter = 0

    init {
        startSyncSimulation()
    }

    fun startSyncSimulation() {
        simulationJob?.cancel()
        simulationJob = scope.launch {
            _status.value = SyncConnectionStatus.CONNECTED
            addAuditLog("WebSocket channel established with server cluster (wss://live.bigboss-voting.internal)", isIncoming = true)

            while (isActive) {
                // Heartbeat / delta update every 5 seconds
                delay(5000L)
                if (_status.value == SyncConnectionStatus.CONNECTED) {
                    simulatedTickCounter++
                    // Simulate random incoming public vote batches across nominated contestants
                    val currentList = repository.loadContestants()
                    val nominated = currentList.filter { it.isNominated }
                    if (nominated.isNotEmpty()) {
                        val luckyContestant = nominated.random()
                        val voteDelta = Random.nextInt(2, 15)
                        val updatedVotes = luckyContestant.votes + voteDelta
                        repository.saveContestantVote(luckyContestant.id, updatedVotes)

                        val updatedList = repository.loadContestants()
                        onContestantsUpdated(updatedList)

                        addAuditLog(
                            "Incoming vote packet: +$voteDelta votes for ${luckyContestant.name} (${luckyContestant.alias})",
                            isIncoming = true,
                        )
                    }
                }
            }
        }
    }

    fun toggleConnection() {
        if (_status.value == SyncConnectionStatus.CONNECTED) {
            _status.value = SyncConnectionStatus.DISCONNECTED
            addAuditLog("WebSocket disconnected by user. Real-time updates paused.", isIncoming = false)
        } else {
            _status.value = SyncConnectionStatus.CONNECTING
            addAuditLog("Reconnecting to WebSocket...", isIncoming = false)
            scope.launch {
                delay(1000L)
                _status.value = SyncConnectionStatus.CONNECTED
                addAuditLog("Reconnected. Synchronized latest poll delta.", isIncoming = true)
            }
        }
    }

    fun triggerManualSync(onComplete: () -> Unit) {
        scope.launch {
            _status.value = SyncConnectionStatus.SYNCING
            delay(800L)
            val updated = repository.loadContestants()
            onContestantsUpdated(updated)
            _status.value = SyncConnectionStatus.CONNECTED
            addAuditLog("Manual full sync completed with cloud database.", isIncoming = true)
            onComplete()
        }
    }

    private fun addAuditLog(message: String, isIncoming: Boolean) {
        val entry = SyncAuditLog(
            id = "log_${Random.nextLong(100000, 999999)}",
            message = message,
            timestampFormatted = "T+${simulatedTickCounter * 5}s",
            isIncoming = isIncoming,
        )
        _auditLogs.value = (listOf(entry) + _auditLogs.value).take(20)
    }

    fun stop() {
        simulationJob?.cancel()
    }
}
