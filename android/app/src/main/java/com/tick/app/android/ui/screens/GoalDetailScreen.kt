package com.tick.app.android.ui.screens

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.ArrowRight
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PlaylistAdd
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Text
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tick.app.android.domain.ProgressEngine
import com.tick.app.android.model.Goal
import com.tick.app.android.model.TaskItem
import com.tick.app.android.model.TaskStatus
import com.tick.app.android.model.TaskType
import com.tick.app.android.model.status
import com.tick.app.android.model.type
import com.tick.app.android.ui.theme.LocalStrings
import com.tick.app.android.ui.theme.Strings
import com.tick.app.android.ui.util.CountdownFormatter
import com.tick.app.android.ui.util.HexColor
import com.tick.app.android.ui.util.iconForName
import androidx.graphics.shapes.Morph

@Composable
fun GoalDetailScreen(
    goal: Goal?,
    tree: List<TaskItem>,
    expandedTasks: Set<String>,
    onToggleExpand: (String) -> Unit,
    onAddRootTask: () -> Unit,
    onNewGoal: () -> Unit,
    onAddSubtask: (TaskItem) -> Unit,
    onEditTask: (TaskItem) -> Unit,
    onDeleteTask: (TaskItem) -> Unit,
    onToggleStatus: (TaskItem) -> Unit,
    onStepProgress: (TaskItem, Double) -> Unit
) {
    val strings = LocalStrings.current
    if (goal == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(strings.noGoal, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text(strings.noGoalHint, style = MaterialTheme.typography.bodyMedium)
            }
        }
        return
    }

    // 删除确认弹窗提升到 screen 层级：避免任务行重建时弹窗被重置/自动消失
    var pendingDelete by remember { mutableStateOf<TaskItem?>(null) }

    val progress = ProgressEngine.goalProgress(goal, tree)
    val countdownText = CountdownFormatter.remaining(
        goal.endDate ?: 0L, goal.endDatePreciseToHour, strings
    )

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // 倒计时
        if (goal.endDate != null) {
            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.countdown, style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.weight(1f))
                    Text(
                        countdownText ?: "",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        // 总进度
        Card(
            Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(Modifier.fillMaxWidth()) {
                    Text(strings.totalProgress, style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.weight(1f))
                    Text(
                        strings.hanDoneCount.replace("{0}", progress.doneItems.toString())
                            .replace("{1}", progress.totalItems.toString()),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(Modifier.height(8.dp))
                AnimatedProgressBar(
                    fraction = progress.fraction,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    percentText(progress.fraction),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        // Material 3 Expressive 分割按钮：主操作「添加任务」+ 关联菜单「新建目标」
        GoalSplitButton(
            addLabel = strings.addTask,
            newGoalLabel = strings.newGoal,
            onAddTask = onAddRootTask,
            onNewGoal = onNewGoal
        )
        Spacer(Modifier.height(12.dp))

        if (tree.isEmpty()) {
            Spacer(Modifier.height(40.dp))
            Text(
                strings.addTask,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clickable { onAddRootTask() }
                    .padding(8.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            tree.forEach { node ->
                TaskRowNode(
                    task = node,
                    depth = 0,
                    expandedTasks = expandedTasks,
                    onToggleExpand = onToggleExpand,
                    onAddSubtask = onAddSubtask,
                    onEditTask = onEditTask,
                    onRequestDelete = { pendingDelete = it },
                    onToggleStatus = onToggleStatus,
                    onStepProgress = onStepProgress
                )
            }
        }
        Spacer(Modifier.height(96.dp))
    }

    // 级联删除确认（screen 层级，随列表刷新保持一致）
    pendingDelete?.let { target ->
        val cascade = target.subtasks.isNotEmpty()
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(strings.delete) },
            text = {
                Text(if (cascade) strings.reasonDeleteTaskCascade else strings.reasonDeleteTask)
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingDelete = null
                    onDeleteTask(target)
                }) { Text(strings.delete) }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text(strings.cancel) } }
        )
    }
}

