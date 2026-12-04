package com.example.tresenrayas.domain.model

data class Board(
    val cells: List<CellValue> = List(9) { CellValue.EMPTY }
) {
    // Obtenés la celda por fila y columna (0-based)
    fun getCell(row: Int, col: Int): CellValue = cells[row * 3 + col]

    // Devuelve un nuevo Board con el movimiento aplicado (inmutabilidad)
    fun withMove(index: Int, value: CellValue): Board {
        require(cells[index] == CellValue.EMPTY) { "Celda ocupada" }
        return copy(cells = cells.toMutableList().also { it[index] = value })
    }

    fun isFull(): Boolean = cells.none { it == CellValue.EMPTY }
}