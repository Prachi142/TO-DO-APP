package com.example.to_do_app.data

import android.content.Context
import com.example.to_do_app.model.DueBucket
import com.example.to_do_app.model.EnergyLevel
import com.example.to_do_app.model.Priority
import com.example.to_do_app.model.SubTask
import com.example.to_do_app.model.TaskCategory
import com.example.to_do_app.model.TaskItem
import com.example.to_do_app.model.UserStats
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class PersistedAppState(
    val tasks: List<TaskItem>,
    val stats: UserStats,
    val darkModeOverride: Boolean?
)

/**
 * Lightweight local persistence backed by SharedPreferences + JSON.
 * No extra third-party serialization dependencies required.
 */
class TaskRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): PersistedAppState {
        val initialized = prefs.getBoolean(KEY_INITIALIZED, false)
        val tasks = if (!initialized) {
            sampleTasks().also {
                saveTasks(it)
                prefs.edit().putBoolean(KEY_INITIALIZED, true).apply()
            }
        } else {
            readTasks()
        }

        val stats = UserStats(
            totalXp = prefs.getInt(KEY_XP, if (!initialized) 85 else 0),
            currentStreak = prefs.getInt(KEY_STREAK, if (!initialized) 3 else 0),
            lastCompletedDate = prefs.getString(KEY_LAST_DATE, "") ?: "",
            totalFocusMinutes = prefs.getInt(KEY_FOCUS_MINUTES, if (!initialized) 25 else 0),
            totalTasksCompleted = prefs.getInt(KEY_TOTAL_DONE, if (!initialized) 4 else 0)
        )

        val darkModeOverride = when (prefs.getInt(KEY_DARK_MODE, -1)) {
            1 -> true
            0 -> false
            else -> null
        }

