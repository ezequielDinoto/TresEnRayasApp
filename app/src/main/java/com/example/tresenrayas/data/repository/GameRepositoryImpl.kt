package com.example.tresenrayas.data.repository

import com.example.tresenrayas.data.remote.GameRemoteDataSource
import com.example.tresenrayas.data.remote.model.GameDto
import com.example.tresenrayas.domain.model.Board
import com.example.tresenrayas.domain.model.CellValue
import com.example.tresenrayas.domain.model.Game
import com.example.tresenrayas.domain.model.GameStatus
import com.example.tresenrayas.domain.model.OpenGame
import com.example.tresenrayas.domain.model.Player
import com.example.tresenrayas.domain.usecase.CheckWinnerUseCase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GameRepositoryImpl @Inject constructor(
    private val remoteDataSource: GameRemoteDataSource,
    private val checkWinner: CheckWinnerUseCase
) : GameRepository {

    override suspend fun createGame(player: Player): String {
        val dto = GameDto(
            playerXId = player.id,
            playerXName = player.name,
            status = "WAITING"
        )
        return remoteDataSource.createGame(dto)
    }

    override suspend fun joinGame(gameId: String, player: Player): Game {
        remoteDataSource.joinGame(gameId, player.id, player.name)
        return Game(
            id = gameId,
            playerX = Player("", "", CellValue.X),
            playerO = player,
            status = GameStatus.Playing
        )
    }

    override suspend fun makeMove(gameId: String, index: Int, symbol: CellValue) {
        val nextTurn = if (symbol == CellValue.X) "O" else "X"
        remoteDataSource.makeMove(
            gameId = gameId,
            index = index,
            symbol = symbol.name,
            nextTurn = nextTurn,
            newStatus = "PLAYING"
        )
    }

    override fun observeGame(gameId: String): Flow<Game?> =
        remoteDataSource.observeGame(gameId).map { dto -> dto?.toDomain() }

    override fun observeOpenGames(): Flow<List<OpenGame>> =
        remoteDataSource.observeOpenGames().map { list ->
            list.map { OpenGame(id = it.id, hostId = it.playerXId, hostName = it.playerXName) }
        }

    override fun deleteGame(gameId: String) = remoteDataSource.deleteGame(gameId)

    override fun resetGame(gameId: String) = remoteDataSource.resetGame(gameId)

    private fun GameDto.toDomain(): Game {
        val board = Board(cells = cells.map { CellValue.valueOf(it) })
        val playerX = Player(playerXId, playerXName, CellValue.X)
        val playerO = if (playerOId != null && playerOName != null)
            Player(playerOId, playerOName, CellValue.O) else null

        val winner = checkWinner(board)
        val gameStatus = when {
            winner != null -> GameStatus.Finished(winner)
            status == "WAITING" -> GameStatus.Waiting
            board.isFull() -> GameStatus.Finished(null)
            else -> GameStatus.Playing
        }

        return Game(
            id = id,
            playerX = playerX,
            playerO = playerO,
            board = board,
            currentTurn = CellValue.valueOf(currentTurn),
            status = gameStatus
        )
    }
}