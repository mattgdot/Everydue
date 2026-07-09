package com.app.dailytodo.presentation.items

import android.content.Intent
import android.speech.RecognizerIntent
import java.util.Locale
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.app.dailytodo.R
import com.app.dailytodo.domain.model.ItemModel
import com.app.dailytodo.presentation.components.ListDialog
import com.app.dailytodo.presentation.todo.TodoListViewModel
import kotlinx.coroutines.launch
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemsScreen(
    listId: String,
    viewModel: TodoListViewModel,
    onBack: () -> Unit
) {
    val currentList by viewModel.currentList.collectAsState()
    val isItemsLoading by viewModel.isItemsLoading.collectAsState()
    val voiceLocale by viewModel.voiceLocale.collectAsState()
    
    var newItemName by remember { mutableStateOf("") }
    var itemToRename by remember { mutableStateOf<ItemModel?>(null) }
    var itemToNote by remember { mutableStateOf<ItemModel?>(null) }
    var showMenu by remember { mutableStateOf(false) }
    var showDeleteCheckedConfirm by remember { mutableStateOf(false) }
    var showDeleteAllConfirm by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val hapticFeedback = LocalHapticFeedback.current
    
    val shareText = stringResource(R.string.share_text, "https://dailytodoapp.github.io/list/$listId")
    val shareTitle = stringResource(R.string.share_list)
    val speakToAddPrompt = stringResource(R.string.speak_to_add)

    val lazyListState = rememberLazyListState()
    val reorderableLazyListState = rememberReorderableLazyListState(lazyListState) { from, to ->
        viewModel.moveItem(listId, from.index, to.index)
        hapticFeedback.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
    }

    val addItemAction = { name: String ->
        if (name.isNotBlank()) {
            viewModel.addItem(listId, name)
        }
    }

    LaunchedEffect(currentList?.content?.size) {
        val size = currentList?.content?.size ?: 0
        if (size > 0) {
            lazyListState.animateScrollToItem(0)
        }
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val spokenText = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.get(0)
            if (!spokenText.isNullOrBlank()) {
                addItemAction(spokenText)
            }
        }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(currentList?.name ?: stringResource(R.string.items)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back_description))
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, shareTitle))
                    }) {
                        Icon(Icons.Default.Share, contentDescription = stringResource(R.string.share_list))
                    }
                    IconButton(onClick = { showMenu = !showMenu }) {
                        Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.menu_description))
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.sort_alphabetically), fontSize = 18.sp) },
                            onClick = { viewModel.sortItemsAlphabetically(listId); showMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.check_all), fontSize = 18.sp) },
                            onClick = { viewModel.checkAllItems(listId, true); showMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.uncheck_all), fontSize = 18.sp) },
                            onClick = { viewModel.checkAllItems(listId, false); showMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.delete_checked), color = MaterialTheme.colorScheme.error, fontSize = 18.sp) },
                            onClick = { showDeleteCheckedConfirm = true; showMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.delete_all), color = MaterialTheme.colorScheme.error, fontSize = 18.sp) },
                            onClick = { showDeleteAllConfirm = true; showMenu = false }
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newItemName,
                        onValueChange = { newItemName = it },
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(focusRequester),
                        placeholder = { Text(stringResource(R.string.quick_add_item), fontSize = 20.sp) },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 20.sp),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                addItemAction(newItemName)
                                newItemName = ""
                            }
                        ),
                        colors = TextFieldDefaults.colors(
                            unfocusedContainerColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                if (voiceLocale.isNotBlank()) {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, voiceLocale)
                                } else {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
                                }
                                putExtra(RecognizerIntent.EXTRA_PROMPT, speakToAddPrompt)
                            }
                            try {
                                focusManager.clearFocus()
                                speechLauncher.launch(intent)
                            } catch (e: Exception) {
                                // Speech not supported
                            }
                        }
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = stringResource(R.string.voice_input_description))
                    }
                    IconButton(
                        onClick = {
                            addItemAction(newItemName)
                            newItemName = ""
                        },
                        enabled = newItemName.isNotBlank()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_description))
                    }
                }
            }
        }
    ) { padding ->
        if (isItemsLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            currentList?.let { list ->
                if (list.content.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.no_items),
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
                        contentPadding = PaddingValues(top = 12.dp, bottom = 12.dp)
                    ) {
                        itemsIndexed(list.content, key = { _, item -> item.id }) { index, item ->
                            ReorderableItem(reorderableLazyListState, key = item.id) { isDragging ->
                                ItemRow(
                                    item = item,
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
                                    onToggle = { viewModel.toggleItem(listId, item) },
                                    onEdit = { itemToRename = item },
                                    onAddNote = { itemToNote = item },
                                    onDeleteNote = { viewModel.updateItemNote(listId, item.id, "") },
                                    onDelete = { viewModel.deleteItem(listId, item.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteCheckedConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteCheckedConfirm = false },
            title = { Text(stringResource(R.string.delete_checked_items_title)) },
            text = { Text(stringResource(R.string.delete_checked_items_confirm)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteCheckedItems(listId)
                        showDeleteCheckedConfirm = false
                    }
                ) {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteCheckedConfirm = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showDeleteAllConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteAllConfirm = false },
            title = { Text(stringResource(R.string.delete_all_items_title)) },
            text = { Text(stringResource(R.string.delete_all_items_confirm)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteAllItems(listId)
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

    itemToRename?.let { item ->
        ListDialog(
            initialName = item.name,
            title = stringResource(R.string.rename_item),
            onDismiss = { itemToRename = null },
            onConfirm = { newName ->
                viewModel.renameItem(listId, item.id, newName)
                itemToRename = null
            }
        )
    }

    itemToNote?.let { item ->
        ListDialog(
            initialName = item.note,
            title = if (item.note.isBlank()) stringResource(R.string.add_note) else stringResource(R.string.edit_note),
            onDismiss = { itemToNote = null },
            onConfirm = { note ->
                viewModel.updateItemNote(listId, item.id, note)
                itemToNote = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemRow(
    item: ItemModel,
    modifier: Modifier = Modifier,
    dragHandleModifier: Modifier = Modifier,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onAddNote: () -> Unit,
    onDeleteNote: () -> Unit,
    onDelete: () -> Unit
) {
    var showItemMenu by remember { mutableStateOf(false) }
    val tooltipState = rememberTooltipState()
    val scope = rememberCoroutineScope()

    ListItem(
        modifier = modifier
            .padding(vertical = 0.dp)
            .heightIn(min = 48.dp),
        headlineContent = {
            Text(
                text = item.name,
                textDecoration = if (item.checked) TextDecoration.LineThrough else null,
                color = if (item.checked) Color.Gray else Color.Unspecified,
                fontSize = 21.sp,
                lineHeight = 24.sp
            )
        },
        leadingContent = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 0.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DragHandle,
                    contentDescription = stringResource(R.string.drag_handle_description),
                    modifier = dragHandleModifier
                        .padding(end = 4.dp)
                        .size(24.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
                Checkbox(
                    checked = item.checked,
                    onCheckedChange = { onToggle() },
                    modifier = Modifier.size(40.dp)
                )
            }
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (item.note.isNotBlank()) {
                    TooltipBox(
                        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(),
                        tooltip = {
                            PlainTooltip {
                                Text(text = item.note, fontSize = 16.sp)
                            }
                        },
                        state = tooltipState
                    ) {
                        IconButton(
                            onClick = {
                                scope.launch { tooltipState.show() }
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Info,
                                contentDescription = stringResource(R.string.item_note_description),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                Box {
                    IconButton(
                        onClick = { showItemMenu = true },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = stringResource(R.string.item_menu_description),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = showItemMenu,
                        onDismissRequest = { showItemMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.edit), fontSize = 18.sp) },
                            onClick = { onEdit(); showItemMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text(if (item.note.isBlank()) stringResource(R.string.add_note) else stringResource(R.string.edit_note), fontSize = 18.sp) },
                            onClick = { onAddNote(); showItemMenu = false }
                        )
                        if (item.note.isNotBlank()) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.delete_note), fontSize = 18.sp) },
                                onClick = { onDeleteNote(); showItemMenu = false }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error, fontSize = 18.sp) },
                            onClick = { onDelete(); showItemMenu = false }
                        )
                    }
                }
            }
        }
    )
}
