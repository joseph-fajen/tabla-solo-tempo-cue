package com.jfajen.tablacue.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.jfajen.tablacue.audio.ClickPlayer
import com.jfajen.tablacue.ui.screens.PerformanceScreen
import com.jfajen.tablacue.ui.screens.SetupScreen
import com.jfajen.tablacue.ui.screens.SoloEditorScreen
import com.jfajen.tablacue.ui.viewmodel.SoloViewModel

/**
 * Navigation graph for the app.
 */
@Composable
fun NavGraph(
    navController: NavHostController,
    viewModel: SoloViewModel,
    clickPlayer: ClickPlayer
) {
    NavHost(
        navController = navController,
        startDestination = Routes.Setup.route
    ) {
        // Setup screen
        composable(Routes.Setup.route) {
            SetupScreen(
                viewModel = viewModel,
                onCreateSolo = {
                    navController.navigate(Routes.Editor.createRoute(null))
                },
                onEditSolo = { soloId ->
                    navController.navigate(Routes.Editor.createRoute(soloId))
                },
                onPlaySolo = { soloId ->
                    navController.navigate(Routes.Performance.createRoute(soloId))
                }
            )
        }

        // Performance screen
        composable(
            route = Routes.Performance.routePattern,
            arguments = listOf(navArgument("soloId") { type = NavType.StringType })
        ) { backStackEntry ->
            val soloId = backStackEntry.arguments?.getString("soloId") ?: return@composable
            PerformanceScreen(
                soloId = soloId,
                viewModel = viewModel,
                clickPlayer = clickPlayer,
                onBack = { navController.popBackStack() }
            )
        }

        // Solo editor screen
        composable(
            route = Routes.Editor.routePattern,
            arguments = listOf(navArgument("soloId") {
                type = NavType.StringType
                nullable = true
            })
        ) { backStackEntry ->
            val soloId = backStackEntry.arguments?.getString("soloId")
            SoloEditorScreen(
                soloId = soloId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
