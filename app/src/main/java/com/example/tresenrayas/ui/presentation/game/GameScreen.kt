import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.tresenrayas.domain.model.CellValue
import com.example.tresenrayas.domain.model.Game
import com.example.tresenrayas.domain.model.GameStatus
import com.example.tresenrayas.ui.presentation.lobby.GameOverActions
import com.example.tresenrayas.ui.presentation.game.GameViewModel
import com.example.tresenrayas.ui.presentation.theme.BackgroundDark
import com.example.tresenrayas.ui.presentation.theme.BocaBlue
import com.example.tresenrayas.ui.presentation.theme.BocaYellow
import com.example.tresenrayas.ui.presentation.theme.SurfaceDark

@Composable
fun GameScreen(
    gameId: String,
    playerId: String,
    onExit: () -> Unit,
    viewModel: GameViewModel = hiltViewModel()
) {
    LaunchedEffect(gameId) {
        viewModel.startObserving(gameId, playerId)
    }

    BackHandler { onExit() }
    val game by viewModel.game.collectAsState()
    val error by viewModel.error.collectAsState()
    val opponentLeft by viewModel.opponentLeft.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark),
        contentAlignment = Alignment.Center
    ) {
        when {
            opponentLeft -> OpponentLeftMessage(onExit = onExit)

            game == null -> CircularProgressIndicator(color = BocaYellow)

            else -> {
                val g = game!!
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    StatusBanner(game = g)

                    if (g.status is GameStatus.Waiting) {
                        Text("Código de partida", color = Color.White.copy(alpha = 0.6f))
                        SelectionContainer {
                            Text(
                                text = gameId,
                                color = BocaYellow,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    BoardGrid(game = g, onCellClick = viewModel::makeMove)

                    error?.let { Text(it, color = BocaYellow) }

                    if (g.status is GameStatus.Finished) {
                        GameOverActions(
                            onRematch = viewModel::rematch,
                            onExit = onExit
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OpponentLeftMessage(onExit: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.padding(32.dp)
    ) {
        Text("😕", fontSize = 56.sp)
        Text(
            "Tu rival abandonó la partida",
            color = BocaYellow,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Button(
            onClick = onExit,
            colors = ButtonDefaults.buttonColors(
                containerColor = BocaYellow,
                contentColor = BocaBlue
            ),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text("Volver al lobby", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
fun StatusBanner(game: Game) {
    val xName = game.playerX.name
    val oName = game.playerO?.name ?: "Rival"

    val text = when (val s = game.status) {
        is GameStatus.Waiting -> "Esperando rival..."
        is GameStatus.Playing ->
            "Turno de ${if (game.currentTurn == CellValue.X) xName else oName}"
        is GameStatus.Finished -> when (s.winner) {
            CellValue.X -> "¡Ganó $xName! 🏆"
            CellValue.O -> "¡Ganó $oName! 🏆"
            else -> "¡Empate! 🤝"
        }
    }

    Text(
        text = text,
        color = BocaYellow,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun BoardGrid(game: Game, onCellClick: (Int) -> Unit) {
    val winningLine = game.board.winningLine() ?: emptyList()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (row in 0..2) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (col in 0..2) {
                    val index = row * 3 + col
                    Cell(
                        value = game.board.cells[index],
                        isWinning = index in winningLine,
                        onClick = { onCellClick(index) }
                    )
                }
            }
        }
    }
}


@Composable
fun Cell(value: CellValue, isWinning: Boolean, onClick: () -> Unit) {
    val background by animateColorAsState(
        targetValue = if (isWinning) BocaYellow.copy(alpha = 0.2f) else SurfaceDark,
        label = "cellBackground"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isWinning) BocaYellow else BocaBlue,
        label = "cellBorder"
    )

    Box(
        modifier = Modifier
            .size(100.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .border(if (isWinning) 3.dp else 2.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(enabled = value == CellValue.EMPTY) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = when (value) {
                CellValue.X -> "✕"
                CellValue.O -> "○"
                CellValue.EMPTY -> ""
            },
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = if (value == CellValue.X) BocaYellow else Color.White
        )
    }
}