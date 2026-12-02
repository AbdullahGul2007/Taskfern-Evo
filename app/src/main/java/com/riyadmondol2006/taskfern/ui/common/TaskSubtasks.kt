package com.riyadmondol2006.taskfern.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.SubdirectoryArrowRight
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.riyadmondol2006.taskfern.R
import com.riyadmondol2006.taskfern.data.db.SubtaskEntity
import kotlinx.coroutines.flow.Flow

/** What a task row needs to show its subtasks inline and tick them from the list. */
interface SubtaskRowActions {
    fun observeSubtasks(taskId: Long): Flow<List<SubtaskEntity>>
    fun toggleSubtask(subtask: SubtaskEntity)
}

/**
 * Compact badge showing the parent task title when viewing or inspecting subtask context.
 */
@Composable
internal fun SubtaskParentBadge(parentTitle: String, modifier: Modifier = Modifier) {
    if (parentTitle.isBlank()) return
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.SubdirectoryArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = parentTitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * The "☑ 1/3 ⌄" chip on a task row. Small to look at, 48 dp to touch; read out as "Show 3 subtasks" or
 * "Hide subtasks", with the progress as its state.
 */
@Composable
internal fun SubtaskChip(done: Int, total: Int, expanded: Boolean, onClick: () -> Unit) {
    val allDone = total > 0 && done >= total
    val label = if (expanded) stringResource(R.string.subtasks_hide) else pluralStringResource(R.plurals.subtasks_show, total, total)
    val state = pluralStringResource(R.plurals.subtasks_done_of, total, done, total)
    val containerColor = when {
        expanded -> MaterialTheme.colorScheme.secondaryContainer
        allDone -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHighest
    }
    val tint = when {
        expanded -> MaterialTheme.colorScheme.onSecondaryContainer
        allDone -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = containerColor,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .semantics {
                contentDescription = label
                stateDescription = state
            },
    ) {
        Row(
            Modifier
                .padding(start = 10.dp, end = 8.dp)
                .clearAndSetSemantics {},
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (allDone) Icons.Outlined.CheckCircle else Icons.Outlined.Checklist,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text("$done/$total", style = MaterialTheme.typography.labelMedium, color = tint, maxLines = 1)
            Icon(
                imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * A task's subtasks inside its row, each with a checkbox and clear completion state icon.
 */
@Composable
internal fun InlineSubtasks(
    taskId: Long,
    actions: SubtaskRowActions,
    modifier: Modifier = Modifier,
    parentTitle: String? = null,
) {
    val flow = remember(taskId, actions) { actions.observeSubtasks(taskId) }
    val subtasks by flow.collectAsStateWithLifecycle(initialValue = emptyList())
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(modifier.fillMaxWidth().padding(start = 16.dp, end = 14.dp, bottom = 6.dp)) {
        if (!parentTitle.isNullOrBlank()) {
            SubtaskParentBadge(
                parentTitle = parentTitle,
                modifier = Modifier.padding(start = 8.dp, bottom = 4.dp),
            )
        }
        subtasks.forEach { s ->
            key(s.id) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(MaterialTheme.shapes.small)
                        .toggleable(value = s.done, role = Role.Checkbox, onValueChange = { actions.toggleSubtask(s) }),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = s.done, onCheckedChange = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        s.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (s.done) muted else MaterialTheme.colorScheme.onSurface,
                        textDecoration = if (s.done) TextDecoration.LineThrough else null,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 4.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = if (s.done) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (s.done) MaterialTheme.colorScheme.primary else muted,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}
