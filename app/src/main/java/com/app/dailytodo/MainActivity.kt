package com.app.dailytodo

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.core.util.Consumer
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.app.dailytodo.presentation.components.AppDrawer
import com.app.dailytodo.presentation.navigation.NavGraph
import com.app.dailytodo.presentation.todo.TodoListViewModel
import com.app.dailytodo.ui.theme.Daily20Theme
import com.google.firebase.Firebase
import com.google.firebase.analytics.analytics
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import androidx.core.net.toUri

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Firebase.analytics

        setContent {
            val vm: TodoListViewModel = viewModel()
            val currentIntent = remember { mutableStateOf(intent) }

            DisposableEffect(Unit) {
                val listener = Consumer<Intent> { currentIntent.value = it }
                addOnNewIntentListener(listener)
                onDispose { removeOnNewIntentListener(listener) }
            }

            LaunchedEffect(currentIntent.value) {
                handleIntent(currentIntent.value, vm)
            }
            
            val themeMode by vm.themeMode.collectAsState()
            val darkTheme = when (themeMode) {
                1 -> false // Light
                2 -> true  // Dark
                else -> isSystemInDarkTheme()
            }

            Daily20Theme(darkTheme = darkTheme) {
                val navController = rememberNavController()
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route ?: "lists"
                val isRootScreen = currentRoute == "lists"

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    gesturesEnabled = isRootScreen,
                    drawerContent = {
                        val drawerRoute = when {
                            currentRoute.startsWith("items/") -> "lists"
                            currentRoute == "privacy" -> "privacy"
                            currentRoute == "faq" -> "faq"
                            currentRoute == "settings" -> "settings"
                            else -> "lists"
                        }
                        AppDrawer(
                            currentRoute = drawerRoute,
                            onItemClick = { item ->
                                scope.launch { drawerState.close() }
                                when (item.route) {
                                    "contact" -> {
                                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                                            data = "mailto:decosoftapps@gmail.com".toUri()
                                        }
                                        
                                        try {
                                            startActivity(intent)
                                        } catch (_: Exception) {
                                            // Fallback
                                        }
                                    }
                                    else -> {
                                        if (currentRoute != item.route) {
                                            navController.navigate(item.route) {
                                                popUpTo(navController.graph.startDestinationId)
                                                launchSingleTop = true
                                            }
                                        }
                                    }
                                }
                            }
                        )
                    }
                ) {
                    NavGraph(
                        navController = navController,
                        viewModel = vm,
                        onOpenDrawer = { scope.launch { drawerState.open() } }
                    )
                }
            }
        }
    }

    private fun handleIntent(intent: Intent?, viewModel: TodoListViewModel) {
        intent?.data?.let { uri ->
            if (uri.host == "dailytodoapp.github.io" && uri.path?.startsWith("/list/") == true) {
                val listId = uri.lastPathSegment
                viewModel.addSharedList(listId)
            }
        }
    }
}
