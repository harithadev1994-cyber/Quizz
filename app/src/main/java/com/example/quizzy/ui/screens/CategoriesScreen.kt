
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
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore

// Screen colours
private val Pink = Color(0xFFFF4FA3)
private val Green = Color(0xFF32CB83)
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
// CATEGORY DATA MODEL
// ------------------------------------

private data class QuizCategory(
    val id: String = "",
    val name: String = "",
    val order: Long = 0
)

// ------------------------------------
// CATEGORIES SCREEN
// ------------------------------------

@Composable
fun CategoriesScreen(
    modifier: Modifier = Modifier,
    onCategoryClick: (String, String) -> Unit
) {

    // Firebase Firestore instance
    val db = remember {
        FirebaseFirestore.getInstance()
    }

    // Store categories retrieved from Firestore
    var categories by remember {
        mutableStateOf<List<QuizCategory>>(emptyList())
    }

    // Loading state
    var isLoading by remember {
        mutableStateOf(true)
    }

    // Error state
    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    // Retry state
    var retryCount by remember {
        mutableIntStateOf(0)
    }

    // Retrieve categories from Firestore
    DisposableEffect(db, retryCount) {

        isLoading = true
        errorMessage = null

        val listener = db.collection("categories")
            .orderBy("order")
            .addSnapshotListener { snapshot, error ->

                if (error != null) {

                    errorMessage =
                        "Unable to load categories. Please try again."

                    isLoading = false

                } else if (snapshot != null) {

                    categories = snapshot.documents.mapNotNull { document ->

                        val name = document.getString("name")

                        if (name.isNullOrBlank()) {

                            null

                        } else {

                            QuizCategory(
                                id = document.id,
                                name = name,
                                order = document.getLong("order") ?: 0
                            )
                        }
                    }

                    errorMessage = null
                    isLoading = false
                }
            }

        // Remove listener when leaving the screen
        onDispose {
            listener.remove()
        }
    }

    // Display categories screen UI
    CategoriesContent(
        modifier = modifier,
        categories = categories,
        isLoading = isLoading,
        errorMessage = errorMessage,

        onRetry = {
            retryCount++
        },

        onCategoryClick = onCategoryClick
    )
}

// ------------------------------------
// CATEGORIES SCREEN UI
// ------------------------------------

@Composable
private fun CategoriesContent(
    modifier: Modifier = Modifier,
    categories: List<QuizCategory>,
    isLoading: Boolean,
    errorMessage: String?,
    onRetry: () -> Unit,
    onCategoryClick: (String, String) -> Unit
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

        when {

            // -------------------------
            // LOADING STATE
            // -------------------------

            isLoading -> {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    CircularProgressIndicator(
                        color = Pink
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "Loading categories...",
                        fontSize = 15.sp,
                        color = DarkText
                    )
                }
            }

            // -------------------------
            // ERROR STATE
            // -------------------------

            errorMessage != null -> {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Text(
                        text = errorMessage,
                        fontSize = 16.sp,
                        color = DarkText,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = onRetry,

                        colors = ButtonDefaults.buttonColors(
                            containerColor = Green
                        )
                    ) {

                        Text(
                            text = "Try Again",
                            color = Color.White
                        )
                    }
                }
            }

            // -------------------------
            // EMPTY DATABASE STATE
            // -------------------------

            categories.isEmpty() -> {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Icon(
                        imageVector = Icons.Rounded.Category,
                        contentDescription = null,
                        tint = Pink,
                        modifier = Modifier.size(60.dp)
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "No categories available",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "Quiz categories will appear here once they are available.",
                        fontSize = 14.sp,
                        color = Color.DarkGray,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // -------------------------
            // DISPLAY FIRESTORE CATEGORIES
            // -------------------------

            else -> {

                categories.forEach { category ->

                    CategoryCard(
                        icon = getCategoryIcon(category.id),
                        title = category.name,

                        onClick = {

                            // Pass category ID and name
                            onCategoryClick(
                                category.id,
                                category.name
                            )
                        }
                    )
                }
            }
        }
    }
}

// ------------------------------------
// CATEGORY ICON SELECTION
// ------------------------------------

private fun getCategoryIcon(
    categoryId: String
): ImageVector {

    return when (categoryId) {

        "programming" -> Icons.Rounded.Code

        "data_structures" -> Icons.Rounded.AccountTree

        "algorithms" -> Icons.Rounded.Functions

        "databases" -> Icons.Rounded.Storage

        "networking" -> Icons.Rounded.Public

        else -> Icons.Rounded.Category
    }
}

// ------------------------------------
// REUSABLE CATEGORY CARD
// ------------------------------------

@Composable
private fun CategoryCard(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clickable {
                onClick()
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

        CategoriesContent(
            categories = listOf(

                QuizCategory(
                    "programming", "Programming", 1
                ),

                QuizCategory(
                    "data_structures", "Data Structures", 2
                ),

                QuizCategory(
                    "algorithms", "Algorithms", 3
                ),

                QuizCategory(
                    "databases", "Databases", 4
                ),

                QuizCategory(
                    "networking", "Networking", 5
                )
            ),

            isLoading = false,
            errorMessage = null,
            onRetry = {},
            onCategoryClick = { _, _ -> }
        )
    }
}
