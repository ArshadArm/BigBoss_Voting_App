package com.example.bigboss_voting_app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

enum class AppTab(val title: String, val icon: String) {
    VOTING("Voting Hub", "🗳️"),
    LEADERBOARD("Poll Analytics", "📊"),
    PREDICTIONS("Fan League", "🏆"),
    REMINDERS("Show Alarms", "⏰"),
}

private val BigBossColorScheme = lightColorScheme(
    primary = Color(0xFF673AB7),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE7F6),
    onPrimaryContainer = Color(0xFF311B92),
    secondary = Color(0xFFE91E63),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFCE4EC),
    onSecondaryContainer = Color(0xFF880E4F),
    tertiary = Color(0xFFFF9800),
    background = Color(0xFFF8F9FA),
    surface = Color.White,
    surfaceVariant = Color(0xFFF0F2F5),
    error = Color(0xFFD32F2F),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun App() {
    MaterialTheme(colorScheme = BigBossColorScheme) {
        val notifier = remember { getNotifier() }
        val repository = remember { VotingRepository() }
        val securityManager = remember { VotingSecurityManager(repository = repository) }
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()

        var selectedTab by rememberSaveable { mutableStateOf(AppTab.VOTING) }
        var contestants by remember { mutableStateOf(repository.loadContestants()) }
        var dailyVotesRemaining by rememberSaveable { mutableIntStateOf(repository.loadDailyVotesRemaining()) }
        var userVoteHistory by remember { mutableStateOf(repository.loadUserVoteHistory()) }
        var tasks by remember { mutableStateOf(repository.loadNotes()) }

        // Selected contestant for multi-pane tablet / foldable detail view
        var selectedContestantId by rememberSaveable {
            mutableStateOf(contestants.firstOrNull { it.isNominated }?.id ?: contestants.firstOrNull()?.id ?: "")
        }

        // Real-time WebSocket syncing engine
        val syncEngine = remember {
            RealtimeSyncEngine(
                scope = scope,
                repository = repository,
                onContestantsUpdated = { updatedList ->
                    contestants = updatedList
                },
            )
        }
        val syncStatus by syncEngine.status.collectAsState()
        val syncLogs by syncEngine.auditLogs.collectAsState()

        DisposableEffect(Unit) {
            onDispose {
                syncEngine.stop()
            }
        }

        var showAddEditDialog by rememberSaveable { mutableStateOf(false) }
        var editingTaskId by rememberSaveable { mutableStateOf<String?>(null) }
        var taskTitle by rememberSaveable { mutableStateOf("") }
        var taskDescription by rememberSaveable { mutableStateOf("") }
        var taskCategory by rememberSaveable { mutableStateOf("Show Note") }
        var selectedTimerSeconds by rememberSaveable { mutableIntStateOf(10) }
        var enableAlarm by rememberSaveable { mutableStateOf(true) }

        var votingFilter by rememberSaveable { mutableStateOf("All") }
        var taskSearchQuery by rememberSaveable { mutableStateOf("") }
        var taskFilterTab by rememberSaveable { mutableStateOf("All") }

        // Phase 4: Biometric & OTP Security Dialog State
        var pendingVoteContestant by remember { mutableStateOf<Contestant?>(null) }
        var activeChallenge by remember { mutableStateOf<SecurityChallenge?>(null) }
        var otpInput by rememberSaveable { mutableStateOf("") }
        var otpError by rememberSaveable { mutableStateOf("") }
        var isStrictMode by rememberSaveable { mutableStateOf(securityManager.isStrictModeEnabled) }

        // Phase 5: Fan Prediction League State
        var fanScore by rememberSaveable { mutableIntStateOf(repository.loadFanScore()) }
        var predictions by remember {
            mutableStateOf(
                SamplePredictions.getInitialPredictions().map { pred ->
                    val savedAnswer = repository.loadPredictionAnswer(pred.id)
                    if (savedAnswer != null) pred.copy(userSelectedOption = savedAnswer) else pred
                },
            )
        }

        fun executeConfirmedVote(contestant: Contestant) {
            if (dailyVotesRemaining > 0) {
                val newRemaining = dailyVotesRemaining - 1
                dailyVotesRemaining = newRemaining
                repository.saveDailyVotesRemaining(newRemaining)

                val updatedUserVotes = repository.incrementUserVote(contestant.id)
                userVoteHistory = userVoteHistory.toMutableMap().apply {
                    put(contestant.id, updatedUserVotes)
                }

                val newTotalVotes = contestant.votes + 1
                repository.saveContestantVote(contestant.id, newTotalVotes)
                contestants = repository.loadContestants()

                notifier.sendNotification(
                    title = "Vote Confirmed! 🗳️",
                    message = "Verified vote cast for ${contestant.name}. ($newRemaining daily votes left)",
                )
                scope.launch {
                    snackbarHostState.showSnackbar("Verified vote recorded for ${contestant.name}! ($newRemaining left today)")
                }
            } else {
                scope.launch {
                    snackbarHostState.showSnackbar("Daily vote limit reached! Resets tomorrow.")
                }
            }
        }

        fun onInitiateVote(contestant: Contestant) {
            if (dailyVotesRemaining <= 0) {
                scope.launch {
                    snackbarHostState.showSnackbar("Daily vote limit reached! Resets tomorrow.")
                }
                return
            }

            if (isStrictMode) {
                pendingVoteContestant = contestant
                otpInput = ""
                otpError = ""
                // Generate biometric or OTP challenge
                activeChallenge = if (securityManager.isBiometricSupported()) {
                    securityManager.generateBiometricChallenge(contestant.name)
                } else {
                    securityManager.generateOtpChallenge(contestant.name)
                }
            } else {
                executeConfirmedVote(contestant)
            }
        }

        fun openCreateDialog() {
            editingTaskId = null
            taskTitle = ""
            taskDescription = ""
            taskCategory = "Show Note"
            selectedTimerSeconds = 10
            enableAlarm = true
            showAddEditDialog = true
        }

        fun openEditDialog(task: NoteTask) {
            editingTaskId = task.id
            taskTitle = task.title
            taskDescription = task.description
            taskCategory = task.category
            selectedTimerSeconds = if (task.timerDelaySeconds > 0) task.timerDelaySeconds else 10
            enableAlarm = task.isAlarmScheduled
            showAddEditDialog = true
        }

        LaunchedEffect(Unit) {
            notifier.requestPermission()
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpandedScreen = maxWidth >= 840.dp
            val isMediumScreen = maxWidth in 600.dp..839.dp

            Row(modifier = Modifier.fillMaxSize()) {
                // Navigation Rail for Expanded (Desktop / Tablet landscape) and Medium (Foldables unfolded)
                if (isExpandedScreen || isMediumScreen) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        header = {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(vertical = 12.dp),
                            ) {
                                Text("👁️", fontSize = 28.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "BigBoss",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        },
                    ) {
                        AppTab.entries.forEach { tab ->
                            NavigationRailItem(
                                selected = selectedTab == tab,
                                onClick = { selectedTab = tab },
                                icon = { Text(tab.icon, fontSize = 20.sp) },
                                label = { Text(tab.title) },
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        // Security Strict Mode Indicator in Navigation Rail
                        IconButton(
                            onClick = {
                                isStrictMode = !isStrictMode
                                securityManager.isStrictModeEnabled = isStrictMode
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (isStrictMode) "🛡️ Anti-Bot Strict Verification Enabled"
                                        else "⚠️ Anti-Bot Strict Mode Disabled",
                                    )
                                }
                            },
                        ) {
                            Text(if (isStrictMode) "🛡️" else "🔓", fontSize = 18.sp)
                        }

                        // WebSocket connection indicator button in Rail
                        IconButton(
                            onClick = { syncEngine.toggleConnection() },
                            modifier = Modifier.padding(bottom = 12.dp),
                        ) {
                            Text(syncStatus.icon, fontSize = 18.sp)
                        }
                    }

                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            title = {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("👁️ BigBoss Live", fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Badge(containerColor = MaterialTheme.colorScheme.secondary) {
                                            Text("Season 18", color = Color.White)
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        AssistChip(
                                            onClick = { syncEngine.toggleConnection() },
                                            label = {
                                                Text(
                                                    "${syncStatus.icon} ${syncStatus.label}",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                )
                                            },
                                        )
                                    }
                                    Text(
                                        "Adaptive Multi-Pane Voting & Show Companion",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                    )
                                }
                            },
                            actions = {
                                // Anti-Bot Verification Strict Mode Toggle
                                AssistChip(
                                    onClick = {
                                        isStrictMode = !isStrictMode
                                        securityManager.isStrictModeEnabled = isStrictMode
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                if (isStrictMode) "🛡️ Anti-Bot Biometric/OTP Verification ON"
                                                else "🔓 Direct Voting (Verification OFF)",
                                            )
                                        }
                                    },
                                    label = {
                                        Text(
                                            if (isStrictMode) "🛡️ Anti-Bot: ON" else "🔓 Anti-Bot: OFF",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    },
                                    modifier = Modifier.padding(end = 4.dp),
                                )
                                IconButton(
                                    onClick = {
                                        syncEngine.triggerManualSync {
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Synchronized poll tallies with server cluster.")
                                            }
                                        }
                                    },
                                ) {
                                    Text("🔄", fontSize = 18.sp)
                                }
                                IconButton(
                                    onClick = {
                                        notifier.requestPermission()
                                        notifier.sendNotification(
                                            title = "BigBoss Voting Active",
                                            message = "Voting lines are currently open! You have $dailyVotesRemaining votes remaining.",
                                        )
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Notification sent! Test alarm on your device.")
                                        }
                                    },
                                ) {
                                    Text("🔔", fontSize = 18.sp)
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                        )
                    },
                    bottomBar = {
                        // Show Bottom Navigation only on compact screens (phones & folded foldables)
                        if (!isExpandedScreen && !isMediumScreen) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                            ) {
                                AppTab.entries.forEach { tab ->
                                    NavigationBarItem(
                                        selected = selectedTab == tab,
                                        onClick = { selectedTab = tab },
                                        icon = { Text(tab.icon, fontSize = 20.sp) },
                                        label = { Text(tab.title) },
                                    )
                                }
                            }
                        }
                    },
                    floatingActionButton = {
                        if (selectedTab == AppTab.REMINDERS) {
                            FloatingActionButton(
                                onClick = { openCreateDialog() },
                                containerColor = MaterialTheme.colorScheme.primary,
                            ) {
                                Text("+", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                            }
                        }
                    },
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(MaterialTheme.colorScheme.background),
                    ) {
                        when (selectedTab) {
                            AppTab.VOTING -> {
                                AdaptiveVotingHub(
                                    isExpandedScreen = isExpandedScreen,
                                    isMediumScreen = isMediumScreen,
                                    contestants = contestants,
                                    selectedContestantId = selectedContestantId,
                                    onSelectContestant = { selectedContestantId = it },
                                    dailyVotesRemaining = dailyVotesRemaining,
                                    userVoteHistory = userVoteHistory,
                                    activeFilter = votingFilter,
                                    syncLogs = syncLogs,
                                    isStrictMode = isStrictMode,
                                    onFilterChange = { votingFilter = it },
                                    onVote = { contestant -> onInitiateVote(contestant) },
                                    onResetVotes = {
                                        repository.resetDailyVotes()
                                        dailyVotesRemaining = 10
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Daily votes reset to 10 and persisted.")
                                        }
                                    },
                                    onCheer = { contestant ->
                                        notifier.sendNotification(
                                            title = "Fan Cheer Sent! 🦁",
                                            message = "Cheered for ${contestant.name} (${contestant.alias})!",
                                        )
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Cheered for ${contestant.name}!")
                                        }
                                    },
                                    onScheduleVotingDeadlineAlarm = { seconds ->
                                        val alarmId = "alarm_voting_deadline_${kotlin.random.Random.nextLong(1000000, 9999999)}"
                                        notifier.scheduleAlarm(
                                            id = alarmId,
                                            title = "⏰ BigBoss Voting Deadline Alert",
                                            message = "Voting lines close in 15 minutes! Use your remaining $dailyVotesRemaining votes now.",
                                            delaySeconds = seconds,
                                        )
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Voting deadline alarm scheduled for ${seconds}s!")
                                        }
                                    },
                                )
                            }

                            AppTab.LEADERBOARD -> {
                                LeaderboardScreenContent(
                                    isExpanded = isExpandedScreen,
                                    contestants = contestants,
                                    onScheduleEvictionAlert = { delaySeconds ->
                                        val alarmId = "alarm_eviction_${kotlin.random.Random.nextLong(1000000, 9999999)}"
                                        notifier.scheduleAlarm(
                                            id = alarmId,
                                            title = "🚨 BigBoss Weekend Ka Vaar Elimination",
                                            message = "Elimination results are being announced by Bigg Boss now!",
                                            delaySeconds = delaySeconds,
                                        )
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Eviction alert scheduled (${delaySeconds}s timer)!")
                                        }
                                    },
                                )
                            }

                            AppTab.PREDICTIONS -> {
                                FanPredictionLeagueContent(
                                    fanScore = fanScore,
                                    predictions = predictions,
                                    onSelectAnswer = { predId, selectedOpt ->
                                        predictions = predictions.map { p ->
                                            if (p.id == predId) {
                                                val isFirstVote = p.userSelectedOption == null
                                                if (isFirstVote) {
                                                    val newScore = fanScore + p.pointsReward
                                                    fanScore = newScore
                                                    repository.saveFanScore(newScore)
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar("+${p.pointsReward} Points Earned! Total Score: $newScore")
                                                    }
                                                }
                                                repository.savePredictionAnswer(predId, selectedOpt)
                                                p.copy(userSelectedOption = selectedOpt)
                                            } else p
                                        }
                                    },
                                    onResetPredictions = {
                                        fanScore = 480
                                        repository.saveFanScore(480)
                                        predictions = SamplePredictions.getInitialPredictions().map { p ->
                                            repository.savePredictionAnswer(p.id, "")
                                            p.copy(userSelectedOption = null)
                                        }
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Fan League predictions reset!")
                                        }
                                    },
                                )
                            }

                            AppTab.REMINDERS -> {
                                NotesScreenContent(
                                    isExpanded = isExpandedScreen,
                                    tasks = tasks,
                                    searchQuery = taskSearchQuery,
                                    filterTab = taskFilterTab,
                                    onSearchQueryChange = { taskSearchQuery = it },
                                    onFilterTabChange = { taskFilterTab = it },
                                    onToggleComplete = { task ->
                                        val updatedTasks = tasks.map {
                                            if (it.id == task.id) it.copy(isCompleted = !it.isCompleted) else it
                                        }
                                        tasks = updatedTasks
                                        repository.saveNotes(updatedTasks)
                                    },
                                    onEdit = { openEditDialog(it) },
                                    onDelete = { task ->
                                        if (task.isAlarmScheduled) {
                                            notifier.cancelAlarm(task.id)
                                        }
                                        repository.deleteNote(task.id)
                                        tasks = repository.loadNotes()
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Deleted note: ${task.title}")
                                        }
                                    },
                                    onNotifyNow = { task ->
                                        notifier.sendNotification(
                                            title = "Reminder: ${task.title}",
                                            message = task.description.ifBlank { "Don't miss today's Bigg Boss episode!" },
                                        )
                                    },
                                    onAddQuickPreset = { title, desc, category, delaySec ->
                                        val newTask = NoteTask(
                                            id = "task_preset_${kotlin.random.Random.nextLong(1000000, 9999999)}",
                                            title = title,
                                            description = desc,
                                            category = category,
                                            timerDelaySeconds = delaySec,
                                            isAlarmScheduled = delaySec > 0,
                                        )
                                        if (delaySec > 0) {
                                            notifier.scheduleAlarm(
                                                id = newTask.id,
                                                title = "⏰ $title",
                                                message = desc,
                                                delaySeconds = delaySec,
                                            )
                                        }
                                        val updated = listOf(newTask) + tasks
                                        tasks = updated
                                        repository.saveNotes(updated)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Added preset: $title with ${delaySec}s alarm!")
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        // Phase 4: Biometric & OTP Verification Challenge Dialog
        if (activeChallenge != null && pendingVoteContestant != null) {
            val challenge = activeChallenge!!
            val contestant = pendingVoteContestant!!

            AlertDialog(
                onDismissRequest = {
                    activeChallenge = null
                    pendingVoteContestant = null
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(challenge.method.icon, fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Anti-Bot Verification", fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "To ensure fair voting and prevent bot automation, please verify your vote for ${contestant.name}.",
                            style = MaterialTheme.typography.bodyMedium,
                        )

                        if (challenge.method == VerificationMethod.BIOMETRIC) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("🔒 Touch Sensor / Camera Active", fontWeight = FontWeight.SemiBold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "Authenticate with fingerprint, FaceID, or system lock to cast vote.",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = {
                                        securityManager.requestBiometricAuth(
                                            contestantName = contestant.name,
                                            onSuccess = {
                                                activeChallenge = null
                                                val toVote = pendingVoteContestant
                                                pendingVoteContestant = null
                                                if (toVote != null) {
                                                    executeConfirmedVote(toVote)
                                                }
                                            },
                                            onError = { err ->
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Biometric error: $err")
                                                }
                                            },
                                        )
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                    ),
                                ) {
                                    Text("Authenticate Now 👆")
                                }

                                TextButton(
                                    onClick = {
                                        // Fallback to OTP Challenge
                                        activeChallenge = securityManager.generateOtpChallenge(contestant.name)
                                        otpInput = ""
                                        otpError = ""
                                    },
                                ) {
                                    Text("Use OTP Code")
                                }
                            }
                        } else {
                            // OTP Challenge
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        "📱 Security OTP Generated:",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        challenge.generatedOtpCode,
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                    Text(
                                        "Enter this 6-digit challenge code below to confirm human interaction.",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = otpInput,
                                onValueChange = {
                                    otpInput = it.take(6)
                                    otpError = ""
                                },
                                label = { Text("Enter 6-digit Code") },
                                modifier = Modifier.fillMaxWidth(),
                                isError = otpError.isNotBlank(),
                                supportingText = if (otpError.isNotBlank()) {
                                    { Text(otpError, color = MaterialTheme.colorScheme.error) }
                                } else null,
                            )
                        }
                    }
                },
                confirmButton = {
                    if (challenge.method == VerificationMethod.OTP) {
                        Button(
                            onClick = {
                                if (otpInput.trim() == challenge.generatedOtpCode.trim()) {
                                    activeChallenge = null
                                    val toVote = pendingVoteContestant
                                    pendingVoteContestant = null
                                    if (toVote != null) {
                                        executeConfirmedVote(toVote)
                                    }
                                } else {
                                    otpError = "Incorrect verification code. Please try again."
                                }
                            },
                        ) {
                            Text("Verify & Vote 🗳️")
                        }
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            activeChallenge = null
                            pendingVoteContestant = null
                        },
                    ) {
                        Text("Cancel")
                    }
                },
            )
        }

        if (showAddEditDialog) {
            val isEditing = editingTaskId != null
            val dialogTitle = if (isEditing) "Edit Show Note / Alarm" else "Add New Show Note / Alarm"
            val timerOptions = listOf(
                10 to "10 Sec",
                30 to "30 Sec",
                60 to "1 Min",
                300 to "5 Min",
                900 to "15 Min",
                3600 to "1 Hour",
            )
            val categories = listOf("Show Note", "Eviction Alert", "Nomination Watch", "General")

            AlertDialog(
                onDismissRequest = { showAddEditDialog = false },
                title = { Text(dialogTitle, fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = taskTitle,
                            onValueChange = { taskTitle = it },
                            label = { Text("Title") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                        OutlinedTextField(
                            value = taskDescription,
                            onValueChange = { taskDescription = it },
                            label = { Text("Details / Prediction") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3,
                        )

                        Text("Category", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(categories) { cat ->
                                FilterChip(
                                    selected = taskCategory == cat,
                                    onClick = { taskCategory = cat },
                                    label = { Text(cat, fontSize = 12.sp) },
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = enableAlarm,
                                onCheckedChange = { enableAlarm = it },
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Schedule Cross-Platform Alarm", style = MaterialTheme.typography.bodyMedium)
                        }

                        if (enableAlarm) {
                            Text(
                                "Alarm Timer Delay:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(timerOptions) { (seconds, label) ->
                                    FilterChip(
                                        selected = selectedTimerSeconds == seconds,
                                        onClick = { selectedTimerSeconds = seconds },
                                        label = { Text(label, fontSize = 11.sp) },
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (taskTitle.isNotBlank()) {
                                val currentId = editingTaskId
                                    ?: "task_${kotlin.random.Random.nextLong(1000000, 9999999)}"

                                val currentTasks = repository.loadNotes()
                                val oldTask = currentTasks.firstOrNull { it.id == currentId }

                                val updatedTask = NoteTask(
                                    id = currentId,
                                    title = taskTitle.trim(),
                                    description = taskDescription.trim(),
                                    category = taskCategory,
                                    isCompleted = oldTask?.isCompleted ?: false,
                                    timerDelaySeconds = if (enableAlarm) selectedTimerSeconds else 0,
                                    isAlarmScheduled = enableAlarm,
                                )

                                if (enableAlarm) {
                                    notifier.scheduleAlarm(
                                        id = updatedTask.id,
                                        title = "⏰ ${updatedTask.title}",
                                        message = updatedTask.description.ifBlank { "Scheduled show reminder timer finished!" },
                                        delaySeconds = selectedTimerSeconds,
                                    )
                                } else if (oldTask?.isAlarmScheduled == true) {
                                    notifier.cancelAlarm(currentId)
                                }

                                val updatedList = if (isEditing) {
                                    currentTasks.map { if (it.id == currentId) updatedTask else it }
                                } else {
                                    listOf(updatedTask) + currentTasks
                                }

                                repository.saveNotes(updatedList)
                                tasks = updatedList
                                showAddEditDialog = false
                            }
                        },
                    ) {
                        Text(if (isEditing) "Update" else "Save & Set Alarm")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddEditDialog = false }) {
                        Text("Cancel")
                    }
                },
            )
        }
    }
}

// --- Adaptive Layout Component: Multi-Pane & Adaptive Grid ---

@Composable
fun AdaptiveVotingHub(
    isExpandedScreen: Boolean,
    isMediumScreen: Boolean,
    contestants: List<Contestant>,
    selectedContestantId: String,
    onSelectContestant: (String) -> Unit,
    dailyVotesRemaining: Int,
    userVoteHistory: Map<String, Int>,
    activeFilter: String,
    syncLogs: List<SyncAuditLog>,
    isStrictMode: Boolean,
    onFilterChange: (String) -> Unit,
    onVote: (Contestant) -> Unit,
    onResetVotes: () -> Unit,
    onCheer: (Contestant) -> Unit,
    onScheduleVotingDeadlineAlarm: (Int) -> Unit,
) {
    val totalVotes = contestants.sumOf { it.votes }.coerceAtLeast(1)
    val filteredContestants = when (activeFilter) {
        "Nominated" -> contestants.filter { it.isNominated }
        "Safe" -> contestants.filter { !it.isNominated }
        else -> contestants
    }

    val selectedContestant = contestants.firstOrNull { it.id == selectedContestantId }
        ?: contestants.firstOrNull()

    if (isExpandedScreen) {
        // Multi-Pane Two-Column Layout for Desktop / Tablets / Unfolded Foldables
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Left Pane: Contestant List & Quick Actions (takes 60% of screen)
            Column(
                modifier = Modifier
                    .weight(0.58f)
                    .fillMaxHeight(),
            ) {
                VotingHeaderCard(
                    dailyVotesRemaining = dailyVotesRemaining,
                    isStrictMode = isStrictMode,
                    onScheduleVotingDeadlineAlarm = onScheduleVotingDeadlineAlarm,
                    onResetVotes = onResetVotes,
                )

                Spacer(modifier = Modifier.height(10.dp))

                FilterRow(
                    contestants = contestants,
                    activeFilter = activeFilter,
                    onFilterChange = onFilterChange,
                )

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(filteredContestants, key = { it.id }) { contestant ->
                        val isSelected = contestant.id == selectedContestant?.id
                        val percentage = (contestant.votes.toFloat() / totalVotes.toFloat())
                        val userVotesForThis = userVoteHistory[contestant.id] ?: 0

                        ContestantVotingCard(
                            contestant = contestant,
                            votePercentage = percentage,
                            userVotes = userVotesForThis,
                            canVote = (dailyVotesRemaining > 0) && contestant.isNominated,
                            isSelected = isSelected,
                            onCardClick = { onSelectContestant(contestant.id) },
                            onVote = { onVote(contestant) },
                            onCheer = { onCheer(contestant) },
                        )
                    }
                }
            }

            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Right Pane: Detail Inspection & Live Sync Audit Feed
            Column(
                modifier = Modifier
                    .weight(0.42f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (selectedContestant != null) {
                    ContestantDetailPane(
                        contestant = selectedContestant,
                        totalVotes = totalVotes,
                        userVotes = userVoteHistory[selectedContestant.id] ?: 0,
                        canVote = (dailyVotesRemaining > 0) && selectedContestant.isNominated,
                        onVote = { onVote(selectedContestant) },
                        onCheer = { onCheer(selectedContestant) },
                    )
                }

                // Realtime Sync Audit Stream Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                "📡 Live WebSocket Feed",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Badge(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                                Text("Realtime Sync", color = MaterialTheme.colorScheme.onPrimaryContainer, fontSize = 11.sp)
                            }
                        }

                        Text(
                            "Incoming server updates & public voting batches:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        if (syncLogs.isEmpty()) {
                            Text(
                                "Connecting to websocket server...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            syncLogs.take(8).forEach { log ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Text(
                                        if (log.isIncoming) "⬇️" else "⬆️",
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(top = 2.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(
                                            log.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontSize = 12.sp,
                                        )
                                        Text(
                                            log.timestampFormatted,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                            fontSize = 10.sp,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        // Single-Column / Adaptive Grid for Phones and Foldable Half-Screen
        LazyVerticalGrid(
            columns = if (isMediumScreen) GridCells.Fixed(2) else GridCells.Fixed(1),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                VotingHeaderCard(
                    dailyVotesRemaining = dailyVotesRemaining,
                    isStrictMode = isStrictMode,
                    onScheduleVotingDeadlineAlarm = onScheduleVotingDeadlineAlarm,
                    onResetVotes = onResetVotes,
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                FilterRow(
                    contestants = contestants,
                    activeFilter = activeFilter,
                    onFilterChange = onFilterChange,
                )
            }

            items(filteredContestants, key = { it.id }) { contestant ->
                val percentage = (contestant.votes.toFloat() / totalVotes.toFloat())
                val userVotesForThis = userVoteHistory[contestant.id] ?: 0

                ContestantVotingCard(
                    contestant = contestant,
                    votePercentage = percentage,
                    userVotes = userVotesForThis,
                    canVote = (dailyVotesRemaining > 0) && contestant.isNominated,
                    isSelected = false,
                    onCardClick = {},
                    onVote = { onVote(contestant) },
                    onCheer = { onCheer(contestant) },
                )
            }
        }
    }
}

@Composable
fun VotingHeaderCard(
    dailyVotesRemaining: Int,
    isStrictMode: Boolean,
    onScheduleVotingDeadlineAlarm: (Int) -> Unit,
    onResetVotes: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        "Weekly Eviction Vote",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Lines Close: Saturday 11:59 PM",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Badge(
                            containerColor = if (isStrictMode) Color(0xFF2E7D32) else MaterialTheme.colorScheme.secondary,
                        ) {
                            Text(
                                if (isStrictMode) "🛡️ Anti-Bot Verified" else "🔓 Direct",
                                color = Color.White,
                                fontSize = 10.sp,
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.secondary)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        "$dailyVotesRemaining Votes Left",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { onScheduleVotingDeadlineAlarm(30) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    Text("⏰ 30s Deadline Alarm", fontSize = 12.sp)
                }

                TextButton(
                    onClick = onResetVotes,
                ) {
                    Text("Reset (10)", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun FilterRow(
    contestants: List<Contestant>,
    activeFilter: String,
    onFilterChange: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        listOf("All", "Nominated", "Safe").forEach { filter ->
            FilterChip(
                selected = activeFilter == filter,
                onClick = { onFilterChange(filter) },
                label = {
                    val count = when (filter) {
                        "Nominated" -> contestants.count { it.isNominated }
                        "Safe" -> contestants.count { !it.isNominated }
                        else -> contestants.size
                    }
                    Text("$filter ($count)")
                },
            )
        }
    }
}

@Composable
fun ContestantVotingCard(
    contestant: Contestant,
    votePercentage: Float,
    userVotes: Int,
    canVote: Boolean,
    isSelected: Boolean,
    onCardClick: () -> Unit,
    onVote: () -> Unit,
    onCheer: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            } else if (contestant.isNominated) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            },
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 2.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(contestant.avatarEmoji, fontSize = 28.sp)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            contestant.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        if (userVotes > 0) {
                            Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                Text("$userVotes by you", fontSize = 10.sp, color = Color.White)
                            }
                        }
                    }
                    Text(
                        "${contestant.alias} • ${contestant.profession}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (contestant.isNominated) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.error.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            "NOMINATED",
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF4CAF50).copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            "SAFE / CAPTAIN",
                            color = Color(0xFF2E7D32),
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                        )
                    }
                }
            }

            if (contestant.bio.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    contestant.bio,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    "${contestant.votes} votes",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "${(votePercentage * 100).toInt()}% of total",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            LinearProgressIndicator(
                progress = { votePercentage },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (contestant.isNominated) MaterialTheme.colorScheme.primary else Color(0xFF4CAF50),
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onVote,
                    enabled = canVote,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                    ),
                ) {
                    Text(if (contestant.isNominated) "Vote 🗳️" else "Safe")
                }

                Button(
                    onClick = onCheer,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                    ),
                ) {
                    Text("Cheer 🦁")
                }
            }
        }
    }
}