/** Expressive 分割按钮：主按钮执行主要操作，尾部按钮展开关联菜单。 */
@Composable
private fun GoalSplitButton(
    addLabel: String,
    newGoalLabel: String,
    onAddTask: () -> Unit,
    onNewGoal: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (menuOpen) 180f else 0f,
        label = "splitChevron"
    )
    SplitButtonLayout(
        leadingButton = {
            SplitButtonDefaults.LeadingButton(onClick = onAddTask) {
                Icon(
                    Icons.Outlined.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(addLabel)
            }
        },
        trailingButton = {
            Box {
                SplitButtonDefaults.TrailingButton(onClick = { menuOpen = true }) {
                    Icon(
                        Icons.Outlined.ArrowDropDown,
                        contentDescription = null,
                        modifier = Modifier.rotate(chevronRotation)
                    )
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(newGoalLabel) },
                        leadingIcon = { Icon(Icons.Outlined.Flag, contentDescription = null) },
                        onClick = {
                            menuOpen = false
                            onNewGoal()
                        }
                    )
                }
            }
        }
    )
}

@Composable
private fun TaskRowNode(
    task: TaskItem,
    depth: Int,
    expandedTasks: Set<String>,
    onToggleExpand: (String) -> Unit,
    onAddSubtask: (TaskItem) -> Unit,
    onEditTask: (TaskItem) -> Unit,
    onRequestDelete: (TaskItem) -> Unit,
    onToggleStatus: (TaskItem) -> Unit,
    onStepProgress: (TaskItem, Double) -> Unit
) {
    val strings = LocalStrings.current
    val hasSubtasks = task.subtasks.isNotEmpty()
    val isExpanded = task.id in expandedTasks
    var menuOpen by remember { mutableStateOf(false) }

    // 按下即反馈：轻微缩放（弹簧、可中断），完成切换时附加触感
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "pressScale"
    )

    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = (depth * 20).dp, top = 4.dp, bottom = 4.dp)
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }
                .clickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current
                ) {
                    if (hasSubtasks) {
                        onToggleExpand(task.id)
                    } else if (task.type == TaskType.SINGLE &&
                        !ProgressEngine.hasActiveSubtasks(task)
                    ) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleStatus(task)
                    }
                }
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 展开箭头
            Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                if (hasSubtasks) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Outlined.ArrowDropDown else Icons.Outlined.KeyboardArrowRight,
                        contentDescription = if (isExpanded) strings.collapse else strings.expand,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 颜色/图标
            val effectiveColor = effectiveColorFor(task)
            if (task.iconSystemName != null) {
                val icon = iconForName(task.iconSystemName)
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = task.name,
                        modifier = Modifier.size(20.dp),
                        tint = effectiveColor
                    )
                } else {
                    ColorDot(effectiveColor)
                }
            } else {
                ColorDot(effectiveColor)
            }

            Spacer(Modifier.width(8.dp))

            // 内容
            val deleted = ProgressEngine.isDeleted(task)
            Column(Modifier.weight(1f)) {
                Text(
                    task.name,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textDecoration = if (deleted) TextDecoration.LineThrough else null,
                    color = if (deleted)
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    else MaterialTheme.colorScheme.onSurface
                )
                if (task.type == TaskType.PROGRESS) {
                    Spacer(Modifier.height(4.dp))
                    val (cur, tot) = ProgressEngine.effectiveProgress(task)
                    val ratio = if (tot > 0) (cur / tot).toDouble().coerceIn(0.0, 1.0) else 0.0
                    AnimatedProgressBar(
                        fraction = ratio,
                        color = effectiveColor,
                        trackColor = effectiveColor.copy(alpha = 0.15f)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        percentText(ratio),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 尾部控件
            if (task.type == TaskType.SINGLE) {
                if (ProgressEngine.hasActiveSubtasks(task)) {
                    // 被有效子任务接管 → 只读展示折算状态
                    EffectiveStatusPill(ProgressEngine.effectiveStatus(task), strings)
                } else if (deleted) {
                    // 删除态：可见的删除图标（再次点击任务行可恢复为未完成）
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = strings.statusDeleted,
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    StatusCircle(status = task.status, color = effectiveColor, enabled = true)
                }
            } else {
                if (!ProgressEngine.hasActiveSubtasks(task)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FilledTonalIconButton(
                            onClick = { onStepProgress(task, -1.0) },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(Icons.Outlined.Remove, contentDescription = strings.decrease)
                        }
                        Spacer(Modifier.width(4.dp))
                        val (cur, tot) = ProgressEngine.effectiveProgress(task)
                        Text("${cur.toInt()}/${tot.toInt()}", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.width(4.dp))
                        FilledTonalIconButton(
                            onClick = { onStepProgress(task, 1.0) },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = strings.increase)
                        }
                    }
                } else {
                    Text(
                        "⚬",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 更多菜单
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(
                        imageVector = Icons.Outlined.MoreVert,
                        contentDescription = strings.settingsMenu,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(strings.addSubtask) },
                        leadingIcon = { Icon(Icons.Outlined.PlaylistAdd, contentDescription = null) },
                        onClick = { menuOpen = false; onAddSubtask(task) }
                    )
                    DropdownMenuItem(
                        text = { Text(strings.edit) },
                        leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
                        onClick = { menuOpen = false; onEditTask(task) }
                    )
                    DropdownMenuItem(
                        text = { Text(strings.delete) },
                        leadingIcon = { Icon(Icons.Outlined.Delete, contentDescription = null) },
                        onClick = { menuOpen = false; onRequestDelete(task) }
                    )
                }
            }
        }

        if (hasSubtasks && isExpanded) {
            task.subtasks.forEach { sub ->
                TaskRowNode(
                    task = sub,
                    depth = depth + 1,
                    expandedTasks = expandedTasks,
                    onToggleExpand = onToggleExpand,
                    onAddSubtask = onAddSubtask,
                    onEditTask = onEditTask,
                    onRequestDelete = onRequestDelete,
                    onToggleStatus = onToggleStatus,
                    onStepProgress = onStepProgress
                )
            }
        }
    }
}

