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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import kotlin.random.Random

enum class AppTab(val title: String, val icon: String) {
    VOTING("Voting Hub", "🗳️"),
    LEADERBOARD("Poll Analytics", "📊"),
    PREDICTIONS("Fan League", "🏆"),
    REMINDERS("Show Alarms", "⏰"),
}

enum class ThemeMode(val title: String, val icon: String) {
    GOLD("Royalty Gold", "👑"),
    DARK("Midnight Dark", "🌙"),
    LIGHT("Studio Light", "☀️"),
}

private val GoldColorScheme = darkColorScheme(
    primary = Color(0xFFFFB300),
    onPrimary = Color(0xFF1E1E2C),
    primaryContainer = Color(0xFF332900),
    onPrimaryContainer = Color(0xFFFFECB3),
    secondary = Color(0xFFFF6D00),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF4A1F00),
    onSecondaryContainer = Color(0xFFFFD180),
    tertiary = Color(0xFFFFD54F),
    background = Color(0xFF12121C),
    surface = Color(0xFF1E1E2E),
    surfaceVariant = Color(0xFF2A2A3E),
    onBackground = Color(0xFFF0F0F0),
    onSurface = Color(0xFFF0F0F0),
    onSurfaceVariant = Color(0xFFC0C0D0),
    error = Color(0xFFFF5252),
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF818CF8),
    onPrimary = Color(0xFF0F172A),
    primaryContainer = Color(0xFF1E293B),
    onPrimaryContainer = Color(0xFFE2E8F0),
    secondary = Color(0xFFEC4899),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF831843),
    onSecondaryContainer = Color(0xFFFBCFE8),
    tertiary = Color(0xFF38BDF8),
    background = Color(0xFF0F172A),
    surface = Color(0xFF1E293B),
    surfaceVariant = Color(0xFF334155),
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF8FAFC),
    onSurfaceVariant = Color(0xFF94A3B8),
    error = Color(0xFFF87171),
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF4F46E5),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEEF2FF),
    onPrimaryContainer = Color(0xFF312E81),
    secondary = Color(0xFFE11D48),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE4E6),
    onSecondaryContainer = Color(0xFF9F1239),
    tertiary = Color(0xFF0284C7),
    background = Color(0xFFF8FAFC),
    surface = Color.White,
    surfaceVariant = Color(0xFFF1F5F9),
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A),
    onSurfaceVariant = Color(0xFF64748B),
    error = Color(0xFFDC2626),
)

