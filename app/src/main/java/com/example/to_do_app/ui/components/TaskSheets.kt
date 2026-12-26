package com.example.to_do_app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.to_do_app.model.DueBucket
import com.example.to_do_app.model.EnergyLevel
import com.example.to_do_app.model.Priority
import com.example.to_do_app.model.SubTask
import com.example.to_do_app.model.TaskCategory
import com.example.to_do_app.model.TaskItem
import com.example.to_do_app.ui.theme.AppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditorBottomSheet(
    initialTask: TaskItem?,
    onDismiss: () -> Unit,
    onSave: (TaskItem) -> Unit,
    onDelete: ((TaskItem) -> Unit)? = null,
    onStartFocus: ((TaskItem) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extra = AppTheme.extra
    val isDark = extra.isDark
    val isEditing = initialTask != null

    var title by remember { mutableStateOf(initialTask?.title ?: "") }
    var notes by remember { mutableStateOf(initialTask?.notes ?: "") }
    var category by remember { mutableStateOf(initialTask?.category ?: TaskCategory.PERSONAL) }
    var priority by remember { mutableStateOf(initialTask?.priority ?: Priority.NORMAL) }
    var energy by remember { mutableStateOf(initialTask?.energy ?: EnergyLevel.MEDIUM) }
    var due by remember { mutableStateOf(initialTask?.due ?: DueBucket.TODAY) }
    var isPinned by remember { mutableStateOf(initialTask?.isPinned ?: false) }
    val subtasks = remember {
        mutableStateListOf<SubTask>().apply {
            if (initialTask != null) addAll(initialTask.subtasks)
        }
    }
    var newSubtaskTitle by remember { mutableStateOf("") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = extra.cardBorder,
        focusedContainerColor = extra.surfaceElevated.copy(alpha = 0.55f),
        unfocusedContainerColor = extra.surfaceElevated.copy(alpha = 0.35f)
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 20.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isEditing) "Edit task" else "New task",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Pin toggle button
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                if (isPinned) MaterialTheme.colorScheme.primaryContainer
                                else extra.surfaceElevated
                            )
                            .clickable { isPinned = !isPinned },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPinned) AppIcons.PinFilled else AppIcons.Pin,
                            contentDescription = "Pin task",
                            tint = if (isPinned) MaterialTheme.colorScheme.primary else extra.inkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    if (isEditing && onStartFocus != null && !initialTask!!.isCompleted) {
                        Box(
                            modifier = Modifier
                                .height(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .clickable {
                                    onDismiss()
                                    onStartFocus(initialTask)
                                }
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = AppIcons.Timer,
                                    contentDescription = "Focus",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Focus",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("What needs to get done?") },
                singleLine = false,
                maxLines = 3,
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                placeholder = { Text("Add notes or context (optional)") },
                singleLine = false,
                maxLines = 3,
                shape = RoundedCornerShape(16.dp),
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Priority selector
            SheetSectionLabel("Priority")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Priority.entries.forEach { option ->
                    val selected = priority == option
                    val color = option.accentColor(isDark)
                    SelectableTag(
                        label = option.label,
                        selected = selected,
                        accentColor = color,
                        onClick = { priority = option },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Category selector
            SheetSectionLabel("Category")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TaskCategory.entries.forEach { option ->
                    val selected = category == option
                    SelectableTag(
                        label = option.label,
                        selected = selected,
                        accentColor = option.accentColor(isDark),
                        onClick = { category = option }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Due bucket selector
            SheetSectionLabel("Schedule")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DueBucket.entries.forEach { option ->
                    val selected = due == option
                    SelectableTag(
                        label = option.label,
                        selected = selected,
                        accentColor = MaterialTheme.colorScheme.primary,
                        onClick = { due = option }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Energy level selector
            SheetSectionLabel("Energy needed")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EnergyLevel.entries.forEach { option ->
                    val selected = energy == option
                    val color = option.accentColor(isDark)
                    SelectableTag(
                        label = option.label,
                        selected = selected,
                        accentColor = color,
                        onClick = { energy = option },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Subtasks editor
            SheetSectionLabel("Checklist (${subtasks.count { it.isDone }}/${subtasks.size})")
            subtasks.forEachIndexed { index, sub ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(extra.surfaceElevated.copy(alpha = 0.55f))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimatedCheckCircle(
                        checked = sub.isDone,
                        accentColor = category.accentColor(isDark),
                        isSelectionMode = false,
                        onClick = {
                            subtasks[index] = sub.copy(isDone = !sub.isDone)
                        },
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = sub.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (sub.isDone) extra.inkMuted else MaterialTheme.colorScheme.onSurface,
                        textDecoration = if (sub.isDone) TextDecoration.LineThrough else TextDecoration.None,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .clickable { subtasks.removeAt(index) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = AppIcons.Close,
                            contentDescription = "Remove subtask",
                            tint = extra.inkMuted,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newSubtaskTitle,
                    onValueChange = { newSubtaskTitle = it },
                    placeholder = { Text("Add a step...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            val trimmed = newSubtaskTitle.trim()
                            if (trimmed.isNotEmpty()) {
                                subtasks.add(SubTask(title = trimmed))
                                newSubtaskTitle = ""
                            }
                        }
                    ),
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .clickable {
                            val trimmed = newSubtaskTitle.trim()
                            if (trimmed.isNotEmpty()) {
                                subtasks.add(SubTask(title = trimmed))
                                newSubtaskTitle = ""
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = AppIcons.Add,
                        contentDescription = "Add step",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Footer actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isEditing && onDelete != null) {
                    TextButton(
                        onClick = {
                            onDelete(initialTask!!)
                            onDismiss()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = extra.danger)
                    ) {
                        Icon(
                            imageVector = AppIcons.Trash,
                            contentDescription = "Delete",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Delete")
                    }
                } else {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                }

                Button(
                    onClick = {
                        val trimmedTitle = title.trim()
                        if (trimmedTitle.isEmpty()) return@Button
                        val updated = (initialTask ?: TaskItem(title = trimmedTitle)).copy(
                            title = trimmedTitle,
                            notes = notes.trim(),
                            category = category,
                            priority = priority,
                            energy = energy,
                            due = due,
                            isPinned = isPinned,
                            subtasks = subtasks.toList()
                        )
                        onSave(updated)
                        onDismiss()
                    },
                    enabled = title.trim().isNotEmpty(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text(
                        text = if (isEditing) "Save changes" else "Create task",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun SheetSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = AppTheme.extra.inkMuted,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun SelectableTag(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.16f) else AppTheme.extra.surfaceElevated,
        label = "tagBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accentColor else Color.Transparent,
        label = "tagBorder"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "tagText"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.2.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = textColor,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}