@Composable
private fun ColorDot(color: Color) {
    Box(
        Modifier
            .size(12.dp)
            .background(color, CircleShape)
    )
}

/**
 * 任务状态圆点：使用 MaterialShapes 在「圆形 ↔ 四叶草」之间做形变动画，
 * 对应 Material 3 Expressive 的状态形变（未完成圆润、完成转为花瓣形）。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StatusCircle(status: TaskStatus, color: Color, enabled: Boolean) {
    val fill = when {
        !enabled -> Color.Gray.copy(alpha = 0.3f)
        status == TaskStatus.DONE -> color
        status == TaskStatus.HALF_DONE -> color.copy(alpha = 0.5f)
        else -> color.copy(alpha = 0.25f)
    }
    val target = when {
        !enabled -> 0f
        status == TaskStatus.DONE -> 1f
        status == TaskStatus.HALF_DONE -> 0.5f
        else -> 0f
    }
    val morphProgress = animateFloatAsState(targetValue = target, label = "statusMorph")
    val morph = remember { Morph(MaterialShapes.Circle, MaterialShapes.Clover4Leaf) }
    val shape = remember(morph, morphProgress) {
        MorphShape(morph) { morphProgress.value }
    }
    Box(
        Modifier
            .size(22.dp)
            .background(fill, shape)
    )
}

/** 将 Morph 进度映射为可绘制 Shape，供 background/clip 使用。 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private class MorphShape(
    private val morph: Morph,
    private val progress: () -> Float
) : Shape {
    private val path = Path()

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        path.reset()
        morph.toPath(progress().coerceIn(0f, 1f), path)
        path.transform(Matrix().apply { scale(size.width, size.height) })
        return Outline.Generic(path)
    }
}

@Composable
private fun EffectiveStatusPill(status: TaskStatus, strings: Strings) {
    val label = when (status) {
        TaskStatus.DONE -> strings.statusDone
        TaskStatus.HALF_DONE -> strings.statusHalfDone
        TaskStatus.DELETED -> strings.statusDeleted
        TaskStatus.NOT_DONE -> strings.statusNotDone
    }
    Text(
        label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun effectiveColorFor(task: TaskItem): Color {
    val hex = ProgressEngine.effectiveColor(task)
    return HexColor.parse(hex) ?: if (hex == "auto") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary
}

/** Material 3 Expressive 强调减速贝塞尔曲线 (0.05, 0.7, 0.1, 1.0)。 */
private val ProgressBezierEasing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

/** Material 3 Expressive 波浪进度条（进度变化使用贝塞尔曲线缓动）。 */
@Composable
private fun AnimatedProgressBar(
    fraction: Double,
    color: Color,
    trackColor: Color = WavyProgressIndicatorDefaults.trackColor
) {
    val animated by animateFloatAsState(
        targetValue = fraction.toFloat().coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700, easing = ProgressBezierEasing),
        label = "progress"
    )
    LinearWavyProgressIndicator(
        progress = { animated },
        modifier = Modifier.fillMaxWidth(),
        color = color,
        trackColor = trackColor
    )
}

private fun percentText(fraction: Double): String =
    "${(fraction.coerceIn(0.0, 1.0) * 100).toInt()}%"