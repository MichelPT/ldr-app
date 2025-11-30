package com.ldrconnect.app.ui.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Pairing : Screen("pairing")
    object Chat : Screen("chat")
    object Moments : Screen("moments")
    object Tasks : Screen("tasks")
    object Calendar : Screen("calendar")
    object Prompts : Screen("prompts")
    object Profile : Screen("profile")
}
