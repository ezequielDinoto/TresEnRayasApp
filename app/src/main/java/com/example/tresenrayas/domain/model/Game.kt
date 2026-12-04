package com.example.tresenrayas.domain.model


data class Game(
    val id: String,
    val playerX: Player,
    val playerO: Player? = null,      // null hasta que se una
    val board: Board = Board(),
    val currentTurn: CellValue = CellValue.X,  // Empieza X
    val status: GameStatus = GameStatus.Waiting
)