package app.krafted.jokersmillion.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object Quiz : Screen("quiz")

    object AnswerReveal : Screen("answer_reveal")
    object Result :
        Screen("result?score={score}&correctCount={correctCount}&isPersonalBest={isPersonalBest}&starsEarned={starsEarned}&recordId={recordId}") {
        fun createRoute(
            score: Int,
            correctCount: Int,
            isPersonalBest: Boolean,
            starsEarned: Int,
            recordId: Int
        ) =
            "result?score=$score&correctCount=$correctCount&isPersonalBest=$isPersonalBest&starsEarned=$starsEarned&recordId=$recordId"
    }

    object Collection : Screen("collection")
    object Leaderboard : Screen("leaderboard")
}

@Composable
fun JokersNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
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
        composable(Screen.Splash.route) { }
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
        composable(Screen.AnswerReveal.route) { }
        composable(
            route = Screen.Result.route,
            arguments = listOf(
                navArgument("score") { type = NavType.IntType; defaultValue = 0 },
                navArgument("correctCount") { type = NavType.IntType; defaultValue = 0 },
                navArgument("isPersonalBest") { type = NavType.BoolType; defaultValue = false },
                navArgument("starsEarned") { type = NavType.IntType; defaultValue = 0 },
                navArgument("recordId") { type = NavType.IntType; defaultValue = 0 }
            )
        ) { backStackEntry ->
            val score = backStackEntry.arguments?.getInt("score") ?: 0
            val correctCount = backStackEntry.arguments?.getInt("correctCount") ?: 0
            val isPersonalBest = backStackEntry.arguments?.getBoolean("isPersonalBest") ?: false
            val starsEarned = backStackEntry.arguments?.getInt("starsEarned") ?: 0
            val recordId = backStackEntry.arguments?.getInt("recordId") ?: 0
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
