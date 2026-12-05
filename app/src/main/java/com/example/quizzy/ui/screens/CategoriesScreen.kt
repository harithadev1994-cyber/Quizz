
package com.example.quizzy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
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
// CATEGORIES SCREEN
// ------------------------------------

@Composable
fun CategoriesScreen(
    modifier: Modifier = Modifier,
    onCategoryClick: (String) -> Unit
) {

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundGradient)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {

        Spacer(Modifier.height(24.dp))

        // Screen title
        Text(
            text = "Quiz Categories",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Pink
        )

        Spacer(Modifier.height(12.dp))

        // Screen description
        Text(
            text = "Choose a Computer Science topic to practise.",
            fontSize = 16.sp,
            color = DarkText
        )

        Spacer(Modifier.height(28.dp))

        // Display available categories
        QuizCategories(
            onCategoryClick = onCategoryClick
        )
    }
}

// ------------------------------------
// QUIZ CATEGORY LIST
// ------------------------------------

@Composable
private fun QuizCategories(
    onCategoryClick: (String) -> Unit
) {

    CategoryCard(
        icon = Icons.Rounded.Code,
        title = "Programming",
        onCategoryClick = onCategoryClick
    )

    CategoryCard(
        icon = Icons.Rounded.AccountTree,
        title = "Data Structures",
        onCategoryClick = onCategoryClick
    )

    CategoryCard(
        icon = Icons.Rounded.Functions,
        title = "Algorithms",
        onCategoryClick = onCategoryClick
    )

    CategoryCard(
        icon = Icons.Rounded.Storage,
        title = "Databases",
        onCategoryClick = onCategoryClick
    )

    CategoryCard(
        icon = Icons.Rounded.Public,
        title = "Networking",
        onCategoryClick = onCategoryClick
    )
}

// ------------------------------------
// REUSABLE CATEGORY CARD
// ------------------------------------

@Composable
private fun CategoryCard(
    icon: ImageVector,
    title: String,
    onCategoryClick: (String) -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clickable {
                onCategoryClick(title)
            },

        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.9f)
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),

            verticalAlignment = Alignment.CenterVertically
        ) {

            // Category icon
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        color = Color(0xFFFFE2F0),
                        shape = RoundedCornerShape(12.dp)
                    ),

                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Pink,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(Modifier.width(16.dp))

            // Category name
            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = DarkText,
                modifier = Modifier.weight(1f)
            )

            // Navigation arrow
            Icon(
                imageVector =
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Pink,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

// ------------------------------------
// JETPACK COMPOSE PREVIEW
// ------------------------------------

@Preview(
    name = "Categories Screen",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun CategoriesScreenPreview() {

    MaterialTheme {

        CategoriesScreen(
            onCategoryClick = {}
        )
    }
}
