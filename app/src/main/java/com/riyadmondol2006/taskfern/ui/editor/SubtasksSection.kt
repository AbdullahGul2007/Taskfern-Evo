package com.riyadmondol2006.taskfern.ui.editor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.DragIndicator
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.riyadmondol2006.taskfern.R
import com.riyadmondol2006.taskfern.data.db.SubtaskEntity
import com.riyadmondol2006.taskfern.domain.LogicalDay
import com.riyadmondol2006.taskfern.domain.SubtaskLogic
import com.riyadmondol2006.taskfern.domain.SubtaskProgress
import com.riyadmondol2006.taskfern.ui.common.DatePickerSheet
import com.riyadmondol2006.taskfern.ui.common.Formatters
import com.riyadmondol2006.taskfern.ui.common.LocalSnackbarHost
import com.riyadmondol2006.taskfern.ui.common.SubtaskParentBadge
import com.riyadmondol2006.taskfern.ui.common.TimePickerDialog
import com.riyadmondol2006.taskfern.ui.common.rememberNotificationPermissionRequest
import com.riyadmondol2006.taskfern.ui.common.showUndo
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.roundToInt

/**
 * The task's subtasks, right under its title and notes: progress, parent indicator badge when provided,
 * an always-ready "Add subtask" field (Enter adds and keeps the keyboard up; pasting several lines adds one
 * subtask per line), tick, rename in place, drag/move reordering, due date & reminder pickers, and delete with undo.
 */
@Composable
internal fun SubtasksSection(
    subtasks: List<SubtaskEntity>,
    taskOpen: Boolean,
    vm: TaskEditorViewModel,
    parentTaskTitle: String? = null,
) {
    val host = LocalSnackbarHost.current
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current
    val undoLabel = stringResource(R.string.action_undo)
    val progress = SubtaskProgress.of(subtasks.map { it.done })

    FieldRow(Icons.Outlined.Checklist) {
        Column(Modifier.fillMaxWidth()) {
            Text(
                if (progress.total == 0) stringResource(R.string.subtasks_title)
                else stringResource(R.string.subtasks_progress, progress.done, progress.total),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(top = 10.dp).semantics { heading() },
            )
            if (!parentTaskTitle.isNullOrBlank()) {
                SubtaskParentBadge(
                    parentTitle = parentTaskTitle,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
            if (progress.total > 0) {
                val fraction by animateFloatAsState(progress.fraction, label = "subtasks")
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 2.dp).height(4.dp),
                )
            }
        }
    }

    // Rows line their 48 dp checkboxes up under the section icon, so titles get the full width.
    Column(Modifier.fillMaxWidth().padding(start = 3.dp, end = 8.dp)) {
        subtasks.forEachIndexed { index, s ->
            key(s.id) {
                SubtaskEditRow(
                    subtask = s,
                    canMoveUp = index > 0,
                    canMoveDown = index < subtasks.lastIndex,
                    maxIndex = subtasks.lastIndex,
                    currentIndex = index,
                    vm = vm,
                    onDelete = {
                        vm.deleteSubtask(s)
                        scope.showUndo(host, resources.getString(R.string.subtasks_deleted), undoLabel) { vm.restoreSubtask(s) }
                    },
                )
            }
        }
        AddSubtaskField(onAdd = vm::addSubtask, onAddMany = vm::addSubtasks)
        AnimatedVisibility(taskOpen && progress.allDone) {
            AllDoneHint(onComplete = vm::toggleComplete)
        }
    }
}

