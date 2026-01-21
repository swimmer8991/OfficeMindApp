package com.example.officemind.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.officemind.ui.aichat.AiChatScreen
import com.example.officemind.ui.notes.AddNoteScreen
import com.example.officemind.ui.notes.NoteEditScreen
import com.example.officemind.ui.notes.NotesScreen
import com.example.officemind.ui.settings.LogoutScreen
import com.example.officemind.utils.Strings

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Notes, Strings.NOTES_TITLE, Icons.Default.List),
    BottomNavItem(Screen.AiChat, Strings.AI_CHAT_TITLE, Icons.Default.MailOutline),
    BottomNavItem(Screen.Profile, Strings.COMMON_LOGOUT, Icons.Default.Person)
)

@Composable
fun BottomBar(navController: NavHostController) {

    val currentDestination =
        navController.currentBackStackEntryAsState().value?.destination

    NavigationBar {
        bottomNavItems.forEach { item ->

            val isSelected =
                currentDestination?.route == item.screen.route

            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    navController.navigate(item.screen.route) {
                        popUpTo(Screen.Notes.route)
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(item.icon, contentDescription = item.label)
                },
                label = { Text(item.label) }
            )
        }
    }
}

@Composable
fun MainScreen(
    rootNavController: NavHostController
) {
    val navController = rememberNavController()

    val navBackStackEntry = navController.currentBackStackEntryAsState().value
    val currentRoute = navBackStackEntry?.destination?.route
    
    val showBottomBar = currentRoute in listOf(
        Screen.Notes.route,
        Screen.AiChat.route,
        Screen.Profile.route
    )

    Scaffold(
        bottomBar = { 
            if (showBottomBar) {
                BottomBar(navController)
            }
        }
    ) { padding ->

        NavHost(
            navController = navController,
            startDestination = Screen.Notes.route,
            modifier = Modifier.padding(padding)
        ) {

            composable(Screen.Notes.route) {
                NotesScreen(navController = navController)
            }

            composable(Screen.AiChat.route) {
                AiChatScreen(
                    onCreateNote = { content ->
                        navController.navigate(Screen.AddNote.create(content))
                    }
                )
            }

            composable(
                route = Screen.AddNote.route,
                arguments = listOf(navArgument("content") { nullable = true; defaultValue = "" })
            ) { backStackEntry ->
                val rawContent = backStackEntry.arguments?.getString("content") ?: ""
                val content = java.net.URLDecoder.decode(rawContent, "UTF-8")
                AddNoteScreen(
                    onSave = { navController.popBackStack() },
                    initialContent = content
                )
            }

            composable(
                route = Screen.EditNote.route,
                arguments = listOf(
                    navArgument("noteId") { type = NavType.StringType }
                )
            ) {
                NoteEditScreen(navController = navController)
            }

            composable(Screen.Profile.route) {
                LogoutScreen(
                    onConfirmLogout = {
                        rootNavController.navigate(Screen.SignIn.route) {
                            popUpTo(Screen.Notes.route) { inclusive = true }
                        }
                    },
                    onCancel = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

@Composable
fun TicketsScreen() {
    AiChatScreen()
}




