package com.example.tresenrayas.domain.model

data class Board(
    val cells: List<CellValue> = List(9) { CellValue.EMPTY }
) {
    fun getCell(row: Int, col: Int): CellValue = cells[row * 3 + col]

    fun withMove(index: Int, value: CellValue): Board {
        require(cells[index] == CellValue.EMPTY) { "Celda ocupada" }
        return copy(cells = cells.toMutableList().also { it[index] = value })
    }

    fun isFull(): Boolean = cells.none { it == CellValue.EMPTY }

    // Índices de las 3 celdas ganadoras, o null si todavía no hay línea
    fun winningLine(): List<Int>? =
        WINNING_LINES.firstOrNull { (a, b, c) ->
            cells[a] != CellValue.EMPTY && cells[a] == cells[b] && cells[a] == cells[c]
        }

    companion object {
        val WINNING_LINES = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6)
        )
    }
}