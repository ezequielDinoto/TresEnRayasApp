package com.example.tresenrayas.domain.model

sealed class GameStatus {
    data object Waiting : GameStatus()   // Esperando al segundo jugador
    data object Playing : GameStatus()   // Partida en curso
    data class Finished(
        val winner: CellValue?      // null = empate, X u O = ganador
    ) : GameStatus()
}