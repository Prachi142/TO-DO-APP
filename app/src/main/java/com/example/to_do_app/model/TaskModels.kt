package com.example.to_do_app.model

import androidx.compose.ui.graphics.Color
import java.util.UUID

enum class Priority(
    val label: String,
    val shortLabel: String,
    val weight: Int,
    val xpReward: Int,
    val colorLight: Color,
    val colorDark: Color
) {
    LOW("Low", "Low", 1, 10, Color(0xFF64748B), Color(0xFF94A3B8)),
    NORMAL("Normal", "Norm", 2, 15, Color(0xFF5B5CE6), Color(0xFF8B8DF8)),
    HIGH("High", "High", 3, 25, Color(0xFFD97706), Color(0xFFFBBF24)),
    URGENT("Urgent", "ASAP", 4, 40, Color(0xFFDC2626), Color(0xFFF87171));

    fun accentColor(isDark: Boolean): Color = if (isDark) colorDark else colorLight
}

enum class TaskCategory(
    val label: String,
    val tag: String,
    val colorLight: Color,
    val colorDark: Color
) {
    WORK("Work", "work", Color(0xFF4F46E5), Color(0xFF818CF8)),
    PERSONAL("Personal", "personal", Color(0xFF0D9488), Color(0xFF2DD4BF)),
    HEALTH("Health", "health", Color(0xFFE11D48), Color(0xFFFB7185)),
    STUDY("Study", "study", Color(0xFF7C3AED), Color(0xFFA78BFA)),
    ERRANDS("Errands", "errands", Color(0xFFEA580C), Color(0xFFFB923C));

    fun accentColor(isDark: Boolean): Color = if (isDark) colorDark else colorLight
}

enum class EnergyLevel(
    val label: String,
    val dots: Int,
    val colorLight: Color,
    val colorDark: Color
) {
    LOW("Chill", 1, Color(0xFF059669), Color(0xFF34D399)),
    MEDIUM("Steady", 2, Color(0xFF2563EB), Color(0xFF60A5FA)),
    HIGH("Deep", 3, Color(0xFF9333EA), Color(0xFFC084FC));

    fun accentColor(isDark: Boolean): Color = if (isDark) colorDark else colorLight
}

enum class DueBucket(val label: String, val tag: String, val order: Int) {
    TODAY("Today", "today", 0),
    TOMORROW("Tomorrow", "tomorrow", 1),
    THIS_WEEK("This week", "week", 2),
    ANYTIME("Anytime", "anytime", 3)
}

enum class TaskFilter(val label: String) {
    ALL("All"),
    ACTIVE("Active"),
    TODAY("Today"),
    PINNED("Pinned"),
    DONE("Done")
}

enum class TaskSort(val label: String) {
    SMART("Smart"),
    PRIORITY("Priority"),
    DUE("Due date"),
    NEWEST("Newest"),
    ALPHABETICAL("A–Z")
}

data class SubTask(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val isDone: Boolean = false
)

data class TaskItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val notes: String = "",
    val category: TaskCategory = TaskCategory.PERSONAL,
    val priority: Priority = Priority.NORMAL,
    val energy: EnergyLevel = EnergyLevel.MEDIUM,
    val due: DueBucket = DueBucket.TODAY,
    val isCompleted: Boolean = false,
    val isPinned: Boolean = false,
    val subtasks: List<SubTask> = emptyList(),
    val focusMinutes: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
) {
    val completedSubtaskCount: Int
        get() = subtasks.count { it.isDone }

    val subtaskProgress: Float
        get() = if (subtasks.isEmpty()) 0f else completedSubtaskCount.toFloat() / subtasks.size.toFloat()
}

data class UserStats(
    val totalXp: Int = 0,
    val currentStreak: Int = 1,
    val lastCompletedDate: String = "",
    val totalFocusMinutes: Int = 0,
    val totalTasksCompleted: Int = 0
) {
    val level: Int
        get() = (totalXp / XP_PER_LEVEL) + 1

    val xpInCurrentLevel: Int
        get() = totalXp % XP_PER_LEVEL

    val levelProgress: Float
        get() = xpInCurrentLevel.toFloat() / XP_PER_LEVEL.toFloat()

    val levelTitle: String
        get() = when {
            level >= 15 -> "Flow Master"
            level >= 10 -> "Zen Finisher"
            level >= 7 -> "Momentum Pro"
            level >= 4 -> "Task Driver"
            level >= 2 -> "Rising Maker"
            else -> "Starter"
        }

    companion object {
        const val XP_PER_LEVEL = 120
    }
}

data class ParsedQuickInput(
    val cleanTitle: String,
    val category: TaskCategory?,
    val priority: Priority?,
    val due: DueBucket?,
    val energy: EnergyLevel?,
    val isPinned: Boolean
) {
    val hasDetectedTags: Boolean
        get() = category != null || priority != null || due != null || energy != null || isPinned
}

/**
 * Parses lightweight inline smart tags from the quick-add input bar:
 * - #work, #personal, #health, #study, #errands
 * - !urgent / !asap, !high, !normal, !low
 * - @today, @tomorrow, @week, @anytime
 * - ~low / ~chill, ~med / ~steady, ~high / ~deep
 * - *pin / !pin
 */
fun parseQuickInput(raw: String): ParsedQuickInput {
    var category: TaskCategory? = null
    var priority: Priority? = null
    var due: DueBucket? = null
    var energy: EnergyLevel? = null
    var isPinned = false

    val keptTokens = mutableListOf<String>()
    raw.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.forEach { token ->
        val lower = token.lowercase()
        when {
            lower == "#work" || lower == "#job" -> category = TaskCategory.WORK
            lower == "#personal" || lower == "#life" -> category = TaskCategory.PERSONAL
            lower == "#health" || lower == "#gym" || lower == "#fitness" -> category = TaskCategory.HEALTH
            lower == "#study" || lower == "#learn" || lower == "#read" -> category = TaskCategory.STUDY
            lower == "#errands" || lower == "#shop" || lower == "#home" -> category = TaskCategory.ERRANDS
            lower == "!urgent" || lower == "!asap" || lower == "!!!" -> priority = Priority.URGENT
            lower == "!high" || lower == "!!" -> priority = Priority.HIGH
            lower == "!normal" || lower == "!med" -> priority = Priority.NORMAL
            lower == "!low" -> priority = Priority.LOW
            lower == "@today" || lower == "@tod" -> due = DueBucket.TODAY
            lower == "@tomorrow" || lower == "@tmr" || lower == "@tom" -> due = DueBucket.TOMORROW
            lower == "@week" || lower == "@soon" -> due = DueBucket.THIS_WEEK
            lower == "@anytime" || lower == "@later" -> due = DueBucket.ANYTIME
            lower == "~low" || lower == "~chill" -> energy = EnergyLevel.LOW
            lower == "~med" || lower == "~steady" -> energy = EnergyLevel.MEDIUM
            lower == "~high" || lower == "~deep" -> energy = EnergyLevel.HIGH
            lower == "*pin" || lower == "!pin" || lower == "#pin" -> isPinned = true
            else -> keptTokens.add(token)
        }
    }

    return ParsedQuickInput(
        cleanTitle = keptTokens.joinToString(" ").trim(),
        category = category,
        priority = priority,
        due = due,
        energy = energy,
        isPinned = isPinned
    )
}
