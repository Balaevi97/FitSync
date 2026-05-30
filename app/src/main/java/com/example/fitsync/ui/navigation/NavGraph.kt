package com.example.fitsync.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.fitsync.data.db.entry.MealEntry
import com.example.fitsync.data.db.entry.WorkoutPlanEntry
import com.example.fitsync.data.model.CatalogViewModel
import com.example.fitsync.data.model.WorkoutViewModel
import com.example.fitsync.ui.calendar.CalendarScreen
import com.example.fitsync.ui.catalog.CatalogScreen
import com.example.fitsync.ui.plan.PlanScreen
import com.example.fitsync.ui.stats.StatisticsScreen
import com.example.fitsync.ui.today.TodayScreen
import com.example.fitsync.ui.weight.WeightScreen

@Composable
fun NavigationGraph(navController: NavHostController) {
    val workoutViewModel: WorkoutViewModel = viewModel()
    val catalogViewModel: CatalogViewModel = viewModel()

    // ბაზიდან ჩატვირთვა
    val exercisesFlow by workoutViewModel.allExercises.collectAsState(initial = emptyList())
    val foodFlow by catalogViewModel.allFood.collectAsState(initial = emptyList())

    // SnapshotStateList-ებში გადაყვანა
    val allExercises = remember { mutableStateListOf<WorkoutPlanEntry>() }
    val allFood = remember { mutableStateListOf<MealEntry>() }

    // ბაზის ცვლილებები SnapshotStateList-ში ასახე
    LaunchedEffect(exercisesFlow) {
        allExercises.clear()
        allExercises.addAll(exercisesFlow)
    }
    LaunchedEffect(foodFlow) {
        allFood.clear()
        allFood.addAll(foodFlow)
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Today.route

    ) {
        composable(Screen.Today.route) {
            TodayScreen(allExercises, allFood)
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