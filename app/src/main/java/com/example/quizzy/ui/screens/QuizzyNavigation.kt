
package com.example.quizzy.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.google.firebase.auth.FirebaseAuth

@Composable
fun QuizzyNavigation() {

    // Firebase Authentication instance
    val auth = remember {
        FirebaseAuth.getInstance()
    }

    // Navigation back stack
    val backStack = remember {
        mutableStateListOf<Routes>(Routes.Splash)
    }

    NavDisplay(
        backStack = backStack,

        // Handle Android Back button
        onBack = {
            if (backStack.size > 1) {
                backStack.removeAt(backStack.lastIndex)
            }
        },

        // Navigation destinations
        entryProvider = { route ->

            when (route) {

                // -------------------------
                // SPLASH SCREEN
                // -------------------------

                Routes.Splash -> NavEntry(route) {

                    SplashScreen(
                        onFinished = {

                            backStack.clear()

                            // Check existing Firebase session
                            if (auth.currentUser != null) {

                                backStack.add(Routes.Home)

                            } else {

                                backStack.add(Routes.Login)
                            }
                        }
                    )
                }

                // -------------------------
                // LOGIN SCREEN
                // -------------------------

                Routes.Login -> NavEntry(route) {

                    LoginPage(
                        onLoginSuccess = {

                            backStack.clear()

                            backStack.add(Routes.Home)
                        }
                    )
                }

                // -------------------------
                // HOME SCREEN
                // -------------------------

                Routes.Home -> NavEntry(route) {

                    HomeScreen(

                        // Navigate to selected quiz
                        onCategorySelected = {
                                categoryId, categoryName ->

                            backStack.add(
                                Routes.Quiz(
                                    categoryId = categoryId,
                                    categoryName = categoryName
                                )
                            )
                        },

                        // Sign out from Firebase
                        onSignOut = {

                            auth.signOut()

                            backStack.clear()

                            backStack.add(Routes.Login)
                        }
                    )
                }

                // -------------------------
                // QUIZ SCREEN
                // -------------------------

                is Routes.Quiz -> NavEntry(route) {

                    QuizzScreen(

                        categoryId = route.categoryId,

                        categoryName = route.categoryName,

                        // Return to previous screen
                        onBack = {

                            if (backStack.size > 1) {
                                backStack.removeAt(
                                    backStack.lastIndex
                                )
                            }
                        },

                        // Navigate to Result Screen
                        onQuizCompleted = {
                                score, totalQuestions ->

                            // Remove completed quiz
                            backStack.removeAt(
                                backStack.lastIndex
                            )

                            // Open Result Screen
                            backStack.add(
                                Routes.Result(
                                    categoryId = route.categoryId,
                                    categoryName = route.categoryName,
                                    score = score,
                                    totalQuestions = totalQuestions
                                )
                            )
                        }
                    )
                }

                // -------------------------
                // RESULT SCREEN
                // -------------------------

                is Routes.Result -> NavEntry(route) {

                    ResultScreen(

                        category = route.categoryName,

                        score = route.score,

                        totalQuestions = route.totalQuestions,

                        attemptId = route.attemptId,

                        completedAt = route.completedAt,

                        // Restart the same quiz
                        onRetry = {

                            backStack.removeAt(
                                backStack.lastIndex
                            )

                            backStack.add(
                                Routes.Quiz(
                                    categoryId = route.categoryId,
                                    categoryName = route.categoryName
                                )
                            )
                        },

                        // Return to Home Screen
                        onHome = {

                            backStack.clear()

                            backStack.add(Routes.Home)
                        }
                    )
                }
            }
        }
    )
}
