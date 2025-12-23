package com.example.hw_3

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.hw_3.screens.Screen1
import com.example.hw_3.presentation.viewmodel.JokeViewModel
import com.example.hw_3.presentation.viewmodel.JokeViewModelFactory
import androidx.lifecycle.viewmodel.compose.viewModel


@Composable
fun NavigationGraph(
    navController: NavHostController,
    onBottomBarVisibilityChanged: (Boolean) -> Unit,
    jokeViewModel: JokeViewModel = viewModel(factory = JokeViewModelFactory())
) {
    NavHost(navController, startDestination = Routes.Welcome.route) {
        composable(Routes.Welcome.route) {
            onBottomBarVisibilityChanged(false)
            Welcome(navController = navController)
        }
        composable(Routes.Screen1.route) {
            onBottomBarVisibilityChanged(true)
            Screen1(navController = navController, viewModel = jokeViewModel)
        }
        composable(Routes.Screen2.route) {
            onBottomBarVisibilityChanged(true)
            Screen2()
        }
        composable(Routes.Screen3.route) {
            onBottomBarVisibilityChanged(true)
            Screen3()
        }
        composable(
            route = Routes.JokeDetail.route,
            arguments = listOf(navArgument("jokeIndex") {
                type = androidx.navigation.NavType.IntType
            })
        ) { backStackEntry ->
            onBottomBarVisibilityChanged(false)
            val jokeIndex = backStackEntry.arguments?.getInt("jokeIndex") ?: 0
            JokeDetailScreen(
                jokeIndex = jokeIndex,
                navController = navController,
                viewModel = jokeViewModel
            )
        }
    }
}