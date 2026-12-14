
package com.example.quizzy.ui.screens

import java.util.UUID

sealed interface Routes {

    // Splash Screen
    data object Splash : Routes

    // Login Screen
    data object Login : Routes

    // Home Screen
    data object Home : Routes

    // Quiz Screen
    data class Quiz(
        val categoryId: String,
        val categoryName: String
    ) : Routes

    // Result Screen
    data class Result(
        val categoryId: String,
        val categoryName: String,
        val score: Int,
        val totalQuestions: Int,

        // Store individual quiz answers
        val answerReviews: List<QuizAnswerReview> = emptyList(),

        // Unique quiz attempt ID
        val attemptId: String = UUID.randomUUID().toString(),

        // Quiz completion timestamp
        val completedAt: Long = System.currentTimeMillis()

    ) : Routes
}
