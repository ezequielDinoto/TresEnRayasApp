package com.example.tresenrayas.ui.presentation.navigation

import GameScreen
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.tresenrayas.ui.presentation.lobby.LobbyScreen

@Composable
fun TresEnRayasNavigation(onCloseApp: () -> Unit) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "lobby") {

        composable("lobby") {
            LobbyScreen(
                onGameReady = { gameId, playerId ->
                    navController.navigate("game/$gameId/$playerId")
                },
                onExit = onCloseApp            // atrás en el lobby = cerrar la app
            )
        }

        composable("game/{gameId}/{playerId}") { backStackEntry ->
            GameScreen(
                gameId = backStackEntry.arguments?.getString("gameId") ?: "",
                playerId = backStackEntry.arguments?.getString("playerId") ?: "",
                onExit = { navController.popBackStack() }   // vuelve al lobby
            )
        }
    }
}