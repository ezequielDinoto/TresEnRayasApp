package com.example.tresenrayas.domain.model


data class Player(
    val id: String,          // UUID o UID de Firebase
    val name: String,
    val symbol: CellValue    // X u O
)