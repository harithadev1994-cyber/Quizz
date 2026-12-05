
package com.example.quizzy.ui.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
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
import java.util.Date
import kotlin.math.roundToInt

// Screen colours
private val Pink = Color(0xFFFF4FA3)
private val Green = Color(0xFF32CB83)
private val Red = Color(0xFFD32F2F)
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
// MAIN RESULT SCREEN
// ------------------------------------

@Composable
fun ResultScreen(
    category: String,
    score: Int,
    totalQuestions: Int,
    attemptId: String,
    completedAt: Long,
    onRetry: () -> Unit,
    onHome: () -> Unit
) {

    // Firebase Firestore instance
    val db = remember {
        FirebaseFirestore.getInstance()
    }

    // Get the signed-in user
    val userId = FirebaseAuth.getInstance().currentUser?.uid

    // Result saving states
    var isSaving by remember(attemptId) {
        mutableStateOf(true)
    }

    var isSaved by remember(attemptId) {
        mutableStateOf(false)
    }

    var errorMessage by remember(attemptId) {
        mutableStateOf<String?>(null)
    }

    var retryCount by remember(attemptId) {
        mutableIntStateOf(0)
    }

    // Automatically save completed quiz
    LaunchedEffect(attemptId, userId, retryCount) {

        isSaving = true
        isSaved = false
        errorMessage = null

        if (userId == null) {

            isSaving = false

            errorMessage =
                "Please sign in to save your result."

        } else if (
            totalQuestions <= 0 ||
            score < 0 ||
            score > totalQuestions
        ) {

            isSaving = false
            errorMessage = "Invalid quiz result."

        } else {

            // Prepare result data
            val result = mapOf(
                "userId" to userId,
                "category" to category,
                "score" to score,
                "totalQuestions" to totalQuestions,
                "completedAt" to Timestamp(
                    Date(completedAt)
                )
            )

            // Save the result using a unique document ID
            db.collection("results")
                .document(attemptId)
                .set(result)

                .addOnSuccessListener {

                    isSaving = false
                    isSaved = true
                    errorMessage = null

                    Log.d(
                        "QuizzyResult",
                        "Quiz result saved successfully."
                    )
                }

                .addOnFailureListener { exception ->

                    isSaving = false
                    isSaved = false

                    errorMessage =
                        "Unable to save your result. Please try again."

                    Log.e(
                        "QuizzyResult",
                        "Failed to save quiz result.",
                        exception
                    )
                }
        }
    }

    // Display result UI
    ResultContent(
        category = category,
        score = score,
        totalQuestions = totalQuestions,
        isSaving = isSaving,
        isSaved = isSaved,
        errorMessage = errorMessage,

        onSaveRetry = {
            retryCount++
        },

        onRetry = onRetry,
        onHome = onHome
    )
}

// ------------------------------------
// RESULT SCREEN UI
// ------------------------------------

@Composable
private fun ResultContent(
    category: String,
    score: Int,
    totalQuestions: Int,
    isSaving: Boolean,
    isSaved: Boolean,
    errorMessage: String?,
    onSaveRetry: () -> Unit,
    onRetry: () -> Unit,
    onHome: () -> Unit
) {

    // Calculate incorrect answers
    val incorrectAnswers = totalQuestions - score

    // Calculate percentage
    val percentage = if (totalQuestions > 0) {
        (score.toDouble() / totalQuestions * 100)
            .roundToInt()
    } else {
        0
    }

    // Performance message
    val message = when {
        percentage >= 80 -> "Excellent Work!"
        percentage >= 60 -> "Well Done!"
        percentage >= 40 -> "Good Effort!"
        else -> "Keep Practising!"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundGradient)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(Modifier.height(24.dp))

        // Trophy icon
        Icon(
            imageVector = Icons.Rounded.EmojiEvents,
            contentDescription = "Quiz completed",
            tint = Color(0xFFFFB300),
            modifier = Modifier.size(100.dp)
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Quiz Completed!",
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Pink
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = category,
            fontSize = 18.sp,
            color = DarkText
        )

        Spacer(Modifier.height(28.dp))

        // Score card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),

            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),

            elevation = CardDefaults.cardElevation(
                defaultElevation = 5.dp
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Text(
                    text = "Your Score",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = DarkText
                )

                Spacer(Modifier.height(12.dp))

                // Circular score indicator
                Box(
                    modifier = Modifier.size(150.dp),

                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator(
                        progress = {
                            percentage / 100f
                        },

                        modifier = Modifier.fillMaxSize(),
                        color = Green,
                        trackColor = Color(0xFFE1FFF0),
                        strokeWidth = 12.dp
                    )

                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "$score/$totalQuestions",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkText
                        )

                        Text(
                            text = "$percentage%",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Green
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                Text(
                    text = message,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Pink
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Every quiz helps you improve your knowledge.",
                    fontSize = 14.sp,
                    color = Color.DarkGray,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // Correct and incorrect answer summary
        Row(
            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            ResultSummaryCard(
                title = "Correct",
                value = score,
                valueColor = Green,
                modifier = Modifier.weight(1f)
            )

            ResultSummaryCard(
                title = "Incorrect",
                value = incorrectAnswers,
                valueColor = Red,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(24.dp))

        // ------------------------------------
        // FIRESTORE SAVE STATUS
        // ------------------------------------

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),

            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                when {

                    // Saving result
                    isSaving -> {

                        CircularProgressIndicator(
                            modifier = Modifier.size(28.dp),
                            color = Pink,
                            strokeWidth = 3.dp
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = "Saving your result...",
                            color = DarkText,
                            fontSize = 14.sp
                        )
                    }

                    // Result saved successfully
                    isSaved -> {

                        Text(
                            text = "Result saved successfully!",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Green
                        )

                        Spacer(Modifier.height(6.dp))

                        Text(
                            text = "You can view this result in your Progress tab.",
                            fontSize = 14.sp,
                            color = DarkText,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Failed to save
                    errorMessage != null -> {

                        Text(
                            text = errorMessage,
                            fontSize = 14.sp,
                            color = Red,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(12.dp))

                        TextButton(
                            onClick = onSaveRetry
                        ) {

                            Text(
                                text = "Retry Saving",
                                fontWeight = FontWeight.Bold,
                                color = Pink
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // Retry quiz button
        Button(
            onClick = onRetry,

            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = Green
            ),

            shape = RoundedCornerShape(16.dp)
        ) {

            Text(
                text = "Try Again",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(Modifier.height(12.dp))

        // Return to Home
        OutlinedButton(
            onClick = onHome,

            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),

            shape = RoundedCornerShape(16.dp),

            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Pink
            )
        ) {

            Text(
                text = "Back to Home",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (!isSaved) {

            Spacer(Modifier.height(8.dp))

            Text(
                text = "If you leave before saving is confirmed, your result may not appear in Progress.",
                fontSize = 12.sp,
                color = DarkText,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(24.dp))
    }
}

// ------------------------------------
// RESULT SUMMARY CARD
// ------------------------------------

@Composable
private fun ResultSummaryCard(
    title: String,
    value: Int,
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
            defaultElevation = 2.dp
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Text(
                text = "$value",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = DarkText
            )
        }
    }
}

// ------------------------------------
// JETPACK COMPOSE PREVIEW
// ------------------------------------

@Preview(
    name = "Result Screen",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun ResultScreenPreview() {

    MaterialTheme {

        ResultContent(
            category = "Programming",
            score = 8,
            totalQuestions = 10,
            isSaving = false,
            isSaved = true,
            errorMessage = null,
            onSaveRetry = {},
            onRetry = {},
            onHome = {}
        )
    }
}
