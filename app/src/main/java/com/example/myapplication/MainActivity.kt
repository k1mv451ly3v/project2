package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppleJuiceGame()
                }
            }
        }
    }
}

@Composable
fun AppleJuiceGame() {
    // Состояния игры
    var applesOnTree by remember { mutableStateOf(5) }
    var applesCollected by remember { mutableStateOf(0) }
    var tapsNeeded by remember { mutableStateOf(0) }
    var currentTaps by remember { mutableStateOf(0) }
    var juiceReady by remember { mutableStateOf(false) }
    var gameFinished by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Заголовок
        Text(
            text = "🍏 Apple Juice Maker 🍎",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Статистика
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "📊 Game Stats",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "🌳", fontSize = 24.sp)
                        Text(text = "$applesOnTree", fontSize = 20.sp)
                        Text(text = "On Tree", fontSize = 12.sp)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "📦", fontSize = 24.sp)
                        Text(text = "$applesCollected", fontSize = 20.sp)
                        Text(text = "Collected", fontSize = 12.sp)
                    }

                    if (tapsNeeded > 0) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "👆", fontSize = 24.sp)
                            Text(text = "$currentTaps/$tapsNeeded", fontSize = 20.sp)
                            Text(text = "Taps", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Игровая зона
        when {
            // 1. Яблоня - собираем яблоки
            applesOnTree > 0 -> {
                GameCard(
                    emoji = "🌳",
                    title = "Tap the Apple Tree",
                    description = "Collect an apple from the tree",
                    onClick = {
                        applesOnTree--
                        applesCollected++
                        tapsNeeded = Random.nextInt(3, 9)
                        currentTaps = 0
                        juiceReady = false
                    },
                    buttonText = "Pick Apple 🍎",
                    backgroundColor = MaterialTheme.colorScheme.primaryContainer
                )
            }

            // 2. Яблоко - тапаем для приготовления сока
            applesCollected > 0 && !juiceReady && tapsNeeded > 0 -> {
                GameCard(
                    emoji = "🍎",
                    title = "Tap the Apple",
                    description = "Tap $tapsNeeded times to make juice",
                    onClick = {
                        currentTaps++
                        if (currentTaps >= tapsNeeded) {
                            juiceReady = true
                            applesCollected--
                        }
                    },
                    buttonText = "Tap Apple 👆 ($currentTaps/$tapsNeeded)",
                    backgroundColor = MaterialTheme.colorScheme.secondaryContainer
                )
            }

            // 3. Сок готов - пьем
            juiceReady -> {
                GameCard(
                    emoji = "🥤",
                    title = "Apple Juice Ready!",
                    description = "Tap to drink your fresh juice",
                    onClick = {
                        juiceReady = false
                        if (applesOnTree == 0 && applesCollected == 0) {
                            gameFinished = true
                        }
                    },
                    buttonText = "Drink Juice 🍹",
                    backgroundColor = Color(0xFF4CAF50).copy(alpha = 0.2f)
                )
            }

            // 4. Игра окончена - начинаем заново
            gameFinished -> {
                GameCard(
                    emoji = "🏆",
                    title = "Game Complete!",
                    description = "All apples processed. Start again?",
                    onClick = {
                        applesOnTree = 5
                        applesCollected = 0
                        tapsNeeded = 0
                        currentTaps = 0
                        juiceReady = false
                        gameFinished = false
                    },
                    buttonText = "Restart Game 🔄",
                    backgroundColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            }

            // 5. Ожидание (если все яблоки собраны, но сок еще не готов)
            else -> {
                Text(
                    text = "Collect more apples from the tree!",
                    fontSize = 18.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Инструкция
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "📋 How to Play:",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                val instructions = when {
                    applesOnTree > 0 -> "1. Tap the tree to collect an apple\n2. You'll need to tap it random times\n3. Drink the juice\n4. Repeat!"
                    applesCollected > 0 && !juiceReady -> "Tap the apple ${tapsNeeded - currentTaps} more times to make juice!"
                    juiceReady -> "Your apple juice is ready! Tap to drink it."
                    else -> "Game finished! Tap to restart."
                }

                Text(
                    text = instructions,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
fun GameCard(
    emoji: String,
    title: String,
    description: String,
    onClick: () -> Unit,
    buttonText: String,
    backgroundColor: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = emoji,
                fontSize = 80.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Text(
                text = title,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Text(
                text = description,
                fontSize = 16.sp,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Button(
                onClick = onClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = buttonText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppleJuiceGamePreview() {
    MyApplicationTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            AppleJuiceGame()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GameCardPreview() {
    MyApplicationTheme {
        GameCard(
            emoji = "🌳",
            title = "Test Title",
            description = "Test description goes here",
            onClick = {},
            buttonText = "Test Button",
            backgroundColor = MaterialTheme.colorScheme.primaryContainer
        )
    }
}