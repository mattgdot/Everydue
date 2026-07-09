package com.app.dailytodo.presentation.lists.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.app.dailytodo.R

@Composable
fun DeleteListDialog(
    listName: String,
    isOwner: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val title = if (isOwner) stringResource(R.string.delete_list) else stringResource(R.string.remove_list)
    val message = if (isOwner) 
        stringResource(R.string.delete_list_confirm, listName)
    else 
        stringResource(R.string.remove_list_confirm, listName)
    val confirmText = if (isOwner) stringResource(R.string.delete) else stringResource(R.string.remove)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(
                onClick = onConfirm
            ) {
                Text(confirmText, color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}