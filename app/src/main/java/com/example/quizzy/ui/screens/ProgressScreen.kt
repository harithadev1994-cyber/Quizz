
package com.example.quizzy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Screen colours
private val Pink = Color(0xFFFF4FA3)
private val DarkText = Color(0xFF273340)

// Background gradient
private val BackgroundGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFFFFE2F0),
        Color(0xFFF9F5FA),
        Color(0xFFE1FFF0)
    )
)

// ------------------------------------
// PROGRESS SCREEN
// ------------------------------------

@Composable
fun ProgressScreen(
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundGradient)
            .padding(24.dp),

        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Progress icon
            Icon(
                imageVector = Icons.Rounded.BarChart,
                contentDescription = null,
                tint = Pink,
                modifier = Modifier.size(60.dp)
            )

            Spacer(Modifier.height(20.dp))

            // Screen title
            Text(
                text = "Your Progress",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Pink
            )

            Spacer(Modifier.height(12.dp))

            // Progress description
            Text(
                text = "Your quiz scores and achievements will appear here once the quiz feature is ready.",
                fontSize = 16.sp,
                color = DarkText,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
        }
    }
}

// ------------------------------------
// JETPACK COMPOSE PREVIEW
// ------------------------------------

@Preview(
    name = "Progress Screen",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun ProgressScreenPreview() {

    MaterialTheme {

        ProgressScreen()
    }
}
