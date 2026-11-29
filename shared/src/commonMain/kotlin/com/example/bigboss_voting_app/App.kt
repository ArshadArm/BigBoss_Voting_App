package com.example.bigboss_voting_app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()

        var selectedTab by remember { mutableStateOf(AppTab.VOTING) }
        var contestants by remember { mutableStateOf(SampleContestants.getInitialContestants()) }
        var dailyVotesRemaining by remember { mutableIntStateOf(10) }
        var userVoteHistory by remember { mutableStateOf(mapOf<String, Int>()) }

        var tasks by remember {
            mutableStateOf(
                listOf(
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
                ),
            )
        }

        var showAddEditDialog by remember { mutableStateOf(false) }
        var editingTask by remember { mutableStateOf<NoteTask?>(null) }
        var taskTitle by remember { mutableStateOf("") }
        var taskDescription by remember { mutableStateOf("") }
        var taskCategory by remember { mutableStateOf("Show Note") }
        var selectedTimerSeconds by remember { mutableIntStateOf(10) }
        var enableAlarm by remember { mutableStateOf(true) }

        var votingFilter by remember { mutableStateOf("All") }
        var taskSearchQuery by remember { mutableStateOf("") }
        var taskFilterTab by remember { mutableStateOf("All") }

        fun openCreateDialog() {
            editingTask = null
            taskTitle = ""
            taskDescription = ""
            taskCategory = "Show Note"
            selectedTimerSeconds = 10
            enableAlarm = true
            showAddEditDialog = true
        }

        fun openEditDialog(task: NoteTask) {
            editingTask = task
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

        Scaffold(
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
                            }
                            Text(
                                "Multiplatform Voting & Show Companion",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                            )
                        }
                    },
                    actions = {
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
                            Text("🔔", fontSize = 20.sp)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                )
            },
            bottomBar = {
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
                        VotingScreenContent(
                            contestants = contestants,
                            dailyVotesRemaining = dailyVotesRemaining,
                            userVoteHistory = userVoteHistory,
                            activeFilter = votingFilter,
                            onFilterChange = { votingFilter = it },
                            onVote = { contestant ->
                                if (dailyVotesRemaining > 0) {
                                    dailyVotesRemaining -= 1
                                    userVoteHistory = userVoteHistory.toMutableMap().apply {
                                        put(contestant.id, (get(contestant.id) ?: 0) + 1)
                                    }
                                    contestants = contestants.map {
                                        if (it.id == contestant.id) it.copy(votes = it.votes + 1) else it
                                    }
                                    notifier.sendNotification(
                                        title = "Vote Confirmed! 🗳️",
                                        message = "You voted for ${contestant.name}. ($dailyVotesRemaining daily votes left)",
                                    )
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Voted for ${contestant.name}! ($dailyVotesRemaining left today)")
                                    }
                                } else {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Daily vote limit reached! Resets tomorrow.")
                                    }
                                }
                            },
                            onResetVotes = {
                                dailyVotesRemaining = 10
                                scope.launch {
                                    snackbarHostState.showSnackbar("Daily votes reset to 10 for testing.")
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

                    AppTab.REMINDERS -> {
                        NotesScreenContent(
                            tasks = tasks,
                            searchQuery = taskSearchQuery,
                            filterTab = taskFilterTab,
                            onSearchQueryChange = { taskSearchQuery = it },
                            onFilterTabChange = { taskFilterTab = it },
                            onToggleComplete = { task ->
                                tasks = tasks.map {
                                    if (it.id == task.id) it.copy(isCompleted = !it.isCompleted) else it
                                }
                            },
                            onEdit = { openEditDialog(it) },
                            onDelete = { task ->
                                if (task.isAlarmScheduled) {
                                    notifier.cancelAlarm(task.id)
                                }
                                tasks = tasks.filterNot { it.id == task.id }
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
                                tasks = listOf(newTask) + tasks
                                scope.launch {
                                    snackbarHostState.showSnackbar("Added preset: $title with ${delaySec}s alarm!")
                                }
                            },
                        )
                    }
                }
            }
        }

        if (showAddEditDialog) {
            val isEditing = editingTask != null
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
                                val currentId = editingTask?.id
                                    ?: "task_${kotlin.random.Random.nextLong(1000000, 9999999)}"

                                val updatedTask = NoteTask(
                                    id = currentId,
                                    title = taskTitle.trim(),
                                    description = taskDescription.trim(),
                                    category = taskCategory,
                                    isCompleted = editingTask?.isCompleted ?: false,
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
                                } else if (editingTask?.isAlarmScheduled == true) {
                                    notifier.cancelAlarm(currentId)
                                }

                                tasks = if (isEditing) {
                                    tasks.map { if (it.id == currentId) updatedTask else it }
                                } else {
                                    listOf(updatedTask) + tasks
                                }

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

@Composable
fun VotingScreenContent(
    contestants: List<Contestant>,
    dailyVotesRemaining: Int,
    userVoteHistory: Map<String, Int>,
    activeFilter: String,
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
                                "Weekly Eviction Vote",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                "Lines Close: Saturday 11:59 PM",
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

        item {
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

        items(filteredContestants, key = { it.id }) { contestant ->
            val percentage = (contestant.votes.toFloat() / totalVotes.toFloat())
            val userVotesForThis = userVoteHistory[contestant.id] ?: 0

            ContestantVotingCard(
                contestant = contestant,
                votePercentage = percentage,
                userVotes = userVotesForThis,
                canVote = dailyVotesRemaining > 0 && contestant.isNominated,
                onVote = { onVote(contestant) },
                onCheer = { onCheer(contestant) },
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
    onVote: () -> Unit,
    onCheer: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (contestant.isNominated) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            },
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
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
                                Text("$userVotes votes by you", fontSize = 10.sp, color = Color.White)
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
fun LeaderboardScreenContent(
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
                        "Quick Show Alarms & Presets",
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
