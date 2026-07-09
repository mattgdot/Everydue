package com.app.dailytodo.presentation.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.app.dailytodo.R
import com.app.dailytodo.presentation.todo.TodoListViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: TodoListViewModel,
    onBack: () -> Unit,
    appVersion: String = "1.0",
) {
    val themeMode by viewModel.themeMode.collectAsState()
    val voiceLocale by viewModel.voiceLocale.collectAsState()
    
    var showThemeDialog by remember { mutableStateOf(false) }
    val selectedTheme = when (themeMode) {
        1 -> stringResource(R.string.light)
        2 -> stringResource(R.string.dark)
        else -> stringResource(R.string.system_default)
    }
    
    var showLanguageDialog by remember { mutableStateOf(false) }
    val selectedLanguage = remember(voiceLocale) {
        if (voiceLocale.isBlank()) "System Default" // Will be translated in dialog
        else Locale.forLanguageTag(voiceLocale).displayName
    }
    
    var showChangelogDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back_description))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(modifier = Modifier.weight(1f)) {
                item {
                    SettingsItem(
                        icon = Icons.Default.Palette,
                        title = stringResource(R.string.app_theme),
                        subtitle = selectedTheme,
                        onClick = { showThemeDialog = true }
                    )
                }
                item {
                    SettingsItem(
                        icon = Icons.Default.Language,
                        title = stringResource(R.string.voice_language),
                        subtitle = if (voiceLocale.isBlank()) stringResource(R.string.system_default) else selectedLanguage,
                        onClick = { showLanguageDialog = true }
                    )
                }
                item {
                    SettingsItem(
                        icon = Icons.Default.Update,
                        title = stringResource(R.string.changelog),
                        subtitle = stringResource(R.string.changelog_subtitle),
                        onClick = { showChangelogDialog = true }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.version_format, appVersion),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showThemeDialog) {
        val themes = listOf(
            stringResource(R.string.system_default) to 0,
            stringResource(R.string.light) to 1,
            stringResource(R.string.dark) to 2
        )
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text(stringResource(R.string.select_theme)) },
            text = {
                Column {
                    themes.forEach { (name, mode) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setThemeMode(mode)
                                    showThemeDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = themeMode == mode, onClick = null)
                            Spacer(Modifier.width(8.dp))
                            Text(name)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    if (showLanguageDialog) {
        val locales = remember {
            Locale.getAvailableLocales()
                .filter { it.displayLanguage.isNotBlank() }
                .distinctBy { it.language }
                .sortedBy { it.displayName }
        }
        
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(stringResource(R.string.select_language)) },
            text = {
                Box(modifier = Modifier.heightIn(max = 400.dp)) {
                    LazyColumn {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.setVoiceLocale("")
                                        showLanguageDialog = false
                                    }
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = voiceLocale.isBlank(), onClick = null)
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.system_default))
                            }
                        }
                        items(locales.size) { index ->
                            val locale = locales[index]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.setVoiceLocale(locale.toLanguageTag())
                                        showLanguageDialog = false
                                    }
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = voiceLocale == locale.toLanguageTag(), onClick = null)
                                Spacer(Modifier.width(8.dp))
                                Text(locale.displayName)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    if (showChangelogDialog) {
        AlertDialog(
            onDismissRequest = { showChangelogDialog = false },
            title = { Text(stringResource(R.string.changelog)) },
            text = {
                Column {
                    Text("v${appVersion}", style = MaterialTheme.typography.titleSmall)
                    Text("• " + stringResource(R.string.rebranded))
                }
            },
            confirmButton = {
                TextButton(onClick = { showChangelogDialog = false }) { Text(stringResource(R.string.close)) }
            }
        )
    }
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = { Text(subtitle) },
        leadingContent = { Icon(icon, contentDescription = null) },
        modifier = Modifier.clickable(onClick = onClick)
    )
}