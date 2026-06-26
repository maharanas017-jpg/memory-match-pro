package com.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CardBlue
import com.example.ui.theme.CardGreen
import com.example.ui.theme.CardOrange

@Composable
fun MenuScreen(
    onPlayClick: () -> Unit,
    onAboutClick: () -> Unit,
    onPrivacyClick: () -> Unit
) {
    val gradientColors = listOf(Color(0xFF64B5F6), Color(0xFFBA68C8), Color(0xFFF06292))
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(gradientColors))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
                shape = RoundedCornerShape(32.dp),
                elevation = CardDefaults.cardElevation(8.dp),
                modifier = Modifier.padding(bottom = 48.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp)
                ) {
                    Text(
                        text = "Memory Match",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF5C6BC0)
                        ),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Text(
                        text = "PRO",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Black,
                            color = CardOrange,
                            letterSpacing = 8.sp
                        )
                    )
                }
            }

            MenuButton(
                text = "Play Game",
                icon = Icons.Default.PlayArrow,
                color = CardGreen,
                onClick = {
                    SoundManager.playClick()
                    onPlayClick()
                },
                testTag = "play_button"
            )
            Spacer(modifier = Modifier.height(16.dp))
            MenuButton(
                text = "About",
                icon = Icons.Default.Info,
                color = CardBlue,
                onClick = {
                    SoundManager.playClick()
                    onAboutClick()
                },
                testTag = "about_button"
            )
            Spacer(modifier = Modifier.height(16.dp))
            MenuButton(
                text = "Privacy Policy",
                icon = Icons.Default.Security,
                color = Color.DarkGray,
                onClick = {
                    SoundManager.playClick()
                    onPrivacyClick()
                },
                testTag = "privacy_button"
            )
        }
    }
}

@Composable
fun MenuButton(
    text: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 32.dp)
            .testTag(testTag),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = RoundedCornerShape(16.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = text,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
