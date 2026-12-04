package com.example.tresenrayas.data.remote.model

data class GameDto(
    val id: String = "",
    val playerXId: String = "",
    val playerXName: String = "",
    val playerOId: String? = null,
    val playerOName: String? = null,
    val cells: List<String> = List(9) { "EMPTY" },
    val currentTurn: String = "X",
    val status: String = "WAITING"
)