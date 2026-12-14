
package com.example.quizzy.ui.screens

import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.random.Random

// Screen colours
private val Pink = Color(0xFFFF4FA3)
private val Green = Color(0xFF32CB83)
private val DarkText = Color(0xFF273340)
private val Red = Color(0xFFD32F2F)

// Background gradient
private val BackgroundGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFFFFE2F0),
        Color(0xFFF9F5FA),
        Color(0xFFE1FFF0)
    )
)

// ------------------------------------
// QUESTION DATA MODEL
// ------------------------------------

private data class QuizQuestion(
    val id: String = "",
    val question: String = "",
    val options: List<String> = emptyList(),
    val correctAnswer: Int = 0,
    val order: Long = 0
)

// ------------------------------------
// MAIN QUIZ SCREEN
// ------------------------------------

@Composable
fun QuizzScreen(
    categoryId: String,
    categoryName: String,
    onBack: () -> Unit,
    onQuizCompleted: (Int, Int) -> Unit
) {

    // Firebase Firestore instance
    val db = remember {
        FirebaseFirestore.getInstance()
    }

    // Store retrieved questions
    var questions by remember(categoryId) {
        mutableStateOf<List<QuizQuestion>>(emptyList())
    }

    // Loading state
    var isLoading by remember(categoryId) {
        mutableStateOf(true)
    }

    // Error state
    var errorMessage by remember(categoryId) {
        mutableStateOf<String?>(null)
    }

    // Retry state
    var retryCount by rememberSaveable(categoryId) {
        mutableIntStateOf(0)
    }

    // ------------------------------------
    // RANDOM QUESTION ORDER
    // ------------------------------------

    // Create a random seed for each quiz attempt
    // Preserve the seed during screen recreation
    val randomSeed = rememberSaveable(
        categoryId,
        retryCount
    ) {
        Random.nextInt()
    }

    // Retrieve questions from Firestore
    DisposableEffect(db, categoryId, retryCount, randomSeed) {

        var isActive = true

        isLoading = true
        errorMessage = null
        questions = emptyList()

        db.collection("questions")
            .whereEqualTo("categoryId", categoryId)
            .get()
            .addOnSuccessListener { snapshot ->

                if (isActive) {

                    questions = snapshot.documents
                        .mapNotNull { document ->

                            val question =
                                document.get("question") as? String

                            val rawOptions =
                                document.get("options") as? List<*>

                            val options = rawOptions
                                ?.filterIsInstance<String>()

                            val correctAnswer =
                                document.get("correctAnswer") as? Long

                            val order =
                                document.get("order") as? Long ?: 0L

                            // Validate Firestore question data
                            if (
                                question.isNullOrBlank() ||
                                rawOptions == null ||
                                options == null ||
                                rawOptions.size != 4 ||
                                options.size != 4 ||
                                options.any { it.isBlank() } ||
                                correctAnswer == null ||
                                correctAnswer < 0 ||
                                correctAnswer >= options.size.toLong()
                            ) {

                                null

                            } else {

                                QuizQuestion(
                                    id = document.id,
                                    question = question,
                                    options = options,
                                    correctAnswer =
                                        correctAnswer.toInt(),
                                    order = order
                                )
                            }

                        }.sortedWith(
                            compareBy<QuizQuestion> { it.order }
                                .thenBy { it.id }
                        )

                        // Randomise the question order
                        .shuffled(Random(randomSeed))

                    isLoading = false
                    errorMessage = null
                }
            }

            .addOnFailureListener {

                if (isActive) {

                    errorMessage =
                        "Unable to load questions. Please try again."

                    isLoading = false
                }
            }

        // Ignore callbacks after leaving the screen
        onDispose {
            isActive = false
        }
    }

    // Display quiz screen
    key(categoryId, retryCount) {

        QuizContent(
            categoryName = categoryName,
            questions = questions,
            isLoading = isLoading,
            errorMessage = errorMessage,

            onRetry = {
                retryCount++
            },

            onBack = onBack,
            onQuizCompleted = onQuizCompleted
        )
    }
}

