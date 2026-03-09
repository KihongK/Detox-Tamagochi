package com.detox.tamagotchi.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.detox.tamagotchi.ui.appselector.AppSelectorScreen
import com.detox.tamagotchi.ui.collection.CollectionScreen
import com.detox.tamagotchi.ui.main.MainScreen
import com.detox.tamagotchi.ui.settings.GameBalanceSettingsScreen
import com.detox.tamagotchi.ui.settings.SettingsScreen
import com.detox.tamagotchi.ui.splash.SplashScreen

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Splash.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onReady = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Main.route) {
            MainScreen(
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAppSelector = {
                    navController.navigate(Screen.AppSelector.route)
                },
                onNavigateToGameBalance = {
                    navController.navigate(Screen.GameBalance.route)
                },
                onNavigateToCollection = {
                    navController.navigate(Screen.Collection.route)
                }
            )
        }
        composable(Screen.AppSelector.route) {
            AppSelectorScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Screen.GameBalance.route) {
            GameBalanceSettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Collection.route) {
            CollectionScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
