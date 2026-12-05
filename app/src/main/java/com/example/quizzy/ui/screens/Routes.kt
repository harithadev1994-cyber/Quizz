
package com.example.quizzy.ui.screens

sealed interface Routes {

    data object Splash : Routes

    data object Login : Routes

    data object Home : Routes

    // Store selected category information
    data class Quiz(
        val categoryId: String,
        val categoryName: String
    ) : Routes

    // Store completed quiz information
    data class Result(
        val categoryId: String,
        val categoryName: String,
        val score: Int,
        val totalQuestions: Int
    ) : Routes
}
