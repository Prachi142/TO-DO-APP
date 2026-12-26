package com.example.to_do_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.to_do_app.data.TaskRepository
import com.example.to_do_app.model.TaskItem
import com.example.to_do_app.model.UserStats
import com.example.to_do_app.ui.TodoAppScreen
import com.example.to_do_app.ui.theme.TODOAPPTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var repository: TaskRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        repository = TaskRepository(applicationContext)
        val initial = repository.load()

        setContent {
            val systemDark = isSystemInDarkTheme()
            var darkModeOverride by remember { mutableStateOf(initial.darkModeOverride) }
            val isDark = darkModeOverride ?: systemDark

            val tasks = remember {
                mutableStateListOf<TaskItem>().apply { addAll(initial.tasks) }
            }
            var stats by remember { mutableStateOf(initial.stats) }
            var confettiKey by remember { mutableIntStateOf(0) }

            val snackbarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()
            val haptic = LocalHapticFeedback.current

            fun persistTasks() {
                repository.saveTasks(tasks.toList())
            }

            fun persistStats(updated: UserStats) {
                stats = updated
                repository.saveStats(updated)
            }

            fun awardCompletion(task: TaskItem, extraXp: Int = 0, focusMinutesAdded: Int = 0) {
                val today = TaskRepository.todayStamp()
                val yesterday = TaskRepository.yesterdayStamp()
                val newStreak = when (stats.lastCompletedDate) {
                    today -> stats.currentStreak.coerceAtLeast(1)
                    yesterday -> stats.currentStreak + 1
                    else -> 1
                }
                persistStats(
                    stats.copy(
                        totalXp = stats.totalXp + task.priority.xpReward + extraXp,
                        currentStreak = newStreak,
                        lastCompletedDate = today,
                        totalFocusMinutes = stats.totalFocusMinutes + focusMinutesAdded,
                        totalTasksCompleted = stats.totalTasksCompleted + 1
                    )
                )
            }

            TODOAPPTheme(darkTheme = isDark) {
                TodoAppScreen(
                    tasks = tasks,
                    stats = stats,
                    isDark = isDark,
                    confettiKey = confettiKey,
                    snackbarHostState = snackbarHostState,
                    onToggleDarkMode = {
                        val next = !isDark
                        darkModeOverride = next
                        repository.saveDarkModeOverride(next)
                    },
                    onAddTask = { newTask ->
                        tasks.add(0, newTask)
                        persistTasks()
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    },
                    onUpdateTask = { updated ->
                        val idx = tasks.indexOfFirst { it.id == updated.id }
                        if (idx != -1) {
                            tasks[idx] = updated
                            persistTasks()
                        }
                    },
                    onToggleComplete = { target ->
                        val idx = tasks.indexOfFirst { it.id == target.id }
                        if (idx != -1) {
                            val nowDone = !target.isCompleted
                            tasks[idx] = target.copy(
                                isCompleted = nowDone,
                                completedAt = if (nowDone) System.currentTimeMillis() else null
                            )
                            persistTasks()
                            haptic.performHapticFeedback(
                                if (nowDone) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                            )
                            if (nowDone) {
                                awardCompletion(target)
                                confettiKey += 1
                            }
                        }
                    },
                    onDeleteTasks = { removedList ->
                        if (removedList.isEmpty()) return@TodoAppScreen
                        val snapshot = tasks.toList()
                        val removeIds = removedList.map { it.id }.toSet()
                        tasks.removeAll { it.id in removeIds }
                        persistTasks()
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)

                        scope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            val label = if (removedList.size == 1) {
                                "Deleted \"${removedList.first().title.take(22)}\""
                            } else {
                                "Deleted ${removedList.size} tasks"
                            }
                            val result = snackbarHostState.showSnackbar(
                                message = label,
                                actionLabel = "Undo",
                                duration = SnackbarDuration.Short
                            )
                            if (result == SnackbarResult.ActionPerformed) {
                                tasks.clear()
                                tasks.addAll(snapshot)
                                persistTasks()
                            }
                        }
                    },
                    onFocusComplete = { target, minutes, markDone ->
                        val idx = tasks.indexOfFirst { it.id == target.id }
                        if (idx != -1) {
                            val updated = target.copy(
                                focusMinutes = target.focusMinutes + minutes,
                                isCompleted = if (markDone) true else target.isCompleted,
                                completedAt = if (markDone) System.currentTimeMillis() else target.completedAt
                            )
                            tasks[idx] = updated
                            persistTasks()
                        }
                        if (markDone && !target.isCompleted) {
                            awardCompletion(target, extraXp = 25, focusMinutesAdded = minutes)
                        } else {
                            persistStats(
                                stats.copy(
                                    totalXp = stats.totalXp + 25,
                                    totalFocusMinutes = stats.totalFocusMinutes + minutes
                                )
                            )
                        }
                        confettiKey += 1
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                message = "Focus complete! +25 XP earned",
                                duration = SnackbarDuration.Short
                            )
                        }
                    }
                )
            }
        }
    }
}
