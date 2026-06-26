package com.example

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    
    NavHost(navController = navController, startDestination = "menu") {
        composable("menu") {
            MenuScreen(
                onPlayClick = { navController.navigate("game") },
                onAboutClick = { navController.navigate("about") },
                onPrivacyClick = { navController.navigate("privacy") }
            )
        }
        composable("game") {
            GameScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
        composable("about") {
            AboutScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
        composable("privacy") {
            PrivacyPolicyScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