@Composable
private fun SubtaskEditRow(
    subtask: SubtaskEntity,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    currentIndex: Int,
    maxIndex: Int,
    vm: TaskEditorViewModel,
    onDelete: () -> Unit,
) {
    var editing by remember(subtask.id, subtask.title) { mutableStateOf(subtask.title) }
    var hadFocus by remember(subtask.id) { mutableStateOf(false) }
    var moveMenu by remember(subtask.id) { mutableStateOf(false) }
    var expandedSchedule by rememberSaveable(subtask.id) { mutableStateOf(false) }

    var dueDate by rememberSaveable(subtask.id) { mutableStateOf<String?>(null) }
    var dueTime by rememberSaveable(subtask.id) { mutableStateOf<String?>(null) }
    var reminderDate by rememberSaveable(subtask.id) { mutableStateOf<String?>(null) }
    var reminderTime by rememberSaveable(subtask.id) { mutableStateOf<String?>(null) }

    var showDueDatePicker by remember { mutableStateOf(false) }
    var showDueTimePicker by remember { mutableStateOf(false) }
    var showReminderDatePicker by remember { mutableStateOf(false) }
    var showReminderTimePicker by remember { mutableStateOf(false) }

    val parsedDueDate = dueDate?.let(LocalDate::parse)
    val parsedDueTime = dueTime?.let(LocalTime::parse)
    val parsedReminderDate = reminderDate?.let(LocalDate::parse)
    val parsedReminderTime = reminderTime?.let(LocalTime::parse)

    val rowStepPx = with(LocalDensity.current) { 52.dp.toPx() }
    var dragOffsetY by remember(subtask.id) { mutableFloatStateOf(0f) }
    var dragging by remember(subtask.id) { mutableStateOf(false) }
    val askNotifications = rememberNotificationPermissionRequest()

    fun commit() {
        // A blank title is not saved; the field shows the stored title again.
        if (SubtaskLogic.cleanTitle(editing) == null) editing = subtask.title
        else if (editing != subtask.title) vm.renameSubtask(subtask, editing)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(if (dragging) 1f else 0f)
            .graphicsLayer { translationY = dragOffsetY },
    ) {
        Surface(
            color = if (dragging) MaterialTheme.colorScheme.secondaryContainer else androidx.compose.ui.graphics.Color.Transparent,
            shape = MaterialTheme.shapes.medium,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.DragIndicator,
                    contentDescription = stringResource(R.string.subtasks_reorder, subtask.title),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(32.dp)
                        .pointerInput(subtask.id, currentIndex, maxIndex) {
                            detectVerticalDragGestures(
                                onDragStart = { dragging = true },
                                onDragEnd = {
                                    val rawSteps = (dragOffsetY / rowStepPx).roundToInt()
                                    val clampedSteps = rawSteps.coerceIn(-currentIndex, maxIndex - currentIndex)
                                    dragOffsetY = 0f
                                    dragging = false
                                    if (clampedSteps != 0) vm.moveSubtask(subtask, clampedSteps)
                                },
                                onDragCancel = {
                                    dragOffsetY = 0f
                                    dragging = false
                                },
                                onVerticalDrag = { change, dragAmount ->
                                    change.consume()
                                    dragOffsetY += dragAmount
                                },
                            )
                        },
                )
                Checkbox(
                    checked = subtask.done,
                    onCheckedChange = { vm.setSubtaskDone(subtask, it) },
                    modifier = Modifier.semantics { contentDescription = subtask.title },
                )
                TextField(
                    value = editing,
                    onValueChange = { v -> editing = v.replace('\n', ' ').replace('\r', ' ') },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        textDecoration = if (subtask.done) TextDecoration.LineThrough else null,
                        color = if (subtask.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { commit(); defaultKeyboardAction(ImeAction.Done) }),
                    colors = transparentFieldColors(),
                    modifier = Modifier.weight(1f).onFocusChanged { f ->
                        // Save a renamed subtask when focus leaves it.
                        if (f.isFocused) hadFocus = true
                        else if (hadFocus) {
                            hadFocus = false
                            commit()
                        }
                    },
                )
                Icon(
                    imageVector = if (subtask.done) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (subtask.done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
                IconButton(onClick = { expandedSchedule = !expandedSchedule }) {
                    Icon(
                        imageVector = Icons.Outlined.Alarm,
                        contentDescription = stringResource(R.string.editor_reminders),
                        tint = if (parsedDueDate != null || parsedReminderDate != null) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
                if (canMoveUp || canMoveDown) {
                    Box {
                        IconButton(onClick = { moveMenu = true }) {
                            Icon(Icons.Outlined.SwapVert, stringResource(R.string.subtasks_reorder, subtask.title))
                        }
                        DropdownMenu(moveMenu, onDismissRequest = { moveMenu = false }) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.tasks_move_up)) },
                                leadingIcon = { Icon(Icons.Outlined.KeyboardArrowUp, null) },
                                enabled = canMoveUp,
                                onClick = { moveMenu = false; vm.moveSubtask(subtask, -1) },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.tasks_move_down)) },
                                leadingIcon = { Icon(Icons.Outlined.KeyboardArrowDown, null) },
                                enabled = canMoveDown,
                                onClick = { moveMenu = false; vm.moveSubtask(subtask, 1) },
                            )
                        }
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.Close, stringResource(R.string.subtasks_delete, subtask.title))
                }
            }
        }

        AnimatedVisibility(visible = expandedSchedule) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 40.dp, end = 8.dp, bottom = 8.dp),
            ) {
                Column(Modifier.padding(10.dp)) {
                    // Subtask Due Date & Time
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Event, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            stringResource(R.string.editor_pick_date),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = parsedDueDate != null,
                            onClick = { showDueDatePicker = true },
                            label = {
                                Text(parsedDueDate?.let(Formatters::shortDate) ?: stringResource(R.string.editor_pick_date))
                            },
                        )
                        if (parsedDueDate != null) {
                            AssistChip(
                                onClick = {
                                    dueDate = null
                                    dueTime = null
                                },
                                label = { Text(stringResource(R.string.no_date)) },
                            )
                        }
                    }
                    if (parsedDueDate != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Schedule, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(6.dp))
                            TextButton(onClick = { showDueTimePicker = true }) {
                                Text(
                                    parsedDueTime?.let { Formatters.time(LocalResources.current.let { _ -> androidx.compose.ui.platform.LocalContext.current }, it) }
                                        ?: stringResource(R.string.editor_add_time),
                                )
                            }
                            if (parsedDueTime != null) {
                                IconButton(onClick = { dueTime = null }) {
                                    Icon(Icons.Outlined.Close, stringResource(R.string.editor_remove_time), Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    // Subtask Reminder Date & Time
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Alarm, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            stringResource(R.string.editor_reminders),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = parsedReminderDate != null,
                            onClick = {
                                askNotifications()
                                showReminderDatePicker = true
                            },
                            label = {
                                Text(parsedReminderDate?.let(Formatters::shortDate) ?: stringResource(R.string.editor_pick_date))
                            },
                        )
                        if (parsedReminderDate != null) {
                            AssistChip(
                                onClick = {
                                    reminderDate = null
                                    reminderTime = null
                                },
                                label = { Text(stringResource(R.string.no_date)) },
                            )
                        }
                    }
                    if (parsedReminderDate != null) {
                        val context = androidx.compose.ui.platform.LocalContext.current
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Schedule, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(6.dp))
                            TextButton(onClick = {
                                askNotifications()
                                showReminderTimePicker = true
                            }) {
                                Text(parsedReminderTime?.let { Formatters.time(context, it) } ?: stringResource(R.string.editor_add_time))
                            }
                            if (parsedReminderTime != null) {
                                IconButton(onClick = { reminderTime = null }) {
                                    Icon(Icons.Outlined.Close, stringResource(R.string.editor_remove_time), Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDueDatePicker) {
        DatePickerSheet(
            initial = parsedDueDate ?: LogicalDay.today(),
            onPick = { picked -> dueDate = picked.toString() },
            onDismiss = { showDueDatePicker = false },
        )
    }
    if (showDueTimePicker) {
        TimePickerDialog(
            initial = parsedDueTime,
            onPick = { picked ->
                dueTime = picked.toString()
                if (dueDate == null) dueDate = LogicalDay.today().toString()
            },
            onDismiss = { showDueTimePicker = false },
            onClear = { dueTime = null },
        )
    }
    if (showReminderDatePicker) {
        DatePickerSheet(
            initial = parsedReminderDate ?: parsedDueDate ?: LogicalDay.today(),
            onPick = { picked -> reminderDate = picked.toString() },
            onDismiss = { showReminderDatePicker = false },
        )
    }
    if (showReminderTimePicker) {
        TimePickerDialog(
            initial = parsedReminderTime ?: parsedDueTime,
            onPick = { picked ->
                reminderTime = picked.toString()
                if (reminderDate == null) reminderDate = (parsedDueDate ?: LogicalDay.today()).toString()
            },
            onDismiss = { showReminderTimePicker = false },
            onClear = { reminderTime = null },
        )
    }
}

/** Enter adds the line and keeps the keyboard up for the next one; a paste with line breaks adds one per line. */
@Composable
private fun AddSubtaskField(onAdd: (String) -> Unit, onAddMany: (List<String>) -> Unit) {
    var input by rememberSaveable { mutableStateOf("") }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.AddCircleOutline, null, tint = MaterialTheme.colorScheme.primary)
        }
        TextField(
            value = input,
            onValueChange = { v ->
                val lines = SubtaskLogic.pastedLines(v)
                if (lines == null) {
                    input = v
                } else {
                    if (lines.isNotEmpty()) onAddMany(lines)
                    input = ""
                }
            },
            placeholder = { Text(stringResource(R.string.subtasks_add_hint)) },
            maxLines = 4,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
            // Handling Done ourselves keeps the focus (and the keyboard) in the field for the next subtask.
            keyboardActions = KeyboardActions(onDone = {
                if (SubtaskLogic.cleanTitle(input) != null) onAdd(input)
                input = ""
            }),
            colors = transparentFieldColors(),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun AllDoneHint(onComplete: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().padding(start = 13.dp, top = 4.dp, bottom = 4.dp),
    ) {
        Row(Modifier.padding(start = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.DoneAll, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                stringResource(R.string.subtasks_all_done),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.weight(1f).padding(vertical = 12.dp),
            )
            TextButton(onClick = onComplete) { Text(stringResource(R.string.subtasks_complete_task)) }
        }
    }
}
