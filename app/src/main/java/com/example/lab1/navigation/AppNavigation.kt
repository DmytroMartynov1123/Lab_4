package com.example.lab1.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.lab1.ui.OverviewDetailsSubScreen
import com.example.lab1.ui.OverviewMainSubScreen

// ЛР №1 (Пункт 5): Власні елементи нижньої навігації
enum class AppDestinations(
    val title: String,
    val code: String
) {
    OVERVIEW("Огляд", "01"),
    MODULES("Модулі", "02"),
    WORKSPACE("Профіль", "03")
}

// ЛР №2 (Пункти 1–2): Внутрішня навігація з двома переходами
@Composable
fun OverviewNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "overview_home"
    ) {
        composable("overview_home") {
            OverviewMainSubScreen(
                onOpenDetails = { navController.navigate("overview_details") }
            )
        }
        composable("overview_details") {
            OverviewDetailsSubScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}