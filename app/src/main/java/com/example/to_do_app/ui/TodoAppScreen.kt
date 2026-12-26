package com.example.to_do_app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.to_do_app.data.TaskRepository
import com.example.to_do_app.model.DueBucket
import com.example.to_do_app.model.EnergyLevel
import com.example.to_do_app.model.Priority
import com.example.to_do_app.model.TaskCategory
import com.example.to_do_app.model.TaskFilter
import com.example.to_do_app.model.TaskItem
import com.example.to_do_app.model.TaskSort
import com.example.to_do_app.model.UserStats
import com.example.to_do_app.model.parseQuickInput
import com.example.to_do_app.ui.components.AppIcons
import com.example.to_do_app.ui.components.ConfettiBurstOverlay
import com.example.to_do_app.ui.components.FocusTimerDialog
import com.example.to_do_app.ui.components.MiniPill
import com.example.to_do_app.ui.components.MomentumHeroCard
import com.example.to_do_app.ui.components.SwipeableTaskCard
import com.example.to_do_app.ui.components.TaskEditorBottomSheet
import com.example.to_do_app.ui.components.TaskRouletteDialog
import com.example.to_do_app.ui.theme.AppTheme
import com.example.to_do_app.ui.theme.TODOAPPTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TodoAppScreen(
    tasks: List<TaskItem>,
    stats: UserStats,
    isDark: Boolean,
    confettiKey: Int,
    snackbarHostState: SnackbarHostState,
    onToggleDarkMode: () -> Unit,
    onAddTask: (TaskItem) -> Unit,
    onUpdateTask: (TaskItem) -> Unit,
    onToggleComplete: (TaskItem) -> Unit,
    onDeleteTasks: (List<TaskItem>) -> Unit,
    onFocusComplete: (TaskItem, Int, Boolean) -> Unit
) {
    val extra = AppTheme.extra

    var activeFilter by remember { mutableStateOf(TaskFilter.ALL) }
    var selectedCategory by remember { mutableStateOf<TaskCategory?>(null) }
    var activeSort by remember { mutableStateOf(TaskSort.SMART) }
    var sortMenuOpen by remember { mutableStateOf(false) }

    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    var isSelectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }

    var quickInput by remember { mutableStateOf("") }
    var editorOpen by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskItem?>(null) }
    var focusTask by remember { mutableStateOf<TaskItem?>(null) }
    var rouletteOpen by remember { mutableStateOf(false) }

    val parsedQuick = remember(quickInput) { parseQuickInput(quickInput) }

    val totalCount = tasks.size
    val completedCount = tasks.count { it.isCompleted }
    val todayRemaining = tasks.count { !it.isCompleted && it.due == DueBucket.TODAY }
    val activeTasks = remember(tasks) { tasks.filter { !it.isCompleted } }

    val filteredTasks = remember(tasks, activeFilter, selectedCategory, searchQuery, activeSort) {
        val query = searchQuery.trim().lowercase()
        tasks
            .filter { task ->
                val matchesFilter = when (activeFilter) {
                    TaskFilter.ALL -> true
                    TaskFilter.ACTIVE -> !task.isCompleted
                    TaskFilter.TODAY -> task.due == DueBucket.TODAY
                    TaskFilter.PINNED -> task.isPinned
                    TaskFilter.DONE -> task.isCompleted
                }
                val matchesCategory = selectedCategory == null || task.category == selectedCategory
                val matchesSearch = query.isEmpty() ||
                    task.title.lowercase().contains(query) ||
                    task.notes.lowercase().contains(query) ||
                    task.category.label.lowercase().contains(query)
                matchesFilter && matchesCategory && matchesSearch
            }
            .let { list ->
                when (activeSort) {
                    TaskSort.SMART -> list.sortedWith(
                        compareBy<TaskItem> { it.isCompleted }
                            .thenByDescending { it.isPinned }
                            .thenBy { it.due.order }
                            .thenByDescending { it.priority.weight }
                            .thenByDescending { it.createdAt }
                    )
                    TaskSort.PRIORITY -> list.sortedWith(
                        compareBy<TaskItem> { it.isCompleted }
                            .thenByDescending { it.priority.weight }
                            .thenBy { it.due.order }
                    )
                    TaskSort.DUE -> list.sortedWith(
                        compareBy<TaskItem> { it.isCompleted }
                            .thenBy { it.due.order }
                            .thenByDescending { it.priority.weight }
                    )
                    TaskSort.NEWEST -> list.sortedWith(
                        compareBy<TaskItem> { it.isCompleted }
                            .thenByDescending { it.createdAt }
                    )
                    TaskSort.ALPHABETICAL -> list.sortedWith(
                        compareBy<TaskItem> { it.isCompleted }
                            .thenBy { it.title.lowercase() }
                    )
                }
            }
    }

    val dateSubtitle = remember {
        SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date())
    }

    fun exitSelectionMode() {
        isSelectionMode = false
        selectedIds = emptySet()
    }

    fun toggleTaskSelection(id: String) {
        val next = if (selectedIds.contains(id)) selectedIds - id else selectedIds + id
        selectedIds = next
        if (next.isEmpty() && isSelectionMode) {
            isSelectionMode = false
        }
    }

    fun submitQuickTask() {
        val title = parsedQuick.cleanTitle
        if (title.isEmpty()) return
        onAddTask(
            TaskItem(
                title = title,
                category = parsedQuick.category ?: selectedCategory ?: TaskCategory.PERSONAL,
                priority = parsedQuick.priority ?: Priority.NORMAL,
                due = parsedQuick.due ?: DueBucket.TODAY,
                energy = parsedQuick.energy ?: EnergyLevel.MEDIUM,
                isPinned = parsedQuick.isPinned
            )
        )
        quickInput = ""
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = 86.dp)
            )
        }
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = dateSubtitle.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (isSelectionMode) "${selectedIds.size} selected" else "My Tasks",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HeaderIconButton(
                            icon = if (searchOpen) AppIcons.Close else AppIcons.Search,
                            contentDescription = "Search tasks",
                            active = searchOpen,
                            onClick = {
                                if (searchOpen) searchQuery = ""
                                searchOpen = !searchOpen
                            }
                        )
                        HeaderIconButton(
                            icon = AppIcons.SelectBox,
                            contentDescription = "Select multiple tasks",
                            active = isSelectionMode,
                            onClick = {
                                if (isSelectionMode) {
                                    exitSelectionMode()
                                } else {
                                    isSelectionMode = true
                                    selectedIds = emptySet()
                                }
                            }
                        )
                        HeaderIconButton(
                            icon = if (isDark) AppIcons.Sun else AppIcons.Moon,
                            contentDescription = "Toggle theme",
                            active = false,
                            onClick = onToggleDarkMode
                        )
                    }
                }

                // Collapsible Search Bar
                AnimatedVisibility(
                    visible = searchOpen,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 10.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, extra.cardBorder, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = AppIcons.Search,
                            contentDescription = null,
                            tint = extra.inkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Search titles, notes, or categories...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extra.inkMuted
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            Icon(
                                imageVector = AppIcons.Close,
                                contentDescription = "Clear search",
                                tint = extra.inkMuted,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { searchQuery = "" }
                            )
                        }
                    }
                }

                // Multi-select Bulk Delete Bar (upgraded core feature!)
                AnimatedVisibility(
                    visible = isSelectionMode,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 10.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(extra.selectedCard)
                            .border(1.dp, extra.selectedBorder.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val allVisibleIds = filteredTasks.map { it.id }.toSet()
                        val allSelected = allVisibleIds.isNotEmpty() && selectedIds.containsAll(allVisibleIds)

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = if (allSelected) "Clear all" else "Select all",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        selectedIds = if (allSelected) emptySet() else allVisibleIds
                                    }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                            Text(
                                text = "Done",
                                style = MaterialTheme.typography.labelLarge,
                                color = extra.inkMuted,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { exitSelectionMode() }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }

                        Button(
                            onClick = {
                                val toDelete = tasks.filter { it.id in selectedIds }
                                if (toDelete.isNotEmpty()) {
                                    onDeleteTasks(toDelete)
                                    exitSelectionMode()
                                }
                            },
                            enabled = selectedIds.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extra.danger,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(
                                imageVector = AppIcons.Trash,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Delete (${selectedIds.size})",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }

                // Scrollable Main Feed
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = 2.dp,
                        bottom = 140.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Hero Momentum Card
                    if (!searchOpen && !isSelectionMode) {
                        item(key = "hero_card") {
                            MomentumHeroCard(
                                completedCount = completedCount,
                                totalCount = totalCount,
                                todayRemaining = todayRemaining,
                                stats = stats,
                                onPickTaskClick = { rouletteOpen = true }
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }

                    // Primary Filter Chips + Sort Dropdown
                    item(key = "filter_bar") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                TaskFilter.entries.forEach { filter ->
                                    val isActive = activeFilter == filter
                                    FilterPill(
                                        label = filter.label,
                                        selected = isActive,
                                        accent = MaterialTheme.colorScheme.primary,
                                        onClick = { activeFilter = filter }
                                    )
                                }
                            }

                            // Category Quick Filters + Sort Dropdown
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    TaskCategory.entries.forEach { category ->
                                        val selected = selectedCategory == category
                                        val catColor = category.accentColor(isDark)
                                        FilterPill(
                                            label = category.label,
                                            selected = selected,
                                            accent = catColor,
                                            compact = true,
                                            onClick = {
                                                selectedCategory = if (selected) null else category
                                            }
                                        )
                                    }
                                }

                                Box {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.surface)
                                            .border(1.dp, extra.cardBorder, RoundedCornerShape(10.dp))
                                            .clickable { sortMenuOpen = true }
                                            .padding(horizontal = 9.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = AppIcons.Sort,
                                            contentDescription = "Sort",
                                            tint = extra.inkMuted,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = activeSort.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    DropdownMenu(
                                        expanded = sortMenuOpen,
                                        onDismissRequest = { sortMenuOpen = false }
                                    ) {
                                        TaskSort.entries.forEach { sort ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = sort.label,
                                                        fontWeight = if (sort == activeSort) FontWeight.Bold else FontWeight.Normal,
                                                        color = if (sort == activeSort) MaterialTheme.colorScheme.primary
                                                        else MaterialTheme.colorScheme.onSurface
                                                    )
                                                },
                                                onClick = {
                                                    activeSort = sort
                                                    sortMenuOpen = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                    }

                    // Tasks List or Empty State
                    if (filteredTasks.isEmpty()) {
                        item(key = "empty_state") {
                            EmptyTasksState(
                                hasTasks = tasks.isNotEmpty(),
                                onAddClick = {
                                    editingTask = null
                                    editorOpen = true
                                },
                                onResetFilters = {
                                    activeFilter = TaskFilter.ALL
                                    selectedCategory = null
                                    searchQuery = ""
                                }
                            )
                        }
                    } else {
                        items(
                            items = filteredTasks,
                            key = { it.id }
                        ) { task ->
                            SwipeableTaskCard(
                                task = task,
                                isSelectionMode = isSelectionMode,
                                isSelected = task.id in selectedIds,
                                onToggleComplete = { onToggleComplete(task) },
                                onClick = {
                                    editingTask = task
                                    editorOpen = true
                                },
                                onLongClick = {
                                    if (!isSelectionMode) {
                                        isSelectionMode = true
                                        selectedIds = setOf(task.id)
                                    } else {
                                        toggleTaskSelection(task.id)
                                    }
                                },
                                onToggleSelect = { toggleTaskSelection(task.id) },
                                onFocusClick = { focusTask = task },
                                onDeleteSwipe = { onDeleteTasks(listOf(task)) },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            }

            // Bottom Floating Quick-Add Bar with soft gradient scrim & Smart-Tag Preview
            AnimatedVisibility(
                visible = !isSelectionMode,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.Transparent,
                                    0.32f to MaterialTheme.colorScheme.background.copy(alpha = 0.88f),
                                    0.65f to MaterialTheme.colorScheme.background
                                )
                            )
                        )
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp)
                ) {
                    QuickAddFloatingBar(
                        value = quickInput,
                        onValueChange = { quickInput = it },
                        parsed = parsedQuick,
                        isDark = isDark,
                        onSubmit = ::submitQuickTask,
                        onExpandEditor = {
                            editingTask = if (parsedQuick.cleanTitle.isNotBlank() || parsedQuick.hasDetectedTags) {
                                TaskItem(
                                    title = parsedQuick.cleanTitle,
                                    category = parsedQuick.category ?: selectedCategory ?: TaskCategory.PERSONAL,
                                    priority = parsedQuick.priority ?: Priority.NORMAL,
                                    due = parsedQuick.due ?: DueBucket.TODAY,
                                    energy = parsedQuick.energy ?: EnergyLevel.MEDIUM,
                                    isPinned = parsedQuick.isPinned
                                )
                            } else {
                                null
                            }
                            quickInput = ""
                            editorOpen = true
                        }
                    )
                }
            }

            // Celebratory Confetti Overlay
            ConfettiBurstOverlay(burstKey = confettiKey)
        }
    }

    // Create / Edit Task Bottom Sheet
    if (editorOpen) {
        val isRealEdit = editingTask != null && tasks.any { it.id == editingTask!!.id }
        TaskEditorBottomSheet(
            initialTask = editingTask,
            onDismiss = {
                editorOpen = false
                editingTask = null
            },
            onSave = { saved ->
                if (isRealEdit) onUpdateTask(saved) else onAddTask(saved)
            },
            onDelete = if (isRealEdit) { task -> onDeleteTasks(listOf(task)) } else null,
            onStartFocus = { task -> focusTask = task }
        )
    }

    // Focus Mode Pomodoro Dialog
    focusTask?.let { task ->
        FocusTimerDialog(
            task = task,
            onDismiss = { focusTask = null },
            onSessionComplete = { minutes, markDone ->
                onFocusComplete(task, minutes, markDone)
                focusTask = null
            }
        )
    }

    // Decision Roulette Dialog
    if (rouletteOpen) {
        TaskRouletteDialog(
            activeTasks = activeTasks,
            onDismiss = { rouletteOpen = false },
            onFocusTask = { task -> focusTask = task },
            onCompleteTask = { task -> onToggleComplete(task) }
        )
    }
}