@Composable
@Preview
fun App() {
    val repository = remember { VotingRepository() }
    var currentThemeMode by rememberSaveable { mutableStateOf(repository.loadThemeMode()) }

    val activeColorScheme = when (currentThemeMode) {
        "DARK" -> DarkColorScheme
        "LIGHT" -> LightColorScheme
        else -> GoldColorScheme
    }

    MaterialTheme(colorScheme = activeColorScheme) {
        val notifier = remember { getNotifier() }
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

        var showAddEditDialog by rememberSaveable { mutableStateOf(value = false) }
        var showControlCenterDialog by rememberSaveable { mutableStateOf(value = false) }
        var editingTaskId by rememberSaveable { mutableStateOf<String?>(null) }
        var taskTitle by rememberSaveable { mutableStateOf("") }
        var taskDescription by rememberSaveable { mutableStateOf("") }
        var taskCategory by rememberSaveable { mutableStateOf("Show Note") }
        var selectedTimerSeconds by rememberSaveable { mutableIntStateOf(10) }
        var enableAlarm by rememberSaveable { mutableStateOf(true) }

        var votingFilter by rememberSaveable { mutableStateOf("All") }
        var votingSearchQuery by rememberSaveable { mutableStateOf("") }
        var votingSortOption by rememberSaveable { mutableStateOf("Votes 📈") }

        var taskSearchQuery by rememberSaveable { mutableStateOf("") }
        var taskFilterTab by rememberSaveable { mutableStateOf("All") }

        // Security State
        var pendingVoteContestant by remember { mutableStateOf<Contestant?>(null) }
        var activeChallenge by remember { mutableStateOf<SecurityChallenge?>(null) }
        var otpInput by rememberSaveable { mutableStateOf("") }
        var otpError by rememberSaveable { mutableStateOf("") }
        var isStrictMode by rememberSaveable { mutableStateOf(securityManager.isStrictModeEnabled) }

        // Fan Prediction League State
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
                activeChallenge = if (securityManager.isBiometricSupported()) {
                    securityManager.generateBiometricChallenge(contestant.name)
                } else {
                    securityManager.generateOtpChallenge(contestant.name)
                }
            } else {
                executeConfirmedVote(contestant)
            }
        }

        fun onReaction(contestant: Contestant, reactionType: String) {
            repository.incrementContestantReaction(contestant.id, reactionType)
            contestants = repository.loadContestants()
            scope.launch {
                snackbarHostState.showSnackbar("Sent $reactionType cheer for ${contestant.name}! 🔥")
            }
        }

        fun cycleTheme() {
            val nextTheme = when (currentThemeMode) {
                "GOLD" -> "DARK"
                "DARK" -> "LIGHT"
                else -> "GOLD"
            }
            currentThemeMode = nextTheme
            repository.saveThemeMode(nextTheme)
            scope.launch {
                snackbarHostState.showSnackbar("Theme updated to ${ThemeMode.valueOf(nextTheme).title}")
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
            val isMediumScreen = maxWidth >= 600.dp && maxWidth < 840.dp

            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("👁️ BigBoss Live", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Badge(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                                    Text(
                                        "${syncStatus.icon} ${syncStatus.label}",
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontSize = 11.sp,
                                    )
                                }
                            }
                        },
                        actions = {
                            IconButton(onClick = { cycleTheme() }) {
                                Text(
                                    when (currentThemeMode) {
                                        "DARK" -> "🌙"
                                        "LIGHT" -> "☀️"
                                        else -> "👑"
                                    },
                                    fontSize = 18.sp,
                                )
                            }

                            IconButton(onClick = { syncEngine.toggleConnection() }) {
                                Text(
                                    if (syncStatus == SyncConnectionStatus.CONNECTED) "📶" else "🔌",
                                    fontSize = 18.sp,
                                )
                            }

                            IconButton(onClick = { showControlCenterDialog = true }) {
                                Text("⚙️", fontSize = 18.sp)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    )
                },
                bottomBar = {
                    if (!isExpandedScreen && !isMediumScreen) {
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                            AppTab.entries.forEach { tab ->
                                NavigationBarItem(
                                    selected = selectedTab == tab,
                                    onClick = { selectedTab = tab },
                                    icon = { Text(tab.icon, fontSize = 20.sp) },
                                    label = { Text(tab.title, fontSize = 11.sp) },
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
                            Text("➕", fontSize = 20.sp, color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                },
            ) { paddingValues ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                ) {
                    if (isExpandedScreen || isMediumScreen) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            Spacer(modifier = Modifier.height(12.dp))
                            AppTab.entries.forEach { tab ->
                                NavigationRailItem(
                                    selected = selectedTab == tab,
                                    onClick = { selectedTab = tab },
                                    icon = { Text(tab.icon, fontSize = 22.sp) },
                                    label = { Text(tab.title, fontSize = 11.sp) },
                                )
                            }

                            Spacer(modifier = Modifier.weight(1f))

                            IconButton(
                                onClick = { cycleTheme() },
                                modifier = Modifier.padding(bottom = 12.dp),
                            ) {
                                Text(
                                    when (currentThemeMode) {
                                        "DARK" -> "🌙"
                                        "LIGHT" -> "☀️"
                                        else -> "👑"
                                    },
                                    fontSize = 20.sp,
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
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
                                    searchQuery = votingSearchQuery,
                                    sortOption = votingSortOption,
                                    syncLogs = syncLogs,
                                    isStrictMode = isStrictMode,
                                    onFilterChange = { votingFilter = it },
                                    onSearchQueryChange = { votingSearchQuery = it },
                                    onSortOptionChange = { votingSortOption = it },
                                    onVote = { onInitiateVote(it) },
                                    onResetVotes = {
                                        repository.resetDailyVotes()
                                        dailyVotesRemaining = repository.loadDailyVotesRemaining()
                                        scope.launch { snackbarHostState.showSnackbar("Daily votes reset to 10!") }
                                    },
                                    onReaction = { c, type -> onReaction(c, type) },
                                    onScheduleVotingDeadlineAlarm = { delaySec ->
                                        notifier.scheduleAlarm(
                                            id = "voting_deadline_alarm",
                                            title = "Eviction Voting Deadline 🗳️",
                                            message = "Voting lines close soon! Cast your final housemate votes now.",
                                            delaySeconds = delaySec,
                                        )
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Alarm set for $delaySec seconds!")
                                        }
                                    },
                                )
                            }

                            AppTab.LEADERBOARD -> {
                                LeaderboardScreenContent(
                                    contestants = contestants,
                                    onReaction = { c, type -> onReaction(c, type) },
                                    onScheduleEvictionAlert = { delaySec ->
                                        notifier.scheduleAlarm(
                                            id = "eviction_alert_alarm",
                                            title = "Eviction Danger Countdown 🚨",
                                            message = "Live eviction round is about to commence! Check bottom housemates.",
                                            delaySeconds = delaySec,
                                        )
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Eviction alarm set for $delaySec seconds!")
                                        }
                                    },
                                    onShowSnackbar = { msg ->
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                    },
                                )
                            }

                            AppTab.PREDICTIONS -> {
                                FanPredictionLeagueContent(
                                    fanScore = fanScore,
                                    predictions = predictions,
                                    onSelectAnswer = { predId, chosenOption ->
                                        predictions = predictions.map { p ->
                                            if (p.id == predId) {
                                                val updated = p.copy(userSelectedOption = chosenOption)
                                                repository.savePredictionAnswer(predId, chosenOption)
                                                updated
                                            } else p
                                        }
                                        val newScore = fanScore + 50
                                        fanScore = newScore
                                        repository.saveFanScore(newScore)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Prediction locked! +50 Fan Points earned 🏆")
                                        }
                                    },
                                    onResetPredictions = {
                                        predictions = SamplePredictions.getInitialPredictions()
                                        predictions.forEach { p -> repository.savePredictionAnswer(p.id, "") }
                                        scope.launch { snackbarHostState.showSnackbar("Predictions reset.") }
                                    },
                                )
                            }

                            AppTab.REMINDERS -> {
                                NotesScreenContent(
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
                                        scope.launch { snackbarHostState.showSnackbar("Note deleted") }
                                    },
                                    onNotifyNow = { task ->
                                        notifier.sendNotification(
                                            title = "⏰ ${task.title}",
                                            message = task.description.ifBlank { "Reminder for category: ${task.category}" },
                                        )
                                        scope.launch { snackbarHostState.showSnackbar("Immediate notification sent!") }
                                    },
                                    onAddQuickPreset = { title, desc, cat, delay ->
                                        val newId = "task_quick_${Random.nextLong(100000, 999999)}"
                                        val newTask = NoteTask(
                                            id = newId,
                                            title = title,
                                            description = desc,
                                            category = cat,
                                            isCompleted = false,
                                            createdAtMillis = 0L,
                                            timerDelaySeconds = delay,
                                            isAlarmScheduled = true,
                                        )
                                        val updatedTasks = tasks + newTask
                                        tasks = updatedTasks
                                        repository.saveNotes(updatedTasks)
                                        notifier.scheduleAlarm(newId, title, desc, delay)
                                        scope.launch { snackbarHostState.showSnackbar("Preset added & alarm scheduled for ${delay}s!") }
                                    },
                                )
                            }
                        }
                    }
                }
            }

            // --- Add / Edit Note Dialog ---
            if (showAddEditDialog) {
                AlertDialog(
                    onDismissRequest = { showAddEditDialog = false },
                    title = { Text(if (editingTaskId == null) "Create Show Note & Alarm" else "Edit Show Note") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = taskTitle,
                                onValueChange = { taskTitle = it },
                                label = { Text("Title / Alert Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )

                            OutlinedTextField(
                                value = taskDescription,
                                onValueChange = { taskDescription = it },
                                label = { Text("Details / Discussion Notes") },
                                modifier = Modifier.fillMaxWidth(),
                            )

                            Text("Category", style = MaterialTheme.typography.bodySmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Eviction Alert", "Show Note", "Nomination Watch").forEach { cat ->
                                    FilterChip(
                                        selected = taskCategory == cat,
                                        onClick = { taskCategory = cat },
                                        label = { Text(cat, fontSize = 11.sp) },
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = enableAlarm,
                                    onCheckedChange = { enableAlarm = it },
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Schedule System Notification Alarm")
                            }

                            if (enableAlarm) {
                                Text("Timer Delay", style = MaterialTheme.typography.bodySmall)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(listOf(10, 30, 60, 300, 900, 3600)) { seconds ->
                                        val label = when {
                                            seconds < 60 -> "${seconds}s"
                                            seconds < 3600 -> "${seconds / 60}m"
                                            else -> "${seconds / 3600}h"
                                        }
                                        FilterChip(
                                            selected = selectedTimerSeconds == seconds,
                                            onClick = { selectedTimerSeconds = seconds },
                                            label = { Text(label) },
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
                                    val idToUse = editingTaskId ?: "task_${Random.nextLong(100000, 999999)}"
                                    val newTask = NoteTask(
                                        id = idToUse,
                                        title = taskTitle,
                                        description = taskDescription,
                                        category = taskCategory,
                                        isCompleted = false,
                                        createdAtMillis = 0L,
                                        timerDelaySeconds = if (enableAlarm) selectedTimerSeconds else 0,
                                        isAlarmScheduled = enableAlarm,
                                    )

                                    val updatedList = if (editingTaskId == null) {
                                        tasks + newTask
                                    } else {
                                        tasks.map { if (it.id == editingTaskId) newTask else it }
                                    }

                                    tasks = updatedList
                                    repository.saveNotes(updatedList)

                                    if (enableAlarm) {
                                        notifier.scheduleAlarm(
                                            id = idToUse,
                                            title = taskTitle,
                                            message = taskDescription.ifBlank { "Show reminder alert triggered!" },
                                            delaySeconds = selectedTimerSeconds,
                                        )
                                    } else {
                                        notifier.cancelAlarm(idToUse)
                                    }

                                    showAddEditDialog = false
                                }
                            },
                        ) {
                            Text("Save Note")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showAddEditDialog = false }) {
                            Text("Cancel")
                        }
                    },
                )
            }

            // --- Control Center & Preferences Dialog ---
            if (showControlCenterDialog) {
                AlertDialog(
                    onDismissRequest = { showControlCenterDialog = false },
                    title = { Text("⚙️ Settings & Data Control") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                ),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Anti-Bot Verification", fontWeight = FontWeight.Bold)
                                        Text(
                                            "Biometric & OTP challenge before voting",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Switch(
                                        checked = isStrictMode,
                                        onCheckedChange = { checked ->
                                            isStrictMode = checked
                                            securityManager.isStrictModeEnabled = checked
                                        },
                                    )
                                }
                            }

                            Text("App Theme Mode", fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                ThemeMode.entries.forEach { mode ->
                                    FilterChip(
                                        selected = currentThemeMode == mode.name,
                                        onClick = {
                                            currentThemeMode = mode.name
                                            repository.saveThemeMode(mode.name)
                                        },
                                        label = { Text("${mode.icon} ${mode.title}", fontSize = 11.sp) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }

                            Text("Data Actions", fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        repository.resetDailyVotes()
                                        dailyVotesRemaining = repository.loadDailyVotesRemaining()
                                        scope.launch { snackbarHostState.showSnackbar("Votes reset to 10!") }
                                    },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Reset Quota", fontSize = 11.sp)
                                }

                                OutlinedButton(
                                    onClick = {
                                        repository.resetAllData()
                                        contestants = repository.loadContestants()
                                        dailyVotesRemaining = repository.loadDailyVotesRemaining()
                                        userVoteHistory = repository.loadUserVoteHistory()
                                        tasks = repository.loadNotes()
                                        fanScore = repository.loadFanScore()
                                        scope.launch { snackbarHostState.showSnackbar("All app data reset to baseline!") }
                                    },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Full Reset 🔄", fontSize = 11.sp)
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(onClick = { showControlCenterDialog = false }) {
                            Text("Done")
                        }
                    },
                )
            }

            // --- Phase 4: Verification Challenge Dialog ---
            val challenge = activeChallenge
            val contestantToVote = pendingVoteContestant
            if (challenge != null && contestantToVote != null) {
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
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                "To prevent bot script manipulation, please authenticate to confirm vote for ${contestantToVote.name}.",
                                style = MaterialTheme.typography.bodyMedium,
                            )

                            if (challenge.method == VerificationMethod.BIOMETRIC) {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    ),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text("👆", fontSize = 42.sp)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            "Biometric Sensor Active",
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        )
                                        Text(
                                            "Touch fingerprint sensor or face unlock",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                        )
                                    }
                                }
                            } else {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    ),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text(
                                            "Your Verification OTP Code:",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        )
                                        Text(
                                            challenge.generatedOtpCode,
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.secondary,
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = otpInput,
                                    onValueChange = {
                                        otpInput = it
                                        otpError = ""
                                    },
                                    label = { Text("Enter 6-Digit OTP Code") },
                                    singleLine = true,
                                    isError = otpError.isNotBlank(),
                                    modifier = Modifier.fillMaxWidth(),
                                )

                                if (otpError.isNotBlank()) {
                                    Text(
                                        otpError,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {
                        if (challenge.method == VerificationMethod.BIOMETRIC) {
                            Button(
                                onClick = {
                                    securityManager.requestBiometricAuth(
                                        contestantName = contestantToVote.name,
                                        onSuccess = {
                                            executeConfirmedVote(contestantToVote)
                                            activeChallenge = null
                                            pendingVoteContestant = null
                                        },
                                        onError = { err ->
                                            scope.launch { snackbarHostState.showSnackbar("Biometric Error: $err") }
                                        },
                                    )
                                },
                            ) {
                                Text("Scan Biometrics 🔒")
                            }
                        } else {
                            Button(
                                onClick = {
                                    if (otpInput.trim() == challenge.generatedOtpCode) {
                                        executeConfirmedVote(contestantToVote)
                                        activeChallenge = null
                                        pendingVoteContestant = null
                                    } else {
                                        otpError = "Incorrect OTP code. Try again."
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
                                if (challenge.method == VerificationMethod.BIOMETRIC) {
                                    activeChallenge = securityManager.generateOtpChallenge(contestantToVote.name)
                                } else {
                                    activeChallenge = null
                                    pendingVoteContestant = null
                                }
                            },
                        ) {
                            Text(if (challenge.method == VerificationMethod.BIOMETRIC) "Use OTP Code 📱" else "Cancel")
                        }
                    },
                )
            }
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
    searchQuery: String,
    sortOption: String,
    syncLogs: List<SyncAuditLog>,
    isStrictMode: Boolean,
    onFilterChange: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSortOptionChange: (String) -> Unit,
    onVote: (Contestant) -> Unit,
    onResetVotes: () -> Unit,
    onReaction: (Contestant, String) -> Unit,
    onScheduleVotingDeadlineAlarm: (Int) -> Unit,
) {
    val totalVotes = contestants.sumOf { it.votes }.coerceAtLeast(1)

    // Filter by Nominated/Safe + Search Query
    val filteredContestants = contestants.filter { contestant ->
        val matchesFilter = when (activeFilter) {
            "Nominated" -> contestant.isNominated
            "Safe" -> !contestant.isNominated
            else -> true
        }
        val matchesSearch = searchQuery.isBlank() ||
            contestant.name.contains(searchQuery, ignoreCase = true) ||
            contestant.alias.contains(searchQuery, ignoreCase = true) ||
            contestant.profession.contains(searchQuery, ignoreCase = true)

        matchesFilter && matchesSearch
    }

    // Sort Contestants
    val sortedContestants = when (sortOption) {
        "Name 🔤" -> filteredContestants.sortedBy { it.name }
        "Risk ⚠️" -> filteredContestants.sortedWith(compareBy({ !it.isNominated }, { it.votes }))
        "Hype 🔥" -> filteredContestants.sortedByDescending { it.hypeCount + it.loveCount + it.winnerCount }
        else -> filteredContestants.sortedByDescending { it.votes }
    }

    val selectedContestant = sortedContestants.firstOrNull { it.id == selectedContestantId }
        ?: sortedContestants.firstOrNull()

    if (isExpandedScreen) {
        // Multi-Pane Two-Column Layout for Desktop / Tablets / Unfolded Foldables
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Left Pane: Contestant List & Quick Actions (takes 58% of screen)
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

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    label = { Text("Search housemates by name or alias...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(8.dp))

                FilterAndSortControls(
                    contestants = contestants,
                    activeFilter = activeFilter,
                    activeSort = sortOption,
                    onFilterChange = onFilterChange,
                    onSortChange = onSortOptionChange,
                )

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(sortedContestants, key = { it.id }) { contestant ->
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
                            onReaction = { type -> onReaction(contestant, type) },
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
                        onReaction = { type -> onReaction(selectedContestant, type) },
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
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    label = { Text("Search housemates...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                FilterAndSortControls(
                    contestants = contestants,
                    activeFilter = activeFilter,
                    activeSort = sortOption,
                    onFilterChange = onFilterChange,
                    onSortChange = onSortOptionChange,
                )
            }

            items(sortedContestants, key = { it.id }) { contestant ->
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
                    onReaction = { type -> onReaction(contestant, type) },
                )
            }
        }
    }
}

@Composable
fun FilterAndSortControls(
    contestants: List<Contestant>,
    activeFilter: String,
    activeSort: String,
    onFilterChange: (String) -> Unit,
    onSortChange: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("All", "Nominated", "Safe")) { filter ->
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

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(listOf("Votes 📈", "Name 🔤", "Risk ⚠️", "Hype 🔥")) { sort ->
                FilterChip(
                    selected = activeSort == sort,
                    onClick = { onSortChange(sort) },
                    label = { Text(sort, fontSize = 11.sp) },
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
fun ContestantVotingCard(
    contestant: Contestant,
    votePercentage: Float,
    userVotes: Int,
    canVote: Boolean,
    isSelected: Boolean,
    onCardClick: () -> Unit,
    onVote: () -> Unit,
    onReaction: (String) -> Unit,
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

            Spacer(modifier = Modifier.height(10.dp))

            // Live Fan Reactions Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AssistChip(
                    onClick = { onReaction("hype") },
                    label = { Text("🔥 ${contestant.hypeCount}", fontSize = 11.sp) },
                )
                AssistChip(
                    onClick = { onReaction("love") },
                    label = { Text("💖 ${contestant.loveCount}", fontSize = 11.sp) },
                )
                AssistChip(
                    onClick = { onReaction("winner") },
                    label = { Text("👑 ${contestant.winnerCount}", fontSize = 11.sp) },
                )

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = onVote,
                    enabled = canVote,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    Text(if (contestant.isNominated) "Vote 🗳️" else "Safe", fontSize = 12.sp)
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
    onReaction: (String) -> Unit,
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

            Spacer(modifier = Modifier.height(14.dp))

            Text("Fan Live Hype & Reactions", fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onReaction("hype") },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("🔥 ${contestant.hypeCount} Hype", fontSize = 12.sp)
                }
                Button(
                    onClick = { onReaction("love") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63)),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("💖 ${contestant.loveCount} Support", fontSize = 12.sp)
                }
                Button(
                    onClick = { onReaction("winner") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB300)),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("👑 ${contestant.winnerCount} Crown", fontSize = 12.sp)
                }
            }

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

            Button(
                onClick = onVote,
                enabled = canVote,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                ),
            ) {
                Text(if (contestant.isNominated) "Cast Official Vote 🗳️" else "Housemate Immune")
            }
        }
    }
}

