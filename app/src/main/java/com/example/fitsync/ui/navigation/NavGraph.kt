package com.example.fitsync.ui.navigation

import MealEntry
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember

import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.fitsync.data.db.entry.WorkoutPlanEntry
import com.example.fitsync.ui.calendar.CalendarScreen
import com.example.fitsync.ui.catalog.CatalogScreen
import com.example.fitsync.ui.plan.PlanScreen
import com.example.fitsync.ui.stats.StatisticsScreen
import com.example.fitsync.ui.today.TodayScreen
import com.example.fitsync.ui.weight.WeightScreen

@Composable
fun NavigationGraph(navController: NavHostController) {
    val allExercises = remember { mutableStateListOf<WorkoutPlanEntry>() }
    val allFood = remember { mutableStateListOf<MealEntry>() }

    NavHost(
        navController = navController,
        startDestination = Screen.Today.route

    ) {
        composable(Screen.Today.route) {
            TodayScreen(allExercises)
        }
        composable(Screen.Plan.route) {
            PlanScreen(allExercises, allFood)
        }
        composable(Screen.Weight.route) {
            WeightScreen()
        }
        composable(Screen.Calendar.route) {
            CalendarScreen(allExercises)
        }
        composable(Screen.Stats.route) {
            StatisticsScreen()
        }
        composable(Screen.Catalog.route) {
            CatalogScreen()
        }
    }
}