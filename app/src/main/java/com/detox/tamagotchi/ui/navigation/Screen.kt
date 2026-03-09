package com.detox.tamagotchi.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Main : Screen("main")
    object Settings : Screen("settings")
    object AppSelector : Screen("app_selector")
    object Collection : Screen("collection")
    object GameBalance : Screen("game_balance")
}
