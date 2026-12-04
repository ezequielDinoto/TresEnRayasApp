package com.example.tresenrayas.domain.usecase

import com.example.tresenrayas.domain.model.CellValue
import com.example.tresenrayas.domain.model.Game
import com.example.tresenrayas.domain.model.GameStatus
import com.example.tresenrayas.data.repository.GameRepository
import javax.inject.Inject

// UseCases
class MakeMoveUseCase @Inject constructor(
    private val repository: GameRepository,
    private val checkWinner: CheckWinnerUseCase
) {
    sealed class Result {
        data object Success : Result()
        object CellOccupied : Result()
        object NotYourTurn : Result()
        object GameNotActive : Result()
    }

    suspend operator fun invoke(
        game: Game,
        index: Int,
        playerId: String
    ): Result {
        // 1. ¿La partida está en curso?
        if (game.status !is GameStatus.Playing) return Result.GameNotActive

        // 2. ¿Es el turno de este jugador?
        val currentPlayer = if (game.currentTurn == CellValue.X)
            game.playerX else game.playerO

        if (currentPlayer?.id != playerId) return Result.NotYourTurn

        // 3. ¿La celda está libre?
        if (game.board.cells[index] != CellValue.EMPTY) return Result.CellOccupied

        // 4. Todo válido → enviamos a Firebase
            repository.makeMove(game.id, index, game.currentTurn)

        return Result.Success
    }
}