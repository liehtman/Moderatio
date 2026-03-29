package com.moderatio.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.moderatio.app.ui.analysis.AnalysisScreen
import com.moderatio.app.ui.drinkpicker.DrinkPickerScreen
import com.moderatio.app.ui.home.HomeScreen
import com.moderatio.app.ui.session.builder.SessionBuilderScreen
import com.moderatio.app.ui.session.detail.SessionDetailScreen
import com.moderatio.app.ui.session.newsession.NewSessionScreen

@Composable
fun ModeratioNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = Route.Home,
        modifier = modifier,
    ) {
        composable<Route.Home> {
            HomeScreen(
                onNewSession = { navController.navigate(Route.NewSession) },
                onSessionTap = { id -> navController.navigate(Route.SessionDetail(id)) },
                onAnalysis = { navController.navigate(Route.Analysis) },
            )
        }

        composable<Route.NewSession> {
            NewSessionScreen(
                onNext = { date, startTime, endTime ->
                    // Pass time range to SessionBuilder via its SavedStateHandle
                    navController.navigate(Route.SessionBuilder)
                    navController.currentBackStackEntry?.savedStateHandle?.apply {
                        set("date", date)
                        set("start_time", startTime)
                        set("end_time", endTime)
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }

        composable<Route.SessionBuilder> { backStackEntry ->
            SessionBuilderScreen(
                onAddDrink = { navController.navigate(Route.DrinkPicker) },
                onSaved = { sessionId ->
                    navController.navigate(Route.SessionDetail(sessionId)) {
                        popUpTo(Route.Home) { inclusive = false }
                    }
                },
                onBack = { navController.popBackStack() },
                savedStateHandle = backStackEntry.savedStateHandle,
            )
        }

        composable<Route.DrinkPicker> {
            DrinkPickerScreen(
                onDrinkSelected = { drinkOptionId ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("selected_drink_id", drinkOptionId)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() },
            )
        }

        composable<Route.SessionDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.SessionDetail>()
            SessionDetailScreen(
                sessionId = route.sessionId,
                onBack = { navController.popBackStack() },
                onDeleted = {
                    navController.popBackStack(Route.Home, inclusive = false)
                },
            )
        }

        composable<Route.Analysis> {
            AnalysisScreen(
                onSessionTap = { id -> navController.navigate(Route.SessionDetail(id)) },
                onBack = { navController.popBackStack() },
            )
        }
    }
}