@Composable
fun ContestantDetailPane(
    contestant: Contestant,
    totalVotes: Int,
    userVotes: Int,
    canVote: Boolean,
    onVote: () -> Unit,
    onCheer: () -> Unit,
) {
    val percentage = (contestant.votes.toFloat() / totalVotes.toFloat())

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(contestant.avatarEmoji, fontSize = 36.sp)
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        contestant.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "${contestant.alias} • ${contestant.profession}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    if (contestant.isNominated) {
                        Text(
                            "⚠️ NOMINATED FOR EVICTION",
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                        )
                    } else {
                        Text(
                            "🛡️ IMMUNE / CURRENT CAPTAIN",
                            color = Color(0xFF2E7D32),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text("Contestant Biography & House Strategy", fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                contestant.bio,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                ),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Public Vote Count", style = MaterialTheme.typography.bodySmall)
                        Text("${contestant.votes} votes", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Your Contributions", style = MaterialTheme.typography.bodySmall)
                        Text("$userVotes votes", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { percentage },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (contestant.isNominated) MaterialTheme.colorScheme.primary else Color(0xFF4CAF50),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onVote,
                    enabled = canVote,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                    ),
                ) {
                    Text(if (contestant.isNominated) "Cast Vote 🗳️" else "Immune")
                }

                Button(
                    onClick = onCheer,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                    ),
                ) {
                    Text("Fan Cheer 🦁")
                }
            }
        }
    }
}

