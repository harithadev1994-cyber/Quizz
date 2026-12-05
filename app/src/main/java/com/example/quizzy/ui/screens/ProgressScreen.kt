
package com.example.quizzy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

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
// QUIZ RESULT DATA MODEL
// ------------------------------------

private data class QuizAttempt(
    val id: String = "",
    val category: String = "",
    val score: Int = 0,
    val totalQuestions: Int = 0,
    val completedAt: Timestamp? = null
) {

    val percentage: Int
        get() = if (totalQuestions > 0) {
            (score.toDouble() / totalQuestions * 100).roundToInt()
        } else {
            0
        }
}

// ------------------------------------
// PROGRESS SCREEN
// ------------------------------------

@Composable
fun ProgressScreen(
    modifier: Modifier = Modifier
) {

    // Firebase Firestore instance
    val db = remember {
        FirebaseFirestore.getInstance()
    }

    // Get the currently signed-in user
    val userId = FirebaseAuth.getInstance().currentUser?.uid

    // Store quiz results
    var results by remember(userId) {
        mutableStateOf<List<QuizAttempt>>(emptyList())
    }

    // Loading state
    var isLoading by remember(userId) {
        mutableStateOf(true)
    }

    // Error state
    var errorMessage by remember(userId) {
        mutableStateOf<String?>(null)
    }

    // Retry state
    var retryCount by remember {
        mutableIntStateOf(0)
    }

    // Retrieve user results from Firestore
    DisposableEffect(db, userId, retryCount) {

        isLoading = true
        errorMessage = null

        if (userId == null) {

            results = emptyList()
            errorMessage = "Please sign in to view your progress."
            isLoading = false

            onDispose {}

        } else {

            val listener = db.collection("results")
                .whereEqualTo("userId", userId)
                .addSnapshotListener { snapshot, error ->

                    if (error != null) {

                        errorMessage =
                            "Unable to load your progress. Please try again."

                        isLoading = false

                    } else if (snapshot != null) {

                        results = snapshot.documents.mapNotNull { document ->

                            val category =
                                document.getString("category")

                            val score =
                                document.getLong("score")

                            val totalQuestions =
                                document.getLong("totalQuestions")

                            if (
                                category.isNullOrBlank() ||
                                score == null ||
                                totalQuestions == null ||
                                totalQuestions <= 0 ||
                                totalQuestions > Int.MAX_VALUE.toLong() ||
                                score < 0 ||
                                score > totalQuestions
                            ) {

                                null

                            } else {

                                QuizAttempt(
                                    id = document.id,
                                    category = category,
                                    score = score.toInt(),
                                    totalQuestions = totalQuestions.toInt(),
                                    completedAt =
                                        document.getTimestamp("completedAt")
                                )
                            }

                        }.sortedByDescending {
                            it.completedAt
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
    }

    // Display progress screen
    ProgressContent(
        modifier = modifier,
        results = results,
        isLoading = isLoading,
        errorMessage = errorMessage,
        onRetry = {
            retryCount++
        }
    )
}

// ------------------------------------
// PROGRESS SCREEN UI
// ------------------------------------

@Composable
private fun ProgressContent(
    modifier: Modifier = Modifier,
    results: List<QuizAttempt>,
    isLoading: Boolean,
    errorMessage: String?,
    onRetry: () -> Unit
) {

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundGradient)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {

        Spacer(Modifier.height(24.dp))

        // Screen header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "Your Progress",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = Pink
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Track your learning journey.",
                    fontSize = 16.sp,
                    color = DarkText
                )
            }

            Icon(
                imageVector = Icons.Rounded.BarChart,
                contentDescription = null,
                tint = Pink,
                modifier = Modifier.size(46.dp)
            )
        }

        Spacer(Modifier.height(28.dp))

        when {

            // Loading state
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
                        text = "Loading your progress...",
                        fontSize = 15.sp,
                        color = DarkText
                    )
                }
            }

            // Error state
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
                        textAlign = TextAlign.Center,
                        color = DarkText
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

            // No completed quizzes
            results.isEmpty() -> {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 80.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Icon(
                        imageVector = Icons.Rounded.BarChart,
                        contentDescription = null,
                        tint = Pink,
                        modifier = Modifier.size(80.dp)
                    )

                    Spacer(Modifier.height(20.dp))

                    Text(
                        text = "No Quizzes Completed Yet",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = "Complete your first quiz to start tracking your progress.",
                        fontSize = 16.sp,
                        color = Color.DarkGray,
                        textAlign = TextAlign.Center,
                        lineHeight = 24.sp
                    )
                }
            }

            // Display actual quiz results
            else -> {

                // Calculate overall statistics
                val totalQuizzes = results.size

                val averageScore = results.map {
                    it.score.toDouble() /
                            it.totalQuestions * 100
                }.average().roundToInt()

                val bestScore = results.maxOf {
                    it.percentage
                }

                // Overall statistics
                Text(
                    text = "Overview",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    ProgressStatCard(
                        title = "Completed",
                        value = "$totalQuizzes",
                        valueColor = Pink,
                        modifier = Modifier.weight(1f)
                    )

                    ProgressStatCard(
                        title = "Average",
                        value = "$averageScore%",
                        valueColor = Green,
                        modifier = Modifier.weight(1f)
                    )

                    ProgressStatCard(
                        title = "Best",
                        value = "$bestScore%",
                        valueColor = Pink,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(32.dp))

                // Quiz history heading
                Text(
                    text = "Quiz History",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Your previously completed quizzes.",
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )

                Spacer(Modifier.height(16.dp))

                // Display individual quiz attempts
                results.forEach { result ->

                    QuizHistoryCard(
                        result = result
                    )

                    Spacer(Modifier.height(12.dp))
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

// ------------------------------------
// PROGRESS STATISTICS CARD
// ------------------------------------

@Composable
private fun ProgressStatCard(
    title: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,

        shape = RoundedCornerShape(18.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 8.dp,
                    vertical = 20.dp
                ),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = valueColor
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = DarkText,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ------------------------------------
// QUIZ HISTORY CARD
// ------------------------------------

@Composable
private fun QuizHistoryCard(
    result: QuizAttempt
) {

    // Format the quiz completion date
    val date = result.completedAt?.let {

        SimpleDateFormat(
            "dd MMM yyyy, HH:mm",
            Locale.getDefault()
        ).format(it.toDate())

    } ?: "Date unavailable"

    // Set colour based on performance
    val scoreColor = if (result.percentage >= 60) {
        Green
    } else {
        Pink
    }

    Card(
        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(18.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(20.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    // Quiz category
                    Text(
                        text = result.category,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )

                    Spacer(Modifier.height(6.dp))

                    // Completion date
                    Text(
                        text = date,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                // Score percentage
                Text(
                    text = "${result.percentage}%",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = scoreColor
                )
            }

            Spacer(Modifier.height(16.dp))

            // Visual score indicator
            LinearProgressIndicator(
                progress = {
                    result.score.toFloat() /
                            result.totalQuestions
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),

                color = scoreColor,
                trackColor = Color(0xFFF0F0F0)
            )

            Spacer(Modifier.height(12.dp))

            // Number of correct answers
            Text(
                text = "${result.score} out of ${result.totalQuestions} correct",
                fontSize = 14.sp,
                color = DarkText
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

        ProgressContent(
            results = listOf(

                QuizAttempt(
                    id = "preview_1",
                    category = "Programming",
                    score = 8,
                    totalQuestions = 10,
                    completedAt = Timestamp.now()
                ),

                QuizAttempt(
                    id = "preview_2",
                    category = "Data Structures",
                    score = 6,
                    totalQuestions = 10,
                    completedAt = Timestamp.now()
                ),

                QuizAttempt(
                    id = "preview_3",
                    category = "Databases",
                    score = 10,
                    totalQuestions = 10,
                    completedAt = Timestamp.now()
                )
            ),

            isLoading = false,
            errorMessage = null,
            onRetry = {}
        )
    }
}

// ------------------------------------
// EMPTY PROGRESS SCREEN PREVIEW
// ------------------------------------

@Preview(
    name = "Empty Progress Screen",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun EmptyProgressScreenPreview() {

    MaterialTheme {

        ProgressContent(
            results = emptyList(),
            isLoading = false,
            errorMessage = null,
            onRetry = {}
        )
    }
}
