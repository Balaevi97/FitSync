import androidx.compose.runtime.Composable

import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
@Composable
fun NavigationGraph(navController: NavHostController) {

    NavHost(
        navController = navController,
        startDestination = Screen.Today.route

    ) {
        composable(Screen.Today.route) {
            TodayScreen()
        }
        composable(Screen.Plan.route) {
            PlanScreen()
        }
        composable(Screen.Weight.route) {
            WeightScreen()
        }
        composable(Screen.Calendar.route) {
            CalendarScreen()
        }
        composable(Screen.Stats.route) {
            StatisticsScreen()
        }
    }
}