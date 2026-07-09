package com.app.dailytodo.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.app.dailytodo.presentation.items.ItemsScreen
import com.app.dailytodo.presentation.lists.ListsScreen
import com.app.dailytodo.presentation.settings.SettingsScreen
import com.app.dailytodo.presentation.todo.TodoListViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    viewModel: TodoListViewModel,
    onOpenDrawer: () -> Unit
) {
    val context = LocalContext.current
    val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
    val appVersion = packageInfo.versionName ?: "1.0"
    
    val onBack = { navController.popBackStack(); Unit }

    NavHost(navController = navController, startDestination = "lists") {
        composable("lists") {
            ListsScreen(
                viewModel = viewModel,
                onListClick = { listId ->
                    viewModel.selectList(listId)
                    navController.navigate("items/$listId")
                },
                onOpenDrawer = onOpenDrawer
            )
        }
        composable("items/{listId}") { backStackEntry ->
            val listId = backStackEntry.arguments?.getString("listId") ?: ""
            ItemsScreen(
                listId = listId,
                viewModel = viewModel,
                onBack = onBack
            )
        }
        composable("settings") { 
            SettingsScreen(
                viewModel = viewModel,
                onBack = onBack,
                appVersion = appVersion
            )
        }
        composable("privacy") {
            WebViewScreen(
                title = "Privacy Policy",
                url = "https://dailytodoapp.github.io/privacypolicy.html",
                onBack = onBack
            )
        }
        composable("faq") {
            WebViewScreen(
                title = "FAQ",
                url = "https://dailytodoapp.github.io/faq.html",
                onBack = onBack
            )
        }
    }
}
