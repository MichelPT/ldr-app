package com.ldrconnect.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ldrconnect.app.ui.auth.AuthState
import com.ldrconnect.app.ui.auth.LoginScreen
import com.ldrconnect.app.ui.auth.RegisterScreen
import com.ldrconnect.app.ui.calendar.CalendarScreen
import com.ldrconnect.app.ui.chat.ChatScreen
import com.ldrconnect.app.ui.moments.MomentsScreen
import com.ldrconnect.app.ui.pairing.PairingScreen
import com.ldrconnect.app.ui.prompts.PromptsScreen
import com.ldrconnect.app.ui.tasks.TasksScreen

sealed class BottomNavItem(
    val route: String,
    val icon: ImageVector,
    val label: String
) {
    object Chat : BottomNavItem(Screen.Chat.route, Icons.Default.Chat, "Chat")
    object Moments : BottomNavItem(Screen.Moments.route, Icons.Default.PhotoLibrary, "Moments")
    object Tasks : BottomNavItem(Screen.Tasks.route, Icons.Default.CheckCircle, "Tasks")
    object Calendar : BottomNavItem(Screen.Calendar.route, Icons.Default.CalendarToday, "Calendar")
    object Prompts : BottomNavItem(Screen.Prompts.route, Icons.Default.QuestionAnswer, "Prompts")
}

@Composable
fun AppNavigation(
    authState: AuthState,
    isPaired: Boolean,
    initialScreen: String?
) {
    val navController = rememberNavController()
    
    // Navigate based on auth state
    LaunchedEffect(authState, isPaired) {
        when {
            authState is AuthState.Unauthenticated -> {
                navController.navigate(Screen.Login.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
            authState is AuthState.Authenticated && !isPaired -> {
                navController.navigate(Screen.Pairing.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
            authState is AuthState.Authenticated && isPaired -> {
                val destination = when (initialScreen) {
                    "moments" -> Screen.Moments.route
                    "chat" -> Screen.Chat.route
                    else -> Screen.Chat.route
                }
                navController.navigate(destination) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }
    
    val bottomNavItems = listOf(
        BottomNavItem.Chat,
        BottomNavItem.Moments,
        BottomNavItem.Tasks,
        BottomNavItem.Calendar,
        BottomNavItem.Prompts
    )
    
    val showBottomBar = authState is AuthState.Authenticated && isPaired
    
    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination
                    
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Login.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = {
                        if (isPaired) {
                            navController.navigate(Screen.Chat.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        } else {
                            navController.navigate(Screen.Pairing.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    }
                )
            }
            
            composable(Screen.Register.route) {
                RegisterScreen(
                    onRegisterSuccess = {
                        navController.navigate(Screen.Pairing.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.popBackStack()
                    }
                )
            }
            
            composable(Screen.Pairing.route) {
                PairingScreen(
                    onPairingComplete = {
                        navController.navigate(Screen.Chat.route) {
                            popUpTo(Screen.Pairing.route) { inclusive = true }
                        }
                    }
                )
            }
            
            composable(Screen.Chat.route) {
                ChatScreen()
            }
            
            composable(Screen.Moments.route) {
                MomentsScreen()
            }
            
            composable(Screen.Tasks.route) {
                TasksScreen()
            }
            
            composable(Screen.Calendar.route) {
                CalendarScreen()
            }
            
            composable(Screen.Prompts.route) {
                PromptsScreen()
            }
        }
    }
}