        return PersistedAppState(
            tasks = tasks,
            stats = stats,
            darkModeOverride = darkModeOverride
        )
    }

    fun saveTasks(tasks: List<TaskItem>) {
        val jsonArray = JSONArray()
        tasks.forEach { task ->
            val obj = JSONObject().apply {
                put("id", task.id)
                put("title", task.title)
                put("notes", task.notes)
                put("category", task.category.name)
                put("priority", task.priority.name)
                put("energy", task.energy.name)
                put("due", task.due.name)
                put("isCompleted", task.isCompleted)
                put("isPinned", task.isPinned)
                put("focusMinutes", task.focusMinutes)
                put("createdAt", task.createdAt)
                if (task.completedAt != null) put("completedAt", task.completedAt)

                val subArray = JSONArray()
                task.subtasks.forEach { sub ->
                    subArray.put(
                        JSONObject().apply {
                            put("id", sub.id)
                            put("title", sub.title)
                            put("isDone", sub.isDone)
                        }
                    )
                }
                put("subtasks", subArray)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString(KEY_TASKS, jsonArray.toString()).apply()
    }

    fun saveStats(stats: UserStats) {
        prefs.edit()
            .putInt(KEY_XP, stats.totalXp)
            .putInt(KEY_STREAK, stats.currentStreak)
            .putString(KEY_LAST_DATE, stats.lastCompletedDate)
            .putInt(KEY_FOCUS_MINUTES, stats.totalFocusMinutes)
            .putInt(KEY_TOTAL_DONE, stats.totalTasksCompleted)
            .apply()
    }

    fun saveDarkModeOverride(darkMode: Boolean?) {
        val value = when (darkMode) {
            true -> 1
            false -> 0
            null -> -1
        }
        prefs.edit().putInt(KEY_DARK_MODE, value).apply()
    }

    private fun readTasks(): List<TaskItem> {
        val raw = prefs.getString(KEY_TASKS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val subArray = obj.optJSONArray("subtasks") ?: JSONArray()
                    val subtasks = buildList {
                        for (j in 0 until subArray.length()) {
                            val s = subArray.getJSONObject(j)
                            add(
                                SubTask(
                                    id = s.optString("id"),
                                    title = s.optString("title"),
                                    isDone = s.optBoolean("isDone", false)
                                )
                            )
                        }
                    }
                    add(
                        TaskItem(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            notes = obj.optString("notes", ""),
                            category = enumOrDefault(obj.optString("category"), TaskCategory.PERSONAL),
                            priority = enumOrDefault(obj.optString("priority"), Priority.NORMAL),
                            energy = enumOrDefault(obj.optString("energy"), EnergyLevel.MEDIUM),
                            due = enumOrDefault(obj.optString("due"), DueBucket.TODAY),
                            isCompleted = obj.optBoolean("isCompleted", false),
                            isPinned = obj.optBoolean("isPinned", false),
                            subtasks = subtasks,
                            focusMinutes = obj.optInt("focusMinutes", 0),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                            completedAt = if (obj.has("completedAt")) obj.optLong("completedAt") else null
                        )
                    )
                }
            }
        }.getOrElse { emptyList() }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(value: String, fallback: T): T =
        runCatching { enumValueOf<T>(value) }.getOrDefault(fallback)

    companion object {
        private const val PREFS_NAME = "flow_todo_prefs"
        private const val KEY_INITIALIZED = "initialized_v2"
        private const val KEY_TASKS = "tasks_json"
        private const val KEY_XP = "user_xp"
        private const val KEY_STREAK = "user_streak"
        private const val KEY_LAST_DATE = "user_last_date"
        private const val KEY_FOCUS_MINUTES = "user_focus_minutes"
        private const val KEY_TOTAL_DONE = "user_total_done"
        private const val KEY_DARK_MODE = "dark_mode_override"

        fun todayStamp(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)

        fun yesterdayStamp(): String = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -1)
        }.let { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(it.time) }

        fun sampleTasks(): List<TaskItem> {
            val now = System.currentTimeMillis()
            return listOf(
                TaskItem(
                    id = "sample-1",
                    title = "Ship presentation deck for sprint review",
                    notes = "Keep slides concise and highlight key milestones.",
                    category = TaskCategory.WORK,
                    priority = Priority.URGENT,
                    energy = EnergyLevel.HIGH,
                    due = DueBucket.TODAY,
                    isPinned = true,
                    focusMinutes = 25,
                    subtasks = listOf(
                        SubTask(id = "sub-1", title = "Update metrics chart", isDone = true),
                        SubTask(id = "sub-2", title = "Add demo screenshots", isDone = true),
                        SubTask(id = "sub-3", title = "Run 5-min dry run", isDone = false)
                    ),
                    createdAt = now - 5_000_000
                ),
                TaskItem(
                    id = "sample-2",
                    title = "Evening 30-min run in the park",
                    notes = "Stretch for 5 minutes before heading out.",
                    category = TaskCategory.HEALTH,
                    priority = Priority.HIGH,
                    energy = EnergyLevel.MEDIUM,
                    due = DueBucket.TODAY,
                    createdAt = now - 4_000_000
                ),
                TaskItem(
                    id = "sample-3",
                    title = "Practice Jetpack Compose animations",
                    notes = "Experiment with spring specs and shared bounds.",
                    category = TaskCategory.STUDY,
                    priority = Priority.NORMAL,
                    energy = EnergyLevel.HIGH,
                    due = DueBucket.TOMORROW,
                    subtasks = listOf(
                        SubTask(id = "sub-4", title = "Try animateContentSize", isDone = true),
                        SubTask(id = "sub-5", title = "Build custom Canvas loader", isDone = false)
                    ),
                    createdAt = now - 3_000_000
                ),
                TaskItem(
                    id = "sample-4",
                    title = "Pick up coffee beans & groceries",
                    notes = "Whole grain bread, oats, berries, oat milk.",
                    category = TaskCategory.ERRANDS,
                    priority = Priority.LOW,
                    energy = EnergyLevel.LOW,
                    due = DueBucket.TODAY,
                    createdAt = now - 2_000_000
                ),
                TaskItem(
                    id = "sample-5",
                    title = "Clear inbox & reply to family",
                    notes = "",
                    category = TaskCategory.PERSONAL,
                    priority = Priority.NORMAL,
                    energy = EnergyLevel.LOW,
                    due = DueBucket.TODAY,
                    isCompleted = true,
                    createdAt = now - 6_000_000,
                    completedAt = now - 1_000_000
                )
            )
        }
    }
}
