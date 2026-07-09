package com.app.dailytodo.presentation.lists

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.app.dailytodo.R
import com.app.dailytodo.domain.model.ListModel
import com.app.dailytodo.presentation.components.ListDialog
import com.app.dailytodo.presentation.components.TodoCard
import com.app.dailytodo.presentation.lists.components.DeleteListDialog
import com.app.dailytodo.presentation.todo.TodoListViewModel
import com.app.dailytodo.util.Time.toTimeDateString
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListsScreen(
    viewModel: TodoListViewModel,
    onListClick: (String) -> Unit,
    onOpenDrawer: () -> Unit
) {
    val lists by viewModel.lists.collectAsState()
    val isListsLoading by viewModel.isListsLoading.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var listToEdit by remember { mutableStateOf<ListModel?>(null) }
    var listToNote by remember { mutableStateOf<ListModel?>(null) }
    var listToDelete by remember { mutableStateOf<ListModel?>(null) }
    var showMenu by remember { mutableStateOf(false) }
    var showDeleteAllConfirm by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val lazyListState = rememberLazyListState()
    val hapticFeedback = LocalHapticFeedback.current
    val reorderableLazyListState = rememberReorderableLazyListState(lazyListState) { from, to ->
        viewModel.moveList(from.index, to.index)
        hapticFeedback.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
    }

    LaunchedEffect(Unit) {
        viewModel.newListIdEvent.collect { listId ->
            onListClick(listId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.my_lists)) },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = stringResource(R.string.menu_description))
                    }
                },
                actions = {
                    IconButton(onClick = { showMenu = !showMenu }) {
                        Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.sort_alphabetically))
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.sort_alphabetically), fontSize = 18.sp) },
                            onClick = {
                                viewModel.sortListsAlphabetically()
                                showMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.delete_all_lists), color = MaterialTheme.colorScheme.error, fontSize = 18.sp) },
                            onClick = {
                                showDeleteAllConfirm = true
                                showMenu = false
                            }
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_list_description))
            }
        }
    ) { padding ->
        if (isListsLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (lists.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.no_lists),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                state = lazyListState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp)
            ) {
                itemsIndexed(lists, key = { _, list -> list.id }) { index, list ->
                    ReorderableItem(reorderableLazyListState, key = list.id) { isDragging ->
                        TodoCard(
                            title = list.name,
                            date = list.timestamp.toTimeDateString(context),
                            note = list.note.takeUnless { it.isBlank() },
                            modifier = Modifier.zIndex(if (isDragging) 10f else 0f) // Keep dragged item on top
                                .animateItem(),
                            dragHandleModifier = Modifier.draggableHandle(
                                onDragStarted = {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                                },
                                onDragStopped = {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.GestureEnd)
                                },
                            ),
                            onListClick = { onListClick(list.id) },
                            onEditClick = { listToEdit = list },
                            onAddNoteClick = { listToNote = list },
                            onDeleteNoteClick = { viewModel.updateListNote(list.id, "") },
                            onDeleteClick = { listToDelete = list }
                        )
                    }
                }
            }
        }

        if (showAddDialog) {
            ListDialog(
                title = stringResource(R.string.new_list),
                onDismiss = { showAddDialog = false },
                onConfirm = { name ->
                    viewModel.addList(name)
                    showAddDialog = false
                }
            )
        }

        listToEdit?.let { list ->
            ListDialog(
                initialName = list.name,
                title = stringResource(R.string.edit_list_name),
                onDismiss = { listToEdit = null },
                onConfirm = { newName ->
                    viewModel.renameList(list.id, newName)
                    listToEdit = null
                }
            )
        }

        listToNote?.let { list ->
            ListDialog(
                initialName = list.note,
                title = if (list.note.isBlank()) stringResource(R.string.add_note) else stringResource(R.string.edit_note),
                onDismiss = { listToNote = null },
                onConfirm = { note ->
                    viewModel.updateListNote(list.id, note)
                    listToNote = null
                }
            )
        }

        listToDelete?.let { list ->
            DeleteListDialog(
                listName = list.name,
                isOwner = list.ownerId == viewModel.userId,
                onDismiss = { listToDelete = null },
                onConfirm = {
                    viewModel.deleteList(list.id)
                    listToDelete = null
                }
            )
        }

        if (showDeleteAllConfirm) {
            AlertDialog(
                onDismissRequest = { showDeleteAllConfirm = false },
                title = { Text(stringResource(R.string.delete_all_lists_title)) },
                text = { Text(stringResource(R.string.delete_all_lists_confirm)) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.deleteAllLists()
                            showDeleteAllConfirm = false
                        }
                    ) {
                        Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteAllConfirm = false }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            )
        }
    }
}