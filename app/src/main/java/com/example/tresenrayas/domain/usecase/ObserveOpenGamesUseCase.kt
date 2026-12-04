package com.example.tresenrayas.domain.usecase

import com.example.tresenrayas.domain.model.OpenGame
import com.example.tresenrayas.data.repository.GameRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveOpenGamesUseCase @Inject constructor(
    private val repository: GameRepository
) {
    operator fun invoke(): Flow<List<OpenGame>> = repository.observeOpenGames()
}