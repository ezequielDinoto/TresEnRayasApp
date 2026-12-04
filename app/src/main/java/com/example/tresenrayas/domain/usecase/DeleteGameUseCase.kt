package com.example.tresenrayas.domain.usecase


import com.example.tresenrayas.data.repository.GameRepository
import javax.inject.Inject

class DeleteGameUseCase @Inject constructor(
    private val repository: GameRepository
) {
    operator fun invoke(gameId: String) = repository.deleteGame(gameId)
}