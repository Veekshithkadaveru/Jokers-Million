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
    object Quiz : Screen("quiz/{category}") {
        fun createRoute(category: String) = "quiz/$category"
    }
    object AnswerReveal : Screen("answer_reveal")
    object Result : Screen("result/{category}") {
        fun createRoute(category: String) = "result/$category"
    }
    object Collection : Screen("collection")
    object Leaderboard : Screen("leaderboard/{category}") {
        fun createRoute(category: String) = "leaderboard/$category"
    }
}

@Composable
fun JokersNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, animationSpec = tween(350))
        },
        exitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, animationSpec = tween(350))
        },
        popEnterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, animationSpec = tween(350))
        },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, animationSpec = tween(350))
        }
    ) {
        composable(Screen.Splash.route) { /* TODO: SplashScreen */ }
        composable(Screen.Home.route) { /* TODO: HomeScreen */ }
        composable(Screen.Quiz.route) { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category") ?: ""
            /* TODO: QuizScreen */
        }
        composable(Screen.AnswerReveal.route) { /* TODO: AnswerRevealScreen */ }
        composable(Screen.Result.route) { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category") ?: ""
            /* TODO: ResultScreen */
        }
        composable(Screen.Collection.route) { /* TODO: CollectionScreen */ }
        composable(Screen.Leaderboard.route) { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category") ?: ""
            /* TODO: LeaderboardScreen */
        }
    }
}
