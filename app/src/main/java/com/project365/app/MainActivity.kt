package com.project365.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.project365.app.data.HabitItem
import com.project365.app.data.Project365Store
import com.project365.app.ui.screens.*
import com.project365.app.ui.theme.*
import com.project365.app.util.ConfettiOverlay
import java.time.LocalDate
import java.util.UUID

private enum class NavTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    WORKOUT("Tập", Icons.Default.FitnessCenter),
    HABITS("Thói quen", Icons.Default.CheckCircle),
    BODY("Chỉ số", Icons.Default.MonitorWeight),
    FIRE("Giữ lửa", Icons.Default.LocalFireDepartment)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = Project365Store(this)

        setContent {
            Project365Theme {
                var state by remember { mutableStateOf(store.load()) }
                var activeTab by remember { mutableStateOf(NavTab.HOME) }
                var showSettings by remember { mutableStateOf(false) }
                var confettiTrigger by remember { mutableIntStateOf(0) }

                fun updateState(newState: com.project365.app.data.AppState) {
                    state = newState
                    store.save(newState)
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    Scaffold(
                        containerColor = BgDark,
                        topBar = {
                            @OptIn(ExperimentalMaterial3Api::class)
                            TopAppBar(
                                title = {
                                    Text(
                                        text = when (activeTab) {
                                            NavTab.HOME -> "Project 365"
                                            NavTab.WORKOUT -> "Tập luyện"
                                            NavTab.HABITS -> "Thói quen"
                                            NavTab.BODY -> "Chỉ số cơ thể"
                                            NavTab.FIRE -> "Giữ lửa"
                                        },
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                },
                                actions = {
                                    IconButton(onClick = { showSettings = true }) {
                                        Icon(Icons.Default.Settings, contentDescription = "Cài đặt", tint = TextSecondary)
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgDark)
                            )
                        },
                        bottomBar = {
                            NavigationBar(containerColor = CardDark) {
                                NavTab.entries.forEach { tab ->
                                    NavigationBarItem(
                                        selected = activeTab == tab,
                                        onClick = { activeTab = tab },
                                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                                        label = { Text(tab.label, fontSize = 11.sp, maxLines = 1) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = FireOrange,
                                            selectedTextColor = FireOrange,
                                            unselectedIconColor = TextMuted,
                                            unselectedTextColor = TextMuted,
                                            indicatorColor = FireOrange.copy(alpha = 0.14f)
                                        )
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Box(modifier = Modifier.padding(innerPadding)) {
                            when (activeTab) {
                                NavTab.HOME -> HomeScreen(
                                    state = state,
                                    onToggleHabit = { date, habitId ->
                                        val current = state.habitLogs[date] ?: emptySet()
                                        val updated = if (habitId in current) current - habitId else current + habitId
                                        val logs = state.habitLogs.toMutableMap().apply { put(date, updated) }
                                        updateState(state.copy(habitLogs = logs))
                                        if (date == LocalDate.now().toString() && updated.size == state.habits.size && state.habits.isNotEmpty()) {
                                            confettiTrigger++
                                        }
                                    },
                                    onNextQuote = {
                                        updateState(state.copy(quoteIndex = state.quoteIndex + 1))
                                    }
                                )

                                NavTab.WORKOUT -> WorkoutsScreen(
                                    state = state,
                                    onToggleExercise = { exId ->
                                        val map = state.workoutChecks.toMutableMap()
                                        map[exId] = !(map[exId] ?: false)
                                        updateState(state.copy(workoutChecks = map))
                                    },
                                    onUpdateNote = { exId, text ->
                                        val map = state.workoutNotes.toMutableMap()
                                        map[exId] = text
                                        updateState(state.copy(workoutNotes = map))
                                    },
                                    onClearDay = { ids ->
                                        val map = state.workoutChecks.toMutableMap()
                                        ids.forEach { map[it] = false }
                                        updateState(state.copy(workoutChecks = map))
                                    },
                                    onCompleteWorkout = {
                                        updateState(state.copy(totalWorkoutsCompleted = state.totalWorkoutsCompleted + 1))
                                        confettiTrigger++
                                    }
                                )

                                NavTab.HABITS -> HabitsScreen(
                                    state = state,
                                    onToggleHabit = { date, habitId ->
                                        val current = state.habitLogs[date] ?: emptySet()
                                        val updated = if (habitId in current) current - habitId else current + habitId
                                        val logs = state.habitLogs.toMutableMap().apply { put(date, updated) }
                                        updateState(state.copy(habitLogs = logs))
                                        if (updated.size == state.habits.size && state.habits.isNotEmpty()) {
                                            confettiTrigger++
                                        }
                                    },
                                    onAddHabit = { label, cat ->
                                        val item = HabitItem(UUID.randomUUID().toString(), label, cat, isCustom = true)
                                        updateState(state.copy(habits = state.habits + item))
                                    },
                                    onDeleteHabit = { id ->
                                        updateState(state.copy(habits = state.habits.filterNot { it.id == id }))
                                    }
                                )

                                NavTab.BODY -> BodyLogScreen(
                                    state = state,
                                    onAddLog = { entry ->
                                        val prevMax = state.bodyLogs.maxOfOrNull { it.weightKg } ?: 0f
                                        updateState(state.copy(bodyLogs = state.bodyLogs + entry))
                                        if (entry.weightKg > prevMax) {
                                            confettiTrigger++
                                        }
                                    },
                                    onDeleteLog = { id ->
                                        if (state.bodyLogs.size > 1) {
                                            updateState(state.copy(bodyLogs = state.bodyLogs.filterNot { it.id == id }))
                                        }
                                    }
                                )

                                NavTab.FIRE -> KeepFireScreen(
                                    state = state,
                                    onManifestoChange = { text ->
                                        updateState(state.copy(manifesto = text))
                                    },
                                    onTriggerConfetti = { confettiTrigger++ }
                                )
                            }
                        }
                    }

                    ConfettiOverlay(
                        trigger = confettiTrigger,
                        onFinished = { }
                    )

                    if (showSettings) {
                        SettingsDialog(
                            settings = state.settings,
                            exportJsonProvider = { store.exportJson(state) },
                            onSaveSettings = { updateState(state.copy(settings = it)) },
                            onImportJson = { raw ->
                                runCatching {
                                    val imported = store.importJson(raw)
                                    updateState(imported)
                                    true
                                }.getOrDefault(false)
                            },
                            onResetAll = {
                                state = store.reset()
                            },
                            onDismiss = { showSettings = false }
                        )
                    }
                }
            }
        }
    }
}
