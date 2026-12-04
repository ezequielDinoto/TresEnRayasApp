package com.example.tresenrayas.data.repository

import com.example.tresenrayas.data.remote.model.GameDto
import com.example.tresenrayas.domain.model.CellValue
import com.example.tresenrayas.domain.model.Game
import com.example.tresenrayas.domain.model.OpenGame
import com.example.tresenrayas.domain.model.Player
import kotlinx.coroutines.flow.Flow

interface GameRepository {



    // Crea una partida nueva y devuelve su ID
    suspend fun createGame(player: Player): String

    // Se une a una partida existente como jugador O
    suspend fun joinGame(gameId: String, player: Player): Game

    // Realiza un movimiento
    suspend fun makeMove(gameId: String, index: Int, symbol: CellValue)

    // Escucha los cambios de la partida en tiempo real
    fun observeOpenGames(): Flow<List<OpenGame>>

    fun trySend(dto: GameDto) {

    }

    fun deleteGame(gameId: String)

    fun observeGame(gameId: String): Flow<Game?>
    fun resetGame(gameId: String)
}
