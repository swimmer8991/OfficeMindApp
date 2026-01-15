package com.example.officemind.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.officemind.ui.notes.NotesScreen
import com.example.officemind.ui.auth.SignInScreen
import com.example.officemind.ui.auth.SignUpScreen
import com.example.officemind.ui.notes.AddNoteScreen
import com.example.officemind.ui.settings.LogoutScreen
import com.example.officemind.ui.splash.SplashScreen

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object SignIn : Screen("sign_in")
    object SignUp : Screen("sign_up")

    // Bottom navigation
    object Notes : Screen("notes")
    object AddNote : Screen("add_note?content={content}") {
        fun create(content: String = ""): String {
            val encoded = java.net.URLEncoder.encode(content, "UTF-8")
            return "add_note?content=$encoded"
        }
    }
    object EditNote : Screen("edit_note/{noteId}") {
        fun create(noteId: String) = "edit_note/$noteId"
    }
    object AiChat : Screen("ai_chat")
    object Profile : Screen("profile")
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToSignIn = {
                    navController.navigate(Screen.SignIn.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToNotes = {
                    navController.navigate(Screen.Notes.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.SignIn.route) {
            SignInScreen(
                modifier = modifier,
                onSignInSuccess = {
                    navController.navigate(Screen.Notes.route) {
                        popUpTo(Screen.SignIn.route) { inclusive = true }
                    }
                },
                onSignUpClick = {
                    navController.navigate(Screen.SignUp.route)
                }
            )
        }

        composable(Screen.SignUp.route) {
            SignUpScreen(
                onSignUpSuccess = {
                    navController.navigate(Screen.Notes.route) {
                        popUpTo(Screen.SignUp.route) { inclusive = true }
                    }
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Notes.route) {
            MainScreen(navController)
        }
    }
}