@Composable
fun LeaderboardScreenContent(
    isExpanded: Boolean,
    contestants: List<Contestant>,
    onScheduleEvictionAlert: (Int) -> Unit,
) {
    val totalVotes = contestants.sumOf { it.votes }.coerceAtLeast(1)
    val sortedContestants = contestants.sortedByDescending { it.votes }
    val bottomTwoNominated = sortedContestants.filter { it.isNominated }.takeLast(2)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Live Poll Analytics & Rankings",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        "Total public votes counted: $totalVotes",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = { onScheduleEvictionAlert(15) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                            ),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("🚨 15s Eviction Alarm", fontSize = 12.sp)
                        }

                        Button(
                            onClick = { onScheduleEvictionAlert(60) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                            ),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("⏰ 1 Min Alarm", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        if (bottomTwoNominated.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("⚠️", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                "Eviction Danger Zone",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error,
                            )
                            Text(
                                "${bottomTwoNominated.joinToString(" & ") { it.name }} have the fewest votes and risk elimination this weekend.",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
        }

        items(sortedContestants) { contestant ->
            val rank = sortedContestants.indexOf(contestant) + 1
            val percentage = (contestant.votes.toFloat() / totalVotes.toFloat())
            val medal = when (rank) {
                1 -> "🥇"
                2 -> "🥈"
                3 -> "🥉"
                else -> "#$rank"
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        medal,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(36.dp),
                    )

                    Text(contestant.avatarEmoji, fontSize = 24.sp)

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                contestant.name,
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            if (contestant.isNominated) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "(Nominated)",
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 11.sp,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        LinearProgressIndicator(
                            progress = { percentage },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = when (rank) {
                                1 -> Color(0xFFFFB300)
                                2 -> Color(0xFF78909C)
                                3 -> Color(0xFF8D6E63)
                                else -> MaterialTheme.colorScheme.primary
                            },
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "${(percentage * 100).toInt()}%",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            "${contestant.votes} v",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotesScreenContent(
    isExpanded: Boolean,
    tasks: List<NoteTask>,
    searchQuery: String,
    filterTab: String,
    onSearchQueryChange: (String) -> Unit,
    onFilterTabChange: (String) -> Unit,
    onToggleComplete: (NoteTask) -> Unit,
    onEdit: (NoteTask) -> Unit,
    onDelete: (NoteTask) -> Unit,
    onNotifyNow: (NoteTask) -> Unit,
    onAddQuickPreset: (String, String, String, Int) -> Unit,
) {
    val filteredTasks = tasks.filter { task ->
        val matchesQuery = task.title.contains(searchQuery, ignoreCase = true) ||
            task.description.contains(searchQuery, ignoreCase = true) ||
            task.category.contains(searchQuery, ignoreCase = true)

        val matchesFilter = when (filterTab) {
            "Active" -> !task.isCompleted
            "Completed" -> task.isCompleted
            "Alarms" -> task.isAlarmScheduled
            else -> true
        }
        matchesQuery && matchesFilter
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                label = { Text("Search show notes & alarms...") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All", "Active", "Alarms", "Completed")) { tab ->
                    FilterChip(
                        selected = filterTab == tab,
                        onClick = { onFilterTabChange(tab) },
                        label = { Text(tab) },
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                ),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        "Quick Show Alarms & Presets (Saved to Disk)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AssistChip(
                            onClick = {
                                onAddQuickPreset(
                                    "Weekend Ka Vaar Tonight",
                                    "Host Salman Khan addresses contestants & eviction twist!",
                                    "Eviction Alert",
                                    30,
                                )
                            },
                            label = { Text("⚡ 30s Weekend Test", fontSize = 11.sp) },
                        )
                        AssistChip(
                            onClick = {
                                onAddQuickPreset(
                                    "Daily 9 PM Episode",
                                    "Live task episode starts on TV & streaming app.",
                                    "Show Note",
                                    60,
                                )
                            },
                            label = { Text("📺 1m Episode Timer", fontSize = 11.sp) },
                        )
                    }
                }
            }
        }

        if (filteredTasks.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "No notes or alarms found. Tap '+' to create one!",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(filteredTasks, key = { it.id }) { task ->
                TaskCard(
                    task = task,
                    onToggleComplete = { onToggleComplete(task) },
                    onEdit = { onEdit(task) },
                    onNotifyNow = { onNotifyNow(task) },
                    onDelete = { onDelete(task) },
                )
            }
        }
    }
}

@Composable
fun TaskCard(
    task: NoteTask,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onNotifyNow: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (task.isCompleted) {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            } else {
                MaterialTheme.colorScheme.surface
            },
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = task.isCompleted,
                    onCheckedChange = { onToggleComplete() },
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(
                    modifier = Modifier.weight(1f),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleMedium,
                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    if (task.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = task.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "📁 ${task.category}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                IconButton(onClick = onEdit) {
                    Text("✏️", style = MaterialTheme.typography.bodyMedium)
                }

                IconButton(onClick = onDelete) {
                    Text("🗑️", style = MaterialTheme.typography.bodyMedium)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (task.isAlarmScheduled && (task.timerDelaySeconds > 0)) {
                    val label = when {
                        task.timerDelaySeconds < 60 -> "${task.timerDelaySeconds}s timer"
                        task.timerDelaySeconds < 3600 -> "${task.timerDelaySeconds / 60}m timer"
                        else -> "${task.timerDelaySeconds / 3600}h timer"
                    }
                    AssistChip(
                        onClick = onEdit,
                        label = { Text("⏰ $label", style = MaterialTheme.typography.labelSmall) },
                    )
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Button(
                    onClick = onNotifyNow,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text("Notify Now", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

// --- Phase 5: Fan Prediction League & Season Leaderboard Composable ---

@Composable
fun FanPredictionLeagueContent(
    fanScore: Int,
    predictions: List<FanPrediction>,
    onSelectAnswer: (String, String) -> Unit,
    onResetPredictions: () -> Unit,
) {
    val leaderboard = remember { SamplePredictions.getSeasonLeaderboard() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                "🏆 Fan Prediction League",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                "Predict weekly task & eviction outcomes to earn season points!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.secondary)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(
                                "$fanScore Pts",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "Tier: 🌟 Rising Analyst (Rank #6)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        TextButton(onClick = onResetPredictions) {
                            Text("Reset Answers", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        item {
            Text(
                "Active Episode Prediction Questions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }

        items(predictions, key = { it.id }) { prediction ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            prediction.question,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        Badge(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                            Text(
                                "+${prediction.pointsReward} Pts",
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontSize = 11.sp,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        prediction.options.forEach { option ->
                            val isSelected = prediction.userSelectedOption == option
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectAnswer(prediction.id, option) },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    },
                                ),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        if (isSelected) "🟢" else "⚪",
                                        fontSize = 14.sp,
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        option,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                "Season 18 Top Fan Leaderboard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }

        items(leaderboard) { fan ->
            val isCurrentUser = fan.name.contains("You")
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (isCurrentUser) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        when (fan.rank) {
                            1 -> "🥇"
                            2 -> "🥈"
                            3 -> "🥉"
                            else -> "#${fan.rank}"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(36.dp),
                    )

                    Text(fan.avatarEmoji, fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(fan.name, fontWeight = FontWeight.Bold)
                        Text(
                            "${fan.badge} • ${fan.accuracy} accuracy",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Text(
                        "${fan.score} pts",
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

