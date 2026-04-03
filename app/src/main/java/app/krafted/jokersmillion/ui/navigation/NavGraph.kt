package app.krafted.jokersmillion.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object Quiz : Screen("quiz")
    object Collection : Screen("collection")
    object Leaderboard : Screen("leaderboard")
}

@Composable
fun JokersNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(350)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(350)
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(350)
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(350)
            )
        }
    ) {
        composable(Screen.Splash.route) {
            app.krafted.jokersmillion.ui.SplashScreen(
                onTimeout = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Home.route) {
            app.krafted.jokersmillion.ui.HomeScreen(
                onPlayClick = { navController.navigate(Screen.Quiz.route) },
                onCollectionClick = { navController.navigate(Screen.Collection.route) },
                onLeaderboardClick = { navController.navigate(Screen.Leaderboard.route) }
            )
        }
        composable(route = Screen.Quiz.route) {
            app.krafted.jokersmillion.ui.GameScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Collection.route) {
            app.krafted.jokersmillion.ui.CollectionScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable(route = Screen.Leaderboard.route) {
            app.krafted.jokersmillion.ui.LeaderboardScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
