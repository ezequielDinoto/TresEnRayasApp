package com.example.tresenrayas.ui.presentation.lobby

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tresenrayas.domain.model.Game
import com.example.tresenrayas.domain.usecase.MakeMoveUseCase
import com.example.tresenrayas.domain.usecase.ObserveGameUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GameViewModel @Inject constructor(
    private val observeGameUseCase: ObserveGameUseCase,
    private val makeMoveUseCase: MakeMoveUseCase
) : ViewModel() {

    private val _game = MutableStateFlow<Game?>(null)
    val game: StateFlow<Game?> = _game.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private var currentPlayerId: String = ""

    fun startObserving(gameId: String, playerId: String) {
        currentPlayerId = playerId
        viewModelScope.launch {
            observeGameUseCase(gameId).collect { game ->
                _game.value = game
            }
        }
    }

    fun makeMove(index: Int) {
        val currentGame = _game.value ?: return
        viewModelScope.launch {
            val result = makeMoveUseCase(currentGame, index, currentPlayerId)
            if (result is MakeMoveUseCase.Result.NotYourTurn) {
                _error.value = "Esperá tu turno"
            }
        }
    }
}