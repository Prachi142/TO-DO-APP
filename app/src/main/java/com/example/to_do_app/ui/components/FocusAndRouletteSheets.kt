package com.example.to_do_app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.to_do_app.model.TaskItem
import com.example.to_do_app.ui.theme.AppTheme
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Unique Feature #1: Built-in Focus Mode (Pomodoro countdown tied directly to a task).
 * Awards bonus XP and logs focus minutes on completion.
 */
@Composable
fun FocusTimerDialog(
    task: TaskItem,
    onDismiss: () -> Unit,
    onSessionComplete: (minutesEarned: Int, markDone: Boolean) -> Unit
) {
    val extra = AppTheme.extra
    val isDark = extra.isDark
    val accent = task.category.accentColor(isDark)
    val primaryColor = MaterialTheme.colorScheme.primary
    val haptic = LocalHapticFeedback.current

    val presets = remember { listOf(1, 15, 25, 45) } // 1m makes trying it out instant!
    var selectedMinutes by remember { mutableIntStateOf(25) }
    var remainingSeconds by remember { mutableIntStateOf(selectedMinutes * 60) }
    var isRunning by remember { mutableStateOf(false) }
    var isFinished by remember { mutableStateOf(false) }

    val totalSeconds = (selectedMinutes * 60).coerceAtLeast(1)
    val progress = remainingSeconds.toFloat() / totalSeconds.toFloat()

    LaunchedEffect(isRunning, remainingSeconds) {
        if (isRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
            if (remainingSeconds == 0) {
                isRunning = false
                isFinished = true
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "focusPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isRunning) 1.045f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val minsText = (remainingSeconds / 60).toString().padStart(2, '0')
    val secsText = (remainingSeconds % 60).toString().padStart(2, '0')

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, extra.cardBorder, RoundedCornerShape(30.dp))
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = AppIcons.Timer,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = if (isFinished) "Session complete!" else "Focus mode",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(extra.surfaceElevated)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = AppIcons.Close,
                            contentDescription = "Close",
                            tint = extra.inkMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                MiniPill(
                    text = "${task.category.label} • +25 bonus XP",
                    containerColor = accent.copy(alpha = 0.14f),
                    contentColor = accent
                )

                Spacer(modifier = Modifier.height(22.dp))

                // Radial countdown ring
                Box(
                    modifier = Modifier
                        .size(204.dp)
                        .scale(pulseScale),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = 12.dp.toPx()
                        val inset = strokePx / 2f
                        val arcSize = Size(size.width - strokePx, size.height - strokePx)
                        drawCircle(
                            color = accent.copy(alpha = if (isRunning) 0.08f else 0.04f),
                            radius = size.minDimension / 2f - strokePx
                        )
                        drawArc(
                            color = extra.surfaceElevated,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(accent, primaryColor, accent)
                            ),
                            startAngle = -90f,
                            sweepAngle = progress * 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isFinished) "DONE" else "$minsText:$secsText",
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isFinished) extra.success else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = when {
                                isFinished -> "Nicely focused"
                                isRunning -> "Stay in the flow"
                                remainingSeconds < totalSeconds -> "Paused"
                                else -> "Ready to begin"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.inkMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Duration presets
                if (!isFinished) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        presets.forEach { mins ->
                            val selected = selectedMinutes == mins
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) accent.copy(alpha = 0.16f)
                                        else extra.surfaceElevated
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) accent else Color.Transparent,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        isRunning = false
                                        selectedMinutes = mins
                                        remainingSeconds = mins * 60
                                    }
                                    .padding(horizontal = 13.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = if (mins == 1) "1m quick" else "${mins}m",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) accent else extra.inkMuted,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(extra.surfaceElevated)
                                .clickable {
                                    isRunning = false
                                    remainingSeconds = selectedMinutes * 60
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = AppIcons.Reset,
                                contentDescription = "Reset timer",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isRunning = !isRunning
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = accent),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                        ) {
                            Icon(
                                imageVector = if (isRunning) AppIcons.Pause else AppIcons.Play,
                                contentDescription = if (isRunning) "Pause" else "Start",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isRunning) "Pause" else if (remainingSeconds < totalSeconds) "Resume" else "Start focus",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onSessionComplete(selectedMinutes, false) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Keep active")
                        }
                        Button(
                            onClick = { onSessionComplete(selectedMinutes, true) },
                            colors = ButtonDefaults.buttonColors(containerColor = extra.success),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(
                                imageVector = AppIcons.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Mark done")
                        }
                    }
                }
            }
        }
    }
}

