package com.example.tresenrayas.domain.usecase

import com.example.tresenrayas.domain.model.Game
import com.example.tresenrayas.domain.model.Player
import com.example.tresenrayas.data.repository.GameRepository
import javax.inject.Inject


class JoinGameUseCase @Inject constructor(
    private val repository: GameRepository
) {
    suspend operator fun invoke(gameId: String, player: Player): Game =
        repository.joinGame(gameId, player)
}