package com.example.tresenrayas.domain.usecase

import com.example.tresenrayas.domain.model.Board
import com.example.tresenrayas.domain.model.CellValue
import javax.inject.Inject

class CheckWinnerUseCase @Inject constructor() {

    private val winningCombinations = listOf(
        listOf(0, 1, 2),
        listOf(3, 4, 5),
        listOf(6, 7, 8),
        listOf(0, 3, 6),
        listOf(1, 4, 7),
        listOf(2, 5, 8),
        listOf(0, 4, 8),
        listOf(2, 4, 6)
    )

    operator fun invoke(board: Board): CellValue? {
        for ((a, b, c) in winningCombinations) {
            val cell = board.cells[a]
            if (cell != CellValue.EMPTY &&
                cell == board.cells[b] &&
                cell == board.cells[c]
            ) {
                return cell
            }
        }
        return null
    }
}