@Composable
fun LeaderboardScreenContent(
    contestants: List<Contestant>,
    onReaction: (Contestant, String) -> Unit,
    onScheduleEvictionAlert: (Int) -> Unit,
    onShowSnackbar: (String) -> Unit,
) {
    val totalVotes = contestants.sumOf { it.votes }.coerceAtLeast(1)
    val sortedContestants = contestants.sortedByDescending { it.votes }
    val bottomTwoNominated = sortedContestants.filter { it.isNominated }.takeLast(2)

    var simulatedBoostVotes by rememberSaveable { mutableFloatStateOf(0f) }
    var selectedSimulatedContestantId by rememberSaveable {
        mutableStateOf(bottomTwoNominated.firstOrNull()?.id ?: sortedContestants.firstOrNull()?.id ?: "")
    }

    // Compute simulated vote standings
    val simulatedContestants = contestants.map { c ->
        if (c.id == selectedSimulatedContestantId) {
            c.copy(votes = c.votes + simulatedBoostVotes.toInt())
        } else c
    }.sortedByDescending { it.votes }

    val simulatedTotalVotes = simulatedContestants.sumOf { it.votes }.coerceAtLeast(1)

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

        // --- Interactive Eviction Danger Zone Simulator ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "🧪 Eviction What-If Simulator",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Badge(containerColor = MaterialTheme.colorScheme.secondary) {
                            Text("Interactive", color = Color.White, fontSize = 10.sp)
                        }
                    }

                    Text(
                        "Simulate adding fan votes to see how housemate rank & danger zone shifts!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(contestants.filter { it.isNominated }) { c ->
                            FilterChip(
                                selected = selectedSimulatedContestantId == c.id,
                                onClick = {
                                    selectedSimulatedContestantId = c.id
                                },
                                label = { Text("${c.avatarEmoji} ${c.name}", fontSize = 11.sp) },
                            )
                        }
                    }

                    val simContestant = contestants.firstOrNull { it.id == selectedSimulatedContestantId }
                    if (simContestant != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Simulating +${simulatedBoostVotes.toInt()} votes for ${simContestant.name}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Slider(
                            value = simulatedBoostVotes,
                            onValueChange = { simulatedBoostVotes = it },
                            valueRange = 0f..10000f,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        TextButton(
                            onClick = {
                                val top1 = simulatedContestants.firstOrNull()?.name ?: ""
                                val summary = "BigBoss Standings Update: #1 $top1 with ${simulatedContestants.firstOrNull()?.votes} votes! Total: $simulatedTotalVotes"
                                onShowSnackbar("Summary copied: $summary")
                            },
                        ) {
                            Text("📋 Export Standing Summary", fontSize = 12.sp)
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

        items(simulatedContestants) { contestant ->
            val rank = simulatedContestants.indexOf(contestant) + 1
            val percentage = (contestant.votes.toFloat() / simulatedTotalVotes.toFloat())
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

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            AssistChip(
                                onClick = { onReaction(contestant, "hype") },
                                label = { Text("🔥 ${contestant.hypeCount}", fontSize = 10.sp) },
                            )
                            AssistChip(
                                onClick = { onReaction(contestant, "love") },
                                label = { Text("💖 ${contestant.loveCount}", fontSize = 10.sp) },
                            )
                            AssistChip(
                                onClick = { onReaction(contestant, "winner") },
                                label = { Text("👑 ${contestant.winnerCount}", fontSize = 10.sp) },
                            )
                        }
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
            "Eviction Alert" -> task.category == "Eviction Alert"
            "Show Note" -> task.category == "Show Note"
            "Nomination Watch" -> task.category == "Nomination Watch"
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
                items(listOf("All", "Active", "Alarms", "Eviction Alert", "Show Note", "Nomination Watch", "Completed")) { tab ->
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
    val answeredCount = predictions.count { it.userSelectedOption != null }
    val totalPredictions = predictions.size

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
                            "Tier: 🌟 Rising Analyst (Rank #6) • 🔥 3 Win Streak",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        TextButton(onClick = onResetPredictions) {
                            Text("Reset Answers", fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        "Answered $answeredCount of $totalPredictions predictions",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { if (totalPredictions > 0) answeredCount.toFloat() / totalPredictions.toFloat() else 0f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = MaterialTheme.colorScheme.secondary,
                    )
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
                        Column(modifier = Modifier.weight(1f)) {
                            Badge(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                                Text(prediction.category, color = MaterialTheme.colorScheme.onPrimaryContainer, fontSize = 10.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                prediction.question,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(fan.name, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Badge(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                                Text("🔥 ${fan.winStreak} Streak", color = MaterialTheme.colorScheme.onSecondaryContainer, fontSize = 10.sp)
                            }
                        }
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
