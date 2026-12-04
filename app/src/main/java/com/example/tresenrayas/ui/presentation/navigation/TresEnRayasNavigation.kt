package com.example.tresenrayas.ui.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.tresenrayas.ui.presentation.game.LobbyScreen
import com.example.tresenrayas.ui.presentation.lobby.GameScreen

@Composable
fun TresEnRayasNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "lobby") {
        composable("lobby") {
            LobbyScreen { gameId, playerId ->
                navController.navigate("game/$gameId/$playerId")
            }
        }

        composable("game/{gameId}/{playerId}") { backStackEntry ->
            GameScreen(
                gameId = backStackEntry.arguments?.getString("gameId") ?: "",
                playerId = backStackEntry.arguments?.getString("playerId") ?: "",
                onExit = { navController.popBackStack() }
            )
        }

    }
}