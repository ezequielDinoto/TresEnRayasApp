package com.example.tresenrayas.ui.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tresenrayas.domain.model.Game
import com.example.tresenrayas.domain.usecase.DeleteGameUseCase
import com.example.tresenrayas.domain.usecase.MakeMoveUseCase
import com.example.tresenrayas.domain.usecase.ObserveGameUseCase
import com.example.tresenrayas.domain.usecase.RematchUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GameViewModel @Inject constructor(
    private val observeGameUseCase: ObserveGameUseCase,
    private val makeMoveUseCase: MakeMoveUseCase,
    private val deleteGameUseCase: DeleteGameUseCase,
    private val rematchUseCase: RematchUseCase
) : ViewModel() {

    private val _game = MutableStateFlow<Game?>(null)
    val game: StateFlow<Game?> = _game.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _opponentLeft = MutableStateFlow(false)
    val opponentLeft: StateFlow<Boolean> = _opponentLeft.asStateFlow()

    private var currentGameId: String = ""
    private var currentPlayerId: String = ""
    private var started = false
    private var hasReceivedGame = false

    fun startObserving(gameId: String, playerId: String) {
        if (started) return
        started = true
        currentGameId = gameId
        currentPlayerId = playerId

        viewModelScope.launch {
            try {
                observeGameUseCase(gameId).collect { game ->
                    if (game != null) {
                        hasReceivedGame = true
                        _game.value = game
                    } else if (hasReceivedGame) {
                        _opponentLeft.value = true   // la partida existía y desapareció
                    }
                }
            } catch (e: Exception) {
                _error.value = "Se perdió la conexión"
            }
        }
    }

    fun makeMove(index: Int) {
        val currentGame = _game.value ?: return
        viewModelScope.launch {
            val result = makeMoveUseCase(currentGame, index, currentPlayerId)
            _error.value = when (result) {
                is MakeMoveUseCase.Result.Success -> null
                is MakeMoveUseCase.Result.NotYourTurn -> "Esperá tu turno"
                is MakeMoveUseCase.Result.CellOccupied -> "Esa celda está ocupada"
                else -> "No se pudo hacer el movimiento"
            }
        }
    }

    fun rematch() {
        if (currentGameId.isNotEmpty()) rematchUseCase(currentGameId)
    }

    override fun onCleared() {
        if (currentGameId.isNotEmpty()) deleteGameUseCase(currentGameId)
        super.onCleared()
    }
}