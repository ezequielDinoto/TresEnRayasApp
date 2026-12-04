package com.example.tresenrayas.ui.presentation.lobby

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tresenrayas.ui.presentation.theme.BocaBlue
import com.example.tresenrayas.ui.presentation.theme.BocaYellow

@Composable
fun GameOverActions(onRematch: () -> Unit, onExit: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onRematch,
            colors = ButtonDefaults.buttonColors(
                containerColor = BocaYellow,
                contentColor = BocaBlue
            ),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text("Revancha", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        OutlinedButton(
            onClick = onExit,
            border = BorderStroke(2.dp, BocaYellow),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(
                "Volver al lobby",
                color = BocaYellow,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}