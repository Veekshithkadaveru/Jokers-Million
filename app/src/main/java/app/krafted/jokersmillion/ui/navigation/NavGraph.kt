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
    object Quiz : Screen("quiz/{category}") {
        fun createRoute(category: String) = "quiz/$category"
    }

    object AnswerReveal : Screen("answer_reveal")
    object Result :
        Screen("result/{category}?score={score}&correctCount={correctCount}&isPersonalBest={isPersonalBest}&starsEarned={starsEarned}&recordId={recordId}") {
        fun createRoute(
            category: String,
            score: Int,
            correctCount: Int,
            isPersonalBest: Boolean,
            starsEarned: Int,
            recordId: Int
        ) =
            "result/$category?score=$score&correctCount=$correctCount&isPersonalBest=$isPersonalBest&starsEarned=$starsEarned&recordId=$recordId"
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
        composable(Screen.Splash.route) { /* TODO: SplashScreen */ }
        composable(Screen.Home.route) { /* TODO: HomeScreen */ }
        composable(
            route = Screen.Quiz.route,
            arguments = listOf(navArgument("category") { type = NavType.StringType })
        ) { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category") ?: "PUNCHLINES"
        }
        composable(Screen.AnswerReveal.route) { /* TODO: AnswerRevealScreen */ }
        composable(
            route = Screen.Result.route,
            arguments = listOf(
                navArgument("category") { type = NavType.StringType },
                navArgument("score") { type = NavType.IntType; defaultValue = 0 },
                navArgument("correctCount") { type = NavType.IntType; defaultValue = 0 },
                navArgument("isPersonalBest") { type = NavType.BoolType; defaultValue = false },
                navArgument("starsEarned") { type = NavType.IntType; defaultValue = 0 },
                navArgument("recordId") { type = NavType.IntType; defaultValue = 0 }
            )
        ) { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category") ?: "PUNCHLINES"
            val score = backStackEntry.arguments?.getInt("score") ?: 0
            val correctCount = backStackEntry.arguments?.getInt("correctCount") ?: 0
            val isPersonalBest = backStackEntry.arguments?.getBoolean("isPersonalBest") ?: false
            val starsEarned = backStackEntry.arguments?.getInt("starsEarned") ?: 0
            val recordId = backStackEntry.arguments?.getInt("recordId") ?: 0
        }
        composable(Screen.Collection.route) { /* TODO: CollectionScreen */ }
        composable(
            route = Screen.Leaderboard.route,
            arguments = listOf(navArgument("category") { type = NavType.StringType })
        ) { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category") ?: "PUNCHLINES"
        }
    }
}
