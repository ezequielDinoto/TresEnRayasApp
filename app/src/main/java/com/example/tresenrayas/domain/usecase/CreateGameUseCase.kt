package com.example.tresenrayas.domain.usecase

import com.example.tresenrayas.domain.model.Player
import com.example.tresenrayas.data.repository.GameRepository
import javax.inject.Inject

class CreateGameUseCase @Inject constructor(
    private val repository: GameRepository
) {
    suspend operator fun invoke(player: Player): String =  // 👈 operator fun invoke
        repository.createGame(player)
}