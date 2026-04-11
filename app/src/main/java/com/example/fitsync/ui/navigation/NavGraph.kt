import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember

import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.fitsync.ui.plan.Exercise
import com.example.fitsync.ui.plan.PlanScreen
import com.example.fitsync.ui.weight.WeightScreen

@Composable
fun NavigationGraph(navController: NavHostController) {
    val allExercises = remember { mutableStateListOf<Exercise>() }
    NavHost(
        navController = navController,
        startDestination = Screen.Today.route

    ) {
        composable(Screen.Today.route) {
            TodayScreen(allExercises)
        }
        composable(Screen.Plan.route) {
            PlanScreen(allExercises)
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
    }
}