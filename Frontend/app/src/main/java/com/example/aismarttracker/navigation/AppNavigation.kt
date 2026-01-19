package com.example.aismarttracker.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.aismarttracker.ui.dashboard.DashboardScreen
import com.example.aismarttracker.ui.habits.CreateHabitScreen
import com.example.aismarttracker.ui.habits.EditHabitScreen
import com.example.aismarttracker.ui.habits.HabitLogScreen
import com.example.aismarttracker.ui.habits.HabitProgressScreen
import com.example.aismarttracker.ui.profile.ProfileScreen
import com.google.gson.Gson

object AppRoutes {
    const val MAIN_APP_SCREEN = "main_app"

    const val DASHBOARD = "dashboard/{userId}"
    const val PROFILE = "profile/{userId}"
    const val CREATE_HABIT = "create_habit/{userId}"
    const val EDIT_HABIT = "edit_habit"
    const val HABIT_LOGS = "habit_logs"
    const val HABIT_PROGRESS = "habit_progress"

    fun dashboardScreen(userId: Int) = "dashboard/$userId"
    fun profileScreen(userId: Int) = "profile/$userId"
    fun createHabitScreen(userId: Int) = "create_habit/$userId"
    fun editHabitScreen(habitJson: String) = "$EDIT_HABIT?habit=$habitJson"
    fun habitLogsScreen(habitJson: String) = "$HABIT_LOGS?habit=$habitJson"
    fun habitProgressScreen(habitJson: String) = "$HABIT_PROGRESS?habit=$habitJson"
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    userId: Int
) {
    NavHost(
        navController = navController,
        startDestination = AppRoutes.MAIN_APP_SCREEN
    ) {

        composable(route = AppRoutes.MAIN_APP_SCREEN) {

            DashboardScreen(
                userId = userId,
                onNavigateToProfile = { navController.navigate(AppRoutes.profileScreen(userId)) },
                onNavigateToCreateHabit = { navController.navigate(AppRoutes.createHabitScreen(userId)) },
                onNavigateToHabitLogs = { habit ->
                    val habitJson = Gson().toJson(habit)
                    navController.navigate(AppRoutes.habitLogsScreen(habitJson))
                },
                onNavigateToEditHabit = { habit ->
                    val habitJson = Gson().toJson(habit)
                    navController.navigate(AppRoutes.editHabitScreen(habitJson))
                },
                onNavigateToHabitProgress = { habit ->
                    val habitJson = Gson().toJson(habit)
                    navController.navigate(AppRoutes.habitProgressScreen(habitJson))
                }
            )
        }



        composable(
            route = AppRoutes.PROFILE,
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) {
            ProfileScreen(viewModel = viewModel())
        }

        composable(
            route = AppRoutes.CREATE_HABIT,
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) {
            CreateHabitScreen(
                userId = userId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "${AppRoutes.HABIT_LOGS}?habit={habit}",
            arguments = listOf(navArgument("habit") { type = NavType.StringType })
        ) { backStackEntry ->
            val habitJson = backStackEntry.arguments?.getString("habit")
            if (habitJson != null) {
                HabitLogScreen(
                    habitJson = habitJson,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToEditHabit = { updatedHabitJson ->
                        navController.navigate(AppRoutes.editHabitScreen(updatedHabitJson))
                    }
                )
            }
        }

        composable(
            route = "${AppRoutes.EDIT_HABIT}?habit={habit}",
            arguments = listOf(navArgument("habit") { type = NavType.StringType })
        ) { backStackEntry ->
            val habitJson = backStackEntry.arguments?.getString("habit")
            if (habitJson != null) {
                val habit = Gson().fromJson(
                    habitJson,
                    com.example.aismarttracker.network.HabitResponse::class.java
                )
                EditHabitScreen(
                    habit = habit,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        composable(
            route = "${AppRoutes.HABIT_PROGRESS}?habit={habit}",
            arguments = listOf(navArgument("habit") { type = NavType.StringType })
        ) { backStackEntry ->
            val habitJson = backStackEntry.arguments?.getString("habit")
            if (habitJson != null) {
                HabitProgressScreen(
                    habitJson = habitJson,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