// ------------------------------------
// QUIZ SCREEN UI
// ------------------------------------

@Composable
private fun QuizContent(
    categoryName: String,
    questions: List<QuizQuestion>,
    isLoading: Boolean,
    errorMessage: String?,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onQuizCompleted: (Int, Int) -> Unit
) {

    // ------------------------------------
    // MOBILE FEATURE - HAPTIC FEEDBACK
    // ------------------------------------

    // Access the current Android View
    val view = LocalView.current

    // Provide short vibration feedback
    val playHapticFeedback: () -> Unit = {

        view.performHapticFeedback(
            HapticFeedbackConstants.VIRTUAL_KEY
        )

        Unit
    }

    // Current question position
    var currentQuestionIndex by rememberSaveable {
        mutableIntStateOf(0)
    }

    // Selected answer
    var selectedAnswer by rememberSaveable {
        mutableIntStateOf(-1)
    }

    // Number of correct answers
    var score by rememberSaveable {
        mutableIntStateOf(0)
    }

    // Prevent duplicate quiz submission
    var quizCompleted by rememberSaveable {
        mutableStateOf(false)
    }

    // ------------------------------------
    // BACK BUTTON AND EXIT CONFIRMATION
    // ------------------------------------

    // Control the exit confirmation dialog
    var showExitDialog by rememberSaveable {
        mutableStateOf(false)
    }

    // Check whether the user has started answering
    val hasQuizProgress = !quizCompleted &&
            (
                    currentQuestionIndex > 0 ||
                            selectedAnswer >= 0
                    )

    // Handle back navigation
    val requestBack: () -> Unit = {

        if (hasQuizProgress) {

            // Ask before leaving an unfinished quiz
            showExitDialog = true

        } else {

            // Return directly if no progress exists
            onBack()
        }
    }

    // Handle Android system Back button and gesture
    BackHandler(enabled = !quizCompleted) {

        requestBack()
    }

    // ------------------------------------
    // QUIZ CONTENT
    // ------------------------------------

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundGradient)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {

        Spacer(Modifier.height(16.dp))

        // Screen header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Back arrow
            IconButton(
                onClick = requestBack
            ) {

                Icon(
                    imageVector =
                        Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Go back",
                    tint = Pink,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(Modifier.width(8.dp))

            Text(
                text = categoryName,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Pink,
                modifier = Modifier.weight(1f)
            )

            Icon(
                imageVector = Icons.Rounded.Quiz,
                contentDescription = null,
                tint = Pink,
                modifier = Modifier.size(34.dp)
            )
        }

        Spacer(Modifier.height(28.dp))

        when {

            // -------------------------
            // LOADING STATE
            // -------------------------

            isLoading -> {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 100.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    CircularProgressIndicator(
                        color = Pink
                    )

                    Spacer(Modifier.height(20.dp))

                    Text(
                        text = "Loading questions...",
                        fontSize = 16.sp,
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
                        .padding(vertical = 60.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Text(
                        text = errorMessage,
                        fontSize = 16.sp,
                        color = DarkText,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(20.dp))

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
            // EMPTY QUESTIONS STATE
            // -------------------------

            questions.isEmpty() -> {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 60.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Icon(
                        imageVector = Icons.Rounded.Quiz,
                        contentDescription = null,
                        tint = Pink,
                        modifier = Modifier.size(80.dp)
                    )

                    Spacer(Modifier.height(20.dp))

                    Text(
                        text = "No Questions Available",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = "Questions for this category will appear here once they are added.",
                        fontSize = 15.sp,
                        color = Color.DarkGray,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(24.dp))

                    Button(
                        onClick = requestBack,

                        colors = ButtonDefaults.buttonColors(
                            containerColor = Green
                        )
                    ) {

                        Text(
                            text = "Back to Categories",
                            color = Color.White
                        )
                    }
                }
            }

            // -------------------------
            // INVALID QUIZ STATE
            // -------------------------

            currentQuestionIndex !in questions.indices -> {

                Text(
                    text = "The questions have changed. Please restart the quiz.",
                    color = DarkText
                )

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = onRetry
                ) {
                    Text("Restart Quiz")
                }
            }

            // -------------------------
            // DISPLAY QUIZ QUESTIONS
            // -------------------------

            else -> {

                val currentQuestion =
                    questions[currentQuestionIndex]

                val totalQuestions = questions.size

                val isLastQuestion =
                    currentQuestionIndex == totalQuestions - 1

                // Question number and progress
                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.SpaceBetween,

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text = "Question ${currentQuestionIndex + 1} of $totalQuestions",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkText
                    )

                    Text(
                        text = "${(currentQuestionIndex + 1) * 100 / totalQuestions}%",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Pink
                    )
                }

                Spacer(Modifier.height(12.dp))

                // Quiz progress bar
                LinearProgressIndicator(
                    progress = {
                        (currentQuestionIndex + 1).toFloat() /
                                totalQuestions
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp),

                    color = Green,
                    trackColor = Color(0xFFFFD5E8)
                )

                Spacer(Modifier.height(28.dp))

                // Question card
                Card(
                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(24.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),

                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 4.dp
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(24.dp)
                    ) {

                        Text(
                            text = "QUESTION",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Pink,
                            letterSpacing = 1.sp
                        )

                        Spacer(Modifier.height(16.dp))

                        Text(
                            text = currentQuestion.question,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText,
                            lineHeight = 30.sp
                        )
                    }
                }

                Spacer(Modifier.height(28.dp))

                Text(
                    text = "Select your answer",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkText
                )

                Spacer(Modifier.height(16.dp))

                // Display answer options
                currentQuestion.options.forEachIndexed {
                        index, option ->

                    AnswerOptionCard(
                        optionNumber = index,
                        optionText = option,
                        isSelected = selectedAnswer == index,
                        enabled = !quizCompleted,

                        onClick = {

                            if (selectedAnswer != index) {

                                selectedAnswer = index

                                // Vibrate when selecting an answer
                                playHapticFeedback()
                            }
                        }
                    )

                    Spacer(Modifier.height(12.dp))
                }

                Spacer(Modifier.height(24.dp))

                // Next question or finish quiz
                Button(
                    onClick = {

                        if (
                            !quizCompleted &&
                            selectedAnswer in
                            currentQuestion.options.indices
                        ) {

                            // Mobile haptic feedback
                            playHapticFeedback()

                            // Check whether answer is correct
                            val updatedScore =
                                if (
                                    selectedAnswer ==
                                    currentQuestion.correctAnswer
                                ) {

                                    score + 1

                                } else {

                                    score
                                }

                            score = updatedScore

                            if (isLastQuestion) {

                                // Finish quiz and pass result
                                quizCompleted = true

                                onQuizCompleted(
                                    updatedScore,
                                    totalQuestions
                                )

                            } else {

                                // Move to next question
                                currentQuestionIndex++

                                // Reset selected answer
                                selectedAnswer = -1
                            }
                        }
                    },

                    enabled =
                        selectedAnswer in
                                currentQuestion.options.indices &&
                                !quizCompleted,

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),

                    shape = RoundedCornerShape(16.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Green,
                        disabledContainerColor =
                            Color(0xFFD5D5D5)
                    )
                ) {

                    Text(
                        text = if (isLastQuestion) {

                            "Finish Quiz"

                        } else {

                            "Next Question"
                        },

                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }

    // ------------------------------------
    // DISPLAY EXIT CONFIRMATION DIALOG
    // ------------------------------------

    if (showExitDialog) {

        QuizExitDialog(

            onContinue = {

                // Close dialog and continue the quiz
                showExitDialog = false
            },

            onLeave = {

                // Close dialog and leave the quiz
                showExitDialog = false

                onBack()
            }
        )
    }
}

// ------------------------------------
// QUIZ EXIT CONFIRMATION DIALOG
// ------------------------------------

@Composable
private fun QuizExitDialog(
    onContinue: () -> Unit,
    onLeave: () -> Unit
) {

    AlertDialog(

        // Pressing outside or Back closes the dialog
        onDismissRequest = onContinue,

        icon = {

            Icon(
                imageVector =
                    Icons.AutoMirrored.Filled.ArrowBack,

                contentDescription = null,
                tint = Pink,
                modifier = Modifier.size(36.dp)
            )
        },

        title = {

            Text(
                text = "Leave Quiz?",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )
        },

        text = {

            Text(
                text = "Are you sure you want to leave? Your current quiz progress will be lost.",
                fontSize = 16.sp,
                color = DarkText,
                lineHeight = 24.sp
            )
        },

        // Leave the quiz
        confirmButton = {

            TextButton(
                onClick = onLeave
            ) {

                Text(
                    text = "Leave Quiz",
                    color = Red,
                    fontWeight = FontWeight.Bold
                )
            }
        },

        // Continue answering questions
        dismissButton = {

            TextButton(
                onClick = onContinue
            ) {

                Text(
                    text = "Continue Quiz",
                    color = Green,
                    fontWeight = FontWeight.Bold
                )
            }
        },

        shape = RoundedCornerShape(24.dp),

        containerColor = Color.White
    )
}

// ------------------------------------
// REUSABLE ANSWER OPTION CARD
// ------------------------------------

@Composable
private fun AnswerOptionCard(
    optionNumber: Int,
    optionText: String,
    isSelected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {

    val optionLetter = ('A' + optionNumber).toString()

    Card(
        onClick = onClick,
        enabled = enabled,

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.cardColors(
            containerColor =
                if (isSelected) {

                    Color(0xFFFFE2F0)

                } else {

                    Color.White
                }
        ),

        border = androidx.compose.foundation.BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,

            color = if (isSelected) {

                Pink

            } else {

                Color(0xFFE5E5E5)
            }
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),

            verticalAlignment = Alignment.CenterVertically
        ) {

            // Answer option letter
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(
                        color = if (isSelected) {

                            Pink

                        } else {

                            Color(0xFFF2F2F2)
                        },

                        shape = RoundedCornerShape(10.dp)
                    ),

                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = optionLetter,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,

                    color = if (isSelected) {

                        Color.White

                    } else {

                        DarkText
                    }
                )
            }

            Spacer(Modifier.width(14.dp))

            // Answer text
            Text(
                text = optionText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = DarkText,
                modifier = Modifier.weight(1f)
            )

            // Selection indicator
            RadioButton(
                selected = isSelected,
                onClick = null,
                enabled = enabled,

                colors = RadioButtonDefaults.colors(
                    selectedColor = Pink,
                    unselectedColor = Color.Gray
                )
            )
        }
    }
}

