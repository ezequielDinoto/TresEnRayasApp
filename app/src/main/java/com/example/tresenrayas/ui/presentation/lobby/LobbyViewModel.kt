package com.example.tresenrayas.ui.presentation.lobby

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tresenrayas.domain.model.CellValue
import com.example.tresenrayas.domain.model.OpenGame
import com.example.tresenrayas.domain.model.Player
import com.example.tresenrayas.domain.usecase.CreateGameUseCase
import com.example.tresenrayas.domain.usecase.JoinGameUseCase
import com.example.tresenrayas.domain.usecase.ObserveOpenGamesUseCase
import com.example.tresenrayas.domain.usecase.SignInAnonymouslyUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LobbyViewModel @Inject constructor(
    private val createGameUseCase: CreateGameUseCase,
    private val joinGameUseCase: JoinGameUseCase,
    private val observeOpenGamesUseCase: ObserveOpenGamesUseCase,
    private val signInAnonymouslyUseCase: SignInAnonymouslyUseCase
) : ViewModel() {

    sealed class LobbyState {
        data object Idle : LobbyState()
        data object Loading : LobbyState()
        data class GameCreated(val gameId: String, val playerId: String) : LobbyState()
        data class GameJoined(val gameId: String, val playerId: String) : LobbyState()
        data class Error(val message: String) : LobbyState()
    }

    private var playerId: String = ""

    var isReady by mutableStateOf(false)
        private set

    var playerName by mutableStateOf("")
        private set

    private val _state = MutableStateFlow<LobbyState>(LobbyState.Idle)
    val state: StateFlow<LobbyState> = _state.asStateFlow()

    private val _openGames = MutableStateFlow<List<OpenGame>>(emptyList())
    val openGames: StateFlow<List<OpenGame>> = _openGames.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                playerId = signInAnonymouslyUseCase()
                isReady = true
                observeOpenGamesUseCase().collect { list ->
                    _openGames.value = list.filter { it.hostId != playerId }
                }
            } catch (e: Exception) {
                Log.e("TresEnRaya", "Auth o lista falló", e)
                _state.value = LobbyState.Error("No se pudo conectar: ${e.message}")
            }
        }
    }

    fun consumeState() {
        _state.value = LobbyState.Idle
    }
    fun onPlayerNameChange(name: String) { playerName = name }

    fun createGame() {
        if (!isReady || playerName.isBlank()) return
        viewModelScope.launch {
            _state.value = LobbyState.Loading
            try {
                val player = Player(playerId, playerName, CellValue.X)
                val gameId = createGameUseCase(player)
                _state.value = LobbyState.GameCreated(gameId, playerId)
            } catch (e: Exception) {
                Log.e("TresEnRaya", "createGame falló", e)
                _state.value = LobbyState.Error("Error: ${e.message}")
            }
        }
    }

    fun joinGame(gameId: String) {
        if (!isReady) return
        if (playerName.isBlank()) {
            _state.value = LobbyState.Error("Escribí tu nombre primero")
            return
        }
        viewModelScope.launch {
            _state.value = LobbyState.Loading
            try {
                val player = Player(playerId, playerName, CellValue.O)
                joinGameUseCase(gameId, player)
                _state.value = LobbyState.GameJoined(gameId, playerId)
            } catch (e: Exception) {
                Log.e("TresEnRaya", "joinGame falló", e)
                _state.value = LobbyState.Error("Error: ${e.message}")
            }
        }
    }
}