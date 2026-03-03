package com.gradeengine.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gradeengine.ui.screens.AddAssignmentScreen
import com.gradeengine.ui.screens.AddCategoryScreen
import com.gradeengine.ui.screens.CourseListScreen
import com.gradeengine.ui.screens.DashboardScreen
import com.gradeengine.ui.screens.SettingsScreen
import com.gradeengine.ui.viewmodel.CourseListViewModel
import com.gradeengine.ui.viewmodel.GradeViewModel

object Routes {
    const val COURSE_LIST     = "course_list"          // ← new start destination
    const val DASHBOARD       = "dashboard"
    const val ADD_CATEGORY    = "add_category"
    const val ADD_ASSIGNMENT  = "add_assignment/{categoryIndex}"
    const val SETTINGS        = "settings"

    fun addAssignment(categoryIndex: Int) = "add_assignment/$categoryIndex"
}

@Composable
fun GlassGradeNavHost() {
    val navController = rememberNavController()

    // Both ViewModels are activity-scoped — shared across all destinations
    val courseListViewModel: CourseListViewModel = viewModel()
    val gradeViewModel: GradeViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.COURSE_LIST) {

        // ── Course List (home) ────────────────────────────────────────────────
        composable(Routes.COURSE_LIST) {
            CourseListScreen(
                courseListViewModel = courseListViewModel,
                gradeViewModel = gradeViewModel,
                onOpenCourse = { navController.navigate(Routes.DASHBOARD) }
            )
        }

        // ── Dashboard ─────────────────────────────────────────────────────────
        composable(Routes.DASHBOARD) {
            DashboardScreen(
                viewModel = gradeViewModel,
                onAddCategory = { navController.navigate(Routes.ADD_CATEGORY) },
                onAddAssignment = { idx -> navController.navigate(Routes.addAssignment(idx)) },
                onSettings = { navController.navigate(Routes.SETTINGS) },
                onBack = { navController.popBackStack() }
            )
        }

        // ── Add Category ──────────────────────────────────────────────────────
        composable(Routes.ADD_CATEGORY) {
            AddCategoryScreen(
                viewModel = gradeViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // ── Add Assignment ────────────────────────────────────────────────────
        composable(
            route = Routes.ADD_ASSIGNMENT,
            arguments = listOf(navArgument("categoryIndex") { type = NavType.IntType })
        ) { backStack ->
            val categoryIndex = backStack.arguments?.getInt("categoryIndex") ?: 0
            AddAssignmentScreen(
                viewModel = gradeViewModel,
                categoryIndex = categoryIndex,
                onBack = { navController.popBackStack() }
            )
        }

        // ── Settings ──────────────────────────────────────────────────────────
        composable(Routes.SETTINGS) {
            SettingsScreen(
                viewModel = gradeViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
