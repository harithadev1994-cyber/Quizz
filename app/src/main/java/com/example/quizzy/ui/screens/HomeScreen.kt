
package com.example.quizzy.ui.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth

// Application colours
private val Pink = Color(0xFFFF4FA3)
private val Green = Color(0xFF32CB83)
private val DarkText = Color(0xFF273340)

// Application background
private val BackgroundGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFFFFE2F0),
        Color(0xFFF9F5FA),
        Color(0xFFE1FFF0)
    )
)

// ------------------------------------
// MAIN HOME SCREEN
// ------------------------------------

@Composable
fun HomeScreen(
    onCategorySelected: (String, String) -> Unit,
    onSignOut: () -> Unit
) {

    // Get the signed-in Firebase user
    val currentUser = FirebaseAuth.getInstance().currentUser

    // =========================================
    // TEMPORARY FIRESTORE DATA UPLOAD
    // DELETE THIS SECTION AFTER SUCCESSFUL UPLOAD
    // =========================================

    LaunchedEffect(currentUser?.uid) {

        if (currentUser != null) {

            QuizDataUploader.uploadQuizData(

                onSuccess = {

                    Log.d(
                        "Quizzy",
                        "Quiz data uploaded successfully!"
                    )
                },

                onFailure = { exception ->

                    Log.e(
                        "Quizzy",
                        "Quiz data upload failed.",
                        exception
                    )
                }
            )
        }
    }

    // =========================================
    // END OF TEMPORARY UPLOAD CODE
    // =========================================

    val displayName = currentUser?.displayName
        ?.takeIf { it.isNotBlank() }
        ?: "Quizzy Learner"

    val userEmail = currentUser?.email
        ?: "No email available"

    val emailVerified = currentUser?.isEmailVerified == true

    // Display the Home layout
    HomeLayout(
        displayName = displayName,
        userEmail = userEmail,
        emailVerified = emailVerified,
        onCategorySelected = onCategorySelected,
        onSignOut = onSignOut
    )
}

// ------------------------------------
// HOME LAYOUT AND BOTTOM NAVIGATION
// ------------------------------------

@Composable
private fun HomeLayout(
    displayName: String,
    userEmail: String,
    emailVerified: Boolean,
    onCategorySelected: (String, String) -> Unit,
    onSignOut: () -> Unit
) {

    // Store the currently selected tab
    var selectedTab by rememberSaveable {
        mutableIntStateOf(0)
    }

    // Control the profile dialog
    var showProfileDialog by rememberSaveable {
        mutableStateOf(false)
    }

    // Bottom navigation tabs
    val tabs = listOf(
        Triple("Home", Icons.Rounded.Home, 0),
        Triple("Categories", Icons.Rounded.Category, 1),
        Triple("Progress", Icons.Rounded.BarChart, 2)
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),

        bottomBar = {

            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 6.dp
            ) {

                tabs.forEach { tab ->

                    val isSelected = selectedTab == tab.third

                    NavigationBarItem(
                        selected = isSelected,

                        onClick = {
                            selectedTab = tab.third
                        },

                        icon = {

                            Icon(
                                imageVector = tab.second,
                                contentDescription = tab.first,
                                modifier = Modifier.size(25.dp)
                            )
                        },

                        label = {

                            Text(
                                text = tab.first,

                                fontWeight =
                                    if (isSelected)
                                        FontWeight.SemiBold
                                    else
                                        FontWeight.Normal
                            )
                        },

                        alwaysShowLabel = true,

                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Pink,
                            selectedTextColor = Pink,
                            indicatorColor = Color(0xFFFFE2F0),
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = DarkText
                        )
                    )
                }
            }
        }

    ) { innerPadding ->

        // Display the selected screen
        when (selectedTab) {

            // -------------------------
            // HOME SCREEN
            // -------------------------

            0 -> HomeContent(
                modifier = Modifier.padding(innerPadding),

                displayName = displayName,

                onProfileClick = {
                    showProfileDialog = true
                },

                // Open Categories tab
                onStartQuiz = {
                    selectedTab = 1
                }
            )

            // -------------------------
            // CATEGORIES SCREEN
            // -------------------------

            1 -> CategoriesScreen(
                modifier = Modifier.padding(innerPadding),

                onCategoryClick = {
                        categoryId, categoryName ->

                    // Pass selected category to navigation
                    onCategorySelected(
                        categoryId,
                        categoryName
                    )
                }
            )

            // -------------------------
            // PROGRESS SCREEN
            // -------------------------

            2 -> ProgressScreen(
                modifier = Modifier.padding(innerPadding)
            )
        }
    }

    // Display Firebase account information
    if (showProfileDialog) {

        ProfileDialog(
            displayName = displayName,
            email = userEmail,
            emailVerified = emailVerified,

            onDismiss = {
                showProfileDialog = false
            },

            onSignOut = {
                showProfileDialog = false
                onSignOut()
            }
        )
    }
}

// ------------------------------------
// HOME CONTENT
// ------------------------------------

