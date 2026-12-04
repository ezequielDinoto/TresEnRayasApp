package com.example.tresenrayas.domain.usecase

import com.example.tresenrayas.domain.model.Game
import com.example.tresenrayas.data.repository.GameRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveGameUseCase @Inject constructor(
    private val repository: GameRepository
) {
    operator fun invoke(gameId: String): Flow<Game?> =
        repository.observeGame(gameId)
}