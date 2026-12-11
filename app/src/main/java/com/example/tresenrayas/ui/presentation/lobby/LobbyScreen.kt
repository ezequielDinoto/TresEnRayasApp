package com.example.tresenrayas.ui.presentation.lobby

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.tresenrayas.ui.presentation.theme.BackgroundDark
import com.example.tresenrayas.ui.presentation.theme.BocaBlue
import com.example.tresenrayas.ui.presentation.theme.BocaYellow


@Composable
fun LobbyScreen(
    viewModel: LobbyViewModel = hiltViewModel(),
    onGameReady: (gameId: String, playerId: String) -> Unit,
    onExit: () -> Unit
) {

    BackHandler { onExit() }

    val state by viewModel.state.collectAsState()
    val openGames by viewModel.openGames.collectAsState()

    LaunchedEffect(state) {
        when (val s = state) {
            is LobbyViewModel.LobbyState.GameCreated -> {
                onGameReady(s.gameId, s.playerId)
                viewModel.consumeState()
            }
            is LobbyViewModel.LobbyState.GameJoined -> {
                onGameReady(s.gameId, s.playerId)
                viewModel.consumeState()
            }
            else -> Unit
        }
    }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BocaYellow,
        unfocusedBorderColor = BocaBlue,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        cursorColor = BocaYellow
    )

    Box(
        modifier = Modifier.fillMaxSize().background(BackgroundDark),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = "⚽ Tres en Raya",
                style = MaterialTheme.typography.headlineLarge,
                color = BocaYellow,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = viewModel.playerName,
                onValueChange = viewModel::onPlayerNameChange,
                label = { Text("Tu nombre", color = BocaYellow) },
                colors = fieldColors,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = viewModel::createGame,
                enabled = viewModel.isReady,                    // 👈 nuevo
                colors = ButtonDefaults.buttonColors(
                    containerColor = BocaYellow,
                    contentColor = BocaBlue,
                    disabledContainerColor = BocaYellow.copy(alpha = 0.4f),   // 👈 opcional
                    disabledContentColor = BocaBlue.copy(alpha = 0.6f)        // 👈 opcional
                ),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("Crear partida", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = BocaBlue)
                Text("  ó  ", color = Color.White.copy(alpha = 0.5f))
                HorizontalDivider(modifier = Modifier.weight(1f), color = BocaBlue)
            }

            Text(
                "Partidas disponibles",
                color = BocaYellow,
                fontWeight = FontWeight.Bold
            )

            if (openGames.isEmpty()) {
                Text(
                    "No hay partidas abiertas. ¡Creá una!",
                    color = Color.White.copy(alpha = 0.5f)
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp)
                ) {
                    items(openGames, key = { it.id }) { game ->
                        OutlinedButton(
                            onClick = { viewModel.joinGame(game.id) },
                            border = BorderStroke(2.dp, BocaYellow),
                            modifier = Modifier.fillMaxWidth().height(52.dp)
                        ) {
                            Text(
                                "⚽ ${game.hostName}",
                                color = BocaYellow,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            when (val s = state) {
                is LobbyViewModel.LobbyState.Loading ->
                    CircularProgressIndicator(color = BocaYellow)
                is LobbyViewModel.LobbyState.Error ->
                    Text(s.message, color = Color(0xFFFF9F9F))
                else -> Unit
            }
        }
    }
}