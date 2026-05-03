package com.blueray.claudedemo.ui.list

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.blueray.claudedemo.R
import com.blueray.claudedemo.data.Priority
import com.blueray.claudedemo.data.Todo
import com.blueray.claudedemo.ui.util.formatDueDate
import org.koin.androidx.compose.koinViewModel
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoListScreen(onOpenDetails: (Long) -> Unit) {
    val vm: TodoListViewModel = koinViewModel()
    val todos by vm.todos.collectAsStateWithLifecycle()
    val selectedIds by vm.selectedIds.collectAsStateWithLifecycle()
    val inSelection by vm.selectionMode.collectAsStateWithLifecycle()

    var pendingSingleDelete by remember { mutableStateOf<Todo?>(null) }
    var showBulkDeleteConfirm by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = inSelection) { vm.clearSelection() }

    val lazyListState = rememberLazyListState()
    val reorderState = rememberReorderableLazyListState(lazyListState) { from, to ->
        vm.move(from.index, to.index)
    }

    Scaffold(
        topBar = {
            if (inSelection) {
                TopAppBar(
                    title = { Text(stringResource(R.string.selected_count, selectedIds.size)) },
                    navigationIcon = {
                        IconButton(onClick = { vm.clearSelection() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_cancel_selection)
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { vm.selectAll() },
                            enabled = todos.isNotEmpty() && selectedIds.size < todos.size
                        ) {
                            Icon(
                                Icons.Default.DoneAll,
                                contentDescription = stringResource(R.string.cd_select_all)
                            )
                        }
                        IconButton(
                            onClick = { if (selectedIds.isNotEmpty()) showBulkDeleteConfirm = true }
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = stringResource(R.string.cd_delete_selected),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                )
            } else {
                TopAppBar(
                    title = { Text(stringResource(R.string.list_title)) },
                    actions = {
                        IconButton(onClick = { showLanguageDialog = true }) {
                            Icon(
                                Icons.Default.Language,
                                contentDescription = stringResource(R.string.cd_change_language)
                            )
                        }
                        IconButton(
                            onClick = { vm.enterSelectionMode() },
                            enabled = todos.isNotEmpty()
                        ) {
                            Icon(
                                Icons.Default.Checklist,
                                contentDescription = stringResource(R.string.cd_select_to_delete)
                            )
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            if (!inSelection) {
                FloatingActionButton(onClick = { vm.create(onOpenDetails) }) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = stringResource(R.string.cd_new_todo)
                    )
                }
            }
        }
    ) { padding ->
        if (todos.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    stringResource(R.string.list_empty),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyColumn(
                state = lazyListState,
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                items(todos, key = { it.id }) { todo ->
                    ReorderableItem(reorderState, key = todo.id) { _ ->
                        val isSelected = todo.id in selectedIds
                        TodoRow(
                            todo = todo,
                            isSelected = isSelected,
                            inSelectionMode = inSelection,
                            dragHandle = if (inSelection) null else ({
                                Icon(
                                    Icons.Default.DragHandle,
                                    contentDescription = stringResource(R.string.cd_drag_to_reorder),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .then(with(this@ReorderableItem) { Modifier.draggableHandle() })
                                )
                            }),
                            onToggle = { vm.toggleDone(todo) },
                            onClick = {
                                if (inSelection) vm.toggleSelection(todo.id)
                                else onOpenDetails(todo.id)
                            },
                            onLongClick = { vm.toggleSelection(todo.id) },
                            onRequestDelete = { pendingSingleDelete = todo }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }

    if (showLanguageDialog) {
        LanguageDialog(onDismiss = { showLanguageDialog = false })
    }

    pendingSingleDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingSingleDelete = null },
            title = { Text(stringResource(R.string.confirm_delete_one_title)) },
            text = {
                Text(
                    if (target.title.isBlank())
                        stringResource(R.string.confirm_delete_simple)
                    else stringResource(R.string.confirm_delete_named, target.title)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.delete(target)
                    pendingSingleDelete = null
                }) {
                    Text(
                        stringResource(R.string.action_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingSingleDelete = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (showBulkDeleteConfirm) {
        val count = selectedIds.size
        AlertDialog(
            onDismissRequest = { showBulkDeleteConfirm = false },
            title = {
                Text(
                    if (count == 1) stringResource(R.string.confirm_delete_one_count_title)
                    else stringResource(R.string.confirm_delete_count_title, count)
                )
            },
            text = { Text(stringResource(R.string.confirm_delete_simple)) },
            confirmButton = {
                TextButton(onClick = {
                    showBulkDeleteConfirm = false
                    vm.deleteSelected()
                }) {
                    Text(
                        stringResource(R.string.action_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showBulkDeleteConfirm = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun TodoRow(
    todo: Todo,
    isSelected: Boolean,
    inSelectionMode: Boolean,
    dragHandle: (@Composable () -> Unit)?,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onRequestDelete: () -> Unit,
) {
    val priority = Priority.fromName(todo.priority)
    val resources = LocalContext.current.resources
    // Swipe-to-delete is disabled while in selection mode (the bulk delete is the right tool).
    val rowContent: @Composable () -> Unit = {
        val rowBg = if (isSelected)
            MaterialTheme.colorScheme.secondaryContainer
        else MaterialTheme.colorScheme.surface
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(rowBg)
                .combinedClickable(onClick = onClick, onLongClick = onLongClick)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .size(width = 4.dp, height = 36.dp)
                    .background(priority.color, RoundedCornerShape(2.dp))
            )
            Checkbox(
                checked = todo.isDone,
                onCheckedChange = { onToggle() },
                modifier = Modifier.padding(start = 4.dp),
                enabled = !inSelectionMode
            )
            Column(
                modifier = Modifier.weight(1f).padding(start = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = todo.title.ifBlank { stringResource(R.string.untitled) },
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textDecoration = if (todo.isDone) TextDecoration.LineThrough else null,
                    color = if (todo.title.isBlank())
                        MaterialTheme.colorScheme.onSurfaceVariant
                    else Color.Unspecified
                )
                if (todo.description.isNotBlank()) {
                    Text(
                        text = todo.description,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (todo.dueDate != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.DateRange,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = formatDueDate(todo.dueDate, resources),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            if (dragHandle != null) {
                Box(modifier = Modifier.padding(end = 8.dp)) { dragHandle() }
            }
        }
    }

    if (inSelectionMode) {
        rowContent()
    } else {
        val dismissState = rememberSwipeToDismissBoxState(
            confirmValueChange = { value ->
                if (value == SwipeToDismissBoxValue.EndToStart || value == SwipeToDismissBoxValue.StartToEnd) {
                    onRequestDelete()
                }
                false
            }
        )
        SwipeToDismissBox(
            state = dismissState,
            backgroundContent = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.errorContainer)
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        ) { rowContent() }
    }
}