/**
 * Unique Feature #2: "Decision Roulette" — playfully picks your next task
 * using priority-weighted randomness with decelerating slot animation.
 */
@Composable
fun TaskRouletteDialog(
    activeTasks: List<TaskItem>,
    onDismiss: () -> Unit,
    onFocusTask: (TaskItem) -> Unit,
    onCompleteTask: (TaskItem) -> Unit
) {
    val extra = AppTheme.extra
    val isDark = extra.isDark
    val haptic = LocalHapticFeedback.current

    var spinTrigger by remember { mutableIntStateOf(1) }
    var isSpinning by remember { mutableStateOf(false) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var chosenTask by remember { mutableStateOf<TaskItem?>(null) }

    val displayedTask = if (activeTasks.isEmpty()) null else activeTasks[currentIndex % activeTasks.size]

    LaunchedEffect(spinTrigger) {
        if (activeTasks.isEmpty()) return@LaunchedEffect
        isSpinning = true
        chosenTask = null

        // Weighted pool favors higher priority tasks slightly
        val weightedPool = activeTasks.flatMap { task -> List(task.priority.weight) { task } }
        val winner = weightedPool[Random.nextInt(weightedPool.size)]
        val winnerIndex = activeTasks.indexOfFirst { it.id == winner.id }.coerceAtLeast(0)

        if (activeTasks.size == 1) {
            delay(250L)
            currentIndex = 0
        } else {
            val steps = 12 + Random.nextInt(5)
            for (step in 0..steps) {
                currentIndex = if (step == steps) winnerIndex else (currentIndex + 1) % activeTasks.size
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                val delayMs = (48L + step * step * 2L).coerceAtMost(260L)
                delay(delayMs)
            }
        }

        chosenTask = activeTasks[winnerIndex]
        isSpinning = false
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, extra.cardBorder, RoundedCornerShape(28.dp))
                .padding(22.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = AppIcons.Dice,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (isSpinning) "Choosing your next win..." else "Your next move",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(extra.surfaceElevated)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = AppIcons.Close,
                            contentDescription = "Close",
                            tint = extra.inkMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                if (displayedTask == null) {
                    Text(
                        text = "No active tasks left to spin! Add a task or enjoy the quiet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.inkMuted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onDismiss, shape = RoundedCornerShape(14.dp)) {
                        Text("Close")
                    }
                } else {
                    val accent = displayedTask.priority.accentColor(isDark)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(accent.copy(alpha = if (isDark) 0.14f else 0.08f))
                            .border(
                                width = if (isSpinning) 1.dp else 1.8.dp,
                                color = accent.copy(alpha = if (isSpinning) 0.35f else 0.85f),
                                shape = RoundedCornerShape(22.dp)
                            )
                            .padding(horizontal = 18.dp, vertical = 22.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(
                            targetState = displayedTask,
                            transitionSpec = {
                                (fadeIn(tween(90)) + slideInVertically { it / 2 }) togetherWith
                                    (fadeOut(tween(70)) + slideOutVertically { -it / 2 })
                            },
                            label = "rouletteCard"
                        ) { item ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    MiniPill(
                                        text = item.category.label,
                                        containerColor = item.category.accentColor(isDark).copy(alpha = 0.16f),
                                        contentColor = item.category.accentColor(isDark)
                                    )
                                    MiniPill(
                                        text = "${item.priority.label} • +${item.priority.xpReward} XP",
                                        containerColor = item.priority.accentColor(isDark).copy(alpha = 0.16f),
                                        contentColor = item.priority.accentColor(isDark)
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { spinTrigger += 1 },
                            enabled = !isSpinning,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(
                                imageVector = AppIcons.Reset,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Re-spin")
                        }

                        Button(
                            onClick = {
                                chosenTask?.let {
                                    onDismiss()
                                    onFocusTask(it)
                                }
                            },
                            enabled = !isSpinning && chosenTask != null,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(
                                imageVector = AppIcons.Timer,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Focus")
                        }
                    }

                    if (chosenTask != null && !isSpinning) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Or mark it complete now",
                            style = MaterialTheme.typography.labelMedium,
                            color = extra.success,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    onCompleteTask(chosenTask!!)
                                    onDismiss()
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}
