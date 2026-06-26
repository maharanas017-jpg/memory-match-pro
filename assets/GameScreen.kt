package com.example

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.CardFaceDownColor
import com.example.ui.theme.CardGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    onBackClick: () -> Unit,
    viewModel: GameViewModel = viewModel()
) {
    val cards by viewModel.cards.collectAsState()
    val moves by viewModel.moves.collectAsState()
    val matches by viewModel.matches.collectAsState()
    val pairsToMatch by viewModel.pairsToMatch.collectAsState()
    val isGameOver by viewModel.isGameOver.collectAsState()
    val currentLevel by viewModel.currentLevel.collectAsState()
    val timeLeft by viewModel.timeLeft.collectAsState()
    val hasWon by viewModel.hasWon.collectAsState()

    val backgrounds = listOf(
        listOf(Color(0xFFE3F2FD), Color(0xFFFFF3E0)),
        listOf(Color(0xFFF3E5F5), Color(0xFFE8EAF6)),
        listOf(Color(0xFFE8F5E9), Color(0xFFF1F8E9)),
        listOf(Color(0xFFFFFDE7), Color(0xFFFFF3E0)),
        listOf(Color(0xFFFFEBEE), Color(0xFFFCE4EC)),
        listOf(Color(0xFFE0F7FA), Color(0xFFE0F2F1)),
        listOf(Color(0xFFFFF8E1), Color(0xFFFBE9E7)),
        listOf(Color(0xFFF3E5F5), Color(0xFFFCE4EC))
    )
    val levelBg = backgrounds[(currentLevel - 1) % backgrounds.size]

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Level $currentLevel") },
                navigationIcon = {
                    IconButton(onClick = {
                        SoundManager.playClick()
                        onBackClick()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        SoundManager.playClick()
                        viewModel.restartGame()
                    }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Restart"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(levelBg))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Time: ${timeLeft}s",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (timeLeft <= 10) Color.Red else Color.DarkGray
                    )
                    Text(
                        text = "Moves: $moves",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    itemsIndexed(cards) { index, card ->
                        MemoryCard(
                            card = card,
                            onClick = { viewModel.onCardClicked(index) }
                        )
                    }
                }

                if (isGameOver) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (hasWon) "Level Completed!" else "Time's Up!",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (hasWon) CardGreen else Color.Red
                            )
                            if (hasWon) {
                                Text(
                                    text = "Completed in $moves moves",
                                    fontSize = 18.sp,
                                    color = Color.DarkGray,
                                    modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
                                )
                            } else {
                                Spacer(modifier = Modifier.height(24.dp))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                OutlinedButton(
                                    onClick = { viewModel.restartGame() },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Retry Level")
                                }
                                if (hasWon) {
                                    Button(
                                        onClick = { viewModel.nextLevel() },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = CardGreen)
                                    ) {
                                        Text("Next Level", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MemoryCard(
    card: CardData,
    onClick: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (card.isFaceUp) 180f else 0f,
        animationSpec = tween(durationMillis = 400),
        label = "cardRotation"
    )

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = !card.isMatched) { onClick() }
            .background(
                if (rotation > 90f) {
                    if (card.isMatched) card.color.copy(alpha = 0.5f) else card.color
                } else {
                    CardFaceDownColor
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (rotation > 90f) {
            Icon(
                imageVector = card.icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .fillMaxSize(0.6f)
                    .graphicsLayer { rotationY = 180f }
            )
        }
    }
}
