
package com.example.quizzy.ui.screens

import java.util.UUID

sealed interface Routes {

    data object Splash : Routes

    data object Login : Routes

    data object Home : Routes

    data class Quiz(
        val categoryId: String,
        val categoryName: String
    ) : Routes

    data class Result(
        val categoryId: String,
        val categoryName: String,
        val score: Int,
        val totalQuestions: Int,
        val attemptId: String = UUID.randomUUID().toString(),
        val completedAt: Long = System.currentTimeMillis()
    ) : Routes
}
