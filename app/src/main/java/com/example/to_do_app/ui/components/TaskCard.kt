package com.example.to_do_app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.to_do_app.model.EnergyLevel
import com.example.to_do_app.model.TaskItem
import com.example.to_do_app.ui.theme.AppTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SwipeableTaskCard(
    task: TaskItem,
    isSelectionMode: Boolean,
    isSelected: Boolean,
    onToggleComplete: () -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onToggleSelect: () -> Unit,
    onFocusClick: () -> Unit,
    onDeleteSwipe: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = AppTheme.extra
    val haptic = LocalHapticFeedback.current

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleComplete()
                    false
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onDeleteSwipe()
                    true
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        },
        positionalThreshold = { it * 0.34f }
    )

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier,
        enableDismissFromStartToEnd = !isSelectionMode,
        enableDismissFromEndToStart = !isSelectionMode,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val bgColor by animateColorAsState(
                targetValue = when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> extra.success.copy(alpha = 0.22f)
                    SwipeToDismissBoxValue.EndToStart -> extra.danger.copy(alpha = 0.22f)
                    SwipeToDismissBoxValue.Settled -> Color.Transparent
                },
                label = "swipeBg"
            )
            val contentColor = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> extra.success
                SwipeToDismissBoxValue.EndToStart -> extra.danger
                SwipeToDismissBoxValue.Settled -> Color.Transparent
            }
            val alignment = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                else -> Alignment.CenterEnd
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp))
                    .background(bgColor)
                    .padding(horizontal = 22.dp),
                contentAlignment = alignment
            ) {
                if (direction == SwipeToDismissBoxValue.StartToEnd) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = AppIcons.Check,
                            contentDescription = if (task.isCompleted) "Mark active" else "Complete task",
                            tint = contentColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (task.isCompleted) "Restore" else "Complete",
                            style = MaterialTheme.typography.labelLarge,
                            color = contentColor
                        )
                    }
                } else if (direction == SwipeToDismissBoxValue.EndToStart) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Delete",
                            style = MaterialTheme.typography.labelLarge,
                            color = contentColor
                        )
                        Icon(
                            imageVector = AppIcons.Trash,
                            contentDescription = "Delete task",
                            tint = contentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    ) {
        TaskCardBody(
            task = task,
            isSelectionMode = isSelectionMode,
            isSelected = isSelected,
            onToggleComplete = onToggleComplete,
            onClick = { if (isSelectionMode) onToggleSelect() else onClick() },
            onLongClick = onLongClick,
            onToggleSelect = onToggleSelect,
            onFocusClick = onFocusClick
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TaskCardBody(
    task: TaskItem,
    isSelectionMode: Boolean,
    isSelected: Boolean,
    onToggleComplete: () -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onToggleSelect: () -> Unit,
    onFocusClick: () -> Unit
) {
    val extra = AppTheme.extra
    val isDark = extra.isDark
    val priorityColor = task.priority.accentColor(isDark)
    val categoryColor = task.category.accentColor(isDark)

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "cardScale"
    )

    val containerColor by animateColorAsState(
        targetValue = when {
            isSelected -> extra.selectedCard
            task.isCompleted -> MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.62f else 0.78f)
            else -> MaterialTheme.colorScheme.surface
        },
        animationSpec = tween(220),
        label = "cardBg"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isSelected) extra.selectedBorder else extra.cardBorder,
        animationSpec = tween(220),
        label = "cardBorder"
    )

    val contentAlpha by animateFloatAsState(
        targetValue = if (task.isCompleted && !isSelected) 0.58f else 1f,
        animationSpec = tween(220),
        label = "cardAlpha"
    )

    val subtaskProgress by animateFloatAsState(
        targetValue = task.subtaskProgress,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
        label = "subtaskProgress"
    )

    val cardShape = RoundedCornerShape(20.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(cardShape)
            .background(containerColor)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = borderColor,
                shape = cardShape
            )
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left priority indicator ribbon
            Box(
                modifier = Modifier
                    .width(4.5.dp)
                    .fillMaxHeight()
                    .background(
                        if (task.isCompleted) extra.inkMuted.copy(alpha = 0.35f)
                        else priorityColor
                    )
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 13.dp, end = 12.dp, top = 13.dp, bottom = 13.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Animated check / selection circle
                AnimatedCheckCircle(
                    checked = if (isSelectionMode) isSelected else task.isCompleted,
                    accentColor = if (isSelectionMode) MaterialTheme.colorScheme.primary else priorityColor,
                    isSelectionMode = isSelectionMode,
                    onClick = if (isSelectionMode) onToggleSelect else onToggleComplete,
                    modifier = Modifier.padding(top = 1.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .alpha(contentAlpha)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (task.isPinned) {
                            Icon(
                                imageVector = AppIcons.PinFilled,
                                contentDescription = "Pinned",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .size(13.dp)
                            )
                        }
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (task.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = task.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.inkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(9.dp))

                    // Metadata chips row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Category pill
                        MiniPill(
                            text = task.category.label,
                            containerColor = categoryColor.copy(alpha = if (isDark) 0.18f else 0.12f),
                            contentColor = categoryColor
                        )

                        // Due tag pill
                        MiniPill(
                            text = task.due.label,
                            containerColor = extra.surfaceElevated,
                            contentColor = extra.inkMuted
                        )

                        // Energy indicator dots
                        EnergyIndicator(energy = task.energy, isDark = isDark)

                        if (task.focusMinutes > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = AppIcons.Timer,
                                    contentDescription = "Focus minutes",
                                    tint = extra.inkMuted,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "${task.focusMinutes}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extra.inkMuted
                                )
                            }
                        }
                    }

                    // Inline subtask progress bar
                    AnimatedVisibility(
                        visible = task.subtasks.isNotEmpty(),
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(modifier = Modifier.padding(top = 9.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(4.dp)
                                        .clip(CircleShape)
                                        .background(extra.surfaceElevated)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(subtaskProgress.coerceIn(0f, 1f))
                                            .height(4.dp)
                                            .clip(CircleShape)
                                            .background(categoryColor)
                                    )
                                }
                                Text(
                                    text = "${task.completedSubtaskCount}/${task.subtasks.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extra.inkMuted
                                )
                            }
                        }
                    }
                }

                // Quick focus launcher button (hidden when completed or selecting)
                if (!task.isCompleted && !isSelectionMode) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.7f else 0.9f))
                            .clickable(onClick = onFocusClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = AppIcons.Timer,
                            contentDescription = "Start focus timer",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedCheckCircle(
    checked: Boolean,
    accentColor: Color,
    isSelectionMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (checked) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
        label = "checkScale"
    )
    val fill by animateColorAsState(
        targetValue = if (checked) accentColor else Color.Transparent,
        animationSpec = tween(180),
        label = "checkFill"
    )
    val stroke by animateColorAsState(
        targetValue = if (checked) accentColor else AppTheme.extra.inkMuted.copy(alpha = 0.55f),
        animationSpec = tween(180),
        label = "checkStroke"
    )
    val shape = if (isSelectionMode) RoundedCornerShape(7.dp) else CircleShape

    Box(
        modifier = modifier
            .size(24.dp)
            .scale(scale)
            .clip(shape)
            .background(fill)
            .border(width = 2.dp, color = stroke, shape = shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = checked,
            enter = fadeIn(tween(140)),
            exit = fadeOut(tween(100))
        ) {
            Icon(
                imageVector = AppIcons.Check,
                contentDescription = "Checked",
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
fun MiniPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(containerColor)
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun EnergyIndicator(
    energy: EnergyLevel,
    isDark: Boolean
) {
    val activeColor = energy.accentColor(isDark)
    val mutedColor = AppTheme.extra.inkMuted.copy(alpha = 0.25f)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        for (i in 1..3) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(if (i <= energy.dots) activeColor else mutedColor)
            )
        }
    }
}
