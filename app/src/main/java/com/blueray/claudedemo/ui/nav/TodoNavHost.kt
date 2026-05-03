package com.blueray.claudedemo.ui.nav

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.blueray.claudedemo.ui.details.TodoDetailsScreen
import com.blueray.claudedemo.ui.list.TodoListScreen

private object Routes {
    const val LIST = "list"
    const val DETAILS = "details/{todoId}"
    fun details(id: Long) = "details/$id"
}

@Composable
fun TodoNavHost() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = Routes.LIST) {
        composable(Routes.LIST) {
            TodoListScreen(onOpenDetails = { id -> nav.navigate(Routes.details(id)) })
        }
        composable(
            route = Routes.DETAILS,
            arguments = listOf(navArgument("todoId") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("todoId") ?: return@composable
            TodoDetailsScreen(todoId = id, onBack = { nav.popBackStack() })
        }
    }
}
