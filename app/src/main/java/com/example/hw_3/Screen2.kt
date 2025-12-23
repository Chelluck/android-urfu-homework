package com.example.hw_3

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import com.example.hw_3.screens.FavoritesScreen

@Composable
fun Screen2(navController: NavHostController) {
    FavoritesScreen(navController = navController)
}