@Composable
private fun HeaderIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val extra = AppTheme.extra
    val bg by animateColorAsState(
        targetValue = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        label = "headerBtnBg"
    )
    val tint by animateColorAsState(
        targetValue = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        label = "headerBtnTint"
    )
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else extra.cardBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    accent: Color,
    compact: Boolean = false,
    onClick: () -> Unit
) {
    val extra = AppTheme.extra
    val bg by animateColorAsState(
        targetValue = if (selected) accent else MaterialTheme.colorScheme.surface,
        label = "filterBg"
    )
    val content by animateColorAsState(
        targetValue = if (selected) Color.White else extra.inkMuted,
        label = "filterText"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accent else extra.cardBorder,
        label = "filterBorder"
    )
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(if (compact) 10.dp else 13.dp))
            .background(bg)
            .border(1.dp, borderColor, RoundedCornerShape(if (compact) 10.dp else 13.dp))
            .clickable(onClick = onClick)
            .padding(
                horizontal = if (compact) 10.dp else 13.dp,
                vertical = if (compact) 5.dp else 7.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
            color = content,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun QuickAddFloatingBar(
    value: String,
    onValueChange: (String) -> Unit,
    parsed: com.example.to_do_app.model.ParsedQuickInput,
    isDark: Boolean,
    onSubmit: () -> Unit,
    onExpandEditor: () -> Unit
) {
    val extra = AppTheme.extra
    val canSubmit = parsed.cleanTitle.isNotEmpty()

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // Live Smart-Tag Preview Chips
        AnimatedVisibility(
            visible = parsed.hasDetectedTags,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                parsed.category?.let {
                    MiniPill(
                        text = "#${it.tag}",
                        containerColor = it.accentColor(isDark).copy(alpha = 0.2f),
                        contentColor = it.accentColor(isDark)
                    )
                }
                parsed.priority?.let {
                    MiniPill(
                        text = "!${it.label.lowercase()}",
                        containerColor = it.accentColor(isDark).copy(alpha = 0.2f),
                        contentColor = it.accentColor(isDark)
                    )
                }
                parsed.due?.let {
                    MiniPill(
                        text = "@${it.tag}",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                }
                parsed.energy?.let {
                    MiniPill(
                        text = "~${it.label.lowercase()}",
                        containerColor = it.accentColor(isDark).copy(alpha = 0.2f),
                        contentColor = it.accentColor(isDark)
                    )
                }
                if (parsed.isPinned) {
                    MiniPill(
                        text = "Pinned",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Floating Pill Container
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (isDark) 12.dp else 14.dp,
                    shape = RoundedCornerShape(24.dp),
                    ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                )
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, extra.cardBorder, RoundedCornerShape(24.dp))
                .padding(start = 10.dp, end = 8.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(extra.surfaceElevated)
                    .clickable(onClick = onExpandEditor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = AppIcons.Expand,
                    contentDescription = "Open full task composer",
                    tint = extra.inkMuted,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(
                        text = "Add task... try #work !high @today",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.inkMuted,
                        maxLines = 1
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { if (canSubmit) onSubmit() }),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            val btnBg by animateColorAsState(
                targetValue = if (canSubmit) MaterialTheme.colorScheme.primary else extra.surfaceElevated,
                label = "addBtnBg"
            )
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(btnBg)
                    .clickable(enabled = canSubmit, onClick = onSubmit),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = AppIcons.Add,
                    contentDescription = "Add task",
                    tint = if (canSubmit) Color.White else extra.inkMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyTasksState(
    hasTasks: Boolean,
    onAddClick: () -> Unit,
    onResetFilters: () -> Unit
) {
    val extra = AppTheme.extra
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 44.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (hasTasks) AppIcons.Search else AppIcons.Sparkle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = if (hasTasks) "Nothing matches those filters" else "Zero tasks, maximum peace",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (hasTasks) {
                "Try clearing a filter or searching something else."
            } else {
                "Capture a task below using quick tags like #work !high @today."
            },
            style = MaterialTheme.typography.bodySmall,
            color = extra.inkMuted,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = if (hasTasks) onResetFilters else onAddClick,
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(if (hasTasks) "Reset filters" else "Create first task")
        }
    }
}

@Preview(name = "Momentum To-Do (Light)", showSystemUi = true)
@Composable
private fun TodoAppLightPreview() {
    TODOAPPTheme(darkTheme = false) {
        TodoAppScreen(
            tasks = TaskRepository.sampleTasks(),
            stats = UserStats(totalXp = 195, currentStreak = 5, totalFocusMinutes = 75, totalTasksCompleted = 14),
            isDark = false,
            confettiKey = 0,
            snackbarHostState = remember { SnackbarHostState() },
            onToggleDarkMode = {},
            onAddTask = {},
            onUpdateTask = {},
            onToggleComplete = {},
            onDeleteTasks = {},
            onFocusComplete = { _, _, _ -> }
        )
    }
}

@Preview(name = "Momentum To-Do (Dark)", showSystemUi = true)
@Composable
private fun TodoAppDarkPreview() {
    TODOAPPTheme(darkTheme = true) {
        TodoAppScreen(
            tasks = TaskRepository.sampleTasks(),
            stats = UserStats(totalXp = 310, currentStreak = 12, totalFocusMinutes = 140, totalTasksCompleted = 28),
            isDark = true,
            confettiKey = 0,
            snackbarHostState = remember { SnackbarHostState() },
            onToggleDarkMode = {},
            onAddTask = {},
            onUpdateTask = {},
            onToggleComplete = {},
            onDeleteTasks = {},
            onFocusComplete = { _, _, _ -> }
        )
    }
}