// ------------------------------------
// JETPACK COMPOSE PREVIEW
// ------------------------------------

@Preview(
    name = "Quiz Screen",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun QuizzScreenPreview() {

    MaterialTheme {

        QuizContent(
            categoryName = "Programming",

            questions = listOf(

                QuizQuestion(
                    id = "preview_1",
                    question =
                        "Which keyword is used to define a function in Python?",

                    options = listOf(
                        "def",
                        "function",
                        "fun",
                        "define"
                    ),

                    correctAnswer = 0,
                    order = 1
                ),

                QuizQuestion(
                    id = "preview_2",
                    question =
                        "Which data type represents True or False?",

                    options = listOf(
                        "String",
                        "Integer",
                        "Boolean",
                        "Float"
                    ),

                    correctAnswer = 2,
                    order = 2
                )
            ),

            isLoading = false,
            errorMessage = null,
            onRetry = {},
            onBack = {},
            onQuizCompleted = { _, _ -> }
        )
    }
}

// ------------------------------------
// EXIT CONFIRMATION DIALOG PREVIEW
// ------------------------------------

@Preview(
    name = "Quiz Exit Confirmation",
    showBackground = true
)
@Composable
private fun QuizExitDialogPreview() {

    MaterialTheme {

        QuizExitDialog(
            onContinue = {},
            onLeave = {}
        )
    }
}
