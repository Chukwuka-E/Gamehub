package com.example.gamehub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable // Add this line
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamehub.ui.theme.GameHubTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GameHubTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TicTacToeApp()
                }
            }
        }
    }
}

@Composable
fun TicTacToeApp() {
    var screen by remember { mutableStateOf("menu") }
    var vsAi by remember { mutableStateOf(false) }

    when (screen) {
        "menu" -> {
            ModeSelectionScreen(
                onVsPlayer = {
                    vsAi = false
                    screen = "game"
                },
                onVsAi = {
                    vsAi = true
                    screen = "game"
                }
            )
        }
        "game" -> {
            TicTacToeScreen(
                vsAi = vsAi,
                onBack = { screen = "menu" }
            )
        }
    }
}

@Composable
fun ModeSelectionScreen(onVsPlayer: () -> Unit, onVsAi: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F2027),
                        Color(0xFF203A43),
                        Color(0xFF2C5364)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(30.dp)
        ) {
            Text(
                "Tic Tac Toe",
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            GameButton(
                text = "Play vs Player",
                onClick = onVsPlayer,
                color = Color(0xFF4ECDC4)
            )

            GameButton(
                text = "Play vs AI",
                onClick = onVsAi,
                color = Color(0xFFFF6B6B)
            )
        }
    }
}

@Composable
fun GameButton(text: String, onClick: () -> Unit, color: Color) {
    Button(
        onClick = onClick,
        modifier = Modifier.width(240.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 8.dp,
            pressedElevation = 4.dp
        )
    ) {
        Text(
            text = text,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(vertical = 8.dp)
        )
    }
}

@Composable
fun TicTacToeScreen(vsAi: Boolean, onBack: () -> Unit) {
    var board by remember { mutableStateOf(List(9) { "" }) }
    var currentPlayer by remember { mutableStateOf("X") }
    var winner by remember { mutableStateOf<String?>(null) }
    var draw by remember { mutableStateOf(false) }

    fun resetBoard() {
        board = List(9) { "" }
        currentPlayer = "X"
        winner = null
        draw = false
    }

    fun checkWinner(): String? {
        val winningPositions = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6)
        )
        for (pos in winningPositions) {
            val (a, b, c) = pos
            if (board[a].isNotEmpty() && board[a] == board[b] && board[a] == board[c]) {
                return board[a]
            }
        }

        // Check for draw
        if (board.all { it.isNotEmpty() }) {
            draw = true
        }

        return null
    }

    fun makeMove(index: Int) {
        if (board[index].isEmpty() && winner == null && !draw) {
            board = board.toMutableList().also { it[index] = currentPlayer }
            winner = checkWinner()
            if (winner == null && !draw) {
                currentPlayer = if (currentPlayer == "X") "O" else "X"
                if (vsAi && currentPlayer == "O") {
                    val emptySpots = board.mapIndexedNotNull { i, v -> if (v.isEmpty()) i else null }
                    if (emptySpots.isNotEmpty()) {
                        val aiMove = emptySpots.random()
                        board = board.toMutableList().also { it[aiMove] = "O" }
                        winner = checkWinner()
                        if (winner == null) currentPlayer = "X"
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F2027),
                        Color(0xFF203A43),
                        Color(0xFF2C5364)
                    )
                )
            )
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top bar with back and restart buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(50.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }

            Text(
                text = if (vsAi) "VS AI" else "VS Player",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )

            IconButton(
                onClick = { resetBoard() },
                modifier = Modifier.size(50.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Restart",
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
        }

        // Game status
        Text(
            text = when {
                winner != null -> "Player $winner wins!"
                draw -> "It's a draw!"
                else -> "Player $currentPlayer's turn"
            },
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 20.dp)
        )

        // Game board
        Box(
            modifier = Modifier
                .aspectRatio(1f)
                .padding(16.dp)
                .background(Color(0x44FFFFFF), RoundedCornerShape(12.dp))
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                for (row in 0 until 3) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (col in 0 until 3) {
                            val index = row * 3 + col
                            GameCell(
                                value = board[index],
                                onClick = { makeMove(index) },
                                isWinningCell = false // You could enhance this to highlight winning cells
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
fun GameCell(value: String, onClick: () -> Unit, isWinningCell: Boolean) {
    val cellColor = if (isWinningCell) Color(0xFF4CAF50) else Color.Transparent

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(4.dp)
            .background(cellColor, RoundedCornerShape(8.dp))
            .clickable(
                enabled = value.isEmpty(),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (value.isNotEmpty()) {
            Text(
                text = value,
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                color = if (value == "X") Color(0xFF4ECDC4) else Color(0xFFFF6B6B)
            )
        }
    }
}