@Composable
private fun HomeContent(
    modifier: Modifier = Modifier,
    displayName: String,
    onProfileClick: () -> Unit,
    onStartQuiz: () -> Unit
) {

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundGradient)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(Modifier.height(24.dp))

        // Application header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "Quizzy",
                    fontSize = 42.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Pink
                )

                Text(
                    text = "LEARN • PLAY • MASTER",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                    color = DarkText
                )
            }

            // Profile icon
            IconButton(
                onClick = onProfileClick,
                modifier = Modifier.size(52.dp)
            ) {

                Icon(
                    imageVector = Icons.Rounded.AccountCircle,
                    contentDescription = "Open my account",
                    tint = Pink,
                    modifier = Modifier.size(40.dp)
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        // Personalised welcome message
        Text(
            text = "Welcome, $displayName!",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Let's learn something new today.",
            fontSize = 15.sp,
            color = Color.DarkGray,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(Modifier.height(24.dp))

        // Start Quiz card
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
                modifier = Modifier.padding(24.dp)
            ) {

                Icon(
                    imageVector = Icons.Rounded.Functions,
                    contentDescription = null,
                    tint = Pink,
                    modifier = Modifier.size(48.dp)
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "Ready for a challenge?",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "Test your Computer Science knowledge with fun and interactive quizzes.",
                    fontSize = 15.sp,
                    color = Color.DarkGray,
                    lineHeight = 23.sp
                )

                Spacer(Modifier.height(24.dp))

                // Navigate to Categories screen
                Button(
                    onClick = onStartQuiz,

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Green
                    ),

                    shape = RoundedCornerShape(16.dp)
                ) {

                    Text(
                        text = "Start Quiz",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(Modifier.height(32.dp))

        // How to Play section
        Text(
            text = "How to Play",
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(Modifier.height(16.dp))

        val instructions = listOf(
            "Choose a quiz category",
            "Answer the questions",
            "View your score and results"
        )

        instructions.forEachIndexed { index, instruction ->

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),

                verticalAlignment = Alignment.CenterVertically
            ) {

                // Step number
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(
                            color = Color(0xFFFFE2F0),
                            shape = RoundedCornerShape(12.dp)
                        ),

                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = "${index + 1}",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Pink
                    )
                }

                Spacer(Modifier.width(16.dp))

                Text(
                    text = instruction,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = DarkText
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // Motivational card
        Card(
            modifier = Modifier.fillMaxWidth(),

            shape = RoundedCornerShape(20.dp),

            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFE1FFF0)
            )
        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text(
                    text = "Keep learning. Keep growing.",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Every quiz is an opportunity to improve your knowledge.",
                    fontSize = 14.sp,
                    color = Color.DarkGray,
                    lineHeight = 21.sp
                )
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

// ------------------------------------
// PROFILE ACCOUNT DIALOG
// ------------------------------------

@Composable
private fun ProfileDialog(
    displayName: String,
    email: String,
    emailVerified: Boolean,
    onDismiss: () -> Unit,
    onSignOut: () -> Unit
) {

    AlertDialog(
        onDismissRequest = onDismiss,

        icon = {

            Icon(
                imageVector = Icons.Rounded.AccountCircle,
                contentDescription = null,
                tint = Pink,
                modifier = Modifier.size(52.dp)
            )
        },

        title = {

            Text(
                text = "My Account",
                fontWeight = FontWeight.Bold,
                color = DarkText
            )
        },

        text = {

            Column(
                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    text = "Display Name",
                    fontSize = 13.sp,
                    color = Color.Gray
                )

                Text(
                    text = displayName,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkText
                )

                Spacer(Modifier.height(18.dp))

                Text(
                    text = "Email Address",
                    fontSize = 13.sp,
                    color = Color.Gray
                )

                Text(
                    text = email,
                    fontSize = 15.sp,
                    color = DarkText
                )

                Spacer(Modifier.height(18.dp))

                Text(
                    text = "Email Verification",
                    fontSize = 13.sp,
                    color = Color.Gray
                )

                Text(
                    text =
                        if (emailVerified)
                            "Verified"
                        else
                            "Not Verified",

                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,

                    color =
                        if (emailVerified)
                            Green
                        else
                            DarkText
                )
            }
        },

        confirmButton = {

            TextButton(
                onClick = onSignOut
            ) {

                Icon(
                    imageVector = Icons.Rounded.Logout,
                    contentDescription = null,
                    tint = Color(0xFFD32F2F),
                    modifier = Modifier.size(18.dp)
                )

                Spacer(Modifier.width(6.dp))

                Text(
                    text = "Sign Out",
                    color = Color(0xFFD32F2F),
                    fontWeight = FontWeight.SemiBold
                )
            }
        },

        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {

                Text(
                    text = "Close",
                    color = Pink
                )
            }
        },

        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White
    )
}

// ------------------------------------
// JETPACK COMPOSE PREVIEW
// ------------------------------------

@Preview(
    name = "Home Screen",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun HomeScreenPreview() {

    MaterialTheme {

        HomeLayout(
            displayName = "Quizzy Learner",
            userEmail = "learner@example.com",
            emailVerified = true,
            onCategorySelected = { _, _ -> },
            onSignOut = {}
        )
    }